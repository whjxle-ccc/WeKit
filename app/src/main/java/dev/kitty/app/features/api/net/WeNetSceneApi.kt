package dev.kitty.app.features.api.net

import dev.ujhhgtg.reflekt.reflekt
import dev.kitty.app.R
import dev.kitty.app.dex.dsl.dexMethod
import dev.kitty.app.features.api.core.WeDatabaseApi
import dev.kitty.app.features.core.ApiFeature
import dev.kitty.app.features.core.FeatureCategoryIds

object WeNetSceneApi : ApiFeature() {
    override val technicalId = "NetScene 服务"
    override val nameRes = R.string.feature_we_net_scene_api_name
    override val categoryIds = listOf(FeatureCategoryIds.API)
    override val descriptionRes = R.string.feature_we_net_scene_api_description

    fun sendNetScene(netScene: Any) {
        val queue =
            WeDatabaseApi.classMmKernel.clazz
                .reflekt()
                .firstMethod {
                    returnType = methodAddNetSceneToQueue.method.declaringClass
                }
                .invoke()!!
        methodAddNetSceneToQueue.method.invoke(queue, netScene, 0)
    }

    val methodAddNetSceneToQueue by dexMethod {
        usingEqStrings(
            "MicroMsg.NetSceneQueue",
            "forbid in waiting: type=",
            "forbid in running: type=",
        )
    }
}
