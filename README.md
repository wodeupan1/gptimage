# GPT 图片工作室 Android

面向 Android 9 及以上、仅 arm64-v8a 的第三方 GPT Image API 客户端。

## 功能
- 文生图：`/v1/generate`、`/v1/generate/async`
- 图片编辑：`/v1/edit`、`/v1/edit/tasks/{id}`
- 模型和任务：`/v1/models`、`/v1/tasks/{id}`
- 远端画廊接口：`/v1/gallery` 已封装在 `ApiClient.gallery()`
- 本地历史画廊：批量保存相册、删除
- 启动时自动刷新模型

> 第三方服务返回字段可能不同。当前客户端会递归识别 `url` 和 `image_url`，并识别 `id`、`task_id`。如服务使用不同字段，可在 `ApiClient.imageUrls` 和 `MainActivity.handleResult` 调整。

## GitHub Secrets
在仓库 Settings -> Secrets and variables -> Actions 添加：
- `RELEASE_KEYSTORE_BASE64`
- `RELEASE_KEYSTORE_PASSWORD`
- `RELEASE_KEY_ALIAS`
- `RELEASE_KEY_PASSWORD`

## 生成签名
```bash
keytool -genkeypair -v -keystore release.jks -alias gptimage -keyalg RSA -keysize 4096 -validity 10000
base64 -w 0 release.jks > release.jks.base64
```
把 `release.jks.base64` 的完整内容保存为 `RELEASE_KEYSTORE_BASE64`。不要提交 jks 文件或密码。

## 构建
推送到 `main` 或手动运行 Actions。产物在 Actions 的 Artifacts 中下载。
本地有 Gradle 8.10.2、JDK 17、Android SDK/NDK 时运行：
```bash
gradle :app:assembleDebug
```
