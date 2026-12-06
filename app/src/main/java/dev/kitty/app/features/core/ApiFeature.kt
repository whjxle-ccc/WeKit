package dev.kitty.app.features.core

abstract class ApiFeature : BaseFeature() {
    final override fun startup() {
        enable()
    }
}
