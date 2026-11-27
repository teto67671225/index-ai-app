# 第三方声明

## 本仓库自有部分（MIT）

- `android/app/src/main/assets/index.html`：应用本体，单文件离线网页应用。
- `android/app/src/main/java/…`、`android/**/*.kts`、`res/`、`docs/`：为本仓库编写的宿主代码、构建配置与文档。

## `apk-unpacked/` 是什么

`apk-unpacked/` 是原始 APK（`Index AI v1.0.2`，`com.indexai.full`，versionCode 66，SHA-256 `4068f9246ad3be78bbf6963b4e15103fa02ea9db5e1ed93e42a15c3a6dc6e20a`）的**完整解包归档**，保留 APK 内的原始路径与原始字节，仅用于比对、审计与研究。

这个目录里的字节**不是**本仓库的产出，也不在 MIT 授权范围内，其中包含：

- **WebToApp 打包器**（`com.webtoapp.*`，APK 内 225 个类）及其运行时（`classes.dex` / `classes2.dex`、`resources.arsc`、`res/`、`lib/`）：版权归该打包器作者/厂商。若你要把它用于商用分发，请向厂商取得授权。
- **AndroidX / Jetpack Compose / Material3**：Apache License 2.0。
- **Firebase（`com.google.firebase.*`、Firebase Messaging / Installations）**：Google APIs Terms。
- **Google Play Services（auth、credentials、basement、tasks、fido 等）**：Google APIs Terms。
- **OkHttp**：Apache License 2.0。
- **Mozilla Rhino / Gecko 组件（`org.mozilla.*`）**：MPL 2.0。
- **Chromium 相关（`org.chromium.*`）**：BSD 3-Clause 及各自的第三方许可。
- **BouncyCastle（`org/bouncycastle` 下的 pkix 定义）**：MIT 风格许可。
- **Coil、kotlinx.coroutines、YAML / apache commons 等**：各自的 Apache License 2.0 或 MIT。

签名文件 `META-INF/CERT.RSA`、`CERT.SF`、`MANIFEST.MF` 是原 APK 的签名材料，随归档保留，**不构成重新签名的授权**——用它重新打包并发布任何修改版都会破坏签名，也不会使修改合法。

## 建议

1. 想基于本仓库做一个自己的应用：只用 `android/` 与 `docs/`，`apk-unpacked/` 可以整个删除。
2. 想研究打包器行为：保留 `apk-unpacked/`，但不要把它当作可复用源码分发。
3. 想发布到应用商店：请自行生成新的包名与签名，并确认应用本体内容的权属。