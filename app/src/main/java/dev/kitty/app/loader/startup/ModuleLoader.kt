package dev.kitty.app.loader.startup

import android.content.Context
import dev.ujhhgtg.reflekt.reflekt
import dev.ujhhgtg.reflekt.utils.ReflectionClassLoader
import dev.kitty.app.R
import dev.kitty.app.constants.PackageNames
import dev.kitty.app.dex.cache.DexCacheManager
import dev.kitty.app.features.core.FeaturesLoader
import dev.kitty.app.i18n.LocaleController
import dev.kitty.app.loader.api.PayloadEnvironment
import dev.kitty.app.loader.utils.ActivityProxy
import dev.kitty.app.loader.utils.HybridClassLoader
import dev.kitty.app.loader.utils.NativeLoader
import dev.kitty.app.loader.utils.OplusFontCompat
import dev.kitty.app.loader.utils.ResourcesInjector
import dev.kitty.app.utils.HostInfo
import dev.kitty.app.utils.RuntimeConfig
import dev.kitty.app.utils.TargetProcesses
import dev.kitty.app.utils.WeLogger
import dev.kitty.app.utils.reflection.ClassLoaders

/** Runs business startup against the already-created real host Application. */
object ModuleLoader {
    private const val TAG = "ModuleLoader"
    private var started = false

    fun startPayload(environment: PayloadEnvironment) {
        // PayloadEntryImpl is created reflectively by the bootstrap. Keep an explicit D8 edge so
        // debug payload builds do not discard the entry class before the reflective load.
        check(PayloadEntryImpl::class.java.name.isNotEmpty()) {
            "payload entry class is unavailable"
        }
        check(!started) { "business payload has already started in this process" }
        // Publish the actual hook bridge before any business hook helper is used.
        StartupInfo.payloadEnvironment = environment
        StartupInfo.hookBridge = environment.hookBridge
        StartupInfo.loaderService = environment.loaderService
        StartupInfo.modulePath = "/proc/self/fd/${environment.payloadApk.fd}"
        ReflectionClassLoader.value = environment.hostClassLoader
        val self = ClassLoaders.MODULE
        HybridClassLoader.INSTANCE.moduleParentClassLoader = self.parent!!
        HybridClassLoader.INSTANCE.moduleClassLoader = self
        HybridClassLoader.INSTANCE.hostClassLoader = environment.hostClassLoader
        self
            .reflekt()
            .firstField {
                name = "parent"
                superclass()
            }
            .set(HybridClassLoader.INSTANCE)
        check(R.string.res_inject_success ushr 24 == 0x69) {
            "payload resource package ID must be 0x69"
        }
        NativeLoader.configurePayload(
            environment.payloadApk,
            environment.payloadSha256,
            environment.nativeDirectory,
            environment.bootstrapApk,
        )
        HostInfo.init(environment.hostApplication)
        NativeLoader.init()
        launch(environment.hostApplication)
        started = true
    }

    private fun launch(context: Context) {
        WeLogger.d(
            TAG,
            "loading in process name=${TargetProcesses.currentName}, type=${TargetProcesses.currentType}",
        )

        DexCacheManager.init()

        val appContext = context.applicationContext ?: context
        ResourcesInjector.injectModuleRes(appContext.resources)
        LocaleController.initialize(HostInfo.application)

        if (TargetProcesses.isInMain) {
            ActivityProxy.init()
            OplusFontCompat.init()

            val prefs =
                context.getSharedPreferences(
                    "${PackageNames.WECHAT}_preferences",
                    Context.MODE_PRIVATE,
                )
            RuntimeConfig.mmPrefs = prefs
        }

        runCatching {
            FeaturesLoader.loadFeatures()
        }
            .onFailure { WeLogger.e(TAG, "failed to load features", it) }
    }
}
