package dev.kitty.app.features.items.contacts

import android.app.Activity
import com.tencent.mm.chatroom.ui.ChatroomInfoUI
import dev.kitty.app.R
import dev.kitty.app.features.api.ui.WeContactHeaderApi
import dev.kitty.app.features.api.ui.WeContactPrefsScreenApi
import dev.kitty.app.features.core.FeatureCategoryIds
import dev.kitty.app.features.core.SwitchFeature
import dev.kitty.app.i18n.localizedString
import dev.kitty.app.utils.android.copyToClipboard
import dev.kitty.app.utils.android.currentWxId
import dev.kitty.app.utils.android.showToast

object ShowWxIdInContactDetails :
    SwitchFeature(), WeContactHeaderApi.Provider, WeContactPrefsScreenApi.IContactInfoProvider {
    override val technicalId = "显示微信 ID"
    override val nameRes = R.string.feature_show_wx_id_in_contact_details_name
    override val categoryIds =
        listOf(FeatureCategoryIds.CONTACTS_GROUPS, FeatureCategoryIds.CONTACT_DETAILS)
    override val descriptionRes = R.string.feature_show_wx_id_in_contact_details_description

    override fun getHeaderText(activity: Activity): String? {
        val wxId = activity.currentWxId ?: return null
        return activity.localizedString(R.string.contacts_wechat_id_value, wxId)
    }

    override fun getContactInfoItem(
        activity: Activity,
    ): List<WeContactPrefsScreenApi.PreferenceItem> {
        // Ordinary contacts use the profile header. Groups and official accounts use
        // the preference list because their profile layouts do not share that header.
        val wxId = activity.currentWxId
        if (wxId == null || activity.javaClass.name != ChatroomInfoUI::class.java.name) {
            return emptyList()
        }
        return listOf(
            WeContactPrefsScreenApi.PreferenceItem(
                title =
                    activity.localizedString(
                        R.string.contacts_wechat_id_value,
                        wxId,
                    ),
                position = 1,
                onClick = onClick@{ itemActivity ->
                        val id = itemActivity.currentWxId ?: return@onClick
                        copyToClipboard(itemActivity, id)
                        showToast(
                            itemActivity,
                            itemActivity.localizedString(R.string.contacts_copied),
                        )
                    },
            ),
        )
    }

    override fun onEnable() {
        WeContactHeaderApi.addProvider(this)
        WeContactPrefsScreenApi.addProvider(this)
    }

    override fun onDisable() {
        WeContactHeaderApi.removeProvider(this)
        WeContactPrefsScreenApi.removeProvider(this)
    }
}
