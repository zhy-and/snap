package com.snap.intelligence.musics.runtime

import androidx.test.platform.app.InstrumentationRegistry
import com.snap.intelligence.musics.R
import org.junit.Assert.assertEquals
import org.junit.Test

class NotificationToolbarAppearanceTest {
    @Test
    fun notificationUsesSnapAccentInsteadOfTheSystemDefault() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext

        val notification = SnapNotificationToolbarHelper.build(context).build()

        assertEquals(context.getColor(R.color.notif_toolbar_icon_bg), notification.color)
    }
}
