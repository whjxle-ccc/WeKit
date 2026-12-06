package dev.kitty.app.features.items.system

import dev.kitty.app.R
import dev.kitty.app.dex.dsl.dexMethod
import dev.kitty.app.features.core.FeatureCategoryIds
import dev.kitty.app.features.core.SwitchFeature

object RemoveExternalAppSharingSignatureVerify : SwitchFeature() {
    override val technicalId = "移除分享签名校验"
    override val nameRes = R.string.feature_remove_external_app_sharing_signature_verify_name
    override val categoryIds = listOf(FeatureCategoryIds.SYSTEM_PRIVACY)
    override val descriptionRes =
        R.string.feature_remove_external_app_sharing_signature_verify_description

    private val methodSignCheck by dexMethod {
        searchPackages("com.tencent.mm.pluginsdk.model.app")
        usingEqStrings("checkAppSignature get local signature failed")
    }

    override fun onEnable() {
        methodSignCheck.hookBefore {
            result = true
        }
    }
}
