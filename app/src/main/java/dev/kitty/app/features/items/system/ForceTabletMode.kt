package dev.kitty.app.features.items.system

import android.content.Context
import android.widget.Button
import androidx.compose.material3.Text
import androidx.compose.ui.res.stringResource
import androidx.core.view.isGone
import androidx.core.view.isVisible
import dev.kitty.app.R
import dev.kitty.app.dex.dsl.dexMethod
import dev.kitty.app.dex.dsl.dexMethodFrom
import dev.kitty.app.dex.resolution.DexResolutionContext
import dev.kitty.app.features.core.FeatureCategoryIds
import dev.kitty.app.features.core.SwitchFeature
import dev.kitty.app.ui.content.AlertDialogContent
import dev.kitty.app.ui.content.TextButton
import dev.kitty.app.ui.utils.showComposeDialog

object ForceTabletMode : SwitchFeature() {
    override val technicalId = "强制平板模式"
    override val nameRes = R.string.feature_force_tablet_mode_name
    override val categoryIds = listOf(FeatureCategoryIds.SYSTEM_PRIVACY)
    override val descriptionRes = R.string.feature_force_tablet_mode_description

    //    private val methodIsTablet2 by dexMethod {
    //        matcher {
    //            usingEqStrings("MicroMsg.UIUtils", "isRoyoleFoldableDevice!!!")
    //        }
    //    }
    private val methodOtherDeviceLoginButtonIsVisible by dexMethod {
        usingEqStrings("loginAsOtherDeviceBtn")
    }

    //    private val methodCgiCheckLoginAsPad by dexMethod {
    //        matcher {
    //            usingEqStrings("MicroMsg.CgiCheckLoginAsPad",
    // "/cgi-bin/micromsg-bin/checkloginaspad")
    //        }
    //    }

    private val methodIsTablet by dexMethodFrom {
        val modernTabletMethods = DexResolutionContext.findMethods {
            returnType = "boolean"
            usingEqString("MicroMsg.UIUtils")
            usingEqString("inTabletEnv, no tablet condition matched, return false")
        }

        when (modernTabletMethods.size) {
            1 -> {
                modernTabletMethods.single()
            }

            0 -> {
                DexResolutionContext.findMethods {
                        returnType = "boolean"
                        usingEqString("Lenovo TB-9707F")
                        usingEqString("eebbk")
                    }
                    .single()
            }

            else -> {
                error(
                    "multiple modern tablet environment methods found: " +
                        modernTabletMethods.joinToString { it.descriptor },
                )
            }
        }
    }

    override fun onEnable() {
        methodIsTablet.hookAfter {
            result = !Throwable().stackTraceToString().contains("com.tencent.mm.pluginsdk.ui.chat")
        }

        //        methodIsTablet2.hookBefore {
        //            result = true
        //        }

        methodOtherDeviceLoginButtonIsVisible.hookBefore {
            val view = args[0] as? Button? ?: return@hookBefore
            if (view.isGone) view.isVisible = true
        }

        //
        // "com.tencent.mm.plugin.account.ui.LoginHistoryUI".toClass().reflekt().firstMethod("initView").hookAfter {
        //            val btn = thisObject!!.reflekt().firstField {
        //                type = Button::class
        //            }.get()!! as Button
        //            btn.isVisible = true
        //        }

        //        methodCgiCheckLoginAsPad.hookBefore {
        //            result = true
        //        }
    }

    override fun onBeforeToggle(newState: Boolean, context: Context): Boolean {
        if (newState) {
            showComposeDialog(context) {
                AlertDialogContent(
                    title = { Text(text = stringResource(R.string.warning)) },
                    text = { Text(text = stringResource(R.string.system_risky_feature_warning)) },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                applyToggle(true)
                                onDismiss()
                            },
                        ) {
                            Text(stringResource(R.string.dialog_confirm))
                        }
                    },
                    dismissButton = {
                        TextButton(onDismiss) {
                            Text(stringResource(R.string.dialog_cancel))
                        }
                    },
                )
            }
            return false
        }

        return true
    }
}
