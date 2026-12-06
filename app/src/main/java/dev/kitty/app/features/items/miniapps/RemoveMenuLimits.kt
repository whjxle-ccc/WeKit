package dev.kitty.app.features.items.miniapps

import dev.ujhhgtg.dexsql.matcher.NameMatch
import dev.kitty.app.R
import dev.kitty.app.dex.dsl.dexMethod
import dev.kitty.app.features.core.FeatureCategoryIds
import dev.kitty.app.features.core.SwitchFeature
import dev.kitty.app.utils.TargetProcess
import dev.kitty.app.utils.enumValueOfClass
import java.lang.reflect.Modifier

object RemoveMenuLimits : SwitchFeature() {
    override val technicalId = "去除菜单限制"
    override val nameRes = R.string.feature_remove_menu_limits_name
    override val categoryIds = listOf(FeatureCategoryIds.MINIAPPS)
    override val descriptionRes = R.string.feature_remove_menu_limits_description

    private lateinit var showAndClickableEnumValue: Any

    override val targetProcesses = setOf(TargetProcess.MAIN, TargetProcess.APPBRAND)

    override fun onEnable() {
        listOf(
                methodGetMenuItemVisibility1,
                methodGetMenuItemVisibility2,
            )
            .forEach {
                it.hookBefore {
                    if (!::showAndClickableEnumValue.isInitialized) {
                        val returnType = methodGetMenuItemVisibility1.method.returnType
                        showAndClickableEnumValue = enumValueOfClass(returnType, "SHOW_CLICKABLE")
                    }
                    result = showAndClickableEnumValue
                }
            }
    }

    private val methodGetMenuItemVisibility1 by dexMethod {
        searchPackages("com.tencent.mm.plugin.appbrand.menu")
        declaredClass {
            superClass {
                modifiers = Modifier.ABSTRACT
            }
            method {
                usingNumbers(39)
            }
        }
        returnType {
            className("com.tencent.mm.plugin.appbrand.menu", NameMatch.Contains)
        }
    }

    private val methodGetMenuItemVisibility2 by dexMethod {
        searchPackages("com.tencent.mm.plugin.appbrand.menu")
        declaredClass {
            superClass {
                modifiers = Modifier.ABSTRACT
            }
            method {
                usingNumbers(30)
            }
        }
        returnType {
            className("com.tencent.mm.plugin.appbrand.menu", NameMatch.Contains)
        }
    }
}
