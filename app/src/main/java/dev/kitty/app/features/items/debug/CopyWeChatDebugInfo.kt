package dev.kitty.app.features.items.debug

import android.view.View
import android.widget.TextView
import androidx.activity.ComponentActivity
import com.tencent.mm.plugin.setting.ui.setting.SettingsAboutMMHeaderPreference
import dev.ujhhgtg.reflekt.reflekt
import dev.ujhhgtg.reflekt.utils.createInstance
import dev.kitty.app.R
import dev.kitty.app.dex.dsl.dexMethod
import dev.kitty.app.features.core.ClickableFeature
import dev.kitty.app.features.core.FeatureCategoryIds
import dev.kitty.app.i18n.localizedString
import dev.kitty.app.utils.android.copyToClipboard
import dev.kitty.app.utils.android.showToast
import dev.kitty.app.utils.hookBeforeDirectly

object CopyWeChatDebugInfo : ClickableFeature() {
    override val technicalId = "复制调试信息"
    override val nameRes = R.string.feature_copy_we_chat_debug_info_name
    override val categoryIds = listOf(FeatureCategoryIds.DEBUG)
    override val descriptionRes = R.string.feature_copy_we_chat_debug_info_description

    override val noSwitchWidget = true

    override fun onClick(context: ComponentActivity) {
        val unhook =
            TextView::class.reflekt()
                .firstMethod {
                    name = "setText"
                    parameters(CharSequence::class)
                }
                .hookBeforeDirectly {
                    val debugText = (args[0] as StringBuilder).toString()
                    copyToClipboard(context, debugText)
                    showToast(context, context.localizedString(R.string.debug_copied))
                    throwable = RuntimeException("halt method")
                }

        val onClickListener =
            methodOnClick.method.declaringClass.createInstance(
                SettingsAboutMMHeaderPreference(context),
            )
        // WeChat has a check:
        // long jCurrentTimeMillis = System.currentTimeMillis();
        //        long j16 = this.f158935d;
        //        if (j16 > jCurrentTimeMillis || jCurrentTimeMillis - j16 > 300) {
        //            this.f158935d = jCurrentTimeMillis;
        //            return;
        //        }
        onClickListener
            .reflekt()
            .firstField {
                type = Long::class
            }
            .set(System.currentTimeMillis())

        runCatching {
            methodOnClick.method.invoke(onClickListener, View(context))
        }
        unhook.unhook()
    }

    private val methodOnClick by dexMethod {
        searchPackages("com.tencent.mm.plugin.setting.ui.setting")
        name = "onClick"
        usingEqStrings(
            "com/tencent/mm/plugin/setting/ui/setting/SettingsAboutMMHeaderPreference\$1",
            "android/view/View\$OnClickListener",
            "onClick",
        )
    }
}
