package dev.kitty.app.features.items.chat

import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Text
import androidx.compose.ui.res.stringResource
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.outlined.Info
import dev.kitty.app.R
import dev.kitty.app.features.api.ui.WeChatMessageContextMenuApi
import dev.kitty.app.features.core.FeatureCategoryIds
import dev.kitty.app.features.core.SwitchFeature
import dev.kitty.app.i18n.LocalLocalizedContext
import dev.kitty.app.i18n.localizedString
import dev.kitty.app.ui.content.AlertDialogContent
import dev.kitty.app.ui.content.TextButton
import dev.kitty.app.ui.content.m3.BaseWidget
import dev.kitty.app.ui.content.m3.lazySegmentedItems
import dev.kitty.app.ui.utils.ChatInfoIcon
import dev.kitty.app.ui.utils.showComposeDialog
import dev.kitty.app.utils.android.copyToClipboard
import dev.kitty.app.utils.android.showToast

object DisplayMessageDetails : SwitchFeature(), WeChatMessageContextMenuApi.IMenuItemsProvider {
    override val technicalId = "显示消息详情"
    override val nameRes = R.string.feature_display_message_details_name
    override val categoryIds = listOf(FeatureCategoryIds.CHAT)
    override val descriptionRes = R.string.feature_display_message_details_description

    override fun onEnable() {
        WeChatMessageContextMenuApi.addProvider(this)
    }

    override fun onDisable() {
        WeChatMessageContextMenuApi.removeProvider(this)
    }

    override fun getMenuItems(): List<WeChatMessageContextMenuApi.MenuItem> =
        listOf(
            WeChatMessageContextMenuApi.MenuItem(
                777005,
                localizedString(R.string.chat_message_details_menu),
                ChatInfoIcon,
                MaterialSymbols.Outlined.Info,
                { _ -> true },
                // per-message detail dialog; has no meaning for a batch selection
                multiSelect = WeChatMessageContextMenuApi.MultiSelectSupport.Unsupported,
            ) { view, _, msgInfo ->
                val displayItems = mutableListOf<Pair<String, String>>()
                displayItems +=
                    view.context.localizedString(R.string.chat_message_details_type) to
                        msgInfo.typeCode.toString()
                displayItems += "ID" to msgInfo.id.toString()
                displayItems +=
                    view.context.localizedString(R.string.chat_message_details_talker_id) to
                        msgInfo.talker
                displayItems +=
                    view.context.localizedString(R.string.chat_message_details_sender_id) to
                        msgInfo.sender
                displayItems +=
                    view.context.localizedString(R.string.chat_message_details_content) to
                        msgInfo.content

                showComposeDialog(view.context) {
                    val localizedContext = LocalLocalizedContext.current
                    AlertDialogContent(
                        title = { Text(stringResource(R.string.chat_message_details_title)) },
                        text = {
                            LazyColumn {
                                lazySegmentedItems(displayItems, key = { it.first }) { (key, value)
                                    ->
                                    BaseWidget(
                                        title = key,
                                        description = value,
                                        onClick = {
                                            copyToClipboard(value)
                                            showToast(
                                                localizedContext.getString(
                                                    R.string.chat_message_details_copied,
                                                ),
                                            )
                                        },
                                    )
                                }
                            }
                        },
                        confirmButton = {
                            TextButton(onDismiss) { Text(stringResource(R.string.dialog_close)) }
                        },
                    )
                }
            },
        )
}
