package dev.kitty.app.features.items.system

import dev.kitty.app.R
import dev.kitty.app.dex.dsl.dexMethodFrom
import dev.kitty.app.dex.resolution.DexResolutionContext
import dev.kitty.app.features.core.FeatureCategoryIds
import dev.kitty.app.features.core.SwitchFeature

object DisableShareScreenshotToast : SwitchFeature() {
    override val technicalId = "禁用「转发截图」提示"
    override val nameRes = R.string.feature_disable_share_screenshot_toast_name
    override val categoryIds = listOf(FeatureCategoryIds.SYSTEM_PRIVACY)
    override val descriptionRes = R.string.feature_disable_share_screenshot_toast_description

    private val methodDisplayToast by dexMethodFrom {
        // Both renderers coexist on some hosts; keep the tongue hook while it is available.
        val tongue = DexResolutionContext.findMethods {
            searchPackages("com.tencent.mm.ui.feature.api.screenshot")
            usingEqStrings(
                "MicroMsg.ScreenShotShareService",
                "showShareTongue, shareTongue already showing, reset onClick & countDown",
            )
        }
        if (tongue.isNotEmpty()) tongue.single()
        else
            DexResolutionContext.findMethods {
                    searchPackages("com.tencent.mm.ui.feature.api.screenshot")
                    returnType = "boolean"
                    paramCount = 2
                    usingEqStrings(
                        "MicroMsg.ScreenShotShareService",
                        "initImageBottomSheet, getTopActivity failed",
                        "initImageBottomSheet, getOriImgPath not exists",
                    )
                }
                .single()
    }

    override fun onEnable() {
        // The bottom-sheet initializer returns success; the older tongue renderer returns void.
        val suppressedResult =
            if (methodDisplayToast.method.returnType == Boolean::class.javaPrimitiveType) false
            else null
        methodDisplayToast.hookBefore {
            result = suppressedResult
        }
    }
}
