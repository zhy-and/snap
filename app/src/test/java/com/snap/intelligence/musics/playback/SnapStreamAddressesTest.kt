package com.snap.intelligence.musics.playback

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SnapStreamAddressesTest {
    @Test fun `keeps an address only before expiry`() {
        val addresses = SnapStreamAddresses()
        addresses.keep("song", "https://example.com/audio", 2_000L)

        assertEquals("https://example.com/audio", addresses.of("song", 1_999L))
        assertNull(addresses.of("song", 2_000L))
    }

    @Test fun `forgets a failed address so replay resolves again`() {
        val addresses = SnapStreamAddresses()
        addresses.keep("song", "https://example.com/audio", 2_000L)

        assertTrue(addresses.playerFailedOn("song"))
        assertNull(addresses.of("song", 1_000L))
    }
}
