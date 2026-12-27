# DefaultNotes

<p align="center">
  <img src="branding/icon-1024.png" width="140" alt="DefaultNotes 图标" />
</p>

<p align="center">
  <strong>一个安静、顺手的本地记事本，也能本地编辑 Office 文档</strong><br/>
  支持 Miuix、Material UI（MUI 规范）与 Mochi 三套界面风格，Android 与 iOS 共用 Compose Multiplatform 界面与业务逻辑。
</p>

## 界面预览

| 首页（Miuix） | 首页（Material 3） | Word 编辑 |
| --- | --- | --- |
| <img src="docs/screenshots/home-light.png" width="210" /> | <img src="docs/screenshots/home-m3.png" width="210" /> | <img src="docs/screenshots/word-editor.png" width="210" /> |
| **Excel 表格** | **PPT 演示** | **Material 3 设置页** |
| <img src="docs/screenshots/excel-editor.png" width="210" /> | <img src="docs/screenshots/ppt-editor.png" width="210" /> | <img src="docs/screenshots/settings-m3.png" width="210" /> |
| **日历视图（1.8）** | **全库备份与恢复（1.8）** | **Mochi 设置页（1.7/1.8）** |
| <img src="docs/screenshots/v18-calendar.png" width="210" /> | <img src="docs/screenshots/v18-backup.png" width="210" /> | <img src="docs/screenshots/mochi-settings-light.png" width="210" /> |
| **专注写作（1.7）** | **双向链接图谱（1.7）** | **相似与重复笔记（1.7）** |
| <img src="docs/screenshots/focus-mode.png" width="210" /> | <img src="docs/screenshots/link-graph.png" width="210" /> | <img src="docs/screenshots/duplicates.png" width="210" /> |
| **快捷文本片段（1.7）** | **每日日记与纸张颜色（1.8）** | **智能标签建议（1.8）** |
| <img src="docs/screenshots/snippets.png" width="210" /> | <img src="docs/screenshots/v18-home.png" width="210" /> | <img src="docs/screenshots/v18-editor.png" width="210" /> |
| **首页 · Material UI（1.9）** | **设置页 · Material UI（1.9）** | **AI 写作助手（1.9）** |
| <img src="docs/screenshots/v19-mui-home.png" width="210" /> | <img src="docs/screenshots/v19-mui-settings.png" width="210" /> | <img src="docs/screenshots/v19-mui-ai-write.png" width="210" /> |
| **AI 知识问答（1.9）** | **AI 关联发现（1.9）** | **Material UI 深色（1.9）** |
| <img src="docs/screenshots/v19-mui-ai-ask.png" width="210" /> | <img src="docs/screenshots/v19-mui-ai-discover.png" width="210" /> | <img src="docs/screenshots/v19-mui-home-dark.png" width="210" /> |
| **首页 · 2.0 知识引擎** | **语义检索（2.0）** | **知识卡片复习（2.0）** |
| <img src="docs/screenshots/v20-home.png" width="210" /> | <img src="docs/screenshots/v20-semantic.png" width="210" /> | <img src="docs/screenshots/v20-review.png" width="210" /> |
| **卡片库（2.0）** | **多笔记汇编（2.0）** | **汇编结果（2.0）** |
| <img src="docs/screenshots/v20-review-library.png" width="210" /> | <img src="docs/screenshots/v20-digest.png" width="210" /> | <img src="docs/screenshots/v20-digest-report.png" width="210" /> |
| **全局时间线（2.0）** | **设置页 · 2.0 入口** | **首页深色 · 2.0** |
| <img src="docs/screenshots/v20-timeline.png" width="210" /> | <img src="docs/screenshots/v20-settings.png" width="210" /> | <img src="docs/screenshots/v20-home-dark.png" width="210" /> |

> 预览图由共享的 Compose Multiplatform 界面离屏渲染生成，与 Android / iOS 运行的是同一套 UI 代码。

## 2.0 新功能

> 主题：**从记录到理解与掌握** —— 全本机知识引擎升级，笔记内容始终不上传。

- **离线语义检索**：首页搜索栏新增「语义 / 关键词」切换。基于 CJK 二元/三元分词 + 词项共现扩展 + TF-IDF 稀疏向量余弦相似度，即使没有完全一致的关键词也能按含义召回相关笔记，展示相关度百分比与命中概念，点击直达原文
- **知识卡片与间隔重复复习（SM-2）**：自动从标题、章节与 `问：/答：`、`Q:/A:` 问答行生成卡片（每篇最多 4 张，总量上限 300 张），支持「重来 / 困难 / 良好 / 简单」四档评分并按遗忘曲线排程；提供今日待复习、今日已复习、已掌握与连续复习天数统计，以及卡片库管理与删除；卡片与复习记录纳入全库备份与合并
- **多笔记汇编（Digest）**：按标签筛选或手动勾选多篇笔记，一键在本机合成结构化 Markdown 报告，包含汇编概览、核心要点、高频关键词、主题聚类、跨笔记待办汇总与内容时间线；可复制或直接保存为新笔记
- **全局时间线**：按日期聚合全部笔记的新建、编辑、每日日记与任务完成事件，支持类型筛选与点击直达来源笔记
- **URL Scheme 2.0 扩展**：新增 `defaultnotes://review`、`defaultnotes://timeline`、`defaultnotes://digest` 与 `defaultnotes://semantic?q=关键词`，并兼容 `cards` 别名与 `https://defaultnotes.app/...`
- **六语言文案同步**：新增 74 项 2.0 文案，简中 / 繁中 / English / 日本語 / 한국어 / Español 全部补齐并通过占位符一致性校验（639 字段 × 6 语言）

### 2.0 URL 示例

| 链接 | 行为 |
| --- | --- |
| `defaultnotes://review` / `cards` | 打开知识卡片复习 |
| `defaultnotes://timeline` | 打开全局时间线 |
| `defaultnotes://digest` | 打开多笔记汇编 |
| `defaultnotes://semantic?q=关键词` | 打开首页并进入语义检索模式 |

## 1.9 新功能

- **离线 AI 助手**：所有计算在本机完成、笔记内容不上传。写作助手提供 10 种操作（智能摘要、润色排版、扩写细化、精简提炼、转为待办、续写引导、拟定标题、提取关键词、正式 / 亲切语气），结果支持复制、追加、替换或存为新笔记；编辑器顶栏同样提供 AI 快捷面板
- **AI 知识问答**：输入自然语言问题或关键词，按标题 / 标签 / 正文词频与 CJK 二元分词权重检索，返回相关度排序的笔记段落与命中关键词，点击直达原文
- **AI 关联发现**：基于 TF-IDF 向量余弦相似度计算笔记关联对，自动聚类主题簇、统计高频关键词与「AI 每日回顾」建议；首页新增每日回顾卡片
- **URL 快捷打开（defaultnotes://）**：Android 与 iOS 均注册自定义 URL Scheme（Android 另支持 `https://defaultnotes.app/...`），可从浏览器、快捷指令、自动化或分享菜单直接打开首页、指定笔记、新建带标题正文的笔记、搜索、AI 助手、日历、任务、设置及切换界面风格；编辑器「更多 → 复制笔记链接」可生成直达链接
- **Material UI 风格（按 [mui.org.cn](https://mui.org.cn/material-ui/getting-started/) 规范落地）**：设置页第三项由「Material 3」升级为「Material UI」，以 MUI 主题令牌（主色 / 次要色 / 错误色 / 背景 / 纸张 / 文本 / 分割线）、Roboto 取向的 300/400/500/700 字重、8dp 间距网格、4/8dp 圆角与 1/24dp 阴影为基础，提供 contained / outlined / text 按钮变体、Chip、AppBar、Tabs、Card、Outlined TextField 与全局主题覆盖（见下方说明）

### URL 示例

| 链接 | 行为 |
| --- | --- |
| `defaultnotes://` / `defaultnotes://home` | 打开首页 |
| `defaultnotes://note/<笔记ID>` | 打开指定笔记 |
| `defaultnotes://note?title=标题` | 按标题查找或新建笔记 |
| `defaultnotes://new?title=标题&body=正文&format=markdown` | 用给定标题与正文新建笔记 |
| `defaultnotes://search?q=关键词` | 打开首页并自动搜索 |
| `defaultnotes://ai?q=问题` | 打开 AI 助手并直接检索 |
| `defaultnotes://calendar` / `tasks` / `settings` / `graph` / `duplicates` / `snippets` / `backup` / `diary` / `stats` | 直达对应页面 |
| `defaultnotes://theme?style=material` | 切换界面风格（`miuix` / `material` / `mochi`） |

### Material UI 与 Compose 的对应方式

MUI（Material UI v9）是 React 组件库，本项目基于 Compose Multiplatform，因此按其 Getting Started / Installation / Usage / Customization 文档的设计方法在 Kotlin 中原生落地（`ui/MuiKit.kt`）：

| mui.org.cn 方法 | Compose Multiplatform 落地 |
| --- | --- |
| `createTheme()` 的 `palette` / `typography` / `shape` / `spacing` | `muiColorScheme()` + `muiTypography()` + `MuiTokens` 注入 `MaterialTheme`（全局主题覆盖） |
| Roboto 300 / 400 / 500 / 700 排版字重 | `FontFamily.SansSerif` + `MuiTokens.light / regular / medium / bold` 字重映射 |
| `Button variant="contained" / "outlined" / "text"` | `MuiButtonVariant.CONTAINED / OUTLINED / TEXT`，经 `AppButton` / `AppTextButton` / `AppFab` 全局生效 |
| `Card`（elevation）、`Chip`、`AppBar`、`Tabs`、`OutlinedTextField` | `MuiCard`、`MuiChip`、`MuiAppBar`、`MuiTabs` 与 MUI 圆角描边输入框 |
| `CssBaseline` 与全局 `styleOverrides` | `AppTheme` 在 `uiStyle = 1` 时统一替换配色与排版，所有共享页面无需逐个覆写 |

## 1.8 新功能

- **日历视图**：月历展示每日笔记活跃度强度（按创建 / 编辑口径切换），支持月份前后切换、回到今天、点选日期查看当天笔记并一键跳转编辑
- **每日日记与连续写作天数**：一键创建或打开以当天日期命名的日记笔记（自带「今日三件小事 / 随手记 / 明日待办」结构），首页与统计页展示当前连续记录天数与最长纪录
- **全库备份与恢复**：完整 JSON 备份涵盖笔记、设置、自定义分类、模板与文本片段；恢复前展示校验结果和内容统计，支持「合并恢复」与「替换恢复」，替换前自动保存快照可一键撤销
- **纸张颜色筛选**：首页新增 6 种纸张颜色筛选条，与格式、标签、分类及搜索条件自由组合
- **智能标签建议**：编辑页根据正文关键词离线推荐最相关的标签，一键添加，无需联网

## 1.7 新功能

- **第三套 UI：Mochi 风格**：Android 端真实接入 [mochi-compose](https://github.com/feice11/mochi-compose) `0.7.0`（iOS 端提供同款分组列表视觉语言），设置页可在 Miuix / Material 3 / Mochi 间自由切换；iOS 风格分组卡片、连续曲率圆角、6 种强调色与深浅色同步生效
- **专注写作模式**：编辑器顶栏一键进入沉浸写作，隐藏多余工具栏，可设字数目标（实时进度条与达成提示）与专注计时（开始 / 暂停 / 重置，倒计时结束提醒）
- **双向链接图谱**：自动分析 `[[笔记标题]]` 引用关系，Canvas 力导向布局展示连接，支持点击节点定位、枢纽笔记与孤立笔记统计
- **相似与重复笔记检测**：按标题与正文指纹计算相似度，分组展示疑似重复笔记，可一键合并或移入回收站
- **快捷文本片段**：自定义常用段落（最多 30 条），支持 `{date}` / `{time}` / `{title}` 占位符，编辑时一键插入

## 1.6 新功能

- **自定义分类管理**：设置页可新增、重命名、删除自定义分类（内置分类可重命名并同步所有笔记，删除自定义分类时其笔记自动移至「未分类」）；首页新增分类筛选条，编辑页与批量分类同步支持
- **高级搜索语法**：搜索框支持 `tag:标签`、`category:分类`、`format:md/txt/todo/docx/xlsx/pptx`、`is:pinned/favorite/todo/done/office`、`after:YYYY-MM-DD`、`before:YYYY-MM-DD` 及自由关键词组合（AND 匹配）
- **写作统计面板**：首页顶栏与设置页可进入统计页，展示笔记总数、总字数、平均每篇字数、任务完成数、标签数、近 14 天编辑活跃度柱状图、常用标签与分类分布
- **Markdown 笔记大纲**：编辑工具栏「大纲」自动提取 `#`～`######` 标题（忽略代码块），点击标题即可跳转至对应位置
- **每日回顾 / 随手一翻**：首页「今日回顾」优先呈现往年今天创建的笔记，否则推荐许久未编辑的笔记，支持「换一篇」与「打开」

## 1.5 新功能

- **任务中心（跨笔记待办汇总）**：首页顶栏一键进入，自动汇总所有笔记中的 `- [ ]` / `- [x]` 任务，显示总进度条，支持按「全部 / 未完成 / 已完成」筛选；直接勾选即可回写原笔记对应行，点击任务可跳转到来源笔记
- **笔记内查找与替换**：编辑器顶栏查找按钮，支持实时匹配计数（第 X / 共 N 处）、上一个 / 下一个定位选中、单处替换与全部替换（忽略大小写）
- **合并与拆分笔记**：首页多选 ≥2 篇笔记可「合并为新笔记」（按创建时间拼接并保留全部标签）；编辑器「更多 → 按分割线拆分」可按 `---` / `***` / `___` 拆分为多篇独立笔记
- **双主题自定义强调色**：设置页提供 6 种主题强调色（暖阳橙、海洋蓝、森林绿、薰衣草紫、玫瑰红、琥珀金），Miuix 与 Material 3 两套主题同时生效并适配深色模式
- **自定义模板**：编辑器「更多 → 保存为模板」将当前笔记存为模板（最多保留 20 个），首页模板库「我的模板」区域可一键套用或删除
- **标签管理**：设置页集中管理全部标签及笔记数量，支持重命名（自动去除 `#`、限制 16 字并同步所有笔记）和删除标签

## 1.4 新功能

- **Markdown 表格与双向链接**：支持 GFM 表格（左/中/右对齐、横向滚动原生表格渲染、HTML 表格导出）与 `[[笔记标题]]` 双向链接，预览点击即可跳转或自动新建笔记
- **反向链接面板**：编辑页自动列出所有引用当前笔记标题的笔记，一键跳转
- **历史版本回溯**：编辑自动快照（间隔节流、每篇上限 20 个版本），支持查看完整内容、手动保存快照与一键恢复（恢复前自动保留当前状态）
- **首页多选批量管理**：顶栏「多选」进入选择模式，支持全选、批量收藏、批量加标签、批量移动分类、合并分享导出、批量移入回收站 / 恢复 / 彻底删除
- **应用 PIN 隐私锁**：纯 Kotlin SHA-256 加盐哈希存储 4–8 位数字密码，启动时需数字键盘解锁，设置页可开启 / 修改 / 关闭
- **Excel 公式与统计增强**：新增 `IF`（惰性分支求值）与 `> >= < <= = <>` 比较运算、`COUNTA`、`MEDIAN`、`PRODUCT`、`ABS`、`ROUND`、`SQRT`、`POWER` 函数，表格编辑页新增全表实时统计栏（求和 / 均值 / 个数 / 最大 / 最小），并修复公式单元格嵌套引用取值问题
- **回收站自动清理**：可选开启超过 30 天自动彻底删除回收站笔记

## 1.3 新功能

- **多语言界面**：支持简体中文、繁体中文、English、日本語、한국어、Español 及跟随系统，设置页实时切换
- **内置模板库**：12 套精美模板（会议纪要、周报、待办清单、简历、预算表、课程表、项目计划等），6 种语言本地化并一键创建笔记或 Office 文档
- **Excel 公式引擎**：支持 `SUM`、`AVERAGE`、`MIN`、`MAX`、`COUNT` 等常用函数、单元格引用与循环引用检测
- **Office 体验增强**：Office 自动保存、从剪贴板/文件导入表格（CSV / TSV）、模板导入导出往返

## 1.2 新功能

- **本地 Office 文档编辑与导出**：新增 Word（`.docx`）、Excel（`.xlsx`）、PowerPoint（`.pptx`）三种文档格式，无需 Office 软件即可在本地创建、编辑、导出与导入标准 OOXML 文件
- **Word 文档**：段落编辑、正文 / 标题 1 / 标题 2 / 项目符号 / 编号列表样式、段落排序、排版预览
- **Excel 表格**：多工作表管理、行列增删、单元格直接编辑、剪贴板 TSV / CSV 粘贴、CSV 导出
- **PowerPoint 演示**：多页幻灯片管理、16:9 实时画布预览、标题与要点编辑
- **Office 文件导入与原生分享**：支持从本地选择 `.docx` / `.xlsx` / `.pptx`（兼容常见压缩格式），通过系统保存 / 分享导出原生 Office 文件
- **双界面主题**：设置页可自由切换 **Miuix 风格** 与 **Material 3 风格**，全局组件实时切换

## 1.1 功能

- **三种文本笔记格式**：Markdown、纯文本、待办清单，编辑页可随时切换
- **Markdown 编辑与预览**、待办清单勾选、多标签筛选、四种排序方式
- **导入导出**：Markdown / 纯文本 / HTML / JSON，支持全量备份恢复与字号设置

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
| Android | [`DefaultNotes-v1.7.0.apk`](dist/DefaultNotes-v1.7.0.apk) | Release 构建，versionCode 8 / 1.7.0，使用 debug 签名可直接安装（minSdk 24） |
| iOS | `DefaultNotes-v1.7.0-unsigned.ipa`（见 Release 附件与 CI Artifacts） | 未签名 IPA，由 GitHub Actions 的 macOS 构建环境生成 |

历史版本：[v1.6.0-kmp Release](https://github.com/Defaultuesr/DefaultNotes/releases/tag/v1.6.0-kmp)、[v1.5.0-kmp Release](https://github.com/Defaultuesr/DefaultNotes/releases/tag/v1.5.0-kmp)、[v1.4.0-kmp Release](https://github.com/Defaultuesr/DefaultNotes/releases/tag/v1.4.0-kmp)、[v1.3.0-kmp Release](https://github.com/Defaultuesr/DefaultNotes/releases/tag/v1.3.0-kmp)、[v1.2.0-kmp Release](https://github.com/Defaultuesr/DefaultNotes/releases/tag/v1.2.0-kmp)、[v1.1.0-kmp Release](https://github.com/Defaultuesr/DefaultNotes/releases/tag/v1.1.0-kmp)、[v1.0.0-kmp Release](https://github.com/Defaultuesr/DefaultNotes/releases/tag/v1.0.0-kmp)。

> **iOS 安装说明**：该 IPA 未使用 Apple 开发者证书签名，不能直接安装到真机。需要使用自己的证书和描述文件重签名（例如 Xcode 打开工程配置 Team 后运行，或使用 Sideloadly / AltStore 等工具自签）。未签名 IPA 仅用于验证构建产物与后续分发。

## 界面与组件

界面支持 **Miuix `0.9.5-rc06`**、**Material 3** 与 **Mochi `0.7.0`** 三套风格（在设置页切换）。Android 端 Mochi 风格使用 [mochi-compose](https://github.com/feice11/mochi-compose) 的 `MochiHostTheme` / `MochiCompactTitleScaffold` / `MochiListSection` / `MochiListRow` / `MochiSwitch` / `MochiSegmentedControl` 等原生组件；由于该库当前仅发布 Android / JVM 产物，iOS 端以共享 Compose 组件呈现同款 iOS 分组列表风格。Miuix 模式下使用到的组件包括：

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
│       ├── model/       # Note / Office 模型 / 纯 Kotlin ZIP 与 OOXML 编解码 / 导出与备份
│       ├── data/        # 存储接口、平台 expect/actual、分享与剪贴板
│       └── ui/          # AppUi 双主题桥接 / HomeScreen / EditorScreen / OfficeEditorScreen / SettingsScreen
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
| Material 3 (Compose) | 1.13.0 |
| kotlinx.serialization | 1.13.0 |

## 许可证

[MIT](LICENSE)
