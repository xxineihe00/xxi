# xxi内核（离线演示版）

黑蓝色科技风 Android 示例工程，使用 Kotlin + Jetpack Compose。

## 当前功能
- 首页状态卡片（模拟 FPS、延迟、运行模式）
- 人物绘制 UI 示意（虚构训练场画面）
- 轨迹线可视化示意
- 本地设置开关
- 全程离线，不申请网络、存储或悬浮窗权限

## 安全边界
此项目不连接《和平精英》，不读取/修改游戏进程，不包含注入、透视、自瞄、子弹追踪、内存修改或反作弊绕过功能。所有图形均为本 App 内的静态/演示可视化。

## 构建 APK
1. 安装 Android Studio（建议较新稳定版）及 Android SDK 35。
2. 解压项目并在 Android Studio 中打开项目根目录。
3. 等待 Gradle Sync 完成。
4. 选择 Build > Build Bundle(s) / APK(s) > Build APK(s)。
5. APK 通常生成在 `app/build/outputs/apk/debug/app-debug.apk`。

命令行构建：在项目根目录执行 `./gradlew assembleDebug`（Windows 使用 `gradlew.bat assembleDebug`）。
首次构建需要 Gradle 下载 Android Gradle Plugin 和依赖。

## 一键云端编译（无需本地安装 Android SDK）
项目已附带 GitHub Actions 工作流 `.github/workflows/build-apk.yml`：
1. 将整个项目上传到你自己的 GitHub 仓库。
2. 打开仓库的 Actions 页面。
3. 选择“Build xxi内核 APK”，点击 Run workflow。
4. 构建成功后，在该次运行页面底部的 Artifacts 下载 `xxi-neihe-debug-apk`。
5. 解压后即可取得 `app-debug.apk`，再传到 Android 手机安装。

这是用于测试/演示的 debug APK，不是发布版签名包。
