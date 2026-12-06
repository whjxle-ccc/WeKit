package dev.kitty.app.features.items.miniapps

import dev.kitty.app.R
import dev.kitty.app.dex.dsl.dexMethod
import dev.kitty.app.features.core.FeatureCategoryIds
import dev.kitty.app.features.core.SwitchFeature
import dev.kitty.app.utils.TargetProcess

object SkipSplash : SwitchFeature() {
    override val technicalId = "跳过启动页面"
    override val nameRes = R.string.feature_skip_splash_name
    override val categoryIds = listOf(FeatureCategoryIds.MINIAPPS)
    override val descriptionRes = R.string.feature_skip_splash_description

    private val methodShowSplash by dexMethod {
        searchPackages("com.tencent.mm.plugin.appbrand")
        declaredClass = "com.tencent.mm.plugin.appbrand.AppBrandRuntime"
        returnType = "void"
        paramCount = 0
        usingEqStrings(
            "public:prepare",
            "Loading页展示",
            "MicroMsg.AppBrandRuntime",
            "showSplash[AppBrandSplashAd], appId:%s, splash:%s",
        )
    }

    override val targetProcesses = setOf(TargetProcess.MAIN, TargetProcess.APPBRAND)

    override fun onEnable() {
        methodShowSplash.hookBefore { result = null }
    }
}
