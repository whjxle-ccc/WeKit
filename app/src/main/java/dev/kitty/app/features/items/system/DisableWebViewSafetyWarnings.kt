package dev.kitty.app.features.items.system

import dev.kitty.app.R
import dev.kitty.app.dex.dsl.dexMethod
import dev.kitty.app.features.core.FeatureCategoryIds
import dev.kitty.app.features.core.SwitchFeature

object DisableWebViewSafetyWarnings : SwitchFeature() {
    override val technicalId = "禁用 WebView 安全警告"
    override val nameRes = R.string.feature_disable_web_view_safety_warnings_name
    override val categoryIds = listOf(FeatureCategoryIds.SYSTEM_PRIVACY)
    override val descriptionRes = R.string.feature_disable_web_view_safety_warnings_description

    private val methodGetIsInterceptEnabled by dexMethod {
        usingEqStrings(
            "MicroMsg.WebViewHighRiskAdH5Interceptor",
            "isInterceptEnabled, expt=",
        )
    }
    private val methodGetIsUrlSafe by dexMethod {
        declaredClass(methodGetIsInterceptEnabled.data.declaredClassName)
        usingEqStrings("http", "https")
    }

    override fun onEnable() {
        methodGetIsInterceptEnabled.hookBefore {
            result = false
        }

        methodGetIsUrlSafe.hookBefore {
            result = true
        }
    }
}
