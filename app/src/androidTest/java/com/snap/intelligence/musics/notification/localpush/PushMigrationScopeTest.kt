package com.snap.intelligence.musics.notification.localpush

import android.content.Intent
import android.content.res.Configuration
import androidx.test.platform.app.InstrumentationRegistry
import com.snap.intelligence.musics.R
import com.snap.intelligence.musics.runtime.SnapRuntimeConfig
import com.snap.intelligence.musics.ui.start.SplashView
import org.junit.Assert.*
import org.junit.Test

class PushMigrationScopeTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @Test fun remoteConfigurationCannotRestoreRemovedAppScenes() {
        val parse = SnapLocalPushConfig::class.java.getDeclaredMethod("parseConfig", String::class.java)
            .apply { isAccessible = true }
        val config = parse.invoke(SnapLocalPushConfig, """{
            "scenes": {"app_install": {}, "app_uninstall": {}, "battery_below_20": {}}
        }""") as SnapLocalPushConfig.Config
        assertEquals(setOf("battery_below_20"), config.scenes.keys)
        assertFalse(SnapLocalEventPushHelper.EventType.entries.any {
            it.name == "APP_INSTALL" || it.name == "APP_UNINSTALL"
        })
    }

    @Test fun pushPlayerAndWidgetEntriesKeepTheirLaunchFlags() {
        val player = SnapLocalEventPushHelper.buildTapTargetIntent(context, "player", "PLAYBACK_PAUSED")!!
        assertEquals(SplashView::class.java.name, player.component!!.className)
        assertTrue(player.getBooleanExtra(SnapLocalPushTapActivity.EXTRA_OPEN_PLAYER, false))
        assertTrue(player.flags and Intent.FLAG_ACTIVITY_NEW_TASK != 0)
        val widget = SnapLocalEventPushHelper.buildTapTargetIntent(context, "widget_pin", "SCHEDULED_PUSH_3")!!
        assertTrue(widget.getBooleanExtra(SnapLocalPushTapActivity.EXTRA_REQUEST_WIDGET_PIN, false))
        val home = SnapLocalEventPushHelper.buildTapTargetIntent(context, "unknown", "BATTERY_BELOW_20")!!
        assertEquals(SplashView::class.java.name, home.component!!.className)
    }

    @Test fun brandAndFcmTopicUseSnapValues() {
        assertEquals("snap_wake", SnapRuntimeConfig.FCM_TOPIC)
        assertEquals(context.getString(R.string.app_name), context.getString(R.string.notif_toolbar_brand_title))
        for (mode in listOf(Configuration.UI_MODE_NIGHT_NO, Configuration.UI_MODE_NIGHT_YES)) {
            val config = Configuration(context.resources.configuration).apply { uiMode = mode }
            val themed = context.createConfigurationContext(config)
            assertEquals(0xFFA41B00.toInt(), themed.getColor(R.color.notif_toolbar_icon_bg))
            assertEquals(0xFFA41B00.toInt(), themed.getColor(R.color.notif_icon_brand))
        }
        assertTrue(context.getString(R.string.widget_description).contains("MusicSnap"))
        assertFalse(context.getString(R.string.widget_description).contains("Minty"))
    }
}
