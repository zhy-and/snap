package com.snap.intelligence.musics.runtime

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SnapRuntimeRemoteConfigTest {
    private val config = """{"organic":{"kpa_fcm_switch":"0"},"paid":{"kpa_fcm_switch":"1"}}"""

    @Test fun paidUsesPaidSwitches() {
        assertEquals("1", SnapRuntimeRemoteConfig.parseSegment(config, "paid")?.get("kpa_fcm_switch")?.asString)
    }

    @Test fun organicNeverFallsBackToPaid() {
        assertNull(SnapRuntimeRemoteConfig.parseSegment("""{"paid":{"kpa_fcm_switch":"1"}}""", "organic"))
    }

    @Test fun oldSingleSegmentConfigRemainsReadable() {
        assertEquals("0", SnapRuntimeRemoteConfig.parseSegment("""{"kpa_fcm_switch":"0"}""", "paid")?.get("kpa_fcm_switch")?.asString)
    }
}
