package dev.kitty.app.features.items.system

import dev.kitty.app.R
import dev.kitty.app.dex.dsl.dexMethod
import dev.kitty.app.features.core.FeatureCategoryIds
import dev.kitty.app.features.core.SwitchFeature

object DisableResumeWatchingToast : SwitchFeature() {
    override val technicalId = "禁用「刚刚在看」提醒"
    override val nameRes = R.string.feature_disable_resume_watching_toast_name
    override val categoryIds = listOf(FeatureCategoryIds.SYSTEM_PRIVACY)
    override val descriptionRes = R.string.feature_disable_resume_watching_toast_description

    private val methodShowRecoveryToast by dexMethod {
        paramCount = 0
        usingEqStrings(
            "MicroMsg.RecoveryHelper",
            "topActivity == null or isFinishing or isDestroyed",
            "recoveryObj == null ",
            "toast_button",
            "view_exp",
        )
    }

    override fun onEnable() {
        methodShowRecoveryToast.hookBefore {
            result = null
        }
    }
}
