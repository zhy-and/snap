package com.snap.intelligence.musics.runtime

import android.app.ActivityManager
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SnapForegroundStartGateTest {
    @Test fun backgroundAndroid12NeedsActualExemption() {
        val cached = ActivityManager.RunningAppProcessInfo.IMPORTANCE_CACHED
        assertFalse(SnapForegroundStartGate.allowsStart(31, false, cached, false))
        assertTrue(SnapForegroundStartGate.allowsStart(31, false, cached, true))
    }

    @Test fun visibleProcessOrPreAndroid12CanStart() {
        val visible = ActivityManager.RunningAppProcessInfo.IMPORTANCE_VISIBLE
        assertTrue(SnapForegroundStartGate.allowsStart(31, false, visible, false))
        assertTrue(SnapForegroundStartGate.allowsStart(30, false, ActivityManager.RunningAppProcessInfo.IMPORTANCE_CACHED, false))
    }
}
