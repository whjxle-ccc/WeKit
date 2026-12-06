package dev.kitty.app.features.items.chat

import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.outlined.Forward
import dev.kitty.app.R
import dev.kitty.app.features.api.core.WeDatabaseApi
import dev.kitty.app.features.api.core.WeMessageApi
import dev.kitty.app.features.api.core.WeServiceApi
import dev.kitty.app.features.api.core.models.MessageInfo
import dev.kitty.app.features.api.core.models.MessageType
import dev.kitty.app.features.api.ui.WeChatMessageContextMenuApi
import dev.kitty.app.features.core.FeatureCategoryIds
import dev.kitty.app.features.core.SwitchFeature
import dev.kitty.app.i18n.localizedQuantity
import dev.kitty.app.i18n.localizedString
import dev.kitty.app.ui.content.contacts.ContactsSelector
import dev.kitty.app.ui.utils.ForwardIcon
import dev.kitty.app.ui.utils.showComposeDialog
import dev.kitty.app.utils.WeLogger
import dev.kitty.app.utils.android.showToast
import dev.kitty.app.utils.android.showToastSuspend
import dev.kitty.app.utils.serialization.XmlUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

object ForwardMessages : SwitchFeature(), WeChatMessageContextMenuApi.IMenuItemsProvider {
    override val technicalId = "转发消息"
    override val nameRes = R.string.feature_forward_messages_name
    override val categoryIds = listOf(FeatureCategoryIds.CHAT)
    override val descriptionRes = R.string.feature_forward_messages_description

    private const val TAG = "ForwardMessages"

    override fun onEnable() {
        WeChatMessageContextMenuApi.addProvider(this)
    }

    override fun onDisable() {
        WeChatMessageContextMenuApi.removeProvider(this)
    }

    override fun getMenuItems(): List<WeChatMessageContextMenuApi.MenuItem> =
        listOf(
            WeChatMessageContextMenuApi.MenuItem(
                777010,
                localizedString(R.string.chat_forward_menu),
                ForwardIcon,
                MaterialSymbols.Outlined.Forward,
                isSupported = { true },
                // forward every selected message to every chosen contact
                multiSelect =
                    WeChatMessageContextMenuApi.MultiSelectSupport.Adapted(
                        isSupported = { true },
                        onClick = { view, _, msgInfos ->
                            showForwardDialog(view) { selectedWxIds ->
                                forwardMessages(msgInfos, selectedWxIds)
                            }
                        },
                    ),
            ) { view, _, msgInfo ->
                showForwardDialog(view) { selectedWxIds ->
                    forwardMessages(listOf(msgInfo), selectedWxIds)
                }
            },
        )

    // shows the contacts picker once; invokes onConfirm with the chosen wxIds (non-empty)
    private fun showForwardDialog(view: android.view.View, onConfirm: (Set<String>) -> Unit) {
        CoroutineScope(Dispatchers.IO).launch {
            val contacts = WeDatabaseApi.getFriends() + WeDatabaseApi.getGroups()

            withContext(Dispatchers.Main) {
                showComposeDialog(view.context) {
                    ContactsSelector(
                        title = localizedString(R.string.chat_forward_select_recipients),
                        contacts = contacts,
                        initialSelectedWxIds = emptySet(),
                        onDismiss = onDismiss,
                        onConfirm = { selectedWxIds ->
                            if (selectedWxIds.isEmpty()) {
                                showToast(
                                    localizedString(R.string.chat_forward_select_at_least_one),
                                )
                                return@ContactsSelector
                            }

                            onDismiss()
                            onConfirm(selectedWxIds)
                        },
                    )
                }
            }
        }
    }

    private fun forwardMessages(msgInfos: List<MessageInfo>, wxIds: Set<String>) {
        CoroutineScope(Dispatchers.IO).launch {
            val total = msgInfos.size * wxIds.size
            showToastSuspend(
                localizedQuantity(
                    R.plurals.chat_forwarding_messages,
                    msgInfos.size,
                    msgInfos.size,
                    wxIds.size,
                ),
            )

            var success = 0
            wxIds.forEach { wxId ->
                msgInfos.forEach { msgInfo ->
                    if (sendTo(wxId, msgInfo)) success++
                }
            }

            showToastSuspend(
                if (success == total) {
                    localizedQuantity(
                        R.plurals.chat_forwarded_to_recipients,
                        wxIds.size,
                        wxIds.size,
                    )
                } else {
                    localizedQuantity(
                        R.plurals.chat_forwarded_partial_messages,
                        total,
                        success,
                        total,
                    )
                },
            )
        }
    }

    @Suppress("DEPRECATION")
    private suspend fun sendTo(toUser: String, msgInfo: MessageInfo): Boolean = runCatching {
        when (msgInfo.type) {
            MessageType.TEXT -> {
                WeMessageApi.sendText(toUser, msgInfo.actualContent)
            }

            MessageType.IMAGE -> {
                forwardImage(toUser, msgInfo)
            }

            MessageType.VOICE -> {
                forwardVoice(toUser, msgInfo)
            }

            MessageType.VIDEO,
            MessageType.MICRO_VIDEO -> {
                forwardVideo(toUser, msgInfo)
            }

            MessageType.STICKER,
            MessageType.SO_GOU_EMOJI -> {
                forwardEmoji(toUser, msgInfo)
            }

            MessageType.APP -> {
                WeMessageApi.sendXmlAppMsg(toUser, msgInfo.actualContent)
            }

            MessageType.QUOTE -> {
                WeMessageApi.sendText(toUser, msgInfo.quoteMsgActualContent!!)
            }

            else -> {
                showToastSuspend(
                    localizedString(R.string.chat_forward_untested_type_warning),
                )
                WeMessageApi.sendXmlAppMsg(toUser, msgInfo.actualContent)
            }
        }
    }
        .getOrElse {
            WeLogger.e(
                TAG,
                "failed to forward message to $toUser: type=${msgInfo.typeCode}",
                it,
            )
            false
        }

    private fun forwardImage(toUser: String, msgInfo: MessageInfo): Boolean {
        val md5 = WeServiceApi.getImageMd5FromMsgInfo(msgInfo)
        WeMessageApi.sendImageByMd5(toUser, md5, null)
        return true
    }

    private fun forwardVoice(toUser: String, msgInfo: MessageInfo): Boolean {
        val encPath = msgInfo.imagePath ?: return false
        val voicePath = WeMessageApi.getVoiceFullPath(encPath)
        val durationMs = XmlUtils.extractXmlAttr(msgInfo.content, "voicelength").toInt()
        return WeMessageApi.sendVoice(toUser, voicePath, durationMs)
    }

    private fun forwardVideo(toUser: String, msgInfo: MessageInfo): Boolean {
        val mp4Path = WeServiceApi.getVideoMp4PathFromMsgInfo(msgInfo)
        return WeMessageApi.sendVideo(toUser, mp4Path)
    }

    private fun forwardEmoji(toUser: String, msgInfo: MessageInfo): Boolean {
        val md5 = msgInfo.stickerMd5 ?: return false
        return WeMessageApi.sendEmojiByMd5(toUser, md5)
    }
}
