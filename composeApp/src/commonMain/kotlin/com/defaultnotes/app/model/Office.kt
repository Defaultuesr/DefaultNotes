package com.defaultnotes.app.model

import kotlinx.serialization.Serializable

@Serializable
enum class ParagraphStyle(val label: String) {
    NORMAL("正文"),
    HEADING1("标题 1"),
    HEADING2("标题 2"),
    BULLET("项目符号"),
    NUMBERED("编号"),
}

@Serializable
data class DocBlock(
    val style: ParagraphStyle = ParagraphStyle.NORMAL,
    val text: String = "",
)

@Serializable
data class SheetData(
    val name: String = "Sheet1",
    val rows: List<List<String>> = emptyList(),
)

@Serializable
data class SlideData(
    val title: String = "",
    val body: String = "",
)

@Serializable
data class OfficeDocument(
    val blocks: List<DocBlock> = emptyList(),
    val sheets: List<SheetData> = emptyList(),
    val slides: List<SlideData> = emptyList(),
)

fun defaultOfficeDocument(format: NoteFormat): OfficeDocument = when (format) {
    NoteFormat.WORD -> OfficeDocument(
        blocks = listOf(
            DocBlock(ParagraphStyle.HEADING1, "文档标题"),
            DocBlock(ParagraphStyle.NORMAL, ""),
        ),
    )

    NoteFormat.EXCEL -> OfficeDocument(
        sheets = listOf(
            SheetData(
                name = "Sheet1",
                rows = List(10) { List(6) { "" } },
            ),
        ),
    )

    NoteFormat.POWERPOINT -> OfficeDocument(
        slides = listOf(
            SlideData(
                title = "演示标题",
                body = "第一点\n第二点",
            ),
        ),
    )

    else -> OfficeDocument()
}

/** Keeps every office document in a shape the editors can rely on. */
fun normalizeOfficeDocument(format: NoteFormat, document: OfficeDocument): OfficeDocument = when (format) {
    NoteFormat.WORD -> OfficeDocument(
        blocks = document.blocks.ifEmpty { listOf(DocBlock(ParagraphStyle.NORMAL, "")) },
    )

    NoteFormat.EXCEL -> {
        val sheets = document.sheets.ifEmpty { listOf(SheetData("Sheet1", listOf(listOf("")))) }
            .mapIndexed { index, sheet ->
                val rows = sheet.rows.ifEmpty { listOf(listOf("")) }
                val columns = rows.maxOf { it.size }.coerceAtLeast(1)
                SheetData(
                    name = sheet.name.ifBlank { "Sheet${index + 1}" },
                    rows = rows.map { row -> List(columns) { row.getOrElse(it) { "" } } },
                )
            }
        OfficeDocument(sheets = sheets)
    }

    NoteFormat.POWERPOINT -> OfficeDocument(
        slides = document.slides.ifEmpty { listOf(SlideData()) },
    )

    else -> document
}

fun officeToPlainText(format: NoteFormat, document: OfficeDocument): String = when (format) {
    NoteFormat.WORD -> document.blocks.joinToString("\n") { block ->
        when (block.style) {
            ParagraphStyle.HEADING1 -> "# ${block.text}"
            ParagraphStyle.HEADING2 -> "## ${block.text}"
            ParagraphStyle.BULLET -> "• ${block.text}"
            ParagraphStyle.NUMBERED -> "1. ${block.text}"
            ParagraphStyle.NORMAL -> block.text
        }
    }.trim()

    NoteFormat.EXCEL -> document.sheets.joinToString("\n\n") { sheet ->
        "【${sheet.name}】\n" + sheet.rows
            .filter { row -> row.any { it.isNotBlank() } }
            .joinToString("\n") { row -> row.joinToString("\t") }
    }.trim()

    NoteFormat.POWERPOINT -> document.slides.mapIndexed { index, slide ->
        val body = slide.body.trim().lines().filter { it.isNotBlank() }
            .joinToString("\n") { "• $it" }
        "第 ${index + 1} 页：${slide.title.ifBlank { "未命名幻灯片" }}" +
            if (body.isNotEmpty()) "\n$body" else ""
    }.joinToString("\n\n").trim()

    else -> ""
}

fun officeSummary(format: NoteFormat, document: OfficeDocument): String = when (format) {
    NoteFormat.WORD -> {
        val text = document.blocks.map { it.text.trim() }.filter { it.isNotEmpty() }.joinToString(" ")
        if (text.isEmpty()) "空白文档，点击开始编辑" else text
    }

    NoteFormat.EXCEL -> {
        val sheet = document.sheets.firstOrNull()
        if (sheet == null) {
            "空白表格"
        } else {
            val filled = sheet.rows.sumOf { row -> row.count { it.isNotBlank() } }
            val cols = sheet.rows.maxOfOrNull { it.size } ?: 0
            "工作表 ${sheet.name} · ${sheet.rows.size} 行 × $cols 列 · $filled 个已填写单元格"
        }
    }

    NoteFormat.POWERPOINT -> {
        val first = document.slides.firstOrNull()
        val preview = first?.let { listOf(it.title) + it.body.lines() }
            ?.map { it.trim() }?.filter { it.isNotEmpty() }?.joinToString(" ").orEmpty()
        "${document.slides.size} 页幻灯片" + if (preview.isNotEmpty()) " · $preview" else ""
    }

    else -> ""
}

fun csvEscapeCell(value: String): String {
    return if (value.any { it == ',' || it == '"' || it == '\n' || it == '\r' }) {
        "\"${value.replace("\"", "\"\"")}\""
    } else {
        value
    }
}

fun officeToCsv(document: OfficeDocument): String = document.sheets.joinToString("\n\n") { sheet ->
    sheet.rows
        .filter { row -> row.any { it.isNotBlank() } }
        .joinToString("\n") { row -> row.joinToString(",") { csvEscapeCell(it) } }
}.trim()

fun parseDelimitedTable(text: String): List<List<String>> {
    val normalized = text.replace("\r\n", "\n").trimEnd('\n', '\r')
    if (normalized.isEmpty()) return emptyList()
    val separator = if (normalized.contains('\t')) '\t' else ','
    return normalized.lines().map { line -> line.split(separator).map { it.trim() } }
}
