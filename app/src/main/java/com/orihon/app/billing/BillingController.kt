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
            mutableState.update { it.copy(ready = false, busy = false, price = null, message = "Purchases are not available in this build.") }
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
                if (!closed) mutableState.update { it.copy(ready = false, busy = false, message = "Google Play could not connect. Try again when you are online.") }
                throw cancelled
            } catch (_: Exception) {
                mutableState.update { it.copy(ready = false, busy = false, message = "Google Play could not connect. Try again when you are online.") }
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
                        mutableState.update { it.copy(message = "Your saved Editions still work offline. ${messageFor(result)}") }
                        return@withLock
                    }
                    process(purchases, authoritative = true)
                    if (canSell(CURRENT_EDITION)) {
                        val offer = withTimeout(20_000) { queryOffer(CURRENT_EDITION) }
                        mutableState.update { it.copy(price = offer?.offer?.formattedPrice, message = it.message ?: if (offer == null) "This Edition is not available from Google Play yet." else null) }
                    } else mutableState.update { it.copy(price = null) }
                } catch (cancelled: CancellationException) {
                    if (!closed) mutableState.update { it.copy(message = "Google Play took too long to respond. Your saved Editions still work offline.") }
                    throw cancelled
                } catch (_: Exception) {
                    mutableState.update { it.copy(message = "Could not check purchases. Your saved Editions still work offline.") }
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
            mutableState.update { it.copy(message = "This Edition is not available to purchase yet.") }
            return
        }
        if (store.entitlements().owns(editionYear)) {
            mutableState.update { it.copy(message = "This Edition is already yours.") }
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
                        mutableState.update { it.copy(busy = false, price = null, message = "This Edition is not available from Google Play yet.") }
                        return@withLock
                    }
                    mutableState.update { it.copy(price = fresh.offer.formattedPrice) }
                    if (activity.isFinishing || activity.isDestroyed) {
                        mutableState.update { it.copy(busy = false, message = "Open Orihon again to finish your purchase.") }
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
                    if (!closed) mutableState.update { it.copy(busy = false, message = "Google Play took too long to respond. Try again.") }
                    throw cancelled
                } catch (_: Exception) {
                    mutableState.update { it.copy(busy = false, message = "Could not open Google Play. Try again.") }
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
                            if (purchases.isNullOrEmpty()) mutableState.update { it.copy(message = "Google Play is still checking the purchase. Tap Restore purchases to check again.") }
                            else process(purchases, authoritative = false)
                        }
                        BillingClient.BillingResponseCode.USER_CANCELED -> mutableState.update { it.copy(message = "Purchase cancelled. No changes were made.") }
                        else -> mutableState.update { it.copy(message = messageFor(result)) }
                    }
                } catch (cancelled: CancellationException) {
                    if (!closed) mutableState.update { it.copy(message = "The purchase is still being confirmed. Tap Restore purchases when you are online.") }
                    throw cancelled
                } catch (_: Exception) {
                    mutableState.update { it.copy(message = "The purchase could not be confirmed yet. Tap Restore purchases to try again.") }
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
            mutableState.update { it.copy(message = "This purchase could not be verified. Your saved Editions have not changed.") }
            return
        }
        val alreadyConfirmed = withContext(Dispatchers.IO) { store.confirmedTokens() }
        for (purchase in completed) {
            if (!purchase.isAcknowledged && purchase.purchaseToken !in alreadyConfirmed) {
                val result = withTimeout(20_000) { acknowledge(purchase.purchaseToken) }
                if (result.responseCode != BillingClient.BillingResponseCode.OK) {
                    mutableState.update { it.copy(message = "The purchase is still being confirmed. Tap Restore purchases when you are online.") }
                    return
                }
            }
        }
        val saved = withContext(Dispatchers.IO) {
            if (authoritative) store.replaceConfirmed(completed) else store.mergeConfirmed(completed)
        }
        if (!saved) {
            mutableState.update { it.copy(message = "Could not save your purchase on this phone. Tap Restore purchases to try again.") }
            return
        }
        val owned = withContext(Dispatchers.IO) { store.entitlements().ownedYears }
        val changed = owned != mutableState.value.ownedEditionYears
        val pending = matching.any { it.purchaseState == Purchase.PurchaseState.PENDING }
        mutableState.update { it.copy(
            ownedEditionYears = owned,
            message = when {
                pending -> "Purchase pending. The Year unlocks when Google Play confirms payment."
                !authoritative && completed.isNotEmpty() -> "Your Edition is ready. The page can now turn itself."
                authoritative && owned.isEmpty() -> "No purchased Editions were found for this Google Play account."
                authoritative -> "Your purchased Editions are restored."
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
                if (!closed) mutableState.update { it.copy(ready = false, busy = false, message = "Google Play is disconnected. Your saved Editions still work offline.") }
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
            return "Google Play could not complete the payment. Check your payment method in Google Play."
        }
        if (result.onPurchasesUpdatedSubResponseCode == BillingClient.OnPurchasesUpdatedSubResponseCode.USER_INELIGIBLE) {
            return "This Google Play offer is not available for your account. Restore purchases or try again."
        }
        return when (result.responseCode) {
        BillingClient.BillingResponseCode.USER_CANCELED -> "Purchase cancelled. No changes were made."
        BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED -> "This Edition is already yours. Restore purchases to use it here."
        BillingClient.BillingResponseCode.BILLING_UNAVAILABLE -> "Google Play purchases are unavailable on this phone."
        BillingClient.BillingResponseCode.ITEM_UNAVAILABLE -> "This Edition is not available from Google Play yet."
        BillingClient.BillingResponseCode.NETWORK_ERROR, BillingClient.BillingResponseCode.SERVICE_UNAVAILABLE,
        BillingClient.BillingResponseCode.SERVICE_DISCONNECTED -> "Google Play could not connect. Try again when you are online."
        else -> "Google Play could not complete the purchase. Please try again."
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
