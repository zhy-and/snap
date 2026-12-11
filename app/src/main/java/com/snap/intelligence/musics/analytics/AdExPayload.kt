package com.snap.intelligence.musics.analytics

import java.math.BigDecimal
import java.util.Locale

internal data class AdExPayload(val eventCode: String, val fields: Map<String, Any>) {
    companion object {
        const val ADMOB_EVENT = "moj2j0"
        const val TOPON_EVENT = "ga6qhf"

        private fun common(
            appId: String, gaid: String, userAgent: String, brand: String,
            model: String, platform: String
        ): LinkedHashMap<String, Any> = linkedMapOf(
            "ad_ex_app_id" to appId,
            "ad_ex_gaid" to gaid,
            "ad_ex_user_agent" to userAgent,
            "ad_ex_brand" to brand,
            "ad_ex_model" to model,
            "ad_ex_platform" to platform,
        )

        fun admob(
            appId: String, gaid: String, userAgent: String, brand: String,
            model: String, valueMicros: Long, currency: String, country: String
        ): AdExPayload {
            val fields = common(appId, gaid, userAgent, brand, model, "admob")
            fields["ad_ex_value"] = BigDecimal(valueMicros).movePointLeft(6).toDouble()
            fields["ad_ex_currency"] = currency
            fields["ad_ex_country"] = country.uppercase(Locale.ROOT)
            return AdExPayload(ADMOB_EVENT, fields)
        }

        fun topOn(
            appId: String, gaid: String, userAgent: String, brand: String,
            model: String, networkName: String, ecpm: Any, currency: String, country: String
        ): AdExPayload {
            val fields = common(appId, gaid, userAgent, brand, model, "topon")
            fields["ad_ex_network_name"] = networkName
            fields["ad_ex_ecpm"] = ecpm
            fields["ad_ex_currency"] = currency
            fields["ad_ex_country"] = country.uppercase(Locale.ROOT)
            return AdExPayload(TOPON_EVENT, fields)
        }
    }
}
