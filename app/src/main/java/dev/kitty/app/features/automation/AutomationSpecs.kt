package dev.kitty.app.features.automation

import dev.kitty.app.features.items.chat.BlockMessagesAutomation
import dev.kitty.app.features.items.chat.autoreply.AutoReplyAutomation
import dev.kitty.app.features.items.contacts.FriendAutomation
import dev.kitty.app.features.items.moments.MomentsAutomation
import dev.kitty.app.features.items.notifications.CustomNotificationsAutomation
import dev.kitty.app.features.items.payment.RedPacketAutomation
import dev.kitty.app.features.items.payment.TransferAutomation

/** Every automation feature's spec, looked up by id when the settings Activity starts. */
object AutomationSpecs {
    private val all: List<AutomationSpec> by lazy {
        listOf(
            RedPacketAutomation,
            TransferAutomation,
            MomentsAutomation.Like,
            MomentsAutomation.Repost,
            FriendAutomation,
            AutoReplyAutomation,
            BlockMessagesAutomation,
            CustomNotificationsAutomation,
        )
    }

    fun byId(id: String): AutomationSpec = all.first { it.id == id }
}
