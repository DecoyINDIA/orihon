package com.orihon.app.billing

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import com.orihon.app.BuildConfig
import com.orihon.app.R
import java.time.LocalDate
import java.time.ZoneOffset
import kotlin.coroutines.resume
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout

/** UI observes this state; no developer key, purchase token, or raw store error is shown. */
data class BillingUiState(
    val ready: Boolean = false,
    val busy: Boolean = false,
    val price: String? = null,
    val message: String? = null,
    val ownedEditionYears: Set<Int> = emptySet(),
)

class BillingController(
    context: Context,
    private val onEntitlementsChanged: () -> Unit,
) : PurchasesUpdatedListener {
    private val appContext = context.applicationContext
    private val store = BillingReceiptStore(appContext)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val work = Mutex()
    private var connectionJob: Job? = null
    private var refreshJob: Job? = null
    private var closed = false
    @Volatile private var purchaseGeneration = 0L
    private val configured: Boolean get() = BuildConfig.PLAY_BILLING_PUBLIC_KEY.isNotBlank()
    private val mutableState = MutableStateFlow(BillingUiState(ownedEditionYears = store.entitlements().ownedYears))
    val state: StateFlow<BillingUiState> = mutableState.asStateFlow()

    private val client = BillingClient.newBuilder(appContext)
        .setListener(this)
        .enablePendingPurchases(PendingPurchasesParams.newBuilder().enableOneTimeProducts().build())
        .enableAutoServiceReconnection()
        .build()

    fun connect() {
        if (closed) return
        if (!configured) {
            mutableState.update { it.copy(ready = false, busy = false, price = null, message = appContext.getString(R.string.billing_unavailable_build)) }
            return
        }
        if (client.isReady) { refresh(); return }
        if (connectionJob?.isActive == true) return
        connectionJob = scope.launch {
            mutableState.update { it.copy(busy = true, message = null) }
            try {
                val result = withTimeout(20_000) { connectToPlay() }
                if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                    mutableState.update { it.copy(ready = true, busy = false) }
                    refresh()
                } else {
                    mutableState.update { it.copy(ready = false, busy = false, message = messageFor(result)) }
                }
            } catch (cancelled: CancellationException) {
                if (!closed) mutableState.update { it.copy(ready = false, busy = false, message = appContext.getString(R.string.billing_connection_failed)) }
                throw cancelled
            } catch (_: Exception) {
                mutableState.update { it.copy(ready = false, busy = false, message = appContext.getString(R.string.billing_connection_failed)) }
            }
        }
    }

    /** Call on resume and for Restore purchases. A failed query preserves signed offline rights. */
    fun refresh() {
        if (closed) return
        if (!configured || !client.isReady) { connect(); return }
        if (refreshJob?.isActive == true) return
        refreshJob = scope.launch {
            work.withLock {
                mutableState.update { it.copy(busy = true, message = null) }
                try {
                    val generation = purchaseGeneration
                    val (result, purchases) = withTimeout(20_000) { queryPurchases() }
                    // A partial purchase update received while this query was running is newer.
                    // Let that update merge first; a later resume/restore gets a fresh full snapshot.
                    if (generation != purchaseGeneration) return@withLock
                    if (result.responseCode != BillingClient.BillingResponseCode.OK) {
                        mutableState.update { it.copy(message = appContext.getString(R.string.billing_saved_editions_offline_error, messageFor(result))) }
                        return@withLock
                    }
                    process(purchases, authoritative = true)
                    if (canSell(CURRENT_EDITION)) {
                        val offer = withTimeout(20_000) { queryOffer(CURRENT_EDITION) }
                        mutableState.update { it.copy(price = offer?.offer?.formattedPrice, message = it.message ?: if (offer == null) appContext.getString(R.string.billing_edition_unavailable_play) else null) }
                    } else mutableState.update { it.copy(price = null) }
                } catch (cancelled: CancellationException) {
                    if (!closed) mutableState.update { it.copy(message = appContext.getString(R.string.billing_check_timeout)) }
                    throw cancelled
                } catch (_: Exception) {
                    mutableState.update { it.copy(message = appContext.getString(R.string.billing_check_failed)) }
                } finally {
                    if (!closed) mutableState.update { it.copy(busy = false, ready = client.isReady) }
                }
            }
        }
    }

    /** The only entry point that opens a purchase UI. Invoke only from an explicit user tap. */
    fun purchase(activity: Activity, editionYear: Int) {
        if (closed || mutableState.value.busy) return
        if (!configured || !canSell(editionYear)) {
            mutableState.update { it.copy(message = appContext.getString(R.string.billing_edition_not_on_sale)) }
            return
        }
        if (store.entitlements().owns(editionYear)) {
            mutableState.update { it.copy(message = appContext.getString(R.string.billing_already_owned)) }
            return
        }
        if (!client.isReady) { connect(); return }
        scope.launch {
            work.withLock {
                mutableState.update { it.copy(busy = true, message = null) }
                try {
                    // Do not launch with an old ProductDetails or offer token cached from an earlier session.
                    val fresh = withTimeout(20_000) { queryOffer(editionYear) }
                    if (fresh == null) {
                        mutableState.update { it.copy(busy = false, price = null, message = appContext.getString(R.string.billing_edition_unavailable_play)) }
                        return@withLock
                    }
                    mutableState.update { it.copy(price = fresh.offer.formattedPrice) }
                    if (activity.isFinishing || activity.isDestroyed) {
                        mutableState.update { it.copy(busy = false, message = appContext.getString(R.string.billing_open_app_to_finish)) }
                        return@withLock
                    }
                    val product = BillingFlowParams.ProductDetailsParams.newBuilder()
                        .setProductDetails(fresh.details)
                        .setOfferToken(requireNotNull(fresh.offer.offerToken))
                        .build()
                    val result = client.launchBillingFlow(activity, BillingFlowParams.newBuilder().setProductDetailsParamsList(listOf(product)).build())
                    if (result.responseCode != BillingClient.BillingResponseCode.OK) {
                        mutableState.update { it.copy(busy = false, message = messageFor(result)) }
                        if (result.responseCode == BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED) refresh()
                    }
                    // On success busy stays true until the store callback (including cancellation).
                } catch (cancelled: CancellationException) {
                    if (!closed) mutableState.update { it.copy(busy = false, message = appContext.getString(R.string.billing_purchase_timeout)) }
                    throw cancelled
                } catch (_: Exception) {
                    mutableState.update { it.copy(busy = false, message = appContext.getString(R.string.billing_open_play_failed)) }
                }
            }
        }
    }

    override fun onPurchasesUpdated(result: BillingResult, purchases: MutableList<Purchase>?) {
        if (closed) return
        purchaseGeneration++
        scope.launch {
            work.withLock {
                mutableState.update { it.copy(busy = true) }
                try {
                    when (result.responseCode) {
                        BillingClient.BillingResponseCode.OK -> {
                            if (purchases.isNullOrEmpty()) mutableState.update { it.copy(message = appContext.getString(R.string.billing_purchase_checking)) }
                            else process(purchases, authoritative = false)
                        }
                        BillingClient.BillingResponseCode.USER_CANCELED -> mutableState.update { it.copy(message = appContext.getString(R.string.billing_cancelled)) }
                        else -> mutableState.update { it.copy(message = messageFor(result)) }
                    }
                } catch (cancelled: CancellationException) {
                    if (!closed) mutableState.update { it.copy(message = appContext.getString(R.string.billing_confirmation_pending)) }
                    throw cancelled
                } catch (_: Exception) {
                    mutableState.update { it.copy(message = appContext.getString(R.string.billing_confirmation_failed)) }
                } finally {
                    if (!closed) mutableState.update { it.copy(busy = false) }
                }
            }
        }
    }

    private suspend fun process(purchases: List<Purchase>, authoritative: Boolean) {
        val matching = purchases.filter { purchase -> purchase.products.any { EditionProduct.year(it) != null } }
        val completed = matching.filter { it.purchaseState == Purchase.PurchaseState.PURCHASED }
        if (completed.any { !store.isAuthenticCompleted(it) }) {
            mutableState.update { it.copy(message = appContext.getString(R.string.billing_verification_failed)) }
            return
        }
        val alreadyConfirmed = withContext(Dispatchers.IO) { store.confirmedTokens() }
        for (purchase in completed) {
            if (!purchase.isAcknowledged && purchase.purchaseToken !in alreadyConfirmed) {
                val result = withTimeout(20_000) { acknowledge(purchase.purchaseToken) }
                if (result.responseCode != BillingClient.BillingResponseCode.OK) {
                    mutableState.update { it.copy(message = appContext.getString(R.string.billing_confirmation_pending)) }
                    return
                }
            }
        }
        val saved = withContext(Dispatchers.IO) {
            if (authoritative) store.replaceConfirmed(completed) else store.mergeConfirmed(completed)
        }
        if (!saved) {
            mutableState.update { it.copy(message = appContext.getString(R.string.billing_save_failed)) }
            return
        }
        val owned = withContext(Dispatchers.IO) { store.entitlements().ownedYears }
        val changed = owned != mutableState.value.ownedEditionYears
        val pending = matching.any { it.purchaseState == Purchase.PurchaseState.PENDING }
        mutableState.update { it.copy(
            ownedEditionYears = owned,
            message = when {
                pending -> appContext.getString(R.string.billing_payment_pending)
                !authoritative && completed.isNotEmpty() -> appContext.getString(R.string.billing_purchase_ready)
                authoritative && owned.isEmpty() -> appContext.getString(R.string.billing_none_found)
                authoritative -> appContext.getString(R.string.billing_restored)
                else -> it.message
            },
        ) }
        if (changed) onEntitlementsChanged()
    }

    private suspend fun connectToPlay(): BillingResult = suspendCancellableCoroutine { continuation ->
        client.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(result: BillingResult) {
                if (continuation.isActive) continuation.resume(result)
            }
            override fun onBillingServiceDisconnected() {
                if (!closed) mutableState.update { it.copy(ready = false, busy = false, message = appContext.getString(R.string.billing_disconnected)) }
            }
        })
    }

    private suspend fun queryPurchases(): Pair<BillingResult, List<Purchase>> = suspendCancellableCoroutine { continuation ->
        client.queryPurchasesAsync(QueryPurchasesParams.newBuilder().setProductType(BillingClient.ProductType.INAPP).build()) { result, purchases ->
            if (continuation.isActive) continuation.resume(result to purchases)
        }
    }

    private data class Offer(val details: ProductDetails, val offer: ProductDetails.OneTimePurchaseOfferDetails)
    private suspend fun queryOffer(year: Int): Offer? = suspendCancellableCoroutine { continuation ->
        val productId = EditionProduct.id(year)
        val query = QueryProductDetailsParams.newBuilder().setProductList(listOf(
            QueryProductDetailsParams.Product.newBuilder().setProductId(productId).setProductType(BillingClient.ProductType.INAPP).build(),
        )).build()
        client.queryProductDetailsAsync(query) { result, response ->
            if (!continuation.isActive) return@queryProductDetailsAsync
            if (result.responseCode != BillingClient.BillingResponseCode.OK) {
                continuation.resume(null)
                return@queryProductDetailsAsync
            }
            val details = response.productDetailsList.firstOrNull { it.productId == productId && it.productType == BillingClient.ProductType.INAPP }
            val offers = details?.oneTimePurchaseOfferDetailsList.orEmpty().filter {
                it.rentalDetails == null && it.preorderDetails == null && !it.offerToken.isNullOrBlank()
            }
            val selected = offers.firstOrNull { it.offerId.isNullOrBlank() } ?: offers.minByOrNull { it.priceAmountMicros }
            continuation.resume(if (details != null && selected != null) Offer(details, selected) else null)
        }
    }

    private suspend fun acknowledge(token: String): BillingResult = suspendCancellableCoroutine { continuation ->
        client.acknowledgePurchase(AcknowledgePurchaseParams.newBuilder().setPurchaseToken(token).build()) { result ->
            if (continuation.isActive) continuation.resume(result)
        }
    }

    private fun canSell(year: Int): Boolean = year == CURRENT_EDITION && !BuildConfig.REFERENCE_CONTENT && LocalDate.now(ZoneOffset.UTC).year >= year

    private fun messageFor(result: BillingResult): String {
        if (result.onPurchasesUpdatedSubResponseCode == BillingClient.OnPurchasesUpdatedSubResponseCode.PAYMENT_DECLINED_DUE_TO_INSUFFICIENT_FUNDS) {
            return appContext.getString(R.string.billing_payment_declined)
        }
        if (result.onPurchasesUpdatedSubResponseCode == BillingClient.OnPurchasesUpdatedSubResponseCode.USER_INELIGIBLE) {
            return appContext.getString(R.string.billing_offer_ineligible)
        }
        return when (result.responseCode) {
        BillingClient.BillingResponseCode.USER_CANCELED -> appContext.getString(R.string.billing_cancelled)
        BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED -> appContext.getString(R.string.billing_already_owned_restore)
        BillingClient.BillingResponseCode.BILLING_UNAVAILABLE -> appContext.getString(R.string.billing_phone_unavailable)
        BillingClient.BillingResponseCode.ITEM_UNAVAILABLE -> appContext.getString(R.string.billing_edition_unavailable_play)
        BillingClient.BillingResponseCode.NETWORK_ERROR, BillingClient.BillingResponseCode.SERVICE_UNAVAILABLE,
        BillingClient.BillingResponseCode.SERVICE_DISCONNECTED -> appContext.getString(R.string.billing_connection_failed)
        else -> appContext.getString(R.string.billing_purchase_failed)
        }
    }

    fun close() {
        if (closed) return
        closed = true
        scope.cancel()
        client.endConnection()
    }

    companion object { const val CURRENT_EDITION: Int = 2028 }
}
