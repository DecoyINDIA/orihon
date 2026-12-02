# Play Billing and offline ownership

Orihon uses Google Play Billing Library 9.1.0 for non-consumable Edition products.
The first product ID is `orihon_edition_2028`. There are no subscriptions,
consumables, ads, analytics identifiers, or account creation in this adapter.

## Public contract

- `BillingController(context, onEntitlementsChanged)` exposes
  `StateFlow<BillingUiState>` with `ready`, `busy`, `price`, `message`, and
  `ownedEditionYears`.
- `connect()` establishes one Play connection and checks purchases. Call
  `refresh()` on resume or when the user chooses Restore purchases.
- `purchase(activity, editionYear)` opens Google's purchase UI only after an
  explicit user action. A fresh product query supplies the localized price and
  one-time purchase offer token. Rental and preorder offers are excluded.
- `close()` cancels work and closes the service connection.
- `BillingReceiptStore(context).entitlements()` reconstructs offline rights
  independently of a screen or Activity, including from the wallpaper service.

## Verification and persistence

Receipts are checked against the app's configured Play licensing public key using
RSA SHA-1 signatures over the exact original JSON bytes. Checks also require the
current application package, a completed purchase state, a nonempty token,
one-unit quantity, and recognized Edition product IDs. An empty or malformed
key cannot unlock purchases. This is the public licensing key, not an APK signing
key or a secret.

Every completed receipt is acknowledged before it is granted or persisted.
Acknowledgement confirmation is stored alongside the unmodified signed receipt;
the app never edits JSON to manufacture an acknowledged signature. Cached receipts
are re-verified whenever ownership is read. Raw tokens and signatures are not
logged or displayed. Android backup is disabled by the application manifest.

Purchase callbacks are partial updates, so they merge new confirmed receipts.
A successful complete INAPP query replaces the cache, removing disappeared or
revoked purchases and their bonus Edition. Failed, offline, unverified, or
unacknowledged responses preserve previously verified rights. Pending transactions
do not unlock or get acknowledged. Restore and resume queries retry outstanding
acknowledgements. No purchase is consumed.

The billing adapter deliberately uses **UTC** for the 1 October cutoff on every
device and restore. A product for Edition N bought during year N on or after
1 October UTC grants N+1 as well. Purchasing an old Edition in a later year does
not grant another Edition. This date basis must be stated in the final commercial
terms; it avoids timezone-dependent restore results.

## Enablement and limits

Configure `-Porihon.playPublicKey=<Play public key>` in the release build and create
the non-consumable product and buy option in Play Console. Reference builds and
pre-Edition dates cannot open purchases. Production content must separately pass
the release content gate. No prices are invented when Play has no eligible offer.
The current adapter sells only the first Edition; adding a later catalogue must
also update the explicit sale allowlist.

Client verification supports the offline-first, account-free architecture. It
cannot stop a patched APK or discover a revocation while the device is offline.
Google recommends server validation for stronger fraud and revocation protection.
A future backend would require an explicit privacy/product decision. No backend
is silently provisioned here.

## Required store tests

Use a Play internal test track and license tester before enabling production sales.
Verify completed payment, cancellation, pending completion/cancellation, offline
restore, reinstall, acknowledgement retry, successful refund revocation, regional
price display, and both sides of the UTC October boundary. Check bonus revocation
and keep an earlier Edition working after rollover. Automated signature and
product-ID tests do not prove real Google Play purchase behavior.

## Primary references

- [Billing 9 migration](https://developer.android.com/google/play/billing/migrate-gpblv9):
  version 9.1.0, current query signatures, explicit pending-purchase configuration,
  and automatic reconnection.
- [Billing integration](https://developer.android.com/google/play/billing/integrate):
  purchase states, acknowledgement, restoration, and lifecycle queries.
- [Purchase API](https://developer.android.com/reference/com/android/billingclient/api/Purchase):
  signed original JSON, package, products, purchase state, and timestamp.
- [One-time offer API](https://developer.android.com/reference/com/android/billingclient/api/ProductDetails.OneTimePurchaseOfferDetails):
  localized prices, buy offer tokens, rentals, and preorders.
- [Google Play licensing key](https://developer.android.com/google/play/licensing/client-side-verification):
  application-specific RSA public keys.
- [Google Play signature verification](https://developer.android.com/games/playgames/native-pc/billing):
  Play's RSA SHA-1 signature scheme.
- [Fraud and abuse guidance](https://developer.android.com/google/play/billing/security):
  server verification and acknowledgement recommendations.
