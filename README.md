# DefaultNotes

> **跨平台版本（Android + iOS）**：仓库的 [`kmp` 分支](https://github.com/Defaultuesr/DefaultNotes/tree/kmp) 提供了基于 Compose Multiplatform 的 Android / iOS 共享实现。最新 **v1.1.0** 新增 Markdown 编辑与预览、待办清单、多标签与筛选、排序、字号设置，以及 Markdown / TXT / HTML / JSON 导入导出，详见 [Release v1.1.0-kmp](https://github.com/Defaultuesr/DefaultNotes/releases/tag/v1.1.0-kmp)。当前 `master` 分支保留原有的纯 Android 版本（v1.0.2）。

一款基于 **Miuix UI 组件库**（遵循小米 HyperOS 设计规范）打造的 Android 记事本应用，使用 Kotlin 与 Jetpack Compose 开发。v1.0.1 引入了 **液态玻璃（Glass）组件**、Symbol 图标、笔记格式与应用图标；v1.0.2 修复了多项界面显示问题。

## 功能

- 新建、编辑、删除笔记；删除进入回收站，可恢复或永久删除
- 笔记置顶（长按卡片或编辑页置顶按钮）、6 种配色标签、5 个分类
- 正文格式工具：标题（`#`）、待办（`- [ ]`）、引用（`>`）、分割线，并统计各类标记数量
- 正文字号可调（14 / 16 / 18 / 20）
- 一键分享 / 导出笔记为纯文本
- 按标题或正文关键词搜索，按分类筛选；置顶优先、时间倒序排列
- 主题模式：跟随系统 / 浅色 / 深色
- 本地持久化保存（SharedPreferences + JSON），自动记录修改时间
- **液态玻璃界面**：GlassTopAppBar、GlassIconButton、GlassFloatingActionButton（背景采样 `layerBackdrop`）
- **应用图标**：自适应图标（adaptive icon），适配各屏幕密度
- 全部界面使用 Miuix 组件：Scaffold、TextField、Card、TextButton、Snackbar 等

## 技术栈

| 项目 | 版本 |
| --- | --- |
| Android Gradle Plugin | 9.5.3 |
| Kotlin | 2.5.0 |
| Compose Multiplatform | 1.13.0 |
| Miuix UI / Icons / Glass | 0.9.5-rc06 |
| compileSdk | 37.2 |
| targetSdk / minSdk | 37 / 24 |

> 液态玻璃效果依赖 Android 13（API 33）+ 的 `RuntimeShader`，低版本自动退化为普通 Miuix 组件。

## v1.0.2 显示修复

- **正文标签不再垂直居中**：编辑器正文改为顶部对齐的独立输入框容器 + `BasicTextField`，彻底避开 Miuix 多行 `TextField` 在占满剩余高度时把标签/内容垂直居中的问题
- **状态栏跟随主题**：启用 edge-to-edge 并按浅色/深色主题动态切换状态栏与导航栏图标明暗，修复深色模式下状态栏图标发黑看不清
- **图标渲染修正**：Symbol 图标统一改用官方 `toImageVector()` + 明确尺寸与 `tint`，避免部分机型图标空白或深色模式下变黑
- **玻璃组件采样修正**：`layerBackdrop` 挂在真正的内容背景容器上，避免玻璃采样自身导致发黑/不透明；不支持 `RuntimeShader` 的设备自动使用普通顶栏与按钮

## 构建

需要 JDK 17+ 与 Android SDK Platform 37.2。

```bash
./gradlew assembleRelease
```

产物位于 `app/build/outputs/apk/release/`；仓库 `apk/` 目录提供已签名安装包：

| 版本 | 文件 |
| --- | --- |
| 1.0.2 | `apk/DefaultNotes-v1.0.2.apk` |
| 1.0.1 | `apk/DefaultNotes-v1.0.1.apk` |
| 1.0 | `apk/DefaultNotes-v1.0.apk` |

## 组件库

- 官方文档：https://compose-miuix-ui.github.io/miuix/zh_CN/components/
- 源码：https://github.com/compose-miuix-ui/miuix

## 许可

Apache-2.0
