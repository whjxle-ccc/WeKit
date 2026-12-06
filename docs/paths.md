# 运行时目录

路径定义集中在 `app/src/main/java/dev/kitty/app/utils/fs/KnownPaths.kt`，新增目录请复用其中的属性，不要自己拼 `Environment.getExternalStorageDirectory()`。

`<host>` 指宿主包名（`HostInfo.packageName`，取不到时回退 `com.tencent.mm`）。

## 模块数据根（外部存储，文件管理器可见）

| 属性 | 实际路径 | 说明 |
|---|---|---|
| `moduleRoot` | `/storage/emulated/0/Android/data/<host>/kitty/` | 主题、素材、日志、脚本、面板素材、dex 缓存 |
| `moduleCache` | `…/kitty/cache/` | 可再生缓存 |
| `moduleAssets` | `…/kitty/assets/` | 用户导入素材（气泡图、头像、背景） |
| `downloads` | `/storage/emulated/0/Download/Kitty/` | 导出落点 |

外部存储在解锁前不可用，此时 `moduleRoot` 自动回退到内部 `/data/data/<host>/files/kitty/`；缓存与素材目录会随根一起变化。

## 内部存储（必须留在私有目录）

| 属性 | 实际路径 | 原因 |
|---|---|---|
| `databaseFile` | `/data/data/<host>/files/kitty-db/kitty.db` | SQLite 在 FUSE 上 WAL + 多进程易损坏 |
| `runtimeRoot` | `/data/data/<host>/files/kitty-runtime/` | 外部存储挂载为 `noexec`，解压出的运行时与工作目录必须可执行 |
| `codeCacheDir` | `/data/data/<host>/code_cache/` | 生成的代理类 |

## 迁移

首次以新布局启动时：

1. 旧根 `files/kitty/` 下除数据库与 `cache/` 外的内容复制到外部根（不删源，目标已存在则跳过）。
2. 旧数据库 `files/kitty/kitty.db`（连同 `-wal`/`-shm`）原子搬移到 `files/kitty-db/`。

任一步失败都保持旧文件不动，模块退回原位置继续工作。
