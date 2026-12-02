package com.orihon.app.billing

import android.content.Context
import com.android.billingclient.api.Purchase
import com.orihon.app.BuildConfig
import com.orihon.core.EditionPurchase
import com.orihon.core.Entitlements
import java.time.Instant
import org.json.JSONArray
import org.json.JSONObject

/** No boolean "paid" preference is trusted. Rights are reconstructed from signed receipts. */
class BillingReceiptStore(context: Context) {
    private val appContext = context.applicationContext
    private val preferences = appContext.getSharedPreferences("orihon_verified_receipts_v1", Context.MODE_PRIVATE)
    private val publicKey: String get() = BuildConfig.PLAY_BILLING_PUBLIC_KEY

    fun entitlements(): Entitlements = Entitlements.fromPurchases(records().flatMap { record ->
        val purchase = record.purchase
        purchase.products.mapNotNull { EditionProduct.year(it) }.map { year ->
            EditionPurchase(year, Instant.ofEpochMilli(purchase.purchaseTime), purchaseZoneId = "UTC")
        }
    })

    internal fun isAuthenticCompleted(purchase: Purchase): Boolean = runCatching {
        val original = JSONObject(purchase.originalJson)
        // PBL maps every raw state except 4 to PURCHASED, including a missing raw state.
        // Check the signed order state explicitly so canceled/malformed data cannot grant rights.
        ReceiptClaims(purchase.packageName, purchase.products, purchase.purchaseToken,
            purchase.purchaseTime, original.optInt("purchaseState", -1), purchase.quantity)
            .matches(appContext.packageName) &&
            purchase.purchaseState == Purchase.PurchaseState.PURCHASED &&
            PurchaseSignatureVerifier.verify(publicKey, purchase.originalJson, purchase.signature)
    }.getOrDefault(false)

    internal fun confirmedTokens(): Set<String> = records().mapTo(mutableSetOf()) { it.purchase.purchaseToken }

    /** Called only after a complete successful query and all necessary acknowledgements succeed. */
    internal fun replaceConfirmed(purchases: List<Purchase>): Boolean = write(purchases)

    /** Purchase-update callbacks are partial; they must not revoke unrelated Editions. */
    internal fun mergeConfirmed(purchases: List<Purchase>): Boolean {
        val merged = (records().map { it.purchase } + purchases).associateBy { it.purchaseToken }.values.toList()
        return write(merged)
    }

    private fun write(purchases: List<Purchase>): Boolean {
        if (purchases.any { !isAuthenticCompleted(it) }) return false
        val array = JSONArray()
        purchases.distinctBy { it.purchaseToken }.forEach { purchase ->
            // The original signed JSON may still say acknowledged=false immediately after a
            // successful acknowledgePurchase response. Preserve its bytes and store that response
            // separately. Never edit signed JSON to make it appear acknowledged.
            array.put(JSONObject().put("json", purchase.originalJson).put("signature", purchase.signature).put("acknowledged", true))
        }
        val previous = preferences.getString("receipts", null)
        if (preferences.edit().putString("receipts", array.toString()).commit()) return true
        // A failed disk commit may still change SharedPreferences memory. Keep independent
        // wallpaper readers consistent with the failed result reported by BillingController.
        val rollback = preferences.edit()
        if (previous == null) rollback.remove("receipts") else rollback.putString("receipts", previous)
        rollback.commit()
        return false
    }

    private data class Record(val purchase: Purchase)
    private fun records(): List<Record> {
        if (publicKey.isBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(preferences.getString("receipts", "[]"))
            buildList {
                for (index in 0 until array.length()) {
                    runCatching {
                        val value = array.getJSONObject(index)
                        val purchase = Purchase(value.getString("json"), value.getString("signature"))
                        if (value.optBoolean("acknowledged", false) && isAuthenticCompleted(purchase)) add(Record(purchase))
                    }
                }
            }
        }.getOrDefault(emptyList())
    }
}
