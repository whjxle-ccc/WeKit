package dev.kitty.app.features.items.contacts

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.kitty.app.R
import dev.kitty.app.data.KvStore
import dev.kitty.app.dex.dsl.dexConstructor
import dev.kitty.app.dex.dsl.dexMethodFrom
import dev.kitty.app.dex.resolution.DexResolutionContext
import dev.kitty.app.features.core.ClickableFeature
import dev.kitty.app.features.core.FeatureCategoryIds
import dev.kitty.app.ui.content.AlertDialogContent
import dev.kitty.app.ui.content.TextButton
import dev.kitty.app.ui.content.m3.BaseItemContainer
import dev.kitty.app.ui.content.m3.IntNumberPickerWidget
import dev.kitty.app.ui.content.m3.SegmentedColumn
import dev.kitty.app.ui.utils.showComposeDialog
import dev.kitty.app.utils.HookParam
import kotlin.math.roundToInt

object RoundAvatars : ClickableFeature() {
    override val technicalId = "圆角头像"
    override val nameRes = R.string.feature_round_avatars_name
    override val categoryIds =
        listOf(FeatureCategoryIds.CONTACTS_GROUPS, FeatureCategoryIds.BEAUTIFY)
    override val descriptionRes = R.string.feature_round_avatars_description

    private const val KEY_ROUND_AVATAR = "round_avatar_radius_factor"

    private val ctorAvatarCreate by dexConstructor {
        usingEqStrings("workerScope", "username")
    }

    private val radiusFactor: Float
        get() = KvStore.getFloatOrDef(KEY_ROUND_AVATAR, 0.5f).coerceIn(0.1f, 0.5f)

    override fun onEnable() {
        CustomLocalFriendAvatars.methodConversationAvatar.hookBefore {
            setFloatArg(2, radiusFactor)
        }

        ctorAvatarCreate.hookBefore {
            setFloatArg(2, radiusFactor)
        }

        if (methodAvatarModify.isFound) {
            methodAvatarModify.hookBefore {
                setFloatArg(3, radiusFactor)
            }
        }

        notifyCustomContactAvatarChanged()
    }

    override fun onDisable() {
        notifyCustomContactAvatarChanged()
    }

    private val methodAvatarModify by
        dexMethodFrom(allowFailure = true) {
            val modifyMethods =
                DexResolutionContext.findMethods {
                        usingEqString("workerScope")
                        usingEqString("username")
                    }
                    .filter { it.name != "<init>" }

            modifyMethods.singleOrNull()
        }

    override fun onClick(context: ComponentActivity) {
        showComposeDialog(context) {
            var percent by remember { mutableIntStateOf((radiusFactor * 100).roundToInt()) }

            AlertDialogContent(
                title = { Text(stringResource(R.string.feature_round_avatars_name)) },
                text = {
                    SegmentedColumn(contentPadding = PaddingValues(0.dp)) {
                        item {
                            BaseItemContainer {
                                IntNumberPickerWidget(
                                    title = stringResource(R.string.contacts_round_avatar_radius),
                                    value = percent,
                                    startInt = 10,
                                    endInt = 50,
                                    stepSize = 1,
                                    valueSuffix = "%",
                                    onValueChange = {
                                        percent = it
                                        KvStore.putFloat(KEY_ROUND_AVATAR, it / 100f)
                                        notifyCustomContactAvatarChanged()
                                    },
                                )
                            }
                        }
                    }
                },
                dismissButton = {
                    TextButton(onDismiss) { Text(stringResource(R.string.dialog_close)) }
                },
            )
        }
    }

    private fun HookParam.setFloatArg(index: Int, value: Float) {
        if (index in args.indices) args[index] = value
    }

    private fun notifyCustomContactAvatarChanged() {
        runCatching {
            if (CustomLocalFriendAvatars.isActive) {
                CustomLocalFriendAvatars.onRoundAvatarConfigChanged()
            }
        }
    }
}
