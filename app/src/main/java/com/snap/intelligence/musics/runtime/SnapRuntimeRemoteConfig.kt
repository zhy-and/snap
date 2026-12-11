package com.snap.intelligence.musics.runtime

import android.content.Context
import android.content.Intent
import android.util.Log
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.snap.intelligence.musics.BuildConfig
import java.util.concurrent.atomic.AtomicBoolean

/** EnMusic's kp_config_v1 segment format; unsupported keepalive routes are ignored. */
object SnapRuntimeRemoteConfig {
    const val KEY = "kp_config_v1"
    private const val TAG = "SnapRuntimeConfig"
    private val coldFetchStarted = AtomicBoolean(false)
    private val hotFetchInFlight = AtomicBoolean(false)
    private val initialized = AtomicBoolean(false)
    private val defaults = """
        {"version":1,
         "organic":{"kpa_boot_switch":"1","kpa_service_switch":"1","kpa_resume_switch":"1","kpa_alarm_switch":"0","kpa_job_switch":"0","kpa_fcm_switch":"0","kpa_home_switch":"0","kpa_delete_intent_switch":"0"},
         "paid":{"kpa_boot_switch":"1","kpa_service_switch":"1","kpa_resume_switch":"1","kpa_alarm_switch":"0","kpa_job_switch":"1","kpa_fcm_switch":"1","kpa_home_switch":"0","kpa_delete_intent_switch":"1"}}
    """.trimIndent()

    fun initialize(context: Context) {
        if (!initialized.compareAndSet(false, true)) return
        val frc = FirebaseRemoteConfig.getInstance()
        frc.setConfigSettingsAsync(FirebaseRemoteConfigSettings.Builder()
            .setMinimumFetchIntervalInSeconds(if (BuildConfig.DEBUG) 0L else 3600L).build())
        frc.setDefaultsAsync(mapOf(KEY to defaults))
        SnapUserSegmentHelper.addOnResolvedListener { applyForCurrentSegment(context.applicationContext) }
    }

    fun refreshIfNeeded(context: Context, hotStart: Boolean = false) {
        initialize(context)
        if (hotStart) {
            if (!hotFetchInFlight.compareAndSet(false, true)) return
        } else if (!coldFetchStarted.compareAndSet(false, true)) return
        if (SnapUserSegmentHelper.isResolved()) applyForCurrentSegment(context)
        FirebaseRemoteConfig.getInstance().fetchAndActivate()
            .addOnSuccessListener { if (SnapUserSegmentHelper.isResolved()) applyForCurrentSegment(context) }
            .addOnFailureListener { Log.w(TAG, "FRC fetch failed", it) }
            .addOnCompleteListener { if (hotStart) hotFetchInFlight.set(false) }
    }

    fun applyForCurrentSegment(context: Context): Boolean {
        if (!SnapUserSegmentHelper.isResolved()) return false
        val raw = FirebaseRemoteConfig.getInstance().getString(KEY).ifBlank { defaults }
        val segment = parseSegment(raw, SnapUserSegmentHelper.currentSegmentKey())
            ?: parseSegment(defaults, "organic") ?: return false
        val beforeService = SnapRuntimeConfig.isServiceEnabled(context)
        val beforeFcm = SnapRuntimeConfig.isFcmEnabled(context)
        for (key in listOf(SnapRuntimeConfig.SERVICE_SWITCH, SnapRuntimeConfig.RESUME_SWITCH, SnapRuntimeConfig.FCM_SWITCH)) {
            val value = segment.get(key)?.let { element ->
                if (!element.isJsonPrimitive) null else when (element.asString) {
                    "1", "true" -> "1"
                    "0", "false" -> "0"
                    else -> null
                }
            }
            if (value != null) SnapRuntimeConfig.write(context, key, value)
        }
        val changed = beforeService != SnapRuntimeConfig.isServiceEnabled(context) ||
            beforeFcm != SnapRuntimeConfig.isFcmEnabled(context)
        if (beforeService && !SnapRuntimeConfig.isServiceEnabled(context)) {
            context.stopService(Intent(context, SnapNotificationToolbarService::class.java))
        }
        if (changed) SnapRuntime.bootstrap(context, SnapRuntime.Trigger.REMOTE_CONFIG)
        return changed
    }

    internal fun parseSegment(raw: String, key: String): JsonObject? = runCatching {
        val root = JsonParser.parseString(raw).asJsonObject
        if (!root.has("organic") && !root.has("paid")) root else {
            val selected = if (key == "paid") root.getAsJsonObject("paid")
                ?: root.getAsJsonObject("organic") else root.getAsJsonObject("organic")
            selected
        }
    }.getOrNull()
}
