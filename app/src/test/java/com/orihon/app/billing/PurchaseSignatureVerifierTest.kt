package com.orihon.app.billing

import java.security.KeyPairGenerator
import java.security.Signature
import java.util.Base64
import org.junit.Assert.*
import org.junit.Test

class PurchaseSignatureVerifierTest {
    private val keyPair = KeyPairGenerator.getInstance("RSA").apply { initialize(2048) }.generateKeyPair()
    private val publicKey = Base64.getEncoder().encodeToString(keyPair.public.encoded)
    private val json = """{"packageName":"com.orihon.app","productId":"orihon_edition_2028","purchaseState":0}"""
    private fun sign(data: String): String = Base64.getEncoder().encodeToString(Signature.getInstance("SHA1withRSA").run {
        initSign(keyPair.private)
        update(data.toByteArray(Charsets.UTF_8))
        sign()
    })

    @Test fun `original receipt bytes verify`() {
        assertTrue(PurchaseSignatureVerifier.verify(publicKey, json, sign(json)))
    }
    @Test fun `tampered product receipt cannot unlock`() {
        assertFalse(PurchaseSignatureVerifier.verify(publicKey, json.replace("2028", "2029"), sign(json)))
    }
    @Test fun `reserializing signed JSON invalidates signature`() {
        assertFalse(PurchaseSignatureVerifier.verify(publicKey, json + " ", sign(json)))
    }
    @Test fun `missing malformed or wrong keys fail closed`() {
        assertFalse(PurchaseSignatureVerifier.verify("", json, sign(json)))
        assertFalse(PurchaseSignatureVerifier.verify("not a key", json, sign(json)))
        assertFalse(PurchaseSignatureVerifier.verify(publicKey, json, "not a signature"))
        val other = KeyPairGenerator.getInstance("RSA").apply { initialize(2048) }.generateKeyPair()
        assertFalse(PurchaseSignatureVerifier.verify(Base64.getEncoder().encodeToString(other.public.encoded), json, sign(json)))
    }
    @Test fun `only explicit purchased raw order state can grant`() {
        val valid = ReceiptClaims("com.orihon.app", listOf("orihon_edition_2028"), "token", 123456L, 0, 1)
        assertTrue(valid.matches("com.orihon.app"))
        for (rawState in listOf(null, -1, 1, 2, 4)) assertFalse(valid.copy(rawPurchaseState = rawState).matches("com.orihon.app"))
        assertFalse(valid.copy(packageName = "another.app").matches("com.orihon.app"))
        assertFalse(valid.copy(products = emptyList()).matches("com.orihon.app"))
        assertFalse(valid.copy(token = "").matches("com.orihon.app"))
        assertFalse(valid.copy(quantity = 2).matches("com.orihon.app"))
    }

    @Test fun `product ids are strict and never inferred from current date`() {
        assertEquals(2028, EditionProduct.year("orihon_edition_2028"))
        assertEquals("orihon_edition_2028", EditionProduct.id(2028))
        for (value in listOf("orihon_edition_2028_bonus", "orihon_edition_-2028", "orihon_edition_9999", "orihon_edition_20", "year_2028")) {
            assertNull(EditionProduct.year(value))
        }
    }
}
