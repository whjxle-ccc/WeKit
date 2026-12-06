package dev.kitty.app.features.items.home_screen_menu

import dev.kitty.app.R
import dev.kitty.app.features.api.core.WeConversationApi
import dev.kitty.app.features.api.ui.WeHomeScreenPopupMenuApi
import dev.kitty.app.features.core.FeatureCategoryIds
import dev.kitty.app.features.core.SwitchFeature
import dev.kitty.app.i18n.localizedString
import dev.kitty.app.ui.utils.MarkChatReadIcon
import dev.kitty.app.utils.HookParam
import dev.kitty.app.utils.android.showToast

object MarkAllAsRead : SwitchFeature(), WeHomeScreenPopupMenuApi.IMenuItemsProvider {

    override val technicalId = "清空未读"
    override val nameRes = R.string.feature_mark_all_as_read_name
    override val categoryIds = listOf(FeatureCategoryIds.HOME_SCREEN_MENU)
    override val descriptionRes = R.string.feature_mark_all_as_read_description

    override fun onEnable() {
        WeHomeScreenPopupMenuApi.addProvider(this)
    }

    override fun onDisable() {
        WeHomeScreenPopupMenuApi.removeProvider(this)
    }

    override fun getMenuItems(param: HookParam): List<WeHomeScreenPopupMenuApi.MenuItem> {
        return listOf(
            WeHomeScreenPopupMenuApi.MenuItem(
                777012,
                localizedString(R.string.home_menu_mark_all_read),
                MarkChatReadIcon,
            ) {
                WeConversationApi.markAllAsRead()
                showToast(localizedString(R.string.home_menu_all_marked_read))
            },
        )
    }
}
