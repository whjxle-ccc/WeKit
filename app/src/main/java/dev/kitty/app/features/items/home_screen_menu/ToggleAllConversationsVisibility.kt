package dev.kitty.app.features.items.home_screen_menu

import dev.kitty.app.R
import dev.kitty.app.features.api.core.WeConversationApi
import dev.kitty.app.features.api.ui.WeHomeScreenPopupMenuApi
import dev.kitty.app.features.core.FeatureCategoryIds
import dev.kitty.app.features.core.SwitchFeature
import dev.kitty.app.i18n.localizedString
import dev.kitty.app.ui.utils.VisibilityIcon
import dev.kitty.app.ui.utils.VisibilityOffIcon
import dev.kitty.app.utils.HookParam

object ToggleAllConversationsVisibility :
    SwitchFeature(), WeHomeScreenPopupMenuApi.IMenuItemsProvider {

    override val technicalId = "显隐全部对话"
    override val nameRes = R.string.feature_toggle_all_conversations_visibility_name
    override val categoryIds = listOf(FeatureCategoryIds.HOME_SCREEN_MENU)
    override val descriptionRes = R.string.feature_toggle_all_conversations_visibility_description

    override fun onEnable() {
        WeHomeScreenPopupMenuApi.addProvider(this)
    }

    override fun onDisable() {
        WeHomeScreenPopupMenuApi.removeProvider(this)
    }

    override fun getMenuItems(param: HookParam): List<WeHomeScreenPopupMenuApi.MenuItem> {
        return listOf(
            WeHomeScreenPopupMenuApi.MenuItem(
                777010,
                localizedString(R.string.home_menu_show_conversations),
                VisibilityIcon,
            ) {
                WeConversationApi.setAllConversationVisibility(true)
            },
            WeHomeScreenPopupMenuApi.MenuItem(
                777011,
                localizedString(R.string.home_menu_hide_conversations),
                VisibilityOffIcon,
            ) {
                WeConversationApi.setAllConversationVisibility(false)
            },
        )
    }
}
