package dev.kitty.app.loader.startup

import dev.kitty.app.loader.abc.IHookBridge
import dev.kitty.app.loader.abc.ILoaderService
import dev.kitty.app.loader.api.InjectionMode
import dev.kitty.app.loader.api.PayloadEnvironment
import dev.kitty.app.loader.api.TelegramRootAccess

object StartupInfo {
    lateinit var payloadEnvironment: PayloadEnvironment
    val injectionMode: InjectionMode
        get() = payloadEnvironment.injectionMode

    val telegramRootAccess: TelegramRootAccess?
        get() = payloadEnvironment.telegramRootAccess

    lateinit var modulePath: String
    lateinit var loaderService: ILoaderService
    lateinit var hookBridge: IHookBridge
}
