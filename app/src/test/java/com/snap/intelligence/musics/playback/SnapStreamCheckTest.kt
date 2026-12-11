package com.snap.intelligence.musics.playback

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SnapStreamCheckTest {
    @Test fun `a final client's rejected address is not playable`() {
        assertFalse(SnapStreamCheck.accept(403, isLast = true))
        assertFalse(SnapStreamCheck.accept(403, isLast = false))
    }

    @Test fun `a successful address is playable and an unreachable final check is tentative`() {
        assertTrue(SnapStreamCheck.accept(200, isLast = false))
        assertTrue(SnapStreamCheck.accept(null, isLast = true))
        assertFalse(SnapStreamCheck.accept(null, isLast = false))
    }

    @Test fun `adopts a server visitor only when current one is invalid`() {
        assertEquals("CgtFresh", SnapStreamCheck.visitorDataToAdopt("null", "CgtFresh"))
        assertEquals(null, SnapStreamCheck.visitorDataToAdopt("CgtCurrent", "CgtFresh"))
        assertEquals(null, SnapStreamCheck.visitorDataToAdopt(null, "undefined"))
    }
}
