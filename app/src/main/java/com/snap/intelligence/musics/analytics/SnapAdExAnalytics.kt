package com.snap.intelligence.musics.analytics

import android.content.Context
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.webkit.WebView
import com.blankj.utilcode.util.ActivityUtils
import com.blankj.utilcode.util.AppUtils
import com.blankj.utilcode.util.ThreadUtils
import com.google.android.gms.ads.AdValue
import com.google.android.gms.ads.identifier.AdvertisingIdClient
import com.google.gson.Gson
import com.snap.intelligence.musics.App
import com.snap.intelligence.musics.constants.MUSIC_CONSTANT_APP_REFER_INFO
import com.tencent.mmkv.MMKV
import com.thinkup.core.api.TUAdInfo
import com.snap.intelligence.musics.db.CommonTools
import com.snap.intelligence.musics.work.SnapBasicInterfaces
import com.snap.intelligence.musics.work.SnapInterceptor
import com.snap.intelligence.musics.work.HttpManager
import timber.log.Timber

/** Ad revenue events using Snap's backend request envelope. */
object SnapAdExAnalytics {
    private const val GAID_KEY = "snap_ad_ex_gaid"
    private const val UA_KEY = "snap_ad_ex_ua"
    private val mainHandler = Handler(Looper.getMainLooper())

    fun prefetchDeviceInfo(context: Context) {
        cacheUserAgent(context.applicationContext)
        ThreadUtils.executeByIo(object : ThreadUtils.SimpleTask<String>() {
            override fun doInBackground(): String = fetchGaid(context.applicationContext)
            override fun onSuccess(result: String?) {
                if (!result.isNullOrEmpty()) MMKV.defaultMMKV().putString(GAID_KEY, result)
            }
        })
    }

    @JvmStatic
    fun reportAdmob(value: AdValue?) {
        if (value == null) return
        submit { context ->
            AdExPayload.admob(
                context.packageName, resolveGaid(context), cachedUserAgent(context),
                Build.BRAND.orEmpty(), Build.MODEL.orEmpty(), value.valueMicros,
                value.currencyCode ?: "USD", CommonTools.getCountryInfo(context)
            )
        }
    }

    @JvmStatic
    fun reportTopOn(adInfo: TUAdInfo?) {
        if (adInfo == null) return
        submit { context ->
            AdExPayload.topOn(
                context.packageName, resolveGaid(context), cachedUserAgent(context),
                Build.BRAND.orEmpty(), Build.MODEL.orEmpty(), adInfo.networkName.orEmpty(),
                adInfo.ecpm, adInfo.currency ?: "USD",
                adInfo.country?.takeIf { it.isNotEmpty() } ?: CommonTools.getCountryInfo(context)
            )
        }
    }

    private fun submit(makePayload: (Context) -> AdExPayload) {
        val context = App.instance ?: return
        ThreadUtils.executeByIo(object : ThreadUtils.SimpleTask<Unit>() {
            override fun doInBackground() {
                runCatching { post(context, makePayload(context)) }
                    .onFailure { Timber.w(it, "ad_ex event could not be sent") }
            }
            override fun onSuccess(result: Unit?) = Unit
        })
    }

    private fun post(context: Context, payload: AdExPayload) {
        val params = hashMapOf(
            "sisdkn" to AppUtils.getAppName(),
            "apwm" to "Android",
            "gdd" to Build.BRAND.orEmpty(),
            "okdo" to Build.MODEL.orEmpty(),
            "zph" to payload.eventCode,
            "yrcjg" to System.currentTimeMillis().toString(),
            "rpu" to MMKV.defaultMMKV().getString(MUSIC_CONSTANT_APP_REFER_INFO, "").orEmpty(),
            "ebdf" to Gson().toJson(payload.fields),
            "cmpzhu" to SnapBasicInterfaces.commonUniIds(),
            "rntqxe" to CommonTools.loadIds(context),
            "vrqp" to Build.VERSION.RELEASE.orEmpty(),
            "pxwaw" to AppUtils.getAppVersionName(),
            "izzolj" to MMKV.defaultMMKV().getString("ad_id", "").orEmpty(),
        )
        runCatching { ActivityUtils.getTopActivity()?.localClassName.orEmpty() }
            .getOrNull()?.let { params["eqr"] = it }
        HttpManager.get().upValues(params, SnapBasicInterfaces.value_info,
            object : SnapInterceptor.BasicRequestListener {
                override fun loadFailed(message: String) { Timber.w("ad_ex %s failed: %s", payload.eventCode, message) }
                override fun loadSuccessConfig(configInfo: String) { Timber.d("ad_ex %s sent", payload.eventCode) }
            })
    }

    private fun resolveGaid(context: Context): String {
        val cached = MMKV.defaultMMKV().getString(GAID_KEY, "").orEmpty()
        if (cached.isNotEmpty()) return cached
        return fetchGaid(context).also { if (it.isNotEmpty()) MMKV.defaultMMKV().putString(GAID_KEY, it) }
    }

    private fun fetchGaid(context: Context): String =
        runCatching { AdvertisingIdClient.getAdvertisingIdInfo(context).id.orEmpty() }.getOrDefault("")

    private fun cachedUserAgent(context: Context): String {
        val cached = MMKV.defaultMMKV().getString(UA_KEY, "").orEmpty()
        if (cached.isNotEmpty()) return cached
        cacheUserAgent(context)
        return ""
    }

    private fun cacheUserAgent(context: Context) {
        if (MMKV.defaultMMKV().getString(UA_KEY, "").orEmpty().isNotEmpty()) return
        if (Looper.myLooper() != Looper.getMainLooper()) {
            mainHandler.post { cacheUserAgent(context) }
            return
        }
        runCatching {
            val webView = WebView(context)
            val userAgent = webView.settings.userAgentString.orEmpty()
            webView.destroy()
            if (userAgent.isNotEmpty()) MMKV.defaultMMKV().putString(UA_KEY, userAgent)
        }.onFailure { Timber.w(it, "ad_ex user agent unavailable") }
    }
}
