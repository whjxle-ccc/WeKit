package dev.kitty.app.features.items.moments

import dev.kitty.app.R
import dev.kitty.app.dex.dsl.dexMethod
import dev.kitty.app.features.core.FeatureCategoryIds
import dev.kitty.app.features.core.SwitchFeature

object DisableVideosAutoPlay : SwitchFeature() {
    override val technicalId = "禁止自动播放视频"
    override val nameRes = R.string.feature_disable_videos_auto_play_name
    override val categoryIds = listOf(FeatureCategoryIds.MOMENTS)
    override val descriptionRes = R.string.feature_disable_videos_auto_play_description

    private val methodCheckAutoPlay by dexMethod {
        usingEqStrings("checkAutoPlay", "com.tencent.mm.plugin.sns.util.SnsAutoPlayUtil")
    }

    private val methodImproveAutoPlayInvoke by dexMethod {
        usingEqStrings(
            "invoke",
            "com.tencent.mm.plugin.sns.ui.improve.util.ImproveAutoPlayManager\$autoPlay\$2",
        )
    }

    override fun onEnable() {
        methodCheckAutoPlay.hookBefore {
            result = false
        }
        methodImproveAutoPlayInvoke.hookBefore {
            result = false
        }
    }
}
