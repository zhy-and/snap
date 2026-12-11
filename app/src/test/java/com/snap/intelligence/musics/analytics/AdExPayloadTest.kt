package com.snap.intelligence.musics.analytics

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class AdExPayloadTest {
    @Test fun admobUsesActualEventCodeAndDollarValue() {
        val payload = AdExPayload.admob(
            appId = "com.snap.intelligence.musics", gaid = "gaid", userAgent = "ua",
            brand = "brand", model = "model", valueMicros = 1_250_000,
            currency = "USD", country = "us"
        )
        assertEquals("moj2j0", payload.eventCode)
        assertEquals("admob", payload.fields["ad_ex_platform"])
        assertEquals(1.25, payload.fields["ad_ex_value"])
        assertEquals("US", payload.fields["ad_ex_country"])
        assertFalse(payload.fields.containsKey("ad_ex_ecpm"))
    }

    @Test fun topOnUsesActualEventCodeAndEcpm() {
        val payload = AdExPayload.topOn(
            appId = "com.snap.intelligence.musics", gaid = "gaid", userAgent = "ua",
            brand = "brand", model = "model", networkName = "Moloco",
            ecpm = 3.75, currency = "USD", country = "gb"
        )
        assertEquals("ga6qhf", payload.eventCode)
        assertEquals("topon", payload.fields["ad_ex_platform"])
        assertEquals("Moloco", payload.fields["ad_ex_network_name"])
        assertEquals(3.75, payload.fields["ad_ex_ecpm"])
        assertEquals("GB", payload.fields["ad_ex_country"])
        assertFalse(payload.fields.containsKey("ad_ex_value"))
    }
}
