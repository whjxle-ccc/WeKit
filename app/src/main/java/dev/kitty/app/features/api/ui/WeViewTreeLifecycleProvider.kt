package dev.kitty.app.features.api.ui

import android.app.Activity
import dev.kitty.app.R
import dev.kitty.app.features.core.ApiFeature
import dev.kitty.app.features.core.FeatureCategoryIds
import dev.kitty.app.ui.utils.LifecycleOwnerProvider
import dev.kitty.app.ui.utils.rootView
import dev.kitty.app.ui.utils.setLifecycleOwner

object WeViewTreeLifecycleProvider : ApiFeature() {
    override val technicalId = "Compose 生命周期提供方"
    override val nameRes = R.string.feature_we_view_tree_lifecycle_provider_name
    override val categoryIds = listOf(FeatureCategoryIds.API)

    override fun onEnable() {
        WeMainActivityBeautifyApi.addListener(
            this,
            object : WeMainActivityBeautifyApi.Listener {
                override fun onLauncherCreated(activity: Activity) {
                    val owner = LifecycleOwnerProvider.getOrCreate(activity)
                    activity.window.decorView.setLifecycleOwner(owner)
                    activity.rootView.setLifecycleOwner(owner)
                }
            },
        )
    }

    override fun onDisable() {
        WeMainActivityBeautifyApi.removeListener(this)
    }
}
