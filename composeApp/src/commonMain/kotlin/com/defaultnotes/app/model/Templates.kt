package com.defaultnotes.app.model

import com.defaultnotes.app.i18n.resolveLanguageCode

data class NoteTemplate(
    val id: String,
    val title: String,
    val subtitle: String,
    val format: NoteFormat,
    val category: String = "未分类",
    val colorIndex: Int = 1,
    val tags: List<String> = emptyList(),
    val content: String = "",
    val office: OfficeDocument? = null,
)

private class TemplateCopy(
    val meeting: String, val meetingSub: String, val meetingLines: List<String>, val meetingAttendees: String,
    val meetingAgenda: String, val meetingTodo: String,
    val projectPlan: String, val projectSub: String, val projectGoal: String, val projectGoalBody: String,
    val projectSchedule: String, val projectRisk: String,
    val weekly: String, val weeklySub: String, val weeklyDone: String, val weeklyNext: String,
    val annualBudget: String, val annualBudgetSub: String, val budgetCategories: List<String>,
    val expenseTracker: String, val expenseSub: String, val expenseCols: List<String>,
    val attendance: String, val attendanceSub: String, val attendanceCols: List<String>,
    val launchDeck: String, val launchSub: String, val launchSlides: List<Pair<String, String>>,
    val reviewDeck: String, val reviewSub: String, val reviewSlides: List<Pair<String, String>>,
    val courseDeck: String, val courseSub: String, val courseSlides: List<Pair<String, String>>,
    val journalTitle: String, val journalSub: String, val journalBody: String,
    val todoTitle: String, val todoSub: String, val todoBody: String,
    val readingTitle: String, val readingSub: String, val readingBody: String,
    val tagTemplate: String,
)

private val tZhCn = TemplateCopy(
    meeting = "会议纪要", meetingSub = "Word · 议题与行动项", meetingLines = listOf("会议时间：____年__月__日 10:00", "会议地点 / 线上会议链接", "主持人："),
    meetingAttendees = "参会人员：张三、李四、王五", meetingAgenda = "会议议题", meetingTodo = "行动项（负责人 / 截止时间）",
    projectPlan = "项目计划书", projectSub = "Word · 目标、排期与风险", projectGoal = "一、项目背景与目标", projectGoalBody = "简述项目背景，列出可衡量的核心目标。",
    projectSchedule = "二、里程碑排期", projectRisk = "三、风险与应对",
    weekly = "工作周报", weeklySub = "Word · 本周进展与下周计划", weeklyDone = "一、本周完成工作", weeklyNext = "二、下周工作计划",
    annualBudget = "年度预算表", annualBudgetSub = "Excel · 自动 SUM 汇总", budgetCategories = listOf("房租物业", "餐饮日用", "交通出行", "学习教育", "娱乐休闲", "其他"),
    expenseTracker = "日常记账表", expenseSub = "Excel · 自动计算余额", expenseCols = listOf("日期", "类别", "说明", "收入", "支出"),
    attendance = "考勤签到表", attendanceSub = "Excel · 月度出勤统计", attendanceCols = listOf("姓名", "出勤天数", "迟到次数", "备注"),
    launchDeck = "产品发布会", launchSub = "PPT · 6 页封面级演示", launchSlides = listOf(
        "全新产品发布" to "让每一天的记录更简单高效",
        "用户痛点" to "工具分散，格式不兼容\n隐私与同步难以兼得",
        "核心方案" to "本地优先，极速响应\n兼容 Office 标准格式",
        "关键特性" to "多语言界面\nExcel 公式与模板库",
        "发布计划" to "内测招募\n公测上线",
        "感谢聆听" to "期待与你一起创造",
    ),
    reviewDeck = "年终总结汇报", reviewSub = "PPT · 回顾与展望结构",
    reviewSlides = listOf(
        "2026 年终总结" to "稳步前行，持续成长",
        "年度目标回顾" to "目标一：核心指标达成\n目标二：重点产品落地",
        "关键数据成果" to "核心数据同比增长\n重点项目按期交付",
        "经验与不足" to "跨团队协作更加顺畅\n前置风险管理仍需加强",
        "明年展望" to "聚焦用户价值\n打造更极致的体验",
        "谢谢" to "欢迎提问交流",
    ),
    courseDeck = "课程教学课件", courseSub = "PPT · 知识点分节讲解",
    courseSlides = listOf(
        "课程主题" to "讲师：____\n日期：____",
        "学习目标" to "掌握核心概念\n能够独立完成实践练习",
        "第一章：基础概念" to "核心定义\n常见误区",
        "第一章小结" to "概念一要点\n概念二要点",
        "第二章：进阶应用" to "典型场景\n实战演练",
        "课后作业" to "完成章节练习\n预习下一节内容",
    ),
    journalTitle = "每日复盘日记", journalSub = "Markdown · 今日收获与感恩",
    journalBody = "## 今天完成了什么\n- \n\n## 有什么新的想法\n\n## 明天最重要的一件事\n- [ ] ",
    todoTitle = "本周待办清单", todoSub = "待办清单 · 优先级分组",
    todoBody = "# 本周待办\n\n## 重要且紧急\n- [ ] \n\n## 重要不紧急\n- [ ] 阅读 30 分钟\n- [ ] 运动 3 次\n\n## 生活琐事\n- [ ] 采购日用品",
    readingTitle = "读书笔记模板", readingSub = "Markdown · 摘录与心得",
    readingBody = "# 《书名》读书笔记\n\n- **作者**：\n- **阅读日期**：\n\n## 精彩摘录\n> \n\n## 核心观点\n1. \n2. \n\n## 我的思考\n",
    tagTemplate = "模板",
)

private val tEn = TemplateCopy(
    meeting = "Meeting Minutes", meetingSub = "Word · Agenda & action items", meetingLines = listOf("Date: ____ / ____ / ____  10:00 AM", "Location / Meeting link", "Host:"),
    meetingAttendees = "Attendees: Alice, Ben, Carol", meetingAgenda = "Agenda", meetingTodo = "Action items (owner / due date)",
    projectPlan = "Project Plan", projectSub = "Word · Goals, timeline & risks", projectGoal = "1. Background & Goals", projectGoalBody = "Describe the background and list measurable goals.",
    projectSchedule = "2. Milestones", projectRisk = "3. Risks & Mitigation",
    weekly = "Weekly Report", weeklySub = "Word · Progress & next steps", weeklyDone = "1. Completed this week", weeklyNext = "2. Planned for next week",
    annualBudget = "Annual Budget", annualBudgetSub = "Excel · Auto SUM totals", budgetCategories = listOf("Housing", "Food", "Transport", "Education", "Entertainment", "Other"),
    expenseTracker = "Expense Tracker", expenseSub = "Excel · Auto balance", expenseCols = listOf("Date", "Category", "Note", "Income", "Expense"),
    attendance = "Attendance Sheet", attendanceSub = "Excel · Monthly summary", attendanceCols = listOf("Name", "Days present", "Late count", "Notes"),
    launchDeck = "Product Launch", launchSub = "PPT · 6-slide pitch deck", launchSlides = listOf(
        "Product Launch" to "Make everyday note-taking effortless",
        "The Problem" to "Scattered tools and incompatible formats\nPrivacy vs. convenience",
        "Our Solution" to "Local-first and lightning fast\nStandard Office compatibility",
        "Key Features" to "Multi-language UI\nFormulas & template gallery",
        "Roadmap" to "Closed beta\nPublic release",
        "Thank You" to "Let's build together",
    ),
    reviewDeck = "Year-end Review", reviewSub = "PPT · Review & outlook",
    reviewSlides = listOf(
        "2026 Year in Review" to "Steady progress, continuous growth",
        "Goals Recap" to "Goal 1: Core metrics achieved\nGoal 2: Key products shipped",
        "Key Results" to "Year-over-year growth\nOn-time project delivery",
        "Lessons Learned" to "Smoother cross-team collaboration\nEarlier risk management needed",
        "Next Year Plan" to "Focus on user value\nCraft a better experience",
        "Thanks" to "Questions welcome",
    ),
    courseDeck = "Course Slides", courseSub = "PPT · Structured lessons",
    courseSlides = listOf(
        "Course Title" to "Instructor: ____\nDate: ____",
        "Learning Goals" to "Understand core concepts\nComplete hands-on exercises",
        "Chapter 1: Basics" to "Key definitions\nCommon pitfalls",
        "Chapter 1 Summary" to "Point one recap\nPoint two recap",
        "Chapter 2: Advanced" to "Typical scenarios\nWorkshop",
        "Homework" to "Finish chapter exercises\nPreview next chapter",
    ),
    journalTitle = "Daily Journal", journalSub = "Markdown · Reflection & gratitude",
    journalBody = "## What I accomplished\n- \n\n## New ideas\n\n## Top priority for tomorrow\n- [ ] ",
    todoTitle = "Weekly To-Do", todoSub = "Checklist · Grouped by priority",
    todoBody = "# Weekly To-Do\n\n## Urgent & important\n- [ ] \n\n## Important, not urgent\n- [ ] Read for 30 min\n- [ ] Work out 3 times\n\n## Errands\n- [ ] Buy groceries",
    readingTitle = "Reading Notes", readingSub = "Markdown · Quotes & insights",
    readingBody = "# \"Book Title\" Notes\n\n- **Author**:\n- **Date**:\n\n## Highlights\n> \n\n## Key Ideas\n1. \n2. \n\n## My Thoughts\n",
    tagTemplate = "Template",
)

private val tZhTw = tZhCn.copyTw()

private fun TemplateCopy.copyTw() = TemplateCopy(
    meeting = "會議紀錄", meetingSub = "Word · 議題與行動項目", meetingLines = listOf("會議時間：____年__月__日 10:00", "會議地點 / 線上會議連結", "主持人："),
    meetingAttendees = "與會人員：張三、李四、王五", meetingAgenda = "會議議題", meetingTodo = "行動項目（負責人 / 截止時間）",
    projectPlan = "專案計畫書", projectSub = "Word · 目標、排期與風險", projectGoal = "一、專案背景與目標", projectGoalBody = "簡述專案背景，列出可衡量的核心目標。",
    projectSchedule = "二、里程碑排期", projectRisk = "三、風險與應對",
    weekly = "工作週報", weeklySub = "Word · 本週進展與下週計畫", weeklyDone = "一、本週完成工作", weeklyNext = "二、下週工作計畫",
    annualBudget = "年度預算表", annualBudgetSub = "Excel · 自動 SUM 彙總", budgetCategories = listOf("房租物業", "餐飲日用", "交通出行", "學習教育", "娛樂休閒", "其他"),
    expenseTracker = "日常記帳表", expenseSub = "Excel · 自動計算餘額", expenseCols = listOf("日期", "類別", "說明", "收入", "支出"),
    attendance = "考勤簽到表", attendanceSub = "Excel · 月度出勤統計", attendanceCols = listOf("姓名", "出勤天數", "遲到次數", "備註"),
    launchDeck = "產品發表會", launchSub = "PPT · 6 頁封面級簡報", launchSlides = tZhCn.launchSlides.mapIndexed { i, p ->
        listOf(
            "全新產品發表" to "讓每一天的記錄更簡單高效",
            "使用者痛點" to "工具分散，格式不相容\n隱私與同步難以兼得",
            "核心方案" to "本機優先，極速回應\n相容 Office 標準格式",
            "關鍵特性" to "多語言介面\nExcel 公式與範本庫",
            "發表計畫" to "內測招募\n公測上線",
            "感謝聆聽" to "期待與你一起創造",
        )[i]
    },
    reviewDeck = "年終總結匯報", reviewSub = "PPT · 回顧與展望結構",
    reviewSlides = listOf(
        "2026 年終總結" to "穩步前行，持續成長",
        "年度目標回顧" to "目標一：核心指標達成\n目標二：重點產品落地",
        "關鍵數據成果" to "核心數據同比增長\n重點專案按期交付",
        "經驗與不足" to "跨團隊協作更加順暢\n前置風險管理仍需加強",
        "明年展望" to "聚焦使用者價值\n打造更極致的體驗",
        "謝謝" to "歡迎提問交流",
    ),
    courseDeck = "課程教學課件", courseSub = "PPT · 知識點分節講解",
    courseSlides = listOf(
        "課程主題" to "講師：____\n日期：____",
        "學習目標" to "掌握核心概念\n能夠獨立完成實作練習",
        "第一章：基礎概念" to "核心定義\n常見誤區",
        "第一章小結" to "概念一要點\n概念二要點",
        "第二章：進階應用" to "典型場景\n實戰演練",
        "課後作業" to "完成章節練習\n預習下一節內容",
    ),
    journalTitle = "每日復盤日記", journalSub = "Markdown · 今日收穫與感恩",
    journalBody = "## 今天完成了什麼\n- \n\n## 有什麼新的想法\n\n## 明天最重要的一件事\n- [ ] ",
    todoTitle = "本週待辦清單", todoSub = "待辦清單 · 優先級分組",
    todoBody = "# 本週待辦\n\n## 重要且緊急\n- [ ] \n\n## 重要不緊急\n- [ ] 閱讀 30 分鐘\n- [ ] 運動 3 次\n\n## 生活瑣事\n- [ ] 採購日用品",
    readingTitle = "讀書筆記範本", readingSub = "Markdown · 摘錄與心得",
    readingBody = "# 《書名》讀書筆記\n\n- **作者**：\n- **閱讀日期**：\n\n## 精彩摘錄\n> \n\n## 核心觀點\n1. \n2. \n\n## 我的思考\n",
    tagTemplate = "範本",
)

private val tJa = tEn.copyJaTpl()

private fun TemplateCopy.copyJaTpl() = TemplateCopy(
    meeting = "議事録", meetingSub = "Word · 議題とアクション", meetingLines = listOf("日時：____年__月__日 10:00", "場所 / オンライン会議URL", "進行役："),
    meetingAttendees = "出席者：山田、佐藤、鈴木", meetingAgenda = "議題", meetingTodo = "アクション項目（担当者 / 期限）",
    projectPlan = "プロジェクト計画書", projectSub = "Word · 目標・日程・リスク", projectGoal = "1. 背景と目標", projectGoalBody = "背景を簡潔に記述し、測定可能な目標を挙げます。",
    projectSchedule = "2. マイルストーン", projectRisk = "3. リスクと対策",
    weekly = "週報", weeklySub = "Word · 今週の進捗と来週の予定", weeklyDone = "1. 今週完了した業務", weeklyNext = "2. 来週の予定",
    annualBudget = "年間予算表", annualBudgetSub = "Excel · SUM 自動集計", budgetCategories = listOf("住居費", "食費", "交通費", "教育費", "娯楽費", "その他"),
    expenseTracker = "家計簿", expenseSub = "Excel · 残高自動計算", expenseCols = listOf("日付", "カテゴリ", "メモ", "収入", "支出"),
    attendance = "出勤管理表", attendanceSub = "Excel · 月次出欠集計", attendanceCols = listOf("氏名", "出勤日数", "遅刻回数", "備考"),
    launchDeck = "製品発表会", launchSub = "PPT · 6 枚のピッチ資料", launchSlides = listOf(
        "新製品発表会" to "毎日の記録をもっとシンプルに",
        "課題の整理" to "ツールの分散と形式の壁\nプライバシーと利便性の両立",
        "解決策" to "ローカルファーストで高速動作\nOffice 標準形式との互換性",
        "主な機能" to "多言語インターフェース\n数式エンジンとテンプレート",
        "リリース計画" to "クローズドベータ開始\n正式版リリース",
        "ご清聴ありがとうございました" to "今後ともよろしくお願いします",
    ),
    reviewDeck = "年末業務レビュー", reviewSub = "PPT · 振り返りと展望",
    reviewSlides = listOf(
        "2026 年度 年末振り返り" to "着実な前進、継続的な成長",
        "目標の振り返り" to "目標 1：主要 KPI の達成\n目標 2：重点製品のリリース",
        "成果データ" to "主要指標の前年比成長\nプロジェクトの期日通り完了",
        "学びと課題" to "チーム間連携の向上\nリスクの早期対応が今後の課題",
        "来期の展望" to "ユーザー価値への集中\nさらに使いやすい体験へ",
        "ありがとうございました" to "ご質問をお受けします",
    ),
    courseDeck = "授業スライド", courseSub = "PPT · 章立ての講義資料",
    courseSlides = listOf(
        "講座タイトル" to "講師：____\n日付：____",
        "学習目標" to "基礎概念の理解\n実践課題を自力で完了する",
        "第 1 章：基礎概念" to "重要な定義\nよくある間違い",
        "第 1 章のまとめ" to "概念 1 のポイント\n概念 2 のポイント",
        "第 2 章：応用編" to "代表的な活用例\nワークショップ",
        "宿題" to "章末練習問題の提出\n次回範囲の予習",
    ),
    journalTitle = "日々の振り返り日記", journalSub = "Markdown · 収穫と感謝",
    journalBody = "## 今日できたこと\n- \n\n## 新しいアイデア\n\n## 明日いちばん大切なこと\n- [ ] ",
    todoTitle = "今週の ToDo リスト", todoSub = "チェックリスト · 優先度別",
    todoBody = "# 今週の ToDo\n\n## 重要かつ緊急\n- [ ] \n\n## 重要だが緊急ではない\n- [ ] 30 分読書する\n- [ ] 運動を 3 回する\n\n## 日常の用事\n- [ ] 日用品の買い物",
    readingTitle = "読書ノート", readingSub = "Markdown · 引用と感想",
    readingBody = "# 『書名』読書ノート\n\n- **著者**：\n- **読了日**：\n\n## 印象に残った一節\n> \n\n## 核心となる考え\n1. \n2. \n\n## 自分の感想\n",
    tagTemplate = "テンプレート",
)

private val tKo = tEn.copyKoTpl()

private fun TemplateCopy.copyKoTpl() = TemplateCopy(
    meeting = "회의록", meetingSub = "Word · 안건과 실행 항목", meetingLines = listOf("일시: ____년 __월 __일 10:00", "장소 / 온라인 회의 링크", "진행자:"),
    meetingAttendees = "참석자: 김민수, 이지은, 박서준", meetingAgenda = "안건", meetingTodo = "실행 항목 (담당자 / 마감일)",
    projectPlan = "프로젝트 계획서", projectSub = "Word · 목표, 일정, 리스크", projectGoal = "1. 배경과 목표", projectGoalBody = "배경을 간략히 설명하고 측정 가능한 목표를 나열하세요.",
    projectSchedule = "2. 마일스톤 일정", projectRisk = "3. 리스크와 대응 방안",
    weekly = "주간 업무 보고", weeklySub = "Word · 금주 실적과 차주 계획", weeklyDone = "1. 금주 완료 업무", weeklyNext = "2. 차주 예정 업무",
    annualBudget = "연간 예산표", annualBudgetSub = "Excel · SUM 자동 합계", budgetCategories = listOf("주거비", "식비", "교통비", "교육비", "여가비", "기타"),
    expenseTracker = "일상 가계부", expenseSub = "Excel · 잔액 자동 계산", expenseCols = listOf("날짜", "분류", "설명", "수입", "지출"),
    attendance = "출석 체크표", attendanceSub = "Excel · 월별 출결 집계", attendanceCols = listOf("이름", "출석 일수", "지각 횟수", "비고"),
    launchDeck = "제품 출시 발표", launchSub = "PPT · 6장짜리 피치 자료", launchSlides = listOf(
        "신제품 출시" to "일상 기록을 더 쉽고 빠르게",
        "사용자 불편" to "분산된 도구와 호환되지 않는 형식\n프라이버시와 편의성의 딜레마",
        "핵심 솔루션" to "로컬 우선과 빠른 반응 속도\nOffice 표준 형식 호환",
        "주요 기능" to "다국어 인터페이스\n수식 엔진과 템플릿 갤러리",
        "출시 계획" to "비공개 베타 모집\n정식 버전 출시",
        "감사합니다" to "함께 만들어 나가길 기대합니다",
    ),
    reviewDeck = "연말 성과 보고", reviewSub = "PPT · 회고와 전망 구성",
    reviewSlides = listOf(
        "2026 연말 결산" to "꾸준한 성장과 도약",
        "연간 목표 회고" to "목표 1: 핵심 지표 달성\n목표 2: 주요 제품 출시",
        "주요 성과 데이터" to "핵심 지표 전년 대비 성장\n주요 프로젝트 기한 내 완료",
        "배운 점과 아쉬움" to "팀 간 협업 개선\n선제적 리스크 관리 필요",
        "내년 계획" to "사용자 가치에 집중\n더 완성도 높은 경험 제공",
        "감사합니다" to "질문을 환영합니다",
    ),
    courseDeck = "수업 강의 자료", courseSub = "PPT · 단원별 개념 설명",
    courseSlides = listOf(
        "강의 주제" to "강사: ____\n일자: ____",
        "학습 목표" to "핵심 개념 이해\n실습 과제를 스스로 완료",
        "1장: 기초 개념" to "핵심 정의\n흔한 오해",
        "1장 요약" to "개념 1 핵심 요점\n개념 2 핵심 요점",
        "2장: 심화 응용" to "대표 활용 사례\n실전 연습",
        "과제 안내" to "단원 연습 문제 풀기\n다음 시간 예습",
    ),
    journalTitle = "하루 회고 일기", journalSub = "Markdown · 오늘의 수확과 감사",
    journalBody = "## 오늘 완료한 일\n- \n\n## 새로 떠오른 아이디어\n\n## 내일 가장 중요한 일\n- [ ] ",
    todoTitle = "이번 주 할 일 목록", todoSub = "체크리스트 · 우선순위 분류",
    todoBody = "# 이번 주 할 일\n\n## 중요하고 긴급\n- [ ] \n\n## 중요하지만 여유 있음\n- [ ] 30분 독서\n- [ ] 운동 3회\n\n## 생활 잡무\n- [ ] 생필품 구매",
    readingTitle = "독서 노트 템플릿", readingSub = "Markdown · 발췌와 느낀점",
    readingBody = "# 《책 제목》 독서 노트\n\n- **저자**: \n- **읽은 날짜**: \n\n## 인상 깊은 문장\n> \n\n## 핵심 주장\n1. \n2. \n\n## 나의 생각\n",
    tagTemplate = "템플릿",
)

private val tEs = tEn.copyEsTpl()

private fun TemplateCopy.copyEsTpl() = TemplateCopy(
    meeting = "Acta de reunión", meetingSub = "Word · Temas y tareas", meetingLines = listOf("Fecha: __/__/____ 10:00", "Lugar / Enlace de videollamada", "Anfitrión/a:"),
    meetingAttendees = "Asistentes: Ana, Luis, Marta", meetingAgenda = "Orden del día", meetingTodo = "Acciones (responsable / fecha límite)",
    projectPlan = "Plan de proyecto", projectSub = "Word · Objetivos y plazos", projectGoal = "1. Contexto y objetivos", projectGoalBody = "Describe el contexto y enumera objetivos medibles.",
    projectSchedule = "2. Cronograma", projectRisk = "3. Riesgos y soluciones",
    weekly = "Informe semanal", weeklySub = "Word · Progresos y plan", weeklyDone = "1. Trabajo completado esta semana", weeklyNext = "2. Plan para la próxima semana",
    annualBudget = "Presupuesto anual", annualBudgetSub = "Excel · Totales con SUM", budgetCategories = listOf("Vivienda", "Alimentación", "Transporte", "Educación", "Ocio", "Otros"),
    expenseTracker = "Control de gastos", expenseSub = "Excel · Saldo automático", expenseCols = listOf("Fecha", "Categoría", "Nota", "Ingreso", "Gasto"),
    attendance = "Lista de asistencia", attendanceSub = "Excel · Resumen mensual", attendanceCols = listOf("Nombre", "Asistencias", "Retrasos", "Notas"),
    launchDeck = "Lanzamiento de producto", launchSub = "PPT · Presentación de 6 diapositivas", launchSlides = listOf(
        "Nuevo producto" to "Hacer tus notas diarias más simples",
        "El problema" to "Herramientas dispersas y formatos incompatibles\nPrivacidad vs. conveniencia",
        "Nuestra solución" to "Local y ultrarrápido\nCompatible con Office estándar",
        "Características" to "Interfaz en 6 idiomas\nFórmulas y plantillas",
        "Hoja de ruta" to "Beta cerrada\nLanzamiento público",
        "Gracias" to "Construyamos juntos",
    ),
    reviewDeck = "Resumen de fin de año", reviewSub = "PPT · Balance y perspectivas",
    reviewSlides = listOf(
        "Balance 2026" to "Avance constante y crecimiento",
        "Objetivos anuales" to "Objetivo 1: métricas logradas\nObjetivo 2: productos lanzados",
        "Resultados clave" to "Crecimiento interanual\nEntregas a tiempo",
        "Aprendizajes" to "Mejor colaboración entre equipos\nGestionar riesgos antes",
        "Plan del próximo año" to "Enfocarse en el usuario\nMejorar la experiencia",
        "Gracias" to "Preguntas y comentarios",
    ),
    courseDeck = "Presentación de clase", courseSub = "PPT · Lección por capítulos",
    courseSlides = listOf(
        "Título del curso" to "Docente: ____\nFecha: ____",
        "Objetivos de aprendizaje" to "Comprender conceptos clave\nCompletar ejercicios prácticos",
        "Capítulo 1: Fundamentos" to "Definiciones clave\nErrores frecuentes",
        "Resumen del capítulo 1" to "Punto clave 1\nPunto clave 2",
        "Capítulo 2: Avanzado" to "Casos de uso\nTaller práctico",
        "Tarea" to "Completar ejercicios del capítulo\nPreparar el siguiente tema",
    ),
    journalTitle = "Diario personal", journalSub = "Markdown · Reflexión diaria",
    journalBody = "## Lo que logré hoy\n- \n\n## Nuevas ideas\n\n## Lo más importante para mañana\n- [ ] ",
    todoTitle = "Tareas de la semana", todoSub = "Lista de tareas · Por prioridad",
    todoBody = "# Tareas de la semana\n\n## Urgente e importante\n- [ ] \n\n## Importante, no urgente\n- [ ] Leer 30 minutos\n- [ ] Hacer ejercicio 3 veces\n\n## Trámites\n- [ ] Comprar víveres",
    readingTitle = "Notas de lectura", readingSub = "Markdown · Citas y reflexiones",
    readingBody = "# Notas de «Título del libro»\n\n- **Autor/a**: \n- **Fecha**: \n\n## Citas destacadas\n> \n\n## Ideas principales\n1. \n2. \n\n## Mis reflexiones\n",
    tagTemplate = "Plantilla",
)

fun builtInTemplates(languageCode: String): List<NoteTemplate> {
    val c = when (resolveLanguageCode(languageCode)) {
        "zh-CN" -> tZhCn
        "zh-TW" -> tZhTw
        "ja" -> tJa
        "ko" -> tKo
        "es" -> tEs
        else -> tEn
    }

    val meetingBlocks = mutableListOf<DocBlock>()
    c.meetingLines.forEach { meetingBlocks += DocBlock(ParagraphStyle.NORMAL, it) }
    meetingBlocks += DocBlock(ParagraphStyle.NORMAL, c.meetingAttendees)
    meetingBlocks += DocBlock(ParagraphStyle.HEADING2, c.meetingAgenda)
    meetingBlocks += DocBlock(ParagraphStyle.BULLET, "1. ")
    meetingBlocks += DocBlock(ParagraphStyle.BULLET, "2. ")
    meetingBlocks += DocBlock(ParagraphStyle.HEADING2, c.meetingTodo)
    meetingBlocks += DocBlock(ParagraphStyle.NUMBERED, "")
    val meetingDoc = OfficeDocument(blocks = meetingBlocks)

    val planBlocks = listOf(
        DocBlock(ParagraphStyle.HEADING1, c.projectPlan, 1),
        DocBlock(ParagraphStyle.HEADING2, c.projectGoal),
        DocBlock(ParagraphStyle.NORMAL, c.projectGoalBody),
        DocBlock(ParagraphStyle.HEADING2, c.projectSchedule),
        DocBlock(ParagraphStyle.NUMBERED, "M1 — "),
        DocBlock(ParagraphStyle.NUMBERED, "M2 — "),
        DocBlock(ParagraphStyle.NUMBERED, "M3 — "),
        DocBlock(ParagraphStyle.HEADING2, c.projectRisk),
        DocBlock(ParagraphStyle.BULLET, ""),
    )
    val planDoc = OfficeDocument(blocks = planBlocks)

    val weeklyDoc = OfficeDocument(
        blocks = listOf(
            DocBlock(ParagraphStyle.HEADING1, c.weekly, 1),
            DocBlock(ParagraphStyle.HEADING2, c.weeklyDone),
            DocBlock(ParagraphStyle.BULLET, ""),
            DocBlock(ParagraphStyle.BULLET, ""),
            DocBlock(ParagraphStyle.HEADING2, c.weeklyNext),
            DocBlock(ParagraphStyle.NUMBERED, ""),
        ),
    )

    val budgetRows = mutableListOf(
        listOf("Item", "Q1", "Q2", "Q3", "Q4", "Total"),
    )
    // Localized "Category / Total" header for budget
    val headerLabel = when (resolveLanguageCode(languageCode)) {
        "zh-CN", "zh-TW" -> "项目"
        "ja" -> "項目"
        "ko" -> "항목"
        "es" -> "Concepto"
        else -> "Item"
    }
    budgetRows[0] = listOf(headerLabel, "Q1", "Q2", "Q3", "Q4", "Total")
    c.budgetCategories.forEachIndexed { idx, cat ->
        val r = idx + 2
        budgetRows += listOf(cat, "1000", "1100", "1050", "1200", "=SUM(B$r:E$r)")
    }
    budgetRows += listOf("Total", "=SUM(B2:B7)", "=SUM(C2:C7)", "=SUM(D2:D7)", "=SUM(E2:E7)", "=SUM(F2:F7)")
    val budgetDoc = OfficeDocument(sheets = listOf(SheetData(name = "Budget", rows = budgetRows)))

    val expenseRows = mutableListOf(c.expenseCols)
    for (day in 1..6) {
        expenseRows += listOf("12-0$day", c.budgetCategories[day % c.budgetCategories.size], "", if (day == 1) "5000" else "0", if (day == 1) "0" else "${day * 25}")
    }
    val balanceLabel = when (resolveLanguageCode(languageCode)) {
        "zh-CN", "zh-TW" -> "结余"
        "ja" -> "残高"
        "ko" -> "잔액"
        "es" -> "Saldo"
        else -> "Balance"
    }
    expenseRows += listOf(balanceLabel, "", "", "=SUM(D2:D7)", "=SUM(E2:E7)")
    val expenseDoc = OfficeDocument(sheets = listOf(SheetData(name = "Ledger", rows = expenseRows)))

    val attendanceRows = mutableListOf(c.attendanceCols)
    listOf("A", "B", "C", "D", "E").forEachIndexed { i, _ ->
        attendanceRows += listOf("Member ${i + 1}", "${20 - (i % 3)}", "${i % 2}", "")
    }
    attendanceRows += listOf("Total", "=SUM(B2:B6)", "=SUM(C2:C6)", "")
    val attendanceDoc = OfficeDocument(sheets = listOf(SheetData(name = "Attendance", rows = attendanceRows)))

    fun deck(slides: List<Pair<String, String>>, accent: Int, withNotes: Boolean = false) = OfficeDocument(
        slides = slides.mapIndexed { i, (title, body) ->
            SlideData(
                title = title,
                body = body,
                layout = if (i == 0 || i == slides.lastIndex) 1 else 0,
                notes = if (withNotes && i == 0) title else "",
            )
        },
        accentIndex = accent,
    )

    fun officeNote(base: NoteTemplate, doc: OfficeDocument) = base.copy(
        content = officeToPlainText(base.format, doc),
        office = normalizeOfficeDocument(base.format, doc),
    )

    val textTemplates = listOf(
        NoteTemplate(
            id = "journal", title = c.journalTitle, subtitle = c.journalSub,
            format = NoteFormat.MARKDOWN, colorIndex = 2, tags = listOf(c.tagTemplate),
            content = c.journalBody,
        ),
        NoteTemplate(
            id = "todo", title = c.todoTitle, subtitle = c.todoSub,
            format = NoteFormat.CHECKLIST, colorIndex = 5, tags = listOf(c.tagTemplate),
            content = c.todoBody,
        ),
        NoteTemplate(
            id = "reading", title = c.readingTitle, subtitle = c.readingSub,
            format = NoteFormat.MARKDOWN, colorIndex = 3, tags = listOf(c.tagTemplate),
            content = c.readingBody,
        ),
    )

    return listOf(
        officeNote(NoteTemplate("word_meeting", c.meeting, c.meetingSub, NoteFormat.WORD, colorIndex = 3, tags = listOf("Word", c.tagTemplate)), meetingDoc),
        officeNote(NoteTemplate("word_plan", c.projectPlan, c.projectSub, NoteFormat.WORD, colorIndex = 3, tags = listOf("Word", c.tagTemplate)), planDoc),
        officeNote(NoteTemplate("word_weekly", c.weekly, c.weeklySub, NoteFormat.WORD, colorIndex = 4, tags = listOf("Word", c.tagTemplate)), weeklyDoc),
        officeNote(NoteTemplate("xlsx_budget", c.annualBudget, c.annualBudgetSub, NoteFormat.EXCEL, colorIndex = 2, tags = listOf("Excel", c.tagTemplate)), budgetDoc),
        officeNote(NoteTemplate("xlsx_expense", c.expenseTracker, c.expenseSub, NoteFormat.EXCEL, colorIndex = 2, tags = listOf("Excel", c.tagTemplate)), expenseDoc),
        officeNote(NoteTemplate("xlsx_attendance", c.attendance, c.attendanceSub, NoteFormat.EXCEL, colorIndex = 5, tags = listOf("Excel", c.tagTemplate)), attendanceDoc),
        officeNote(NoteTemplate("ppt_launch", c.launchDeck, c.launchSub, NoteFormat.POWERPOINT, colorIndex = 1, tags = listOf("PPT", c.tagTemplate)), deck(c.launchSlides, 0, true)),
        officeNote(NoteTemplate("ppt_review", c.reviewDeck, c.reviewSub, NoteFormat.POWERPOINT, colorIndex = 4, tags = listOf("PPT", c.tagTemplate)), deck(c.reviewSlides, 3, true)),
        officeNote(NoteTemplate("ppt_course", c.courseDeck, c.courseSub, NoteFormat.POWERPOINT, colorIndex = 2, tags = listOf("PPT", c.tagTemplate)), deck(c.courseSlides, 2, true)),
    ) + textTemplates
}
