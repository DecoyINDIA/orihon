package com.orihon.core

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

enum class PurchaseState { PURCHASED, PENDING, REVOKED }

/** The Android billing adapter supplies authenticated store state, never a UI toggle. */
data class EditionPurchase(
    val editionYear: Int,
    val purchasedAt: Instant,
    val state: PurchaseState = PurchaseState.PURCHASED,
    /** Persist the date basis with a verified receipt; changing the phone timezone must not add an Edition. */
    val purchaseZoneId: String = "UTC",
) {
    init { require(editionYear in 2000..9998); ZoneId.of(purchaseZoneId) }
    val purchasedOn: LocalDate get() = purchasedAt.atZone(ZoneId.of(purchaseZoneId)).toLocalDate()
}

data class Entitlements(val ownedYears: Set<Int> = emptySet()) {
    fun owns(editionYear: Int): Boolean = editionYear in ownedYears
    val latestOwnedYear: Int? get() = ownedYears.maxOrNull()

    companion object {
        fun fromPurchases(purchases: List<EditionPurchase>): Entitlements = Entitlements(
            purchases.filter { it.state == PurchaseState.PURCHASED }.flatMap { purchase ->
                val date = purchase.purchasedOn
                // Buying an old Edition in a later year does not grant that later year's successor.
                if (date.year == purchase.editionYear && !date.isBefore(LocalDate.of(purchase.editionYear, 10, 1))) {
                    listOf(purchase.editionYear, purchase.editionYear + 1)
                } else listOf(purchase.editionYear)
            }.toSet(),
        )
    }
}

sealed interface PurchaseSnapshot {
    data class Verified(val purchases: List<EditionPurchase>) : PurchaseSnapshot
    data object Unavailable : PurchaseSnapshot
}

object OwnershipSync {
    /** A failed/offline query must not erase purchases. Only a successful complete snapshot can revoke. */
    fun reconcile(cached: Entitlements, snapshot: PurchaseSnapshot): Entitlements = when (snapshot) {
        is PurchaseSnapshot.Verified -> Entitlements.fromPurchases(snapshot.purchases)
        PurchaseSnapshot.Unavailable -> cached
    }
}
