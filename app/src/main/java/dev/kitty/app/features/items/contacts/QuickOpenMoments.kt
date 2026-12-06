package dev.kitty.app.features.items.contacts

import dev.kitty.app.R
import dev.kitty.app.features.api.core.WeApi
import dev.kitty.app.features.api.ui.WeConversationContextMenuApi
import dev.kitty.app.features.core.FeatureCategoryIds
import dev.kitty.app.features.core.SwitchFeature
import dev.kitty.app.features.items.chat.ConversationAggregation
import dev.kitty.app.i18n.localizedString
import dev.kitty.app.ui.utils.CameraIcon
import dev.kitty.app.utils.strings.isGroupChatWxId

object QuickOpenMoments : SwitchFeature(), WeConversationContextMenuApi.IMenuItemsProvider {
    override val technicalId = "快捷打开朋友圈"
    override val nameRes = R.string.feature_quick_open_moments_name
    override val categoryIds = listOf(FeatureCategoryIds.CONTACTS_GROUPS)
    override val descriptionRes = R.string.feature_quick_open_moments_description

    override fun onEnable() {
        WeConversationContextMenuApi.addProvider(this)
    }

    override fun onDisable() {
        WeConversationContextMenuApi.removeProvider(this)
    }

    override fun getMenuItems(): List<WeConversationContextMenuApi.MenuItem> =
        listOf(
            WeConversationContextMenuApi.MenuItem(
                id = 777018,
                text = localizedString(R.string.contacts_open_moments),
                drawable = CameraIcon,
                shouldShow = { context, _ ->
                    val talker = context.talker
                    talker.isNotEmpty() &&
                        !talker.isGroupChatWxId &&
                        !talker.startsWith("gh_") &&
                        !talker.endsWith("@app") &&
                        !talker.startsWith(ConversationAggregation.FOLDER_PREFIX)
                },
            ) { context ->
                WeApi.openMoments(context.activity, context.talker)
            },
        )
}
