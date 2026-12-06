package dev.kitty.app.features.items.chat_input_bar_menu

import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.outlined.Voice_chat
import dev.kitty.app.R
import dev.kitty.app.features.api.ui.WeChatInputBarMenuApi
import dev.kitty.app.features.api.ui.WeCurrentConversationApi
import dev.kitty.app.features.core.FeatureCategoryIds
import dev.kitty.app.features.core.SwitchFeature
import dev.kitty.app.features.items.chat.panel.selectAndSendVoice
import dev.kitty.app.i18n.localizedString

object SendVoiceFile : SwitchFeature() {

    override val technicalId = "发送语音文件"
    override val nameRes = R.string.feature_send_voice_file_name
    override val categoryIds =
        listOf(FeatureCategoryIds.CHAT, FeatureCategoryIds.CHAT_INPUT_BAR_MENU)
    override val descriptionRes = R.string.feature_send_voice_file_description

    private val provider = WeChatInputBarMenuApi.IActionItemsProvider {
        listOf(
            WeChatInputBarMenuApi.ActionItem(
                id = "send_voice_file",
                icon = MaterialSymbols.Outlined.Voice_chat,
                label = localizedString(R.string.feature_send_voice_file_name),
                onClick = { context, _ ->
                    selectAndSendVoice(context, WeCurrentConversationApi.value)
                },
            ),
        )
    }

    override fun onEnable() {
        WeChatInputBarMenuApi.addProvider(provider)
    }

    override fun onDisable() {
        WeChatInputBarMenuApi.removeProvider(provider)
    }
}
