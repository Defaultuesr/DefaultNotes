package com.defaultnotes.app

import com.defaultnotes.app.data.currentTimeMillis
import com.defaultnotes.app.data.newId
import com.defaultnotes.app.i18n.resolveLanguageCode
import com.defaultnotes.app.model.AppData
import com.defaultnotes.app.model.DocBlock
import com.defaultnotes.app.model.Note
import com.defaultnotes.app.model.NoteFormat
import com.defaultnotes.app.model.OfficeDocument
import com.defaultnotes.app.model.ParagraphStyle
import com.defaultnotes.app.model.SheetData
import com.defaultnotes.app.model.SlideData
import com.defaultnotes.app.model.officeToPlainText

private class WelcomeCopy(
    val welcomeTitle: String,
    val welcomeBody: String,
    val tagWelcome: String,
    val tagUpdate: String,
    val wordTitle: String,
    val wordBlocks: List<DocBlock>,
    val wordTag: String,
    val excelTitle: String,
    val excelSheetName: String,
    val excelRows: List<List<String>>,
    val excelSheet2Name: String,
    val excelSheet2Rows: List<List<String>>,
    val excelTags: List<String>,
    val pptTitle: String,
    val pptSlides: List<SlideData>,
    val pptTags: List<String>,
    val catIdea: String,
    val catWork: String,
    val catLife: String,
)

private val zhCnCopy = WelcomeCopy(
    welcomeTitle = "欢迎使用 DefaultNotes 1.3",
    welcomeBody = """
        ## 你好，欢迎回来

        DefaultNotes 1.3 带来**多语言界面**与更多实用功能，并继续支持在本地编辑 **Word、Excel 和 PPT** 文档。

        ### 1.3 新功能
        - **多语言界面**：设置 → 语言，支持简/繁中文、English、日本語、한국어、Español 与跟随系统
        - **模板库**：会议纪要、项目计划、年度预算、产品发布等 12 个模板一键创建
        - **Excel 公式与 CSV**：支持 `=SUM(A1:A5)` 等常用公式自动计算并导出，支持导入 `.csv` 文件
        - **Word 段落对齐**：左对齐 / 居中 / 右对齐，写入标准 `.docx` 格式
        - **PPT 版式与备注**：封面 / 标准 / 章节版式、6 种主题色与演讲者备注
        - **搜索与筛选**：首页按格式筛选笔记，搜索关键词自动高亮

        > 所有内容只保存在这台设备上，不会上传云端。

        - [x] 打开 DefaultNotes 1.3
        - [ ] 去首页「新建 → 从模板库新建」挑一个模板
        - [ ] 在设置页切换语言或 Material 3 界面风格
    """.trimIndent(),
    tagWelcome = "欢迎", tagUpdate = "1.3 更新",
    wordTitle = "产品季度总结（Word）",
    wordBlocks = listOf(
        DocBlock(ParagraphStyle.HEADING1, "产品季度总结", 1),
        DocBlock(ParagraphStyle.NORMAL, "本季度我们完成了离线文档引擎的升级，新增多语言界面与模板库，所有文件均在本地生成与编辑。"),
        DocBlock(ParagraphStyle.HEADING2, "重点成果"),
        DocBlock(ParagraphStyle.BULLET, "支持标准 .docx / .xlsx / .pptx 格式导出与 .csv 导入"),
        DocBlock(ParagraphStyle.BULLET, "Excel 公式实时计算，Word 段落支持多种对齐方式"),
        DocBlock(ParagraphStyle.BULLET, "Miuix 与 Material 3 双界面主题 + 6 种界面语言"),
        DocBlock(ParagraphStyle.HEADING2, "下一步计划"),
        DocBlock(ParagraphStyle.NUMBERED, "收集用户反馈，优化表格编辑体验"),
        DocBlock(ParagraphStyle.NUMBERED, "完善富文本与更多导出格式"),
    ),
    wordTag = "文档",
    excelTitle = "十二月开支表（Excel）",
    excelSheetName = "月度预算",
    excelRows = listOf(
        listOf("项目", "预算", "实际", "差额"),
        listOf("房租", "3500", "3500", "=B2-C2"),
        listOf("餐饮", "1800", "1650", "=B3-C3"),
        listOf("交通", "400", "320", "=B4-C4"),
        listOf("学习", "600", "420", "=B5-C5"),
        listOf("娱乐", "500", "610", "=B6-C6"),
        listOf("合计", "=SUM(B2:B6)", "=SUM(C2:C6)", "=SUM(D2:D6)"),
    ),
    excelSheet2Name = "备注",
    excelSheet2Rows = listOf(listOf("说明", "金额单位：元"), listOf("公式", "合计行使用 SUM 自动计算")),
    excelTags = listOf("表格", "公式"),
    pptTitle = "项目汇报演示（PPT）",
    pptSlides = listOf(
        SlideData(title = "2026 Q4 项目汇报", body = "DefaultNotes 1.3 版本发布\n多语言界面与模板库上线\nExcel 公式引擎正式可用", layout = 1, notes = "开场问候，简要介绍 1.3 版本主题。"),
        SlideData(title = "核心亮点", body = "六种界面语言一键切换\n12 个内置模板快速上手\n纯本地编辑与存储，隐私安全", notes = "重点强调隐私安全与本地化体验。"),
        SlideData(title = "谢谢观看", body = "欢迎提出宝贵建议", layout = 1),
    ),
    pptTags = listOf("演示", "汇报"),
    catIdea = "灵感", catWork = "工作", catLife = "生活",
)

private val enCopy = WelcomeCopy(
    welcomeTitle = "Welcome to DefaultNotes 1.3",
    welcomeBody = """
        ## Hello, welcome back

        DefaultNotes 1.3 brings a **multi-language interface** and powerful new tools, alongside local **Word, Excel and PowerPoint** editing.

        ### What's new in 1.3
        - **6 interface languages**: Settings → Language (Simplified/Traditional Chinese, English, Japanese, Korean, Spanish, or System default)
        - **Template gallery**: 12 ready-to-use templates for meeting notes, budgets, product launches and more
        - **Excel formulas & CSV**: automatic `=SUM(A1:A5)` calculations, native formula export, and `.csv` file import
        - **Word alignment**: left, center and right alignment written to standard `.docx` files
        - **PPT layouts & notes**: Cover, Standard and Section layouts, 6 accent themes and speaker notes
        - **Filters & highlights**: filter home feed by format and highlight search keywords

        > Everything stays on this device. Nothing is uploaded to the cloud.

        - [x] Open DefaultNotes 1.3
        - [ ] Try New → Template gallery on the home screen
        - [ ] Switch language or Material 3 style in Settings
    """.trimIndent(),
    tagWelcome = "Welcome", tagUpdate = "1.3",
    wordTitle = "Quarterly Product Review (Word)",
    wordBlocks = listOf(
        DocBlock(ParagraphStyle.HEADING1, "Quarterly Product Summary", 1),
        DocBlock(ParagraphStyle.NORMAL, "This quarter we upgraded the offline document engine with multi-language support and a built-in template gallery."),
        DocBlock(ParagraphStyle.HEADING2, "Key achievements"),
        DocBlock(ParagraphStyle.BULLET, "Standard .docx / .xlsx / .pptx export and .csv import"),
        DocBlock(ParagraphStyle.BULLET, "Live Excel formulas and Word paragraph alignment"),
        DocBlock(ParagraphStyle.BULLET, "Miuix & Material 3 themes plus 6 interface languages"),
        DocBlock(ParagraphStyle.HEADING2, "Next steps"),
        DocBlock(ParagraphStyle.NUMBERED, "Collect feedback to improve spreadsheet editing"),
        DocBlock(ParagraphStyle.NUMBERED, "Expand rich-text and export options"),
    ),
    wordTag = "Docs",
    excelTitle = "Monthly Budget (Excel)",
    excelSheetName = "Budget",
    excelRows = listOf(
        listOf("Item", "Budget", "Actual", "Diff"),
        listOf("Rent", "3500", "3500", "=B2-C2"),
        listOf("Food", "1800", "1650", "=B3-C3"),
        listOf("Transit", "400", "320", "=B4-C4"),
        listOf("Study", "600", "420", "=B5-C5"),
        listOf("Fun", "500", "610", "=B6-C6"),
        listOf("Total", "=SUM(B2:B6)", "=SUM(C2:C6)", "=SUM(D2:D6)"),
    ),
    excelSheet2Name = "Notes",
    excelSheet2Rows = listOf(listOf("Currency", "USD"), listOf("Formula", "Totals use SUM automatically")),
    excelTags = listOf("Sheet", "Formula"),
    pptTitle = "Project Report (PPT)",
    pptSlides = listOf(
        SlideData(title = "2026 Q4 Project Review", body = "DefaultNotes 1.3 release\nMulti-language UI & templates\nSpreadsheet formula engine", layout = 1, notes = "Welcome everyone and introduce the 1.3 theme."),
        SlideData(title = "Highlights", body = "Six interface languages\n12 built-in templates\nPrivate on-device storage", notes = "Emphasize privacy and offline reliability."),
        SlideData(title = "Thank you", body = "Questions and suggestions are welcome", layout = 1),
    ),
    pptTags = listOf("Slides", "Report"),
    catIdea = "灵感", catWork = "工作", catLife = "生活",
)

private val jaCopy = enCopy.copyJa()

private fun WelcomeCopy.copyJa() = WelcomeCopy(
    welcomeTitle = "DefaultNotes 1.3 へようこそ",
    welcomeBody = """
        ## こんにちは、おかえりなさい

        DefaultNotes 1.3 では**多言語インターフェース**と新機能が追加され、ローカルでの **Word・Excel・PowerPoint** 編集もそのまま使えます。

        ### 1.3 の新機能
        - **6 か国語 UI**：設定 → 言語から選択（簡体字・繁体字中国語、英語、日本語、韓国語、スペイン語、システム設定）
        - **テンプレート**：議事録、予算表、製品発表など 12 種類のテンプレートを内蔵
        - **Excel 数式と CSV**：`=SUM(A1:A5)` などの自動計算と `.csv` ファイルの読み込みに対応
        - **Word 段落揃え**：左・中央・右揃えを標準 `.docx` に出力
        - **PPT レイアウトとノート**：表紙・標準・セクションの 3 種類の版式、6 色のテーマカラー、発表者ノート
        - **絞り込みとハイライト**：形式でのフィルターと検索キーワードの強調表示

        > すべてのデータは端末内にのみ保存され、クラウドへ送信されません。

        - [x] DefaultNotes 1.3 を開いた
        - [ ] ホームの「新規 → テンプレートから作成」を試す
        - [ ] 設定で言語や Material 3 スタイルを切り替える
    """.trimIndent(),
    tagWelcome = "ようこそ", tagUpdate = "1.3 更新",
    wordTitle = "製品四半期サマリー（Word）",
    wordBlocks = listOf(
        DocBlock(ParagraphStyle.HEADING1, "製品四半期サマリー", 1),
        DocBlock(ParagraphStyle.NORMAL, "今期はオフライン文書エンジンを強化し、多言語 UI とテンプレートギャラリーを追加しました。すべて端末内で処理されます。"),
        DocBlock(ParagraphStyle.HEADING2, "主な成果"),
        DocBlock(ParagraphStyle.BULLET, "標準 .docx / .xlsx / .pptx の書き出しと .csv の読み込み"),
        DocBlock(ParagraphStyle.BULLET, "Excel 数式のリアルタイム計算と Word の段落揃え"),
        DocBlock(ParagraphStyle.BULLET, "Miuix / Material 3 の 2 テーマと 6 言語 UI"),
        DocBlock(ParagraphStyle.HEADING2, "次のステップ"),
        DocBlock(ParagraphStyle.NUMBERED, "表編集の使いやすさを改善する"),
        DocBlock(ParagraphStyle.NUMBERED, "リッチテキストと書き出し形式を拡充する"),
    ),
    wordTag = "文書",
    excelTitle = "月間予算表（Excel）",
    excelSheetName = "予算",
    excelRows = listOf(
        listOf("項目", "予算", "実績", "差額"),
        listOf("家賃", "3500", "3500", "=B2-C2"),
        listOf("食費", "1800", "1650", "=B3-C3"),
        listOf("交通", "400", "320", "=B4-C4"),
        listOf("学習", "600", "420", "=B5-C5"),
        listOf("娯楽", "500", "610", "=B6-C6"),
        listOf("合計", "=SUM(B2:B6)", "=SUM(C2:C6)", "=SUM(D2:D6)"),
    ),
    excelSheet2Name = "メモ",
    excelSheet2Rows = listOf(listOf("単位", "円"), listOf("数式", "合計行は SUM で自動計算")),
    excelTags = listOf("表", "数式"),
    pptTitle = "プロジェクト報告（PPT）",
    pptSlides = listOf(
        SlideData(title = "2026 Q4 プロジェクト報告", body = "DefaultNotes 1.3 リリース\n多言語 UI とテンプレート搭載\nExcel 数式エンジンを搭載", layout = 1, notes = "挨拶をして 1.3 のテーマを簡単に紹介します。"),
        SlideData(title = "主な特長", body = "6 言語 UI をワンタップ切替\n12 の内蔵テンプレート\n完全ローカル保存で安心", notes = "プライバシーとオフライン性を強調します。"),
        SlideData(title = "ご清聴ありがとうございました", body = "ご質問・ご意見をお待ちしています", layout = 1),
    ),
    pptTags = listOf("プレゼン", "報告"),
    catIdea = "灵感", catWork = "工作", catLife = "生活",
)

private val koCopy = WelcomeCopy(
    welcomeTitle = "DefaultNotes 1.3에 오신 것을 환영합니다",
    welcomeBody = """
        ## 안녕하세요, 다시 만나서 반갑습니다

        DefaultNotes 1.3은 **다국어 인터페이스**와 새로운 기능을 제공하며, 로컬 **Word·Excel·PowerPoint** 편집도 계속 지원합니다.

        ### 1.3 새 기능
        - **6개 국어 UI**: 설정 → 언어에서 선택(간체/번체 중국어, 영어, 일본어, 한국어, 스페인어, 시스템 설정)
        - **템플릿 갤러리**: 회의록, 예산표, 제품 발표 등 12가지 템플릿 내장
        - **Excel 수식 및 CSV**: `=SUM(A1:A5)` 자동 계산과 `.csv` 파일 가져오기 지원
        - **Word 단락 정렬**: 왼쪽/중앙/오른쪽 정렬을 표준 `.docx`로 내보내기
        - **PPT 레이아웃과 노트**: 표지/기본/섹션 3가지 레이아웃, 6가지 테마 색상, 발표자 노트
        - **필터와 강조**: 형식별 필터링 및 검색어 하이라이트

        > 모든 데이터는 기기에만 저장되며 클라우드에 업로드되지 않습니다.

        - [x] DefaultNotes 1.3 열기
        - [ ] 홈에서 새로 만들기 → 템플릿에서 만들기 사용해 보기
        - [ ] 설정에서 언어 또는 Material 3 스타일 변경해 보기
    """.trimIndent(),
    tagWelcome = "환영", tagUpdate = "1.3 업데이트",
    wordTitle = "분기 제품 요약 (Word)",
    wordBlocks = listOf(
        DocBlock(ParagraphStyle.HEADING1, "분기 제품 요약", 1),
        DocBlock(ParagraphStyle.NORMAL, "이번 분기에는 오프라인 문서 엔진을 업그레이드하고 다국어 UI와 템플릿 갤러리를 추가했습니다."),
        DocBlock(ParagraphStyle.HEADING2, "주요 성과"),
        DocBlock(ParagraphStyle.BULLET, "표준 .docx / .xlsx / .pptx 내보내기 및 .csv 가져오기"),
        DocBlock(ParagraphStyle.BULLET, "Excel 수식 실시간 계산과 Word 단락 정렬"),
        DocBlock(ParagraphStyle.BULLET, "Miuix / Material 3 듀얼 테마와 6개 국어 UI"),
        DocBlock(ParagraphStyle.HEADING2, "다음 계획"),
        DocBlock(ParagraphStyle.NUMBERED, "표 편집 경험 개선"),
        DocBlock(ParagraphStyle.NUMBERED, "서식과 내보내기 형식 확대"),
    ),
    wordTag = "문서",
    excelTitle = "월간 예산표 (Excel)",
    excelSheetName = "예산",
    excelRows = listOf(
        listOf("항목", "예산", "실제", "차이"),
        listOf("월세", "3500", "3500", "=B2-C2"),
        listOf("식비", "1800", "1650", "=B3-C3"),
        listOf("교통", "400", "320", "=B4-C4"),
        listOf("학습", "600", "420", "=B5-C5"),
        listOf("여가", "500", "610", "=B6-C6"),
        listOf("합계", "=SUM(B2:B6)", "=SUM(C2:C6)", "=SUM(D2:D6)"),
    ),
    excelSheet2Name = "메모",
    excelSheet2Rows = listOf(listOf("단위", "원"), listOf("수식", "합계 행은 SUM으로 자동 계산")),
    excelTags = listOf("표", "수식"),
    pptTitle = "프로젝트 보고 (PPT)",
    pptSlides = listOf(
        SlideData(title = "2026 Q4 프로젝트 보고", body = "DefaultNotes 1.3 출시\n다국어 UI와 템플릿 탑재\nExcel 수식 엔진 지원", layout = 1, notes = "인사를 하고 1.3 버전의 핵심 주제를 소개합니다."),
        SlideData(title = "핵심 장점", body = "6개 국어 UI 전환\n12개 내장 템플릿\n로컬 저장으로 안전한 프라이버시", notes = "프라이버시와 오프라인 사용성을 강조합니다."),
        SlideData(title = "감사합니다", body = "소중한 의견을 기다리겠습니다", layout = 1),
    ),
    pptTags = listOf("프레젠테이션", "보고"),
    catIdea = "灵感", catWork = "工作", catLife = "生活",
)

private val esCopy = enCopy.copyEs()

private fun WelcomeCopy.copyEs() = WelcomeCopy(
    welcomeTitle = "Bienvenido a DefaultNotes 1.3",
    welcomeBody = """
        ## Hola, bienvenido de nuevo

        DefaultNotes 1.3 incorpora una **interfaz multilingüe** y nuevas herramientas, además de edición local de **Word, Excel y PowerPoint**.

        ### Novedades de la 1.3
        - **6 idiomas de interfaz**: Ajustes → Idioma (chino simplificado/tradicional, inglés, japonés, coreano, español o idioma del sistema)
        - **Galería de plantillas**: 12 plantillas listas para actas de reunión, presupuestos, lanzamientos y más
        - **Fórmulas de Excel y CSV**: cálculo automático como `=SUM(A1:A5)` e importación de archivos `.csv`
        - **Alineación en Word**: izquierda, centro y derecha en archivos `.docx` estándar
        - **Diseños y notas en PPT**: diseños Portada, Estándar y Sección, 6 colores de tema y notas del orador
        - **Filtros y resaltado**: filtra por formato en el inicio y resalta palabras al buscar

        > Todo se guarda únicamente en este dispositivo. Nada se sube a la nube.

        - [x] Abrir DefaultNotes 1.3
        - [ ] Probar Nuevo → Crear desde plantilla en el inicio
        - [ ] Cambiar el idioma o el estilo Material 3 en Ajustes
    """.trimIndent(),
    tagWelcome = "Bienvenida", tagUpdate = "1.3",
    wordTitle = "Resumen trimestral (Word)",
    wordBlocks = listOf(
        DocBlock(ParagraphStyle.HEADING1, "Resumen trimestral de producto", 1),
        DocBlock(ParagraphStyle.NORMAL, "Este trimestre mejoramos el motor de documentos sin conexión con interfaz multilingüe y galería de plantillas."),
        DocBlock(ParagraphStyle.HEADING2, "Logros principales"),
        DocBlock(ParagraphStyle.BULLET, "Exportación estándar .docx / .xlsx / .pptx e importación .csv"),
        DocBlock(ParagraphStyle.BULLET, "Fórmulas de Excel en tiempo real y alineación en Word"),
        DocBlock(ParagraphStyle.BULLET, "Temas Miuix y Material 3 más 6 idiomas de interfaz"),
        DocBlock(ParagraphStyle.HEADING2, "Próximos pasos"),
        DocBlock(ParagraphStyle.NUMBERED, "Mejorar la edición de hojas de cálculo"),
        DocBlock(ParagraphStyle.NUMBERED, "Ampliar el formato enriquecido y la exportación"),
    ),
    wordTag = "Docs",
    excelTitle = "Presupuesto mensual (Excel)",
    excelSheetName = "Presupuesto",
    excelRows = listOf(
        listOf("Concepto", "Presupuesto", "Real", "Dif."),
        listOf("Alquiler", "3500", "3500", "=B2-C2"),
        listOf("Comida", "1800", "1650", "=B3-C3"),
        listOf("Transporte", "400", "320", "=B4-C4"),
        listOf("Estudio", "600", "420", "=B5-C5"),
        listOf("Ocio", "500", "610", "=B6-C6"),
        listOf("Total", "=SUM(B2:B6)", "=SUM(C2:C6)", "=SUM(D2:D6)"),
    ),
    excelSheet2Name = "Notas",
    excelSheet2Rows = listOf(listOf("Moneda", "EUR"), listOf("Fórmula", "Los totales usan SUM automáticamente")),
    excelTags = listOf("Tabla", "Fórmula"),
    pptTitle = "Informe de proyecto (PPT)",
    pptSlides = listOf(
        SlideData(title = "Informe Q4 2026", body = "Lanzamiento de DefaultNotes 1.3\nInterfaz multilingüe y plantillas\nMotor de fórmulas para Excel", layout = 1, notes = "Saludo inicial y presentación del tema de la versión 1.3."),
        SlideData(title = "Puntos clave", body = "Seis idiomas de interfaz\n12 plantillas integradas\nPrivacidad total en el dispositivo", notes = "Destacar la privacidad y el uso sin conexión."),
        SlideData(title = "Gracias", body = "Agradecemos tus comentarios y sugerencias", layout = 1),
    ),
    pptTags = listOf("Diapositivas", "Informe"),
    catIdea = "灵感", catWork = "工作", catLife = "生活",
)

private val zhTwCopy = zhCnCopy.let { base ->
    WelcomeCopy(
        welcomeTitle = "歡迎使用 DefaultNotes 1.3",
        welcomeBody = base.welcomeBody
            .replace("你好，欢迎回来", "你好，歡迎回來")
            .replace("DefaultNotes 1.3 带来**多语言界面**与更多实用功能，并继续支持在本地编辑 **Word、Excel 和 PPT** 文档。", "DefaultNotes 1.3 帶來**多語言介面**與更多實用功能，並繼續支援在本機編輯 **Word、Excel 和 PPT** 文件。")
            .replace("1.3 新功能", "1.3 新功能")
            .replace("**多语言界面**：设置 → 语言，支持简/繁中文、English、日本語、한국어、Español 与跟随系统", "**多語言介面**：設定 → 語言，支援簡/繁中文、English、日本語、한국어、Español 與跟隨系統")
            .replace("**模板库**：会议纪要、项目计划、年度预算、产品发布等 12 个模板一键创建", "**範本庫**：會議紀錄、專案計畫、年度預算、產品發表等 12 個範本一鍵建立")
            .replace("**Excel 公式与 CSV**：支持 `=SUM(A1:A5)` 等常用公式自动计算并导出，支持导入 `.csv` 文件", "**Excel 公式與 CSV**：支援 `=SUM(A1:A5)` 等常用公式自動計算並匯出，支援匯入 `.csv` 檔案")
            .replace("**Word 段落对齐**：左对齐 / 居中 / 右对齐，写入标准 `.docx` 格式", "**Word 段落對齊**：靠左 / 置中 / 靠右，寫入標準 `.docx` 格式")
            .replace("**PPT 版式与备注**：封面 / 标准 / 章节版式、6 种主题色与演讲者备注", "**PPT 版式與備註**：封面 / 標準 / 章節版式、6 種主題色與演講者備註")
            .replace("**搜索与筛选**：首页按格式筛选笔记，搜索关键词自动高亮", "**搜尋與篩選**：首頁按格式篩選筆記，搜尋關鍵詞自動高亮")
            .replace("所有内容只保存在这台设备上，不会上传云端。", "所有內容只儲存在這台裝置上，不會上傳雲端。")
            .replace("打开 DefaultNotes 1.3", "開啟 DefaultNotes 1.3")
            .replace("去首页「新建 → 从模板库新建」挑一个模板", "去首頁「新建 → 從範本庫新建」挑一個範本")
            .replace("在设置页切换语言或 Material 3 界面风格", "在設定頁切換語言或 Material 3 介面風格"),
        tagWelcome = "歡迎", tagUpdate = "1.3 更新",
        wordTitle = "產品季度總結（Word）",
        wordBlocks = base.wordBlocks.map {
            val text = when (it.text) {
                "产品季度总结" -> "產品季度總結"
                "本季度我们完成了离线文档引擎的升级，新增多语言界面与模板库，所有文件均在本地生成与编辑。" -> "本季我們完成了離線文件引擎的升級，新增多語言介面與範本庫，所有檔案均在本機產生與編輯。"
                "重点成果" -> "重點成果"
                "支持标准 .docx / .xlsx / .pptx 格式导出与 .csv 导入" -> "支援標準 .docx / .xlsx / .pptx 格式匯出與 .csv 匯入"
                "Excel 公式实时计算，Word 段落支持多种对齐方式" -> "Excel 公式即時計算，Word 段落支援多種對齊方式"
                "Miuix 与 Material 3 双界面主题 + 6 种界面语言" -> "Miuix 與 Material 3 雙介面主題 + 6 種介面語言"
                "下一步计划" -> "下一步計畫"
                "收集用户反馈，优化表格编辑体验" -> "收集使用者回饋，優化表格編輯體驗"
                "完善富文本与更多导出格式" -> "完善富文字與更多匯出格式"
                else -> it.text
            }
            it.copy(text = text)
        },
        wordTag = "文件",
        excelTitle = "十二月開支表（Excel）",
        excelSheetName = "月度預算",
        excelRows = listOf(
            listOf("項目", "預算", "實際", "差額"),
            listOf("房租", "3500", "3500", "=B2-C2"),
            listOf("餐飲", "1800", "1650", "=B3-C3"),
            listOf("交通", "400", "320", "=B4-C4"),
            listOf("學習", "600", "420", "=B5-C5"),
            listOf("娛樂", "500", "610", "=B6-C6"),
            listOf("合計", "=SUM(B2:B6)", "=SUM(C2:C6)", "=SUM(D2:D6)"),
        ),
        excelSheet2Name = "備註",
        excelSheet2Rows = listOf(listOf("說明", "金額單位：元"), listOf("公式", "合計列使用 SUM 自動計算")),
        excelTags = listOf("表格", "公式"),
        pptTitle = "專案匯報簡報（PPT）",
        pptSlides = listOf(
            SlideData(title = "2026 Q4 專案匯報", body = "DefaultNotes 1.3 版本發表\n多語言介面與範本庫上線\nExcel 公式引擎正式可用", layout = 1, notes = "開場問候，簡要介紹 1.3 版本主題。"),
            SlideData(title = "核心亮點", body = "六種介面語言一鍵切換\n12 個內建範本快速上手\n純本機編輯與儲存，隱私安全", notes = "重點強調隱私安全與本地化體驗。"),
            SlideData(title = "謝謝觀看", body = "歡迎提出寶貴建議", layout = 1),
        ),
        pptTags = listOf("簡報", "匯報"),
        catIdea = "灵感", catWork = "工作", catLife = "生活",
    )
}

fun createWelcomeData(languageCode: String = "zh-CN"): AppData {
    val resolved = resolveLanguageCode(languageCode)
    val copy = when (resolved) {
        "zh-CN" -> zhCnCopy
        "zh-TW" -> zhTwCopy
        "ja" -> jaCopy
        "ko" -> koCopy
        "es" -> esCopy
        else -> enCopy
    }
    val now = currentTimeMillis()
    val welcome = Note(
        id = newId(),
        title = copy.welcomeTitle,
        content = copy.welcomeBody,
        createdAt = now,
        updatedAt = now - 60_000L,
        isFavorite = true,
        isPinned = true,
        colorIndex = 1,
        category = copy.catIdea,
        format = NoteFormat.MARKDOWN,
        tags = listOf(copy.tagWelcome, copy.tagUpdate),
    )

    val wordOffice = OfficeDocument(blocks = copy.wordBlocks)
    val wordNote = Note(
        id = newId(),
        title = copy.wordTitle,
        content = officeToPlainText(NoteFormat.WORD, wordOffice),
        createdAt = now - 300_000L,
        updatedAt = now - 120_000L,
        colorIndex = 3,
        category = copy.catWork,
        format = NoteFormat.WORD,
        tags = listOf("Office", copy.wordTag),
        office = wordOffice,
    )

    val excelOffice = OfficeDocument(
        sheets = listOf(
            SheetData(name = copy.excelSheetName, rows = copy.excelRows),
            SheetData(name = copy.excelSheet2Name, rows = copy.excelSheet2Rows),
        ),
    )
    val excelNote = Note(
        id = newId(),
        title = copy.excelTitle,
        content = officeToPlainText(NoteFormat.EXCEL, excelOffice),
        createdAt = now - 600_000L,
        updatedAt = now - 240_000L,
        colorIndex = 2,
        category = copy.catLife,
        format = NoteFormat.EXCEL,
        tags = copy.excelTags,
        office = excelOffice,
    )

    val pptOffice = OfficeDocument(slides = copy.pptSlides, accentIndex = 0)
    val pptNote = Note(
        id = newId(),
        title = copy.pptTitle,
        content = officeToPlainText(NoteFormat.POWERPOINT, pptOffice),
        createdAt = now - 900_000L,
        updatedAt = now - 360_000L,
        colorIndex = 4,
        category = copy.catWork,
        format = NoteFormat.POWERPOINT,
        tags = copy.pptTags,
        office = pptOffice,
    )

    return AppData(notes = listOf(welcome, wordNote, excelNote, pptNote))
}
