package dev.kitty.app.loader.startup

import androidx.annotation.Keep
import dev.kitty.app.loader.api.PayloadEntry
import dev.kitty.app.loader.api.PayloadEnvironment

/** The signed release manifest names this entry; no installed payload APK is required. */
@Keep
class PayloadEntryImpl : PayloadEntry {
    override fun start(environment: PayloadEnvironment) {
        ModuleLoader.startPayload(environment)
    }
}
