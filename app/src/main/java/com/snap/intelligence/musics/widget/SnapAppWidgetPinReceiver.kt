package com.snap.intelligence.musics.widget

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

class SnapAppWidgetPinReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != ACTION_PIN_SUCCESS) return
        Log.i("AppWidgetPin", "Widget pinned from ${intent.getStringExtra(SnapWidgetPinHelper.EXTRA_FROM_KEY).orEmpty()}")
        SnapMusicPlayerAppWidgetProvider.refreshAll(context)
    }

    companion object {
        const val ACTION_PIN_SUCCESS = "com.snap.intelligence.musics.action.WIDGET_PIN_SUCCESS"
    }
}
