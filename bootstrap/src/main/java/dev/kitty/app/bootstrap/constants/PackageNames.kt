package dev.kitty.app.bootstrap.constants

object PackageNames {

    const val WECHAT = "com.tencent.mm"
    const val MODULE = "dev.kitty.app"

    @Suppress("NOTHING_TO_INLINE")
    @JvmStatic
    inline fun isWeChat(packageName: String) = packageName.startsWith(WECHAT)
}
