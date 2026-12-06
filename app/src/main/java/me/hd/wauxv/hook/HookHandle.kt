package me.hd.wauxv.hook

import androidx.annotation.Keep
import dev.kitty.app.loader.abc.IHookBridge

@Keep
class HookHandle(val unhook: IHookBridge.MemberUnhookHandle) {
    override fun toString(): String = "HookHandle(delegate=${unhook.member})"
}
