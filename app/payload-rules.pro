-keep class dev.kitty.app.loader.startup.PayloadEntryImpl { public <init>(); public void start(dev.kitty.app.loader.api.PayloadEnvironment); }
-keepclasseswithmembernames,includedescriptorclasses class * { native <methods>; }

# material-kolor 的 sealed/enum 辅助类只出现在方法签名里，R8 会判定不可达而删掉；运行时解析
# 这些签名就会抛 ClassNotFoundException（Monet 取色在 onAttachedToWindow 阶段触发）。
-keep class com.materialkolor.** { *; }
