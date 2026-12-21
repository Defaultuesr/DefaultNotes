# DefaultNotes

一款基于 **Miuix UI 组件库**（遵循小米 HyperOS 设计规范）打造的 Android 记事本应用，使用 Kotlin 与 Jetpack Compose 开发。

## 功能

- 新建、编辑、删除笔记
- 按标题或正文关键词搜索笔记
- 本地持久化保存（SharedPreferences + JSON）
- 自动记录最后修改时间
- 跟随系统的浅色 / 深色主题
- 全部界面使用 Miuix 组件：Scaffold、SmallTopAppBar、TextField、Card、Button、TextButton、IconButton、FloatingActionButton、Snackbar 等

## 技术栈

| 项目 | 版本 |
| --- | --- |
| Android Gradle Plugin | 9.5.3 |
| Kotlin | 2.5.0 |
| Compose Multiplatform | 1.13.0 |
| Miuix UI | 0.9.5-rc06 |
| compileSdk | 37.2 |
| targetSdk | 37 |
| minSdk | 24 |

## 构建

需要 JDK 17+ 与 Android SDK Platform 37.2。

```bash
./gradlew assembleRelease
```

产物位于 `app/build/outputs/apk/release/`，同时仓库的 `apk/` 目录提供了已构建好的安装包。

## 组件库

- 官方文档：https://compose-miuix-ui.github.io/miuix/zh_CN/components/
- 源码：https://github.com/compose-miuix-ui/miuix

## 许可

Apache-2.0
