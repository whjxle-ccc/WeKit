package dev.kitty.app.activity.settings

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import dev.kitty.app.data.KvStore
import dev.kitty.app.features.core.BaseFeature
import dev.kitty.app.features.core.ClickableFeature
import dev.kitty.app.features.core.FeaturesProvider
import dev.kitty.app.features.core.NewFeatures
import dev.kitty.app.features.core.SwitchFeature

object FeatureCategoryState {
    var revision by mutableIntStateOf(0)
        private set

    val newItems: List<BaseFeature> by lazy {
        val visibleCategories = FEATURE_CATEGORIES.mapTo(mutableSetOf()) { it.id }
        FeaturesProvider.ALL_FEATURES.associateBy { it.technicalId }
            .values
            .mapNotNull { item ->
                FeaturesProvider.SOURCE_KEY_BY_FEATURE[item]?.let(
                        NewFeatures.ADDED_AT_BY_SOURCE_KEY::get,
                    )
                    ?.let { addedAt -> item to addedAt }
            }
            .filter { (item, _) -> item.categoryIds.any { it in visibleCategories } }
            .sortedWith(
                compareByDescending<Pair<BaseFeature, Long>> { it.second }
                    .thenBy { it.first.technicalId },
            )
            .map { (item, _) -> item }
    }

    fun enabledItems(): List<SwitchFeature> =
        FeaturesProvider.ALL_FEATURES.associateBy { it.technicalId }
            .values
            .filterIsInstance<SwitchFeature>()
            .filter { feature ->
                KvStore.getBoolOrDef(feature.technicalId, feature.defaultEnabled) ||
                    feature is ClickableFeature && feature.alwaysEnabled
            }
            .sortedBy { it.technicalId }

    fun notifyToggleChanged() {
        revision++
    }
}
