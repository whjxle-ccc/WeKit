-keep class dev.kitty.app.loader.startup.PayloadEntryImpl { public <init>(); public void start(dev.kitty.app.loader.api.PayloadEnvironment); }
-keepclasseswithmembernames,includedescriptorclasses class * { native <methods>; }

# material-kolor 的 sealed/enum 辅助类只出现在方法签名里，R8 会判定不可达而删掉；运行时解析
# 这些签名就会抛 ClassNotFoundException（Monet 取色在 onAttachedToWindow 阶段触发）。
-keep class com.materialkolor.** { *; }

# material-color-utilities 的这三组类只被继承/出现在签名里，R8 的 full mode 会把父类合并掉，
# 即使 `-keep class com.materialkolor.**` 也保不住，运行时解析签名就 ClassNotFound。
-keep class com.materialkolor.scheme.** { *; }
-keep class com.materialkolor.palettes.** { *; }
-keep class com.materialkolor.dynamiccolor.** { *; }
-keep class com.materialkolor.hct.** { *; }
