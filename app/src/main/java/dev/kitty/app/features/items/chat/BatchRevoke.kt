package dev.kitty.app.features.items.chat

import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.outlined.Edit
import dev.kitty.app.R
import dev.kitty.app.features.api.core.WeMessageApi
import dev.kitty.app.features.api.ui.WeChatMessageContextMenuApi
import dev.kitty.app.features.core.FeatureCategoryIds
import dev.kitty.app.features.core.SwitchFeature
import dev.kitty.app.i18n.localizedQuantity
import dev.kitty.app.i18n.localizedString
import dev.kitty.app.ui.utils.UndoIcon
import dev.kitty.app.utils.WeLogger
import dev.kitty.app.utils.android.showToast

object BatchRevoke : SwitchFeature(), WeChatMessageContextMenuApi.IMenuItemsProvider {
    override val technicalId = "批量撤回"
    override val nameRes = R.string.feature_batch_revoke_name
    override val categoryIds = listOf(FeatureCategoryIds.CHAT)
    override val descriptionRes = R.string.feature_batch_revoke_description

    override fun onEnable() {
        WeChatMessageContextMenuApi.addProvider(this)
    }

    override fun onDisable() {
        WeChatMessageContextMenuApi.removeProvider(this)
    }

    override fun getMenuItems(): List<WeChatMessageContextMenuApi.MenuItem> =
        listOf(
            WeChatMessageContextMenuApi.MenuItem(
                777023,
                localizedString(R.string.chat_batch_revoke_menu),
                UndoIcon,
                MaterialSymbols.Outlined.Edit,
                isSupported = { false },
                // revokes then loads one message's text into the input box; single-message only
                multiSelect =
                    WeChatMessageContextMenuApi.MultiSelectSupport.Adapted(
                        isSupported = { true },
                        onClick = { view, _, msgs ->
                            // yeah i know this is very cursed; this is the sequelae of writing too
                            // much python
                            val succeeded = msgs.sumOf { msg ->
                                runCatching {
                                    WeMessageApi.revokeMsg(msg)
                                    1
                                }
                                    .getOrElse {
                                        WeLogger.e(
                                            "BatchRevoke",
                                            "failed to revoke msgId=${msg.id}",
                                            it,
                                        )
                                        0
                                    }
                            }
                            showToast(
                                view.context,
                                view.context.localizedQuantity(
                                    R.plurals.chat_batch_revoke_result,
                                    msgs.size,
                                    succeeded,
                                    msgs.size,
                                ),
                            )
                        },
                    ),
            ) { _, _, _ ->
            },
        )
}
