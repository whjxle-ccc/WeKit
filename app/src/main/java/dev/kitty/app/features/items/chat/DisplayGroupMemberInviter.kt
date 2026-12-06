package dev.kitty.app.features.items.chat

import android.app.Activity
import dev.kitty.app.R
import dev.kitty.app.features.api.core.WeDatabaseApi
import dev.kitty.app.features.api.ui.WeContactPrefsScreenApi
import dev.kitty.app.features.api.ui.WeContactPrefsScreenApi.IContactInfoProvider
import dev.kitty.app.features.api.ui.WeContactPrefsScreenApi.PreferenceItem
import dev.kitty.app.features.api.ui.WeCurrentConversationApi
import dev.kitty.app.features.core.FeatureCategoryIds
import dev.kitty.app.features.core.SwitchFeature
import dev.kitty.app.i18n.localizedString
import dev.kitty.app.utils.WeLogger
import dev.kitty.app.utils.android.currentWxId
import dev.kitty.app.utils.android.showToast
import dev.kitty.app.utils.android.showToastSuspend
import dev.kitty.app.utils.strings.isGroupChatWxId
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

object DisplayGroupMemberInviter : SwitchFeature(), IContactInfoProvider {
    override val technicalId = "查看群成员邀请者"
    override val nameRes = R.string.feature_display_group_member_inviter_name
    override val categoryIds = listOf(FeatureCategoryIds.CONTACTS_GROUPS)
    override val descriptionRes = R.string.feature_display_group_member_inviter_description

    private const val TAG = "DisplayGroupMemberInviter"

    override fun onEnable() {
        WeContactPrefsScreenApi.addProvider(this)
    }

    override fun onDisable() {
        WeContactPrefsScreenApi.removeProvider(this)
    }

    // ── IContactInfoProvider ──────────────────────────────────────────────────

    /** Only shown for an individual group member (not the group itself), inside a group chat. */
    override fun getContactInfoItem(activity: Activity): List<PreferenceItem> {
        if (!WeCurrentConversationApi.value.isGroupChatWxId) return emptyList()
        val memberId = activity.currentWxId ?: return emptyList()
        if (memberId.isGroupChatWxId) return emptyList()

        return listOf(
            PreferenceItem(
                title = activity.localizedString(R.string.chat_member_inviter_title),
                summary = activity.localizedString(R.string.chat_contact_tap_to_view),
                position = 1,
                onClick = onClick@{ activity ->
                        val groupId =
                            WeCurrentConversationApi.value.takeIf { it.isGroupChatWxId }
                                ?: return@onClick
                        val clickedMemberId = activity.currentWxId ?: return@onClick

                        showToast(
                            activity,
                            activity.localizedString(R.string.chat_member_inviter_querying),
                        )
                        CoroutineScope(Dispatchers.IO).launch {
                            val inviterId = runCatching {
                                WeDatabaseApi.getGroupMemberInviter(groupId, clickedMemberId)
                            }
                                .onFailure {
                                    WeLogger.e(
                                        TAG,
                                        "failed to resolve inviter for $clickedMemberId in $groupId",
                                        it,
                                    )
                                }
                                .getOrDefault("")

                            val message =
                                when {
                                    inviterId.isEmpty() -> {
                                        activity.localizedString(
                                            R.string.chat_member_inviter_no_record,
                                        )
                                    }

                                    inviterId == clickedMemberId -> {
                                        activity.localizedString(
                                            R.string.chat_member_inviter_self_joined,
                                        )
                                    }

                                    else -> {
                                        val inviterName = runCatching {
                                            WeDatabaseApi.getDisplayName(inviterId)
                                        }
                                            .getOrDefault(inviterId)
                                        val groupNick = runCatching {
                                            WeDatabaseApi.getGroupMemberDisplayName(
                                                groupId,
                                                inviterId,
                                            )
                                        }
                                            .getOrDefault("")

                                        val nameLabel =
                                            if (
                                                groupNick.isNotBlank() && groupNick != inviterName
                                            ) {
                                                "$inviterName ($groupNick)"
                                            } else {
                                                inviterName
                                            }
                                        activity.localizedString(
                                            R.string.chat_member_inviter_result,
                                            nameLabel,
                                        )
                                    }
                                }
                            showToastSuspend(activity, message)
                        }
                    },
            ),
        )
    }
}
