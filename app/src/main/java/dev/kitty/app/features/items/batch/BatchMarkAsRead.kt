package dev.kitty.app.features.items.batch

import androidx.activity.ComponentActivity
import dev.kitty.app.R
import dev.kitty.app.features.api.core.WeConversationApi
import dev.kitty.app.features.api.core.WeDatabaseApi
import dev.kitty.app.features.core.ClickableFeature
import dev.kitty.app.features.core.FeatureCategoryIds
import dev.kitty.app.i18n.localizedQuantity
import dev.kitty.app.i18n.localizedString
import dev.kitty.app.ui.content.contacts.ContactsSelector
import dev.kitty.app.ui.utils.showComposeDialog
import dev.kitty.app.utils.WeLogger
import dev.kitty.app.utils.android.showToast
import dev.kitty.app.utils.android.showToastSuspend
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

object BatchMarkAsRead : ClickableFeature() {
    override val technicalId = "批量标为已读"
    override val nameRes = R.string.feature_batch_mark_as_read_name
    override val categoryIds = listOf(FeatureCategoryIds.BATCH)
    override val descriptionRes = R.string.feature_batch_mark_as_read_description

    private const val TAG = "BatchMarkAsRead"

    override val noSwitchWidget = true

    override fun onClick(context: ComponentActivity) {
        val contacts = WeDatabaseApi.getFriends() + WeDatabaseApi.getGroups()

        showComposeDialog(context) {
            ContactsSelector(
                title = context.localizedString(R.string.batch_mark_read_select),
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
                    markAsRead(selectedWxIds)
                },
            )
        }
    }

    private fun markAsRead(wxIds: Set<String>) {
        // These are local DB writes (no server CGI), so no rate-limit pacing is needed.
        CoroutineScope(Dispatchers.IO).launch {
            wxIds.forEach { wxId ->
                runCatching { WeConversationApi.markAsRead(wxId) }
                    .onFailure { WeLogger.e(TAG, "failed to mark $wxId as read", it) }
            }
            WeConversationApi.reloadConversations()
            showToastSuspend(
                localizedQuantity(R.plurals.batch_mark_read_done, wxIds.size, wxIds.size),
            )
        }
    }
}
