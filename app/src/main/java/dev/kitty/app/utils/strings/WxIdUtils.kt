package dev.kitty.app.utils.strings

val String.isGroupChatWxId
    get() = this.endsWith("@chatroom") || this.endsWith("@im.chatroom")
