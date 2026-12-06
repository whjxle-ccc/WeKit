package dev.kitty.app.utils.motion_photo

import java.io.File

/** Prepare with `cargo build -p kitty-native --lib` before running parser integration tests. */
object MotionPhotoNativeTestRuntime {
    init {
        System.load(File("../target/debug/libkitty_native.so").canonicalPath)
    }

    fun load() = Unit
}
