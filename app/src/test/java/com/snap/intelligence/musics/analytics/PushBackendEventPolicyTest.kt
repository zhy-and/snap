package com.snap.intelligence.musics.analytics

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PushBackendEventPolicyTest {
    @Test fun onlyScopedFcmArrivalEventIsUploaded() {
        assertTrue(PushBackendEventPolicy.shouldReport("10018"))
        assertFalse(PushBackendEventPolicy.shouldReport("10008"))
        assertFalse(PushBackendEventPolicy.shouldReport("i252tp"))
        assertFalse(PushBackendEventPolicy.shouldReport("iooaqe"))
    }
}
