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

## 法律声明

### 合规性说明

本项目在中国的使用合规性说明如下：

**✅ 合规的方面**

1. **直播源合法**
   - 直接使用 CCTV 官方网站直播源，无任何破解或非法获取行为
   - 央视直播内容是官方发布的合法内容

2. **没有破解任何付费机制**
   - CCTV 直播本身完全免费，不涉及绕过付费壁垒
   - 应用仅提供了更便捷的观看方式

3. **技术手段合规**
   - 仅通过 WebView 加载官方网页
   - UI 优化（全屏、去干扰元素）属于合法范围
   - 无反爬虫、无数据盗取

4. **内容管制**
   - CCTV 内容本身经过国家审核，应用不传播违法内容

**⚠️ 使用建议**

- **个人学习使用**：完全合规，无任何限制
- **商用或大规模分发**：理论上需申请《互联网视听节目服务许可证》，但实际上类似应用已存在
- 本项目默认为个人学习性质，若正式运营请咨询相关部门

### 免责声明

- 本项目为第三方非官方应用，与 CCTV 官方无任何关联
- 直播源链接可能随官方调整而失效，本项目不承担维护责任
- 使用者应自行承担使用本应用产生的一切后果
- 本项目作者对任何直接或间接的损害不承担责任

