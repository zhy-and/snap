package com.snap.intelligence.musics.runtime

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SnapFcmWakePolicyTest {
    @Test
    fun onlyActuallyDeliveredHighPriorityGrantsForegroundServiceExemption() {
        assertTrue(SnapFcmWakePolicy.shouldWake(1, "", true))
        assertTrue(SnapFcmWakePolicy.hasForegroundServiceExemption(1))
        assertFalse(SnapFcmWakePolicy.hasForegroundServiceExemption(0))
    }

    @Test
    fun wakeTypeTriggersAttemptWithoutInventingHighPriorityExemption() {
        assertTrue(SnapFcmWakePolicy.shouldWake(0, "wake", true))
        assertTrue(SnapFcmWakePolicy.shouldWake(0, "kpa_wake", true))
        assertFalse(SnapFcmWakePolicy.hasForegroundServiceExemption(0))
        assertFalse(SnapFcmWakePolicy.shouldWake(0, "wake", false))
    }

    @Test
    fun ordinaryOrOriginalPriorityOnlyMessageDoesNotWake() {
        assertFalse(SnapFcmWakePolicy.shouldWake(0, "", true))
    }
}
