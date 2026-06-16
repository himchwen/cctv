# CCTV5Player

这是一个 Android 应用，直接通过内置 `WebView` 观看 CCTV 电视台直播频道，适合在电视盒子、Android TV 或大屏设备上运行。

## 功能介绍

- 直接打开央视直播页面，无需额外安装直播 App
- 支持自动全屏播放、隐藏页面干扰元素
- 支持远程控制/遥控器按键输入频道切换
- 支持广告和统计域名拦截
- 横屏全屏显示，适配电视/大屏幕

## 频道列表

应用内内置了以下 CCTV 频道：

- CCTV-1 综合
- CCTV-2 财经
- CCTV-3 综艺
- CCTV-4 中文国际
- CCTV-5 体育
- CCTV-5+ 体育赛事
- CCTV-6 电影
- CCTV-7 国防军事
- CCTV-8 电视剧
- CCTV-9 纪录
- CCTV-10 科教
- CCTV-11 戏曲
- CCTV-12 社会与法
- CCTV-13 新闻
- CCTV-14 少儿
- CCTV-15 音乐
- CCTV-16 奥林匹克
- CCTV-17 农业农村

## 项目结构

- `app/`：Android 应用模块
- `app/src/main/java/com/cctv/player/`：主入口和播放器 Activity
- `app/src/main/AndroidManifest.xml`：应用清单，配置为横屏、电视启动器
- `app/build.gradle.kts`：模块构建配置
- `settings.gradle.kts`：工程名称 `CCTV5Player`

## 技术细节

- 应用包名：`com.cctv.player`
- 最低 SDK：`21`
- 目标 SDK：`34`
- 使用依赖：
  - `androidx.core:core-ktx:1.12.0`
  - `androidx.appcompat:appcompat:1.6.1`
  - `androidx.webkit:webkit:1.9.0`
- 基于 `WebView` 实现直播页面加载与全屏处理
- 使用自定义 JavaScript：伪装 UA、隐藏页面元素、自动播放视频
- 在 `AndroidManifest.xml` 中开启 `INTERNET` 权限和 `usesCleartextTraffic`，确保直播页面加载

## 本地构建

1. 克隆仓库：

```bash
git clone https://github.com/himchwen/cctv.git
cd cctv
```

2. 使用 Android Studio 打开项目，或命令行构建：

```bash
./gradlew assembleDebug
```

3. 安装 APK：

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

## 运行说明

- 应用启动后会自动进入 `PlayerActivity`，直接加载当前频道直播页面
- 电视盒子或 Android TV 设备上更适合使用遥控器切换频道
- 如果页面未能直接播放，可尝试切换频道或检查网络连接

## 注意事项

- 本项目仅作为学习和测试用途，直播源由 CCTV 官网提供
- 直播源链接可能会随 CCTV 官方网页调整而失效，需要手动更新
- 若遇到加载失败，可查看 `PlayerActivity` 中的 `WebViewClient` 和 `WebChromeClient` 逻辑

