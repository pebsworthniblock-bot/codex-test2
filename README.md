# 敲木鱼

一个可以安装在安卓手机上的敲木鱼小软件。

## 下载安装

点这里直接下载 APK，下载后在手机上打开即可安装：

**[下载 muyu.apk](https://github.com/pebsworthniblock-bot/codex-test2/releases/download/latest/muyu.apk)**

> 这是调试签名版 APK，安装时手机可能会提示「未知来源」，允许安装即可。

## 功能

- 点一下木鱼，木棒落下敲中木鱼，发出「笃」的一声
- 右边面板记录总功德和今日次数，关掉 App 也不会丢
- 敲击时飘出「功德 +1」，带轻微震动（可关闭）
- 今日次数每天自动清零，总数一直累计
- 可以一键重置计数

## 技术

- 原生 Android（Java），无第三方依赖，支持 Android 7.0（API 24）及以上
- 木鱼和木棒用 Canvas 绘制，敲击声用代码合成，不带音频文件
- GitHub Actions 自动打包：每次推送到 `main` 分支都会重新构建 APK，并更新到 [latest release](https://github.com/pebsworthniblock-bot/codex-test2/releases/tag/latest)

## 本地构建

需要 JDK 17 和 Android SDK（platform 34、build-tools 34）：

```bash
gradle assembleDebug
# APK 在 app/build/outputs/apk/debug/app-debug.apk
```
