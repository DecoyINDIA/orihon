package com.orihon.app.billing

import java.security.KeyFactory
import java.security.Signature
import java.security.interfaces.RSAPublicKey
import java.security.spec.X509EncodedKeySpec
import java.util.Base64

/** Verifies Play's original bytes. Never reserialize JSON before checking its signature. */
object PurchaseSignatureVerifier {
    fun verify(publicKeyBase64: String, signedData: String, signatureBase64: String): Boolean {
        if (publicKeyBase64.isBlank() || signedData.isBlank() || signatureBase64.isBlank()) return false
        return runCatching {
            val keyBytes = Base64.getDecoder().decode(publicKeyBase64.filterNot(Char::isWhitespace))
            val publicKey = KeyFactory.getInstance("RSA").generatePublic(X509EncodedKeySpec(keyBytes)) as RSAPublicKey
            if (publicKey.modulus.bitLength() < 2048) return false
            val signature = Base64.getDecoder().decode(signatureBase64.filterNot(Char::isWhitespace))
            Signature.getInstance("SHA1withRSA").run {
                initVerify(publicKey)
                update(signedData.toByteArray(Charsets.UTF_8))
                verify(signature)
            }
        }.getOrDefault(false)
    }
}

object EditionProduct {
    private val pattern = Regex("^orihon_edition_([0-9]{4})$")
    fun id(year: Int): String {
        require(year in 2000..9998)
        return "orihon_edition_$year"
    }
    fun year(productId: String): Int? = pattern.matchEntire(productId)?.groupValues?.get(1)?.toIntOrNull()?.takeIf { it in 2000..9998 }
}

/** Raw purchaseState in Play's signed order JSON uses 0 for completed, not the SDK enum 1. */
internal data class ReceiptClaims(
    val packageName: String,
    val products: List<String>,
    val token: String,
    val purchaseTimeMillis: Long,
    val rawPurchaseState: Int?,
    val quantity: Int,
) {
    fun matches(expectedPackage: String): Boolean = packageName == expectedPackage &&
        rawPurchaseState == 0 && token.isNotBlank() && purchaseTimeMillis > 0 && quantity == 1 &&
        products.isNotEmpty() && products.all { EditionProduct.year(it) != null }
}
