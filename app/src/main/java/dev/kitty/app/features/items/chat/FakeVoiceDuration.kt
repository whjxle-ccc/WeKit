package dev.kitty.app.features.items.chat

import androidx.activity.ComponentActivity
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import dev.kitty.app.R
import dev.kitty.app.data.KvStore
import dev.kitty.app.dex.dsl.dexMethod
import dev.kitty.app.features.core.ClickableFeature
import dev.kitty.app.features.core.FeatureCategoryIds
import dev.kitty.app.i18n.localizedString
import dev.kitty.app.ui.content.AlertDialogContent
import dev.kitty.app.ui.content.TextButton
import dev.kitty.app.ui.utils.showComposeDialog
import dev.kitty.app.utils.android.showToast

object FakeVoiceDuration : ClickableFeature() {
    override val technicalId = "伪装语音时长"
    override val nameRes = R.string.feature_fake_voice_duration_name
    override val categoryIds = listOf(FeatureCategoryIds.CHAT)
    override val descriptionRes = R.string.feature_fake_voice_duration_description

    private val methodVoiceRecorderGetLength by dexMethod {
        returnType = "long"
        declaredClass {
            usingEqStrings("MicroMsg.SceneVoice.Recorder")
            usingEqStrings("Stop file success: ")
        }
    }
    private const val KEY_DURATION = "fake_voice_duration"

    /**
     * The duration every outgoing voice should report, in milliseconds, or null when the feature is
     * off. Senders that do not go through WeChat's own recorder consult this before measuring.
     */
    fun durationOverride(): Long? {
        if (!isEnabled) return null
        return KvStore.getLongOrDef(KEY_DURATION, 0L).takeIf { it > 0 }
    }

    override fun onEnable() {
        methodVoiceRecorderGetLength.hookBefore {
            result = KvStore.getLongOrDef(KEY_DURATION, 0L)
        }
    }

    override fun onClick(context: ComponentActivity) {
        showComposeDialog(context) {
            var durationInput by remember {
                mutableStateOf(KvStore.getLongOrDef(KEY_DURATION, 0).toString())
            }
            AlertDialogContent(
                title = { Text(stringResource(R.string.feature_fake_voice_duration_name)) },
                text = {
                    TextField(
                        value = durationInput,
                        onValueChange = { durationInput = it.filter { c -> c.isDigit() } },
                        label = { Text(stringResource(R.string.chat_fake_voice_duration_millis)) },
                    )
                },
                dismissButton = {
                    TextButton(onDismiss) { Text(stringResource(R.string.dialog_cancel)) }
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            val durationMs = durationInput.toLongOrNull()
                            if (durationMs == null) {
                                showToast(
                                    localizedString(R.string.chat_fake_voice_duration_invalid),
                                )
                                return@TextButton
                            }

                            KvStore.putLong(KEY_DURATION, durationMs)
                            onDismiss()
                        },
                    ) {
                        Text(stringResource(R.string.dialog_confirm))
                    }
                },
            )
        }
    }
}
