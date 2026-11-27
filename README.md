# Index AI · 离线小宇宙

一个完全离线的单文件网页应用，外加一个把它装进手机的 Android WebView 宿主工程。

| 项目 | 值 |
| --- | --- |
| 应用名 | Index AI（离线小宇宙） |
| 应用本体 | `android/app/src/main/assets/index.html` — 559,918 字节 / 12,099 行 |
| 本体 SHA-256 | `9b9f0b1fc792c4311b6cacec7ed051d339234d5c12b30ce7ac662e713aa6e96b` |
| 外部依赖 | 无：`http(s)://` 外链 0 个，无 CDN、无 API、无密钥 |
| 数据存放 | WebView / 浏览器的 `localStorage`，不联网、不上报 |
| 宿主实现 | Java + 原生 `android.webkit.WebView`，不引入任何第三方库 |

## 为什么整个应用是一个 HTML 文件

这个仓库的内容来自对一个真实 APK（`Index AI v1.0.2`，`versionCode 66`，`com.indexai.full`）的拆解：

- APK 内 `assets/html/index_20261127_120025.html` 就是**全部应用逻辑**，559,918 字节，哈希与上表一致；
- APK 内 `classes.dex`（10,001,848 字节）与 `classes2.dex`（7,046,132 字节）中**没有任何本应用的类**：`com/indexai/*` 为 0 个类，`com/webtoapp/*` 有 225 个，其余是 androidx / Compose / Firebase / OkHttp / Chromium / Rhino；
- 也就是说，原 APK 由第三方「网页转 App」打包器（WebToApp）生成，壳是厂商的，网页才是应用本身。

因此仓库按「应用本体 + 最小可编译宿主 + 原始解包归档」三块组织：任何人 clone 下来都能直接看源码、直接构建出一个等价的可安装应用，而不需要依赖那个商用壳。

## 目录结构

```
.
├── android/                            可编译的 Android 宿主工程
│   ├── app/src/main/
│   │   ├── assets/index.html           ← 应用本体（唯一副本，浏览器也能直接打开）
│   │   ├── java/com/indexai/app/
│   │   │   └── MainActivity.java        WebView 宿主：全屏、竖屏、文件选择、blob 下载桥
│   │   ├── res/                        图标（取自原 APK）、主题、字符串
│   │   └── AndroidManifest.xml
│   ├── app/build.gradle.kts
│   ├── build.gradle.kts / settings.gradle.kts / gradle.properties
│   └── gradle/wrapper/gradle-wrapper.properties
├── docs/
│   ├── apk-analysis.md                 拆解报告：组件、权限、配置、哈希
│   ├── AndroidManifest.decoded.xml     原 APK 清单（二进制 AXML 解码后的文本）
│   ├── app_config.apk.json             原 APK 的打包器配置（110 项 + 184 项 WebView 参数）
│   └── apk-file-list.txt               原 APK 1,041 行文件清单（路径 + 字节数）
├── apk-unpacked/                       原 APK 的完整解包归档（原始路径、原始字节）
└── .github/workflows/build-apk.yml     推送即尝试构建 debug APK
```

## 快速开始

**电脑或手机浏览器：** 直接打开 `android/app/src/main/assets/index.html`。双击即可，不需要服务器。

**构建 APK：** 用 Android Studio 打开 `android/` 直接 Sync & Run；命令行则先补 wrapper（仓库不提交 `gradle-wrapper.jar`）：

```bash
cd android
gradle wrapper --gradle-version 8.11.1
./gradlew assembleDebug
# 产物：android/app/build/outputs/apk/debug/app-debug.apk
```

## 应用里有什么

首页 7 个模块 + 1 张工具箱宽卡，底部 6 项导航：

- **聊天**：离线规则式对话；**冷笑话**：25 条；**表情包**：Canvas 生成；**找音乐**：Web Audio 合成；**生成图片**：Canvas；**发语音**：`SpeechSynthesis`；**贪吃蛇**
- **工具箱**（14 个工具，按 音游 / 实用 / 娱乐 分组）：SUS 校验、BPM 换算（480 ticks/beat）、密度柱状图、谱面生成、节拍器、谱面预览视频、番茄钟、便签、决策轮盘、密码生成器（含 JSON / 时间戳 / Base64）、2048、键盘钢琴、开发者小工具、**谱面工作台**
- **描述即生成**：说一句「做个计数器 / 猜数字 / 待办」就拼出一个自包含小页面，在 `sandbox="allow-scripts"` 的 iframe 里预览，可下载
- **Chartview AI**：先生成「音符表」，再由 `OfflineAudioContext` 合成 WAV 与画面，导出视频与 `.sus`
- **V家·音游资料站**：调音软件 7 项、P 主 11 位、音游 13 款，实时搜索

所有功能都在本地执行：合成音频用 `OfflineAudioContext`，录制视频用 `MediaRecorder` + `captureStream`，导出用 `Blob` + `<a download>`。

## 与原 APK 的差异

| 能力 | 原 APK（WebToApp 壳） | 本仓库宿主 |
| --- | --- | --- |
| 页面来源 | 本地 HTTP 服务 `127.0.0.1:17888` | `file:///android_asset/index.html` |
| 联网权限 | 声明 INTERNET、ACCESS_NETWORK_STATE 等 8 项 | 不申请任何权限 |
| blob 下载 | 壳内置拦截 | 注入脚本拦截 `a[download]` → base64 → `MediaStore.Downloads/Index AI/` |
| 文件选择 | 壳内置 | `WebChromeClient.onShowFileChooser` 标准实现 |
| 全屏 / 竖屏 | 壳配置 | 沉浸式全屏 + `screenOrientation="portrait"` |
| 返回键 | 壳的 `GO_BACK` 策略 | 先发 `indexai-back` 事件，未处理则历史回退，再退到桌面 |
| 主题 / 广告 / 激活码 / 公告 | 壳的功能（原 APK 全部关闭） | 不实现 |

原 APK 的配置里广告、激活码、公告全部为空且关闭，所以去掉壳不影响任何应用功能。

## 已知限制

- **宿主源码未在本仓库的交付环境里编译验证**：编写时没有 Android SDK / Gradle 可用，只做了静态检查。GitHub Actions 工作流会在推送后尝试构建，若失败请看构建日志。
- **blob 下载走 base64 过桥**：长视频（几十 MB 以上）会比原生下载慢，并占用较多内存；短音频、SUS、图片、WebM 片段没有明显影响。
- 应用本体不修改一行：`android/app/src/main/assets/index.html` 与 APK 内文件逐字节一致（哈希可核对）。

## 第三方与许可

本仓库自写的宿主代码与应用本体以 **MIT** 发布，见 [LICENSE](LICENSE)。`apk-unpacked/` 是原 APK 的解包归档，其中打包器与各开源库的版权归各自所有者，**不在 MIT 授权范围内**——使用前请读 [NOTICE.md](NOTICE.md)。