# DefaultNotes

<p align="center">
  <img src="branding/icon-1024.png" width="140" alt="DefaultNotes 图标" />
</p>

<p align="center">
  <strong>一个安静、顺手的本地记事本</strong><br/>
  使用 <a href="https://compose-miuix-ui.github.io/miuix/zh_CN/components/">Miuix</a> 组件库构建，Android 与 iOS 共用 Compose Multiplatform 界面与业务逻辑。
</p>

## 界面预览

| 首页（浅色） | 首页（深色） | 编辑笔记 |
| --- | --- | --- |
| <img src="docs/screenshots/home-light.png" width="210" /> | <img src="docs/screenshots/home-dark.png" width="210" /> | <img src="docs/screenshots/editor.png" width="210" /> |
| **Markdown 预览** | **待办清单** | **设置** |
| <img src="docs/screenshots/editor-preview.png" width="210" /> | <img src="docs/screenshots/checklist.png" width="210" /> | <img src="docs/screenshots/settings.png" width="210" /> |

> 预览图由共享的 Compose Multiplatform 界面离屏渲染生成，与 Android / iOS 运行的是同一套 UI 代码。

## 1.1 新功能

- **三种笔记格式**：Markdown、纯文本、待办清单，编辑页可随时切换
- **Markdown 编辑与预览**：工具栏支持标题、粗体、斜体、删除线、列表、待办、引用、行内代码、代码块、分割线与链接；一键切换阅读预览
- **待办清单**：`- [ ]` / `- [x]` 语法，预览中点击方框即可勾选，卡片显示完成进度
- **多标签**：每篇笔记最多 8 个标签，首页标签筛选，搜索支持标签
- **排序方式**：最近编辑、最近创建、标题排序、字数最多
- **导入导出**：单篇笔记可导出为 Markdown / 纯文本 / HTML / JSON 并复制或系统分享；全部笔记可导出 JSON 备份并恢复
- **字号设置**：小 / 标准 / 大，编辑与预览同步生效
- **其他**：笔记副本、剪贴板粘贴导入、自动保存时间提示、设置页格式统计

## 功能

- 新建、编辑、自动保存笔记，按最后编辑时间排序
- 标题、正文、分类与 6 种纸张配色
- 星标收藏、置顶、全文搜索（标题 / 正文 / 分类 / 标签）
- 回收站：恢复、彻底删除、清空回收站（带二次确认）
- 设置：主题模式、正文字号、字数统计、默认笔记格式、导入导出
- 数据仅保存在本机：Android 使用 `SharedPreferences`，iOS 使用 `NSUserDefaults`
- 首次启动附带一篇欢迎笔记，介绍主要功能

## 下载

构建产物位于 [`dist/`](dist) 目录，并会同步发布到 GitHub Releases：

| 平台 | 文件 | 说明 |
| --- | --- | --- |
| Android | [`DefaultNotes-v1.1.0.apk`](dist/DefaultNotes-v1.1.0.apk) | Release 构建，使用 debug 签名，可直接安装（minSdk 24） |
| iOS | [`DefaultNotes-v1.1.0-unsigned.ipa`](dist/DefaultNotes-v1.1.0-unsigned.ipa) | 未签名 IPA，由 GitHub Actions 的 macOS 构建环境生成 |

历史版本：[v1.0.0-kmp Release](https://github.com/Defaultuesr/DefaultNotes/releases/tag/v1.0.0-kmp)。

> **iOS 安装说明**：该 IPA 未使用 Apple 开发者证书签名，不能直接安装到真机。需要使用自己的证书和描述文件重签名（例如 Xcode 打开工程配置 Team 后运行，或使用 Sideloadly / AltStore 等工具自签）。未签名 IPA 仅用于验证构建产物与后续分发。

## 界面与组件

界面完全基于 Miuix `0.9.5-rc06`，使用到的组件包括：

- 布局与导航：`Scaffold`、`TopAppBar`、`SmallTopAppBar`、`NavigationBar`、`NavigationBarItem`、`FloatingActionButton`
- 内容展示：`Card`、`SmallTitle`、`Text`、`HorizontalDivider`、`Badge`
- 输入与操作：`TextField`、`Button`、`TextButton`、`IconButton`、`Switch`
- 浮层与反馈：`OverlayDialog`、`SnackbarHost`
- 图标：`miuix-icons-symbol`（`MiuixIcons.Symbol.*`）
- 主题：`MiuixTheme` + `ThemeController`（System / Light / Dark）

## 工程结构

```
DefaultNotes/
├── composeApp/          # Kotlin Multiplatform 共享模块（commonMain / androidMain / iosMain）
│   └── src/commonMain/kotlin/com/defaultnotes/app/
│       ├── App.kt       # 应用入口、主题、导航、数据操作
│       ├── model/       # Note / AppSettings / Markdown 解析 / 导出与备份
│       ├── data/        # 存储接口、平台 expect/actual、分享与剪贴板
│       └── ui/          # HomeScreen / EditorScreen / SettingsScreen / MarkdownView / 导出弹窗 / 图标 / 纸张配色
├── androidApp/          # Android 应用壳（MainActivity、主题、图标）
├── iosApp/              # iOS Xcode 工程与 SwiftUI 容器
├── .github/workflows/   # Android APK 与 iOS 未签名 IPA 的 CI 构建
├── branding/            # 应用图标
└── dist/                # 构建产物（APK / IPA）
```

## 本地构建

环境要求：JDK 17+（推荐 21）、Android SDK（Platform 37.2、Build Tools 37.0.0）；iOS 需要 macOS 与 Xcode。

```bash
# Android Release APK
./gradlew :androidApp:assembleRelease

# 产物位置
androidApp/build/outputs/apk/release/androidApp-release.apk
```

iOS：

```bash
cd iosApp
xcodebuild -project iosApp.xcodeproj -scheme iosApp -configuration Release \
  -sdk iphoneos -destination 'generic/platform=iOS' build
```

也可以直接运行 `./gradlew :composeApp:linkDebugFrameworkIosArm64` 验证共享框架编译。

## 技术栈

| 项目 | 版本 |
| --- | --- |
| Kotlin Multiplatform | 2.5.0 |
| Compose Multiplatform | 1.13.0 |
| Android Gradle Plugin | 9.5.3 |
| Miuix | 0.9.5-rc06 |
| kotlinx.serialization | 1.13.0 |

## 许可证

[MIT](LICENSE)
