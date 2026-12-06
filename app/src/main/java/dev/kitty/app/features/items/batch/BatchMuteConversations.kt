package dev.kitty.app.features.items.batch

import android.content.Context
import androidx.activity.ComponentActivity
import androidx.compose.foundation.clickable
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import dev.kitty.app.R
import dev.kitty.app.features.api.core.WeConversationApi
import dev.kitty.app.features.api.core.WeDatabaseApi
import dev.kitty.app.features.core.ClickableFeature
import dev.kitty.app.features.core.FeatureCategoryIds
import dev.kitty.app.i18n.localizedQuantity
import dev.kitty.app.i18n.localizedString
import dev.kitty.app.ui.content.AlertDialogContent
import dev.kitty.app.ui.content.DefaultColumn
import dev.kitty.app.ui.content.TextButton
import dev.kitty.app.ui.content.contacts.ContactsSelector
import dev.kitty.app.ui.utils.ListItem
import dev.kitty.app.ui.utils.showComposeDialog
import dev.kitty.app.utils.WeLogger
import dev.kitty.app.utils.android.showToast
import dev.kitty.app.utils.android.showToastSuspend
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

object BatchMuteConversations : ClickableFeature() {
    override val technicalId = "批量免打扰"
    override val nameRes = R.string.feature_batch_mute_conversations_name
    override val categoryIds = listOf(FeatureCategoryIds.BATCH)
    override val descriptionRes = R.string.feature_batch_mute_conversations_description

    private const val TAG = "BatchMuteConversations"

    override val noSwitchWidget = true

    override fun onClick(context: ComponentActivity) {
        showComposeDialog(context) {
            AlertDialogContent(
                title = { Text(stringResource(R.string.batch_mute_title)) },
                text = {
                    DefaultColumn {
                        ListItem(
                            modifier =
                                Modifier.clickable {
                                    onDismiss()
                                    pickAndApply(context, mute = true)
                                },
                            supportingContent = {
                                Text(stringResource(R.string.batch_mute_enable_description))
                            },
                            content = { Text(stringResource(R.string.batch_mute_enable)) },
                        )
                        ListItem(
                            modifier =
                                Modifier.clickable {
                                    onDismiss()
                                    pickAndApply(context, mute = false)
                                },
                            supportingContent = {
                                Text(stringResource(R.string.batch_mute_disable_description))
                            },
                            content = { Text(stringResource(R.string.batch_mute_disable)) },
                        )
                    }
                },
                dismissButton = {
                    TextButton(onDismiss) { Text(stringResource(R.string.dialog_cancel)) }
                },
            )
        }
    }

    private fun pickAndApply(context: Context, mute: Boolean) {
        val contacts = WeDatabaseApi.getFriends() + WeDatabaseApi.getGroups()

        showComposeDialog(context) {
            ContactsSelector(
                title =
                    context.localizedString(
                        if (mute) {
                            R.string.batch_mute_select_enable
                        } else {
                            R.string.batch_mute_select_disable
                        },
                    ),
                contacts = contacts,
                initialSelectedWxIds = emptySet(),
                onDismiss = onDismiss,
                onConfirm = { selectedWxIds ->
                    if (selectedWxIds.isEmpty()) {
                        showToast(
                            context.localizedString(
                                R.string.batch_select_at_least_one_conversation,
                            ),
                        )
                        return@ContactsSelector
                    }

                    onDismiss()
                    apply(selectedWxIds, mute)
                },
            )
        }
    }

    private fun apply(wxIds: Set<String>, mute: Boolean) {
        CoroutineScope(Dispatchers.IO).launch {
            showToastSuspend(
                localizedQuantity(R.plurals.batch_mute_progress, wxIds.size, wxIds.size),
            )
            wxIds.forEach { wxId ->
                runCatching { WeConversationApi.setDnd(wxId, mute) }
                    .onFailure { WeLogger.e(TAG, "failed to set mute=$mute for $wxId", it) }
                delay(100.milliseconds)
            }
            WeConversationApi.reloadConversations()
            showToastSuspend(
                localizedQuantity(
                    if (mute) R.plurals.batch_mute_enabled else R.plurals.batch_mute_disabled,
                    wxIds.size,
                    wxIds.size,
                ),
            )
        }
    }
}
