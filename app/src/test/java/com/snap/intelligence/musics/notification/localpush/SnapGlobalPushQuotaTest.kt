package com.snap.intelligence.musics.notification.localpush

import org.junit.Assert.assertEquals
import org.junit.Test

class SnapGlobalPushQuotaTest {

    @Test
    fun `uses first max before the first 24 hours end`() {
        val quota = SnapGlobalPushQuota.select(
            firstMax = 2,
            dailyMax = 5,
            installAgeMs = 23L * 60 * 60 * 1000,
        )

        assertEquals(2, quota.max)
        assertEquals(SnapGlobalPushQuota.Period.FIRST_24_HOURS, quota.period)
    }

    @Test
    fun `uses daily max at exactly 24 hours after installation`() {
        val quota = SnapGlobalPushQuota.select(
            firstMax = 2,
            dailyMax = 5,
            installAgeMs = 24L * 60 * 60 * 1000,
        )

        assertEquals(5, quota.max)
        assertEquals(SnapGlobalPushQuota.Period.DAILY, quota.period)
    }

    @Test
    fun `uses daily max during first 24 hours when legacy config omits first max`() {
        val quota = SnapGlobalPushQuota.select(
            firstMax = null,
            dailyMax = 5,
            installAgeMs = 60_000,
        )

        assertEquals(5, quota.max)
        assertEquals(SnapGlobalPushQuota.Period.FIRST_24_HOURS, quota.period)
    }
}
