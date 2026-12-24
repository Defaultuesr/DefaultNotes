package com.defaultnotes.app.model

data class ImportedOffice(
    val format: NoteFormat,
    val title: String,
    val document: OfficeDocument,
)

private const val XML_HEADER = "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
private const val NS_W = "http://schemas.openxmlformats.org/wordprocessingml/2006/main"
private const val NS_R = "http://schemas.openxmlformats.org/officeDocument/2006/relationships"
private const val NS_REL = "http://schemas.openxmlformats.org/package/2006/relationships"
private const val NS_CT = "http://schemas.openxmlformats.org/package/2006/content-types"
private const val REL_OFFICE = "http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument"
private const val REL_CORE = "http://schemas.openxmlformats.org/package/2006/relationships/metadata/core-properties"
private const val REL_APP = "http://schemas.openxmlformats.org/officeDocument/2006/relationships/extended-properties"
private const val REL_SLIDE = "http://schemas.openxmlformats.org/officeDocument/2006/relationships/slide"
private const val REL_LAYOUT = "http://schemas.openxmlformats.org/officeDocument/2006/relationships/slideLayout"
private const val REL_MASTER = "http://schemas.openxmlformats.org/officeDocument/2006/relationships/slideMaster"
private const val REL_THEME = "http://schemas.openxmlformats.org/officeDocument/2006/relationships/theme"

private const val CT_WORD = "application/vnd.openxmlformats-officedocument.wordprocessingml.document.main+xml"
private const val CT_STYLES = "application/vnd.openxmlformats-officedocument.wordprocessingml.styles+xml"
private const val CT_NUMBERING = "application/vnd.openxmlformats-officedocument.wordprocessingml.numbering+xml"
private const val CT_SHEET = "application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"
private const val CT_SST = "application/vnd.openxmlformats-officedocument.spreadsheetml.sharedStrings+xml"
private const val CT_XL_STYLES = "application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml"
private const val CT_WORKBOOK = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml"
private const val CT_PRES = "application/vnd.openxmlformats-officedocument.presentationml.presentation.main+xml"
private const val CT_SLIDE = "application/vnd.openxmlformats-officedocument.presentationml.slide+xml"
private const val CT_LAYOUT = "application/vnd.openxmlformats-officedocument.presentationml.slideLayout+xml"
private const val CT_MASTER = "application/vnd.openxmlformats-officedocument.presentationml.slideMaster+xml"
private const val CT_THEME = "application/vnd.openxmlformats-officedocument.theme+xml"
private const val CT_PRES_PROPS = "application/vnd.openxmlformats-officedocument.presentationml.presProps+xml"
private const val CT_VIEW_PROPS = "application/vnd.openxmlformats-officedocument.presentationml.viewProps+xml"
private const val CT_TABLE_STYLES = "application/vnd.openxmlformats-officedocument.presentationml.tableStyles+xml"
private const val CT_CORE = "application/vnd.openxmlformats-package.core-properties+xml"
private const val CT_APP = "application/vnd.openxmlformats-officedocument.extended-properties+xml"

private val DotAll = setOf(RegexOption.DOT_MATCHES_ALL)

fun officeFileName(title: String, format: NoteFormat): String {
    var base = title.trim()
    val suffix = ".${format.extension}"
    if (base.endsWith(suffix, ignoreCase = true)) base = base.dropLast(suffix.length)
    base = base.replace(Regex("""[\\/:*?"<>|]"""), "_").trim().trim('.').take(60)
    if (base.isEmpty()) base = "未命名"
    return base + suffix
}

fun exportOffice(format: NoteFormat, title: String, document: OfficeDocument): ByteArray {
    val normalized = normalizeOfficeDocument(format, document)
    return when (format) {
        NoteFormat.WORD -> exportDocx(title, normalized)
        NoteFormat.EXCEL -> exportXlsx(title, normalized)
        NoteFormat.POWERPOINT -> exportPptx(title, normalized)
        else -> throw IllegalArgumentException("不支持的 Office 格式")
    }
}

/** Imports .docx/.xlsx/.pptx as well as .csv / .tsv tables into an Excel document. */
fun importOfficeOrCsv(fileName: String, bytes: ByteArray): ImportedOffice {
    val ext = fileName.substringAfterLast('.', "").lowercase()
    if (ext == "csv" || ext == "tsv" || ext == "txt" && !bytes.startsWithZipMagic()) {
        val text = bytes.decodeToString().removePrefix("\uFEFF")
        val rows = parseCsvText(text).ifEmpty { throw IllegalArgumentException("CSV 文件为空") }
        val baseTitle = fileName.substringBeforeLast('.').trim().ifEmpty { "导入表格" }
        val doc = normalizeOfficeDocument(
            NoteFormat.EXCEL,
            OfficeDocument(sheets = listOf(SheetData(name = "Sheet1", rows = rows))),
        )
        return ImportedOffice(NoteFormat.EXCEL, baseTitle, doc)
    }
    return importOffice(fileName, bytes)
}

private fun ByteArray.startsWithZipMagic(): Boolean =
    size >= 4 && this[0] == 0x50.toByte() && this[1] == 0x4B.toByte()

fun importOffice(fileName: String, bytes: ByteArray): ImportedOffice {
    val entries = ZipCodec.read(bytes)
    val format = when {
        "word/document.xml" in entries -> NoteFormat.WORD
        "xl/workbook.xml" in entries -> NoteFormat.EXCEL
        "ppt/presentation.xml" in entries -> NoteFormat.POWERPOINT
        else -> when (fileName.substringAfterLast('.', "").lowercase()) {
            "docx" -> NoteFormat.WORD
            "xlsx" -> NoteFormat.EXCEL
            "pptx" -> NoteFormat.POWERPOINT
            else -> throw IllegalArgumentException("仅支持 .docx / .xlsx / .pptx / .csv 文件")
        }
    }
    val fallbackTitle = fileName.substringBeforeLast('.').trim().ifEmpty { "导入的文档" }
    val coreTitle = parseCoreTitle(entries)
    return when (format) {
        NoteFormat.WORD -> parseDocx(entries, coreTitle ?: fallbackTitle)
        NoteFormat.EXCEL -> parseXlsx(entries, coreTitle ?: fallbackTitle)
        NoteFormat.POWERPOINT -> parsePptx(entries, coreTitle ?: fallbackTitle)
        else -> throw IllegalArgumentException("不支持的 Office 格式")
    }
}

// ---------------------------------------------------------------------------
// Shared helpers
// ---------------------------------------------------------------------------

private fun xmlEscape(text: String): String = buildString(text.length + 16) {
    text.forEach { ch ->
        when (ch) {
            '&' -> append("&amp;")
            '<' -> append("&lt;")
            '>' -> append("&gt;")
            '"' -> append("&quot;")
            '\'' -> append("&apos;")
            else -> append(ch)
        }
    }
}

private fun xmlUnescape(text: String): String {
    if ('&' !in text) return text
    var value = text
    value = Regex("&#x([0-9a-fA-F]+);").replace(value) { match ->
        val code = match.groupValues[1].toIntOrNull(16)
        if (code != null && code in 0..0x10FFFF) codePointToString(code) else match.value
    }
    value = Regex("&#([0-9]+);").replace(value) { match ->
        val code = match.groupValues[1].toIntOrNull()
        if (code != null && code in 0..0x10FFFF) codePointToString(code) else match.value
    }
    return value
        .replace("&lt;", "<")
        .replace("&gt;", ">")
        .replace("&quot;", "\"")
        .replace("&apos;", "'")
        .replace("&amp;", "&")
}

private fun codePointToString(code: Int): String = if (code <= 0xFFFF) {
    code.toChar().toString()
} else {
    val value = code - 0x10000
    charArrayOf((0xD800 + (value shr 10)).toChar(), (0xDC00 + (value and 0x3FF)).toChar()).concatToString()
}

private fun attr(tag: String, name: String): String? =
    Regex("(?<![\\w:])${Regex.escape(name)}=\"([^\"]*)\"").find(tag)?.groupValues?.get(1)

private fun relsXml(items: List<Triple<String, String, String>>): String = buildString {
    append(XML_HEADER).append("<Relationships xmlns=\"").append(NS_REL).append("\">")
    items.forEach { (id, type, target) ->
        append("<Relationship Id=\"").append(id).append("\" Type=\"").append(type)
            .append("\" Target=\"").append(target).append("\"/>")
    }
    append("</Relationships>")
}

private data class Relationship(val id: String, val type: String, val target: String)

private fun parseRelationships(xml: String?): List<Relationship> {
    if (xml == null) return emptyList()
    return Regex("<Relationship\\b[^>]*/>").findAll(xml).mapNotNull { match ->
        val tag = match.value
        val id = attr(tag, "Id") ?: return@mapNotNull null
        val target = attr(tag, "Target") ?: return@mapNotNull null
        Relationship(id = id, type = attr(tag, "Type").orEmpty(), target = target)
    }.toList()
}

private fun resolvePart(baseDir: String, target: String): String {
    val normalized = target.replace('\\', '/')
    val parts = if (normalized.startsWith("/")) {
        normalized.trimStart('/').split('/')
    } else {
        (baseDir.trim('/') + "/" + normalized).split('/')
    }
    val stack = mutableListOf<String>()
    parts.forEach { part ->
        when (part) {
            "", "." -> Unit
            ".." -> if (stack.isNotEmpty()) stack.removeAt(stack.lastIndex)
            else -> stack.add(part)
        }
    }
    return stack.joinToString("/")
}

private fun relsPathFor(part: String): String {
    val index = part.lastIndexOf('/')
    return if (index < 0) "_rels/$part.rels" else part.substring(0, index) + "/_rels/" + part.substring(index + 1) + ".rels"
}

private fun parseCoreTitle(entries: Map<String, ByteArray>): String? {
    val xml = entries["docProps/core.xml"]?.decodeToString() ?: return null
    val title = Regex("<dc:title[^>]*>(.*?)</dc:title>", DotAll).find(xml)?.groupValues?.get(1)
    return title?.let { xmlUnescape(it).trim() }?.takeIf { it.isNotEmpty() }
}

private fun coreXml(title: String): String = buildString {
    append(XML_HEADER)
    append("<cp:coreProperties xmlns:cp=\"http://schemas.openxmlformats.org/package/2006/metadata/core-properties\" ")
    append("xmlns:dc=\"http://purl.org/dc/elements/1.1/\" xmlns:dcterms=\"http://purl.org/dc/terms/\" ")
    append("xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\">")
    append("<dc:title>").append(xmlEscape(title)).append("</dc:title>")
    append("<dc:creator>DefaultNotes</dc:creator><cp:lastModifiedBy>DefaultNotes</cp:lastModifiedBy>")
    append("</cp:coreProperties>")
}

private fun appXml(application: String): String = buildString {
    append(XML_HEADER)
    append("<Properties xmlns=\"http://schemas.openxmlformats.org/officeDocument/2006/extended-properties\" ")
    append("xmlns:vt=\"http://schemas.openxmlformats.org/officeDocument/2006/docPropsVTypes\">")
    append("<Application>").append(application).append("</Application><AppVersion>1.3</AppVersion>")
    append("</Properties>")
}

private fun rootRels(mainPart: String): String = relsXml(
    listOf(
        Triple("rId1", REL_OFFICE, mainPart),
        Triple("rId2", REL_CORE, "docProps/core.xml"),
        Triple("rId3", REL_APP, "docProps/app.xml"),
    ),
)

private fun contentTypes(overrides: List<Pair<String, String>>): String = buildString {
    append(XML_HEADER).append("<Types xmlns=\"").append(NS_CT).append("\">")
    append("<Default Extension=\"rels\" ContentType=\"application/vnd.openxmlformats-package.relationships+xml\"/>")
    append("<Default Extension=\"xml\" ContentType=\"application/xml\"/>")
    overrides.forEach { (part, type) ->
        append("<Override PartName=\"").append(part).append("\" ContentType=\"").append(type).append("\"/>")
    }
    append("</Types>")
}

private fun columnName(index: Int): String {
    var value = index + 1
    val builder = StringBuilder()
    while (value > 0) {
        val remainder = (value - 1) % 26
        builder.append(('A' + remainder))
        value = (value - 1) / 26
    }
    return builder.reverse().toString()
}

private fun columnIndex(ref: String): Int {
    var value = 0
    for (ch in ref) {
        when (ch) {
            in 'A'..'Z' -> value = value * 26 + (ch - 'A' + 1)
            in 'a'..'z' -> value = value * 26 + (ch - 'a' + 1)
            else -> break
        }
    }
    return (value - 1).coerceAtLeast(0)
}

// ---------------------------------------------------------------------------
// Word (.docx)
// ---------------------------------------------------------------------------

private fun exportDocx(title: String, document: OfficeDocument): ByteArray {
    val entries = listOf(
        ZipEntry(
            "[Content_Types].xml",
            contentTypes(
                listOf(
                    "/word/document.xml" to CT_WORD,
                    "/word/styles.xml" to CT_STYLES,
                    "/word/numbering.xml" to CT_NUMBERING,
                    "/docProps/core.xml" to CT_CORE,
                    "/docProps/app.xml" to CT_APP,
                ),
            ).encodeToByteArray(),
        ),
        ZipEntry("_rels/.rels", rootRels("word/document.xml").encodeToByteArray()),
        ZipEntry("word/document.xml", docxDocumentXml(document).encodeToByteArray()),
        ZipEntry(
            "word/_rels/document.xml.rels",
            relsXml(
                listOf(
                    Triple("rId1", "$NS_R/styles", "styles.xml"),
                    Triple("rId2", "$NS_R/numbering", "numbering.xml"),
                ),
            ).encodeToByteArray(),
        ),
        ZipEntry("word/styles.xml", docxStylesXml().encodeToByteArray()),
        ZipEntry("word/numbering.xml", docxNumberingXml().encodeToByteArray()),
        ZipEntry("docProps/core.xml", coreXml(title).encodeToByteArray()),
        ZipEntry("docProps/app.xml", appXml("DefaultNotes Word").encodeToByteArray()),
    )
    return ZipCodec.write(entries)
}

private fun docxDocumentXml(document: OfficeDocument): String = buildString {
    append(XML_HEADER)
    append("<w:document xmlns:w=\"").append(NS_W).append("\" xmlns:r=\"").append(NS_R).append("\"><w:body>")
    document.blocks.forEach { block -> append(docxParagraph(block)) }
    append("<w:sectPr><w:pgSz w:w=\"11906\" w:h=\"16838\"/>")
    append("<w:pgMar w:top=\"1440\" w:right=\"1440\" w:bottom=\"1440\" w:left=\"1440\" w:header=\"720\" w:footer=\"720\" w:gutter=\"0\"/>")
    append("</w:sectPr></w:body></w:document>")
}

private fun docxParagraph(block: DocBlock): String {
    val stylePr = when (block.style) {
        ParagraphStyle.NORMAL -> ""
        ParagraphStyle.HEADING1 -> "<w:pStyle w:val=\"Heading1\"/>"
        ParagraphStyle.HEADING2 -> "<w:pStyle w:val=\"Heading2\"/>"
        ParagraphStyle.BULLET -> "<w:pStyle w:val=\"ListParagraph\"/><w:numPr><w:ilvl w:val=\"0\"/><w:numId w:val=\"1\"/></w:numPr>"
        ParagraphStyle.NUMBERED -> "<w:pStyle w:val=\"ListParagraph\"/><w:numPr><w:ilvl w:val=\"0\"/><w:numId w:val=\"2\"/></w:numPr>"
    }
    val alignPr = when (block.align) {
        1 -> "<w:jc w:val=\"center\"/>"
        2 -> "<w:jc w:val=\"right\"/>"
        else -> ""
    }
    val inner = stylePr + alignPr
    val properties = if (inner.isEmpty()) "" else "<w:pPr>$inner</w:pPr>"
    return "<w:p>$properties${docxRuns(block.text)}</w:p>"
}

private fun docxRuns(text: String): String {
    if (text.isEmpty()) return ""
    return buildString {
        text.split('\n').forEachIndexed { index, line ->
            if (index > 0) append("<w:r><w:br/></w:r>")
            if (line.isNotEmpty()) {
                append("<w:r><w:t xml:space=\"preserve\">").append(xmlEscape(line)).append("</w:t></w:r>")
            }
        }
    }
}

private fun docxStylesXml(): String = buildString {
    append(XML_HEADER)
    append("<w:styles xmlns:w=\"").append(NS_W).append("\">")
    append("<w:docDefaults><w:rPrDefault><w:rPr>")
    append("<w:rFonts w:ascii=\"Calibri\" w:hAnsi=\"Calibri\" w:eastAsia=\"Microsoft YaHei\" w:cs=\"Calibri\"/>")
    append("<w:sz w:val=\"22\"/><w:szCs w:val=\"22\"/><w:lang w:val=\"en-US\" w:eastAsia=\"zh-CN\"/>")
    append("</w:rPr></w:rPrDefault><w:pPrDefault><w:pPr><w:spacing w:after=\"160\" w:line=\"300\" w:lineRule=\"auto\"/></w:pPr></w:pPrDefault></w:docDefaults>")
    append("<w:style w:type=\"paragraph\" w:default=\"1\" w:styleId=\"Normal\"><w:name w:val=\"Normal\"/><w:qFormat/></w:style>")
    append("<w:style w:type=\"paragraph\" w:styleId=\"Heading1\"><w:name w:val=\"heading 1\"/><w:basedOn w:val=\"Normal\"/><w:next w:val=\"Normal\"/><w:qFormat/>")
    append("<w:pPr><w:keepNext/><w:spacing w:before=\"280\" w:after=\"140\"/><w:outlineLvl w:val=\"0\"/></w:pPr>")
    append("<w:rPr><w:b/><w:bCs/><w:sz w:val=\"36\"/><w:szCs w:val=\"36\"/></w:rPr></w:style>")
    append("<w:style w:type=\"paragraph\" w:styleId=\"Heading2\"><w:name w:val=\"heading 2\"/><w:basedOn w:val=\"Normal\"/><w:next w:val=\"Normal\"/><w:qFormat/>")
    append("<w:pPr><w:keepNext/><w:spacing w:before=\"220\" w:after=\"100\"/><w:outlineLvl w:val=\"1\"/></w:pPr>")
    append("<w:rPr><w:b/><w:bCs/><w:sz w:val=\"28\"/><w:szCs w:val=\"28\"/></w:rPr></w:style>")
    append("<w:style w:type=\"paragraph\" w:styleId=\"ListParagraph\"><w:name w:val=\"List Paragraph\"/><w:basedOn w:val=\"Normal\"/><w:qFormat/>")
    append("<w:pPr><w:ind w:left=\"720\"/></w:pPr></w:style>")
    append("</w:styles>")
}

private fun docxNumberingXml(): String = buildString {
    append(XML_HEADER)
    append("<w:numbering xmlns:w=\"").append(NS_W).append("\">")
    append("<w:abstractNum w:abstractNumId=\"0\"><w:multiLevelType w:val=\"hybridMultilevel\"/>")
    append("<w:lvl w:ilvl=\"0\"><w:start w:val=\"1\"/><w:numFmt w:val=\"bullet\"/><w:lvlText w:val=\"•\"/><w:lvlJc w:val=\"left\"/>")
    append("<w:pPr><w:ind w:left=\"720\" w:hanging=\"360\"/></w:pPr></w:lvl></w:abstractNum>")
    append("<w:abstractNum w:abstractNumId=\"1\"><w:multiLevelType w:val=\"hybridMultilevel\"/>")
    append("<w:lvl w:ilvl=\"0\"><w:start w:val=\"1\"/><w:numFmt w:val=\"decimal\"/><w:lvlText w:val=\"%1.\"/><w:lvlJc w:val=\"left\"/>")
    append("<w:pPr><w:ind w:left=\"720\" w:hanging=\"360\"/></w:pPr></w:lvl></w:abstractNum>")
    append("<w:num w:numId=\"1\"><w:abstractNumId w:val=\"0\"/></w:num>")
    append("<w:num w:numId=\"2\"><w:abstractNumId w:val=\"1\"/></w:num>")
    append("</w:numbering>")
}

private fun parseDocx(entries: Map<String, ByteArray>, fallbackTitle: String): ImportedOffice {
    val xml = entries["word/document.xml"]?.decodeToString()
        ?: throw IllegalArgumentException("不是有效的 Word 文档")
    val numbering = parseDocxNumbering(entries["word/numbering.xml"]?.decodeToString())
    val styleNumIds = parseDocxStyleNumIds(entries["word/styles.xml"]?.decodeToString())
    val body = Regex("<w:body[^>]*>(.*)</w:body>", DotAll).find(xml)?.groupValues?.get(1) ?: xml
    val blocks = mutableListOf<DocBlock>()
    Regex("<w:p(?:\\s[^>]*)?/>|<w:p(?:\\s[^>]*)?>.*?</w:p>", DotAll).findAll(body).forEach { match ->
        val paragraph = match.value
        val styleId = Regex("<w:pStyle\\b[^>]*\\bw:val=\"([^\"]+)\"").find(paragraph)?.groupValues?.get(1)?.lowercase()
        val directNumId = Regex("<w:numId\\b[^>]*\\bw:val=\"([^\"]+)\"").find(paragraph)?.groupValues?.get(1)
        val numId = directNumId ?: styleId?.let { styleNumIds[it] }
        val style = when {
            styleId != null && (styleId.contains("heading1") || styleId == "1" || styleId == "title") -> ParagraphStyle.HEADING1
            styleId != null && (styleId.contains("heading2") || styleId == "2" || styleId == "subtitle") -> ParagraphStyle.HEADING2
            numId != null && numId != "0" -> {
                val format = numbering[numId]?.lowercase().orEmpty()
                if (format.contains("bullet")) ParagraphStyle.BULLET else ParagraphStyle.NUMBERED
            }
            styleId != null && (styleId.contains("bullet") || styleId == "listbullet") -> ParagraphStyle.BULLET
            styleId != null && (styleId.contains("number") || styleId == "listnumber") -> ParagraphStyle.NUMBERED
            else -> ParagraphStyle.NORMAL
        }
        val text = buildString {
            Regex("<w:t\\b[^>]*>(.*?)</w:t>|<w:tab\\s*/>|<w:br\\b[^>]*/>", DotAll).findAll(paragraph).forEach { token ->
                val value = token.value
                when {
                    value.startsWith("<w:t") -> append(xmlUnescape(token.groupValues[1]))
                    value.startsWith("<w:tab") -> append('\t')
                    else -> append('\n')
                }
            }
        }
        val jc = Regex("<w:jc\\b[^>]*\\bw:val=\"([^\"]+)\"").find(paragraph)?.groupValues?.get(1)?.lowercase()
        val align = when (jc) {
            "center" -> 1
            "right", "end" -> 2
            else -> 0
        }
        if (text.isNotBlank() || style != ParagraphStyle.NORMAL) {
            blocks += DocBlock(style = style, text = text.trim(), align = align)
        }
    }
    val document = normalizeOfficeDocument(NoteFormat.WORD, OfficeDocument(blocks = blocks))
    val title = parseCoreTitle(entries) ?: fallbackTitle
    return ImportedOffice(NoteFormat.WORD, title, document)
}

private fun parseDocxStyleNumIds(xml: String?): Map<String, String> {
    if (xml == null) return emptyMap()
    val map = HashMap<String, String>()
    Regex("<w:style\\b[^>]*\\bw:styleId=\"([^\"]+)\"[^>]*>(.*?)</w:style>", DotAll).findAll(xml).forEach { match ->
        val numId = Regex("<w:numId\\b[^>]*\\bw:val=\"([^\"]+)\"").find(match.groupValues[2])?.groupValues?.get(1)
        if (numId != null) map[match.groupValues[1]] = numId
        // Some producers use pStyle inside w:numPr or style name fallback handled elsewhere.
    }
    return map
}

private fun parseDocxNumbering(xml: String?): Map<String, String> {
    if (xml == null) return emptyMap()
    val abstractFormats = HashMap<String, String>()
    Regex("<w:abstractNum\\b[^>]*\\bw:abstractNumId=\"([^\"]+)\"[^>]*>(.*?)</w:abstractNum>", DotAll).findAll(xml).forEach { match ->
        val body = match.groupValues[2]
        val level = Regex("<w:lvl\\b[^>]*\\bw:ilvl=\"0\"[^>]*>(.*?)</w:lvl>", DotAll).find(body)?.groupValues?.get(1) ?: body
        val format = Regex("<w:numFmt\\b[^>]*\\bw:val=\"([^\"]+)\"").find(level)?.groupValues?.get(1) ?: "bullet"
        abstractFormats[match.groupValues[1]] = format
    }
    val formats = HashMap<String, String>()
    Regex("<w:num\\b[^>]*\\bw:numId=\"([^\"]+)\"[^>]*>(.*?)</w:num>", DotAll).findAll(xml).forEach { match ->
        val abstractId = Regex("<w:abstractNumId\\b[^>]*\\bw:val=\"([^\"]+)\"").find(match.groupValues[2])?.groupValues?.get(1)
        if (abstractId != null) abstractFormats[abstractId]?.let { formats[match.groupValues[1]] = it }
    }
    return formats
}

// ---------------------------------------------------------------------------
// Excel (.xlsx)
// ---------------------------------------------------------------------------

private fun sanitizeSheetName(name: String, index: Int): String {
    var value = name.replace(Regex("""[\[\]:*?/\\]"""), " ").trim().trim('\'').take(31).trim()
    if (value.isEmpty()) value = "Sheet${index + 1}"
    return value
}

private fun isNumericCell(value: String): Boolean {
    if (value.isEmpty() || value.length > 15) return false
    if (!Regex("^-?(0|[1-9]\\d*)(\\.\\d+)?$").matches(value)) return false
    return value.toDoubleOrNull() != null
}

private fun exportXlsx(title: String, document: OfficeDocument): ByteArray {
    val sheets = document.sheets.ifEmpty { listOf(SheetData("Sheet1", listOf(listOf("")))) }
        .mapIndexed { index, sheet -> sheet.copy(name = sanitizeSheetName(sheet.name, index)) }
        .let { list ->
            // Sheet names must be unique (case-insensitive) for Excel.
            val used = HashSet<String>()
            list.mapIndexed { index, sheet ->
                var name = sheet.name
                var suffix = 2
                while (!used.add(name.lowercase())) {
                    val base = sheet.name.take(28)
                    name = "${base}_${suffix++}"
                }
                sheet.copy(name = name)
            }
        }
    val entries = mutableListOf<ZipEntry>()
    val overrides = mutableListOf(
        "/xl/workbook.xml" to CT_WORKBOOK,
        "/xl/styles.xml" to CT_XL_STYLES,
        "/docProps/core.xml" to CT_CORE,
        "/docProps/app.xml" to CT_APP,
    )
    val relItems = mutableListOf<Triple<String, String, String>>()
    val sheetRefs = StringBuilder()
    sheets.forEachIndexed { index, sheet ->
        val number = index + 1
        overrides += "/xl/worksheets/sheet$number.xml" to CT_SHEET
        relItems += Triple("rId$number", "$NS_R/worksheet", "worksheets/sheet$number.xml")
        sheetRefs.append("<sheet name=\"").append(xmlEscape(sheet.name)).append("\" sheetId=\"")
            .append(number).append("\" r:id=\"rId").append(number).append("\"/>")
        entries += ZipEntry("xl/worksheets/sheet$number.xml", xlsxSheetXml(sheet).encodeToByteArray())
    }
    relItems += Triple("rId${sheets.size + 1}", "$NS_R/styles", "styles.xml")
    entries += ZipEntry("[Content_Types].xml", contentTypes(overrides).encodeToByteArray())
    entries += ZipEntry("_rels/.rels", rootRels("xl/workbook.xml").encodeToByteArray())
    entries += ZipEntry(
        "xl/workbook.xml",
        buildString {
            append(XML_HEADER).append("<workbook xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\" xmlns:r=\"")
            append(NS_R).append("\"><bookViews><workbookView xWindow=\"0\" yWindow=\"0\" windowWidth=\"24000\" windowHeight=\"12000\"/></bookViews>")
            append("<sheets>").append(sheetRefs).append("</sheets><calcPr fullCalcOnLoad=\"1\"/></workbook>")
        }.encodeToByteArray(),
    )
    entries += ZipEntry("xl/_rels/workbook.xml.rels", relsXml(relItems).encodeToByteArray())
    entries += ZipEntry("xl/styles.xml", xlsxStylesXml().encodeToByteArray())
    entries += ZipEntry("docProps/core.xml", coreXml(title).encodeToByteArray())
    entries += ZipEntry("docProps/app.xml", appXml("DefaultNotes Excel").encodeToByteArray())
    return ZipCodec.write(entries)
}

private fun xlsxSheetXml(sheet: SheetData): String = buildString {
    append(XML_HEADER)
    append("<worksheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\">")
    var maxRow = 0
    var maxCol = 0
    sheet.rows.forEachIndexed { rowIndex, row ->
        row.forEachIndexed { colIndex, value ->
            if (value.isNotEmpty()) {
                maxRow = maxOf(maxRow, rowIndex + 1)
                maxCol = maxOf(maxCol, colIndex + 1)
            }
        }
    }
    val dimension = if (maxRow == 0 || maxCol == 0) "A1" else "A1:${columnName(maxCol - 1)}$maxRow"
    append("<dimension ref=\"").append(dimension).append("\"/>")
    append("<sheetViews><sheetView workbookViewId=\"0\"/></sheetViews><sheetFormatPr defaultRowHeight=\"15\"/><sheetData>")
    val evaluated = evaluatedSheetValues(sheet)
    sheet.rows.forEachIndexed { rowIndex, row ->
        if (row.any { it.isNotEmpty() }) {
            append("<row r=\"").append(rowIndex + 1).append("\">")
            row.forEachIndexed { colIndex, value ->
                if (value.isNotEmpty()) {
                    val ref = columnName(colIndex) + (rowIndex + 1)
                    val trimmed = value.trim()
                    if (trimmed.startsWith("=") && trimmed.length > 1) {
                        val cached = evaluated.rows.getOrNull(rowIndex)?.getOrNull(colIndex).orEmpty()
                        val typeAttr = when {
                            cached.startsWith("#") -> " t=\"e\""
                            isNumericCell(cached) -> ""
                            else -> " t=\"str\""
                        }
                        append("<c r=\"").append(ref).append("\"").append(typeAttr).append("><f>")
                            .append(xmlEscape(trimmed.substring(1))).append("</f><v>")
                            .append(xmlEscape(cached)).append("</v></c>")
                    } else if (isNumericCell(value)) {
                        append("<c r=\"").append(ref).append("\"><v>").append(value).append("</v></c>")
                    } else {
                        append("<c r=\"").append(ref).append("\" t=\"inlineStr\"><is><t xml:space=\"preserve\">")
                            .append(xmlEscape(value)).append("</t></is></c>")
                    }
                }
            }
            append("</row>")
        }
    }
    append("</sheetData></worksheet>")
}

private fun xlsxStylesXml(): String = buildString {
    append(XML_HEADER)
    append("<styleSheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\">")
    append("<fonts count=\"1\"><font><sz val=\"11\"/><name val=\"Calibri\"/></font></fonts>")
    append("<fills count=\"2\"><fill><patternFill patternType=\"none\"/></fill><fill><patternFill patternType=\"gray125\"/></fill></fills>")
    append("<borders count=\"1\"><border><left/><right/><top/><bottom/><diagonal/></border></borders>")
    append("<cellStyleXfs count=\"1\"><xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"0\"/></cellStyleXfs>")
    append("<cellXfs count=\"1\"><xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"0\" xfId=\"0\"/></cellXfs>")
    append("<cellStyles count=\"1\"><cellStyle name=\"Normal\" xfId=\"0\" builtinId=\"0\"/></cellStyles>")
    append("</styleSheet>")
}

private fun parseXlsx(entries: Map<String, ByteArray>, fallbackTitle: String): ImportedOffice {
    val workbook = entries["xl/workbook.xml"]?.decodeToString()
        ?: throw IllegalArgumentException("不是有效的 Excel 工作簿")
    val rels = parseRelationships(entries["xl/_rels/workbook.xml.rels"]?.decodeToString())
        .associateBy { it.id }
    val shared = parseSharedStrings(entries["xl/sharedStrings.xml"]?.decodeToString())
    val sheets = mutableListOf<SheetData>()
    Regex("<sheet\\b[^>]*/>|<sheet\\b[^>]*>.*?</sheet>", DotAll).findAll(workbook).forEach { match ->
        val tag = match.value
        val name = xmlUnescape(attr(tag, "name") ?: "Sheet")
        val relId = attr(tag, "r:id") ?: return@forEach
        val target = rels[relId]?.target ?: return@forEach
        val sheetXml = entries[resolvePart("xl", target)]?.decodeToString() ?: return@forEach
        sheets += SheetData(name = name, rows = parseSheetXml(sheetXml, shared))
    }
    if (sheets.isEmpty()) {
        entries.filterKeys { Regex("^xl/worksheets/sheet\\d+\\.xml$").matches(it) }
            .toList()
            .sortedBy { (key, _) -> key.substringAfterLast('/').filter(Char::isDigit).toIntOrNull() ?: 0 }
            .forEachIndexed { index, entry ->
                sheets += SheetData("Sheet${index + 1}", parseSheetXml(entry.second.decodeToString(), shared))
            }
    }
    val document = normalizeOfficeDocument(NoteFormat.EXCEL, OfficeDocument(sheets = sheets))
    return ImportedOffice(NoteFormat.EXCEL, parseCoreTitle(entries) ?: fallbackTitle, document)
}

private fun parseSharedStrings(xml: String?): List<String> {
    if (xml == null) return emptyList()
    val cleaned = Regex("<rPh\\b.*?</rPh>", DotAll).replace(xml, "")
    return Regex("<si\\b[^>]*>(.*?)</si>", DotAll).findAll(cleaned).map { match ->
        Regex("<t\\b[^>]*>(.*?)</t>", DotAll).findAll(match.groupValues[1]).joinToString("") {
            xmlUnescape(it.groupValues[1])
        }
    }.toList()
}

private fun parseSheetXml(xml: String, shared: List<String>): List<List<String>> {
    data class Cell(val row: Int, val col: Int, val value: String)
    val cells = mutableListOf<Cell>()
    var maxRow = -1
    var maxCol = -1
    Regex("<row\\b([^>]*?)(?:/>|>(.*?)</row>)", DotAll).findAll(xml).forEach { rowMatch ->
        val rowAttr = rowMatch.groupValues[1]
        val rowBody = rowMatch.groupValues[2]
        var nextRow = attr(rowAttr, "r")?.toIntOrNull()?.minus(1) ?: (maxRow + 1)
        if (rowBody.isEmpty()) {
            if (nextRow > maxRow) maxRow = nextRow
            return@forEach
        }
        var nextCol = 0
        Regex("<c\\b([^>]*?)(?:/>|>(.*?)</c>)", DotAll).findAll(rowBody).forEach { cellMatch ->
            val cellAttr = cellMatch.groupValues[1]
            val inner = cellMatch.groupValues[2]
            val ref = attr(cellAttr, "r")
            val col = if (ref != null) columnIndex(ref) else nextCol
            val row = if (ref != null) ref.filter(Char::isDigit).toIntOrNull()?.minus(1) ?: nextRow else nextRow
            nextCol = col + 1
            val type = attr(cellAttr, "t")
            val formula = Regex("<f\\b[^>]*>(.*?)</f>", DotAll).find(inner)?.groupValues?.get(1)
            val value = if (!formula.isNullOrBlank()) {
                "=" + xmlUnescape(formula)
            } else when (type) {
                "s" -> Regex("<v[^>]*>(.*?)</v>", DotAll).find(inner)?.groupValues?.get(1)?.trim()
                    ?.toIntOrNull()?.let { shared.getOrNull(it) }.orEmpty()

                "inlineStr" -> Regex("<t\\b[^>]*>(.*?)</t>", DotAll).findAll(inner).joinToString("") {
                    xmlUnescape(it.groupValues[1])
                }

                "b" -> if (Regex("<v[^>]*>(.*?)</v>", DotAll).find(inner)?.groupValues?.get(1)?.trim() == "1") "TRUE" else "FALSE"
                else -> {
                    val raw = Regex("<v[^>]*>(.*?)</v>", DotAll).find(inner)?.groupValues?.get(1).orEmpty()
                    xmlUnescape(raw)
                }
            }
            cells += Cell(row.coerceAtLeast(0), col, value)
            maxRow = maxOf(maxRow, row.coerceAtLeast(0))
            maxCol = maxOf(maxCol, col)
        }
    }
    if (maxRow < 0 || maxCol < 0) return listOf(listOf(""))
    val rows = MutableList(maxRow + 1) { MutableList(maxCol + 1) { "" } }
    cells.forEach { cell ->
        if (cell.row in rows.indices && cell.col in 0..maxCol) rows[cell.row][cell.col] = cell.value
    }
    return rows.map { it.toList() }
}

// ---------------------------------------------------------------------------
// PowerPoint (.pptx)
// ---------------------------------------------------------------------------

private fun exportPptx(title: String, document: OfficeDocument): ByteArray {
    val slides = document.slides.ifEmpty { listOf(SlideData()) }
    val entries = mutableListOf<ZipEntry>()
    val overrides = mutableListOf(
        "/ppt/presentation.xml" to CT_PRES,
        "/ppt/slideMasters/slideMaster1.xml" to CT_MASTER,
        "/ppt/slideLayouts/slideLayout1.xml" to CT_LAYOUT,
        "/ppt/theme/theme1.xml" to CT_THEME,
        "/ppt/presProps.xml" to CT_PRES_PROPS,
        "/ppt/viewProps.xml" to CT_VIEW_PROPS,
        "/ppt/tableStyles.xml" to CT_TABLE_STYLES,
        "/docProps/core.xml" to CT_CORE,
        "/docProps/app.xml" to CT_APP,
    )
    val sldIds = StringBuilder()
    val presRels = mutableListOf(
        Triple("rId1", REL_MASTER, "slideMasters/slideMaster1.xml"),
        Triple("rId2", "$NS_R/presProps", "presProps.xml"),
        Triple("rId3", "$NS_R/viewProps", "viewProps.xml"),
        Triple("rId4", REL_THEME, "theme/theme1.xml"),
        Triple("rId5", "$NS_R/tableStyles", "tableStyles.xml"),
    )
    slides.forEachIndexed { index, slide ->
        val number = index + 1
        val relId = "rId${6 + index}"
        overrides += "/ppt/slides/slide$number.xml" to CT_SLIDE
        sldIds.append("<p:sldId id=\"").append(256 + index).append("\" r:id=\"").append(relId).append("\"/>")
        presRels += Triple(relId, REL_SLIDE, "slides/slide$number.xml")
        entries += ZipEntry("ppt/slides/slide$number.xml", pptxSlideXml(slide, PptxAccentHex[document.accentIndex.coerceIn(0, PptxAccentHex.lastIndex)]).encodeToByteArray())
        entries += ZipEntry(
            "ppt/slides/_rels/slide$number.xml.rels",
            relsXml(listOf(Triple("rId1", REL_LAYOUT, "../slideLayouts/slideLayout1.xml"))).encodeToByteArray(),
        )
    }
    entries += ZipEntry("[Content_Types].xml", contentTypes(overrides).encodeToByteArray())
    entries += ZipEntry("_rels/.rels", rootRels("ppt/presentation.xml").encodeToByteArray())
    entries += ZipEntry(
        "ppt/presentation.xml",
        buildString {
            append(XML_HEADER)
            append("<p:presentation xmlns:a=\"http://schemas.openxmlformats.org/drawingml/2006/main\" xmlns:r=\"")
            append(NS_R).append("\" xmlns:p=\"http://schemas.openxmlformats.org/presentationml/2006/main\" saveSubsetFonts=\"1\" autoCompressPictures=\"0\">")
            append("<p:sldMasterIdLst><p:sldMasterId id=\"2147483648\" r:id=\"rId1\"/></p:sldMasterIdLst>")
            append("<p:sldIdLst>").append(sldIds).append("</p:sldIdLst>")
            append("<p:sldSz cx=\"12192000\" cy=\"6858000\"/><p:notesSz cx=\"6858000\" cy=\"9144000\"/>")
            append("<p:defaultTextStyle><a:defPPr><a:defRPr lang=\"zh-CN\"/></a:defPPr>")
            append("<a:lvl1pPr marL=\"0\" algn=\"l\" defTabSz=\"457200\" rtl=\"0\" eaLnBrk=\"1\" latinLnBrk=\"0\" hangingPunct=\"1\">")
            append("<a:defRPr sz=\"1800\" kern=\"1200\"><a:solidFill><a:schemeClr val=\"tx1\"/></a:solidFill>")
            append("<a:latin typeface=\"+mn-lt\"/><a:ea typeface=\"+mn-ea\"/><a:cs typeface=\"+mn-cs\"/></a:defRPr></a:lvl1pPr>")
            append("</p:defaultTextStyle></p:presentation>")
        }.encodeToByteArray(),
    )
    entries += ZipEntry("ppt/_rels/presentation.xml.rels", relsXml(presRels).encodeToByteArray())
    entries += ZipEntry("ppt/slideMasters/slideMaster1.xml", PptxTemplate.Master.encodeToByteArray())
    entries += ZipEntry(
        "ppt/slideMasters/_rels/slideMaster1.xml.rels",
        relsXml(
            listOf(
                Triple("rId1", REL_LAYOUT, "../slideLayouts/slideLayout1.xml"),
                Triple("rId2", REL_THEME, "../theme/theme1.xml"),
            ),
        ).encodeToByteArray(),
    )
    entries += ZipEntry("ppt/slideLayouts/slideLayout1.xml", PptxTemplate.Layout.encodeToByteArray())
    entries += ZipEntry(
        "ppt/slideLayouts/_rels/slideLayout1.xml.rels",
        relsXml(listOf(Triple("rId1", REL_MASTER, "../slideMasters/slideMaster1.xml"))).encodeToByteArray(),
    )
    entries += ZipEntry("ppt/theme/theme1.xml", PptxTemplate.Theme.encodeToByteArray())
    entries += ZipEntry("ppt/presProps.xml", PptxTemplate.PresProps.encodeToByteArray())
    entries += ZipEntry("ppt/viewProps.xml", PptxTemplate.ViewProps.encodeToByteArray())
    entries += ZipEntry("ppt/tableStyles.xml", PptxTemplate.TableStyles.encodeToByteArray())
    entries += ZipEntry("docProps/core.xml", coreXml(title).encodeToByteArray())
    entries += ZipEntry("docProps/app.xml", appXml("DefaultNotes PowerPoint").encodeToByteArray())
    return ZipCodec.write(entries)
}

val PptxAccentHex = listOf("E8832A", "2F6BFF", "2E9E62", "8B5CF6", "E0485A", "D99B26")
val PptxAccentColors = listOf(
    androidx.compose.ui.graphics.Color(0xFFE8832A),
    androidx.compose.ui.graphics.Color(0xFF2F6BFF),
    androidx.compose.ui.graphics.Color(0xFF2E9E62),
    androidx.compose.ui.graphics.Color(0xFF8B5CF6),
    androidx.compose.ui.graphics.Color(0xFFE0485A),
    androidx.compose.ui.graphics.Color(0xFFD99B26),
)

private fun pptxSlideXml(slide: SlideData, accentHex: String): String = buildString {
    append(XML_HEADER)
    append("<p:sld xmlns:a=\"http://schemas.openxmlformats.org/drawingml/2006/main\" xmlns:p=\"http://schemas.openxmlformats.org/presentationml/2006/main\" xmlns:r=\"")
    append(NS_R).append("\"><p:cSld><p:spTree>")
    append("<p:nvGrpSpPr><p:cNvPr id=\"1\" name=\"\"/><p:cNvGrpSpPr/><p:nvPr/></p:nvGrpSpPr><p:grpSpPr/>")
    // Top accent bar
    append("<p:sp><p:nvSpPr><p:cNvPr id=\"4\" name=\"AccentBar\"/><p:cNvSpPr/><p:nvPr/></p:nvSpPr>")
    append("<p:spPr><a:xfrm><a:off x=\"0\" y=\"0\"/><a:ext cx=\"12192000\" cy=\"152400\"/></a:xfrm>")
    append("<a:prstGeom prst=\"rect\"><a:avLst/></a:prstGeom><a:solidFill><a:srgbClr val=\"").append(accentHex).append("\"/></a:solidFill>")
    append("<a:ln><a:noFill/></a:ln></p:spPr>")
    append("<p:txBody><a:bodyPr/><a:lstStyle/><a:p><a:endParaRPr lang=\"zh-CN\"/></a:p></p:txBody></p:sp>")

    val layout = slide.layout.coerceIn(0, 2)
    val titleY = when (layout) { 1 -> "2011680"; 2 -> "1463040"; else -> "548640" }
    val titleCy = when (layout) { 1 -> "1463040"; 2 -> "914400"; else -> "1097280" }
    val titleSize = when (layout) { 1 -> "4400"; 2 -> "3800"; else -> "3200" }
    val titleAlign = if (layout == 0) "" else "<a:pPr algn=\"ctr\"/>"
    val titleColor = if (layout == 2) "<a:solidFill><a:srgbClr val=\"$accentHex\"/></a:solidFill>" else ""
    append("<p:sp><p:nvSpPr><p:cNvPr id=\"2\" name=\"Title\"/><p:cNvSpPr txBox=\"1\"/><p:nvPr/></p:nvSpPr>")
    append("<p:spPr><a:xfrm><a:off x=\"731520\" y=\"").append(titleY).append("\"/><a:ext cx=\"10698480\" cy=\"").append(titleCy).append("\"/></a:xfrm>")
    append("<a:prstGeom prst=\"rect\"><a:avLst/></a:prstGeom><a:noFill/></p:spPr>")
    append("<p:txBody><a:bodyPr wrap=\"square\" anchor=\"t\"><a:normAutofit/></a:bodyPr><a:lstStyle/>")
    val titleLines = slide.title.split('\n').ifEmpty { listOf("") }
    if (slide.title.isEmpty()) {
        append("<a:p>$titleAlign<a:endParaRPr lang=\"zh-CN\" sz=\"$titleSize\"/></a:p>")
    } else {
        titleLines.forEach { line ->
            append("<a:p>$titleAlign<a:r><a:rPr lang=\"zh-CN\" sz=\"$titleSize\" b=\"1\" dirty=\"0\">$titleColor</a:rPr><a:t>")
                .append(xmlEscape(line)).append("</a:t></a:r></a:p>")
        }
    }
    append("</p:txBody></p:sp>")

    if (layout != 2 || slide.body.isNotBlank()) {
        val bodyY = when (layout) { 1 -> "3566160"; else -> "1828800" }
        append("<p:sp><p:nvSpPr><p:cNvPr id=\"3\" name=\"Content\"/><p:cNvSpPr txBox=\"1\"/><p:nvPr/></p:nvSpPr>")
        append("<p:spPr><a:xfrm><a:off x=\"731520\" y=\"").append(bodyY).append("\"/><a:ext cx=\"10698480\" cy=\"4206240\"/></a:xfrm>")
        append("<a:prstGeom prst=\"rect\"><a:avLst/></a:prstGeom><a:noFill/></p:spPr>")
        append("<p:txBody><a:bodyPr wrap=\"square\" anchor=\"t\"><a:normAutofit/></a:bodyPr><a:lstStyle/>")
        val bodyLines = slide.body.split('\n').map { it.trimEnd() }.filter { it.isNotEmpty() }
        if (bodyLines.isEmpty()) {
            append("<a:p><a:endParaRPr lang=\"zh-CN\" sz=\"2200\"/></a:p>")
        } else {
            bodyLines.forEach { line ->
                if (layout == 1) {
                    append("<a:p><a:pPr algn=\"ctr\"/><a:r><a:rPr lang=\"zh-CN\" sz=\"2200\" dirty=\"0\"/><a:t>")
                        .append(xmlEscape(line)).append("</a:t></a:r></a:p>")
                } else {
                    append("<a:p><a:pPr marL=\"342900\" indent=\"-342900\"><a:buFont typeface=\"Arial\"/><a:buChar char=\"•\"/></a:pPr>")
                    append("<a:r><a:rPr lang=\"zh-CN\" sz=\"2200\" dirty=\"0\"/><a:t>").append(xmlEscape(line)).append("</a:t></a:r></a:p>")
                }
            }
        }
        append("</p:txBody></p:sp>")
    }
    append("</p:spTree></p:cSld><p:clrMapOvr><a:masterClrMapping/></p:clrMapOvr></p:sld>")
}

private fun parsePptx(entries: Map<String, ByteArray>, fallbackTitle: String): ImportedOffice {
    val presentation = entries["ppt/presentation.xml"]?.decodeToString()
        ?: throw IllegalArgumentException("不是有效的 PowerPoint 演示文稿")
    val rels = parseRelationships(entries["ppt/_rels/presentation.xml.rels"]?.decodeToString()).associateBy { it.id }
    val orderedPaths = Regex("<p:sldId\\b[^>]*/>").findAll(presentation).mapNotNull { match ->
        val relId = attr(match.value, "r:id") ?: return@mapNotNull null
        rels[relId]?.target?.let { resolvePart("ppt", it) }
    }.filter { it in entries }.toList()
    val slidePaths = orderedPaths.ifEmpty {
        entries.keys.filter { Regex("^ppt/slides/slide\\d+\\.xml$").matches(it) }
            .sortedBy { Regex("(\\d+)\\.xml$").find(it)?.groupValues?.get(1)?.toIntOrNull() ?: 0 }
    }
    val slides = slidePaths.map { path -> parsePptxSlide(entries[path]?.decodeToString().orEmpty()) }
    val document = normalizeOfficeDocument(NoteFormat.POWERPOINT, OfficeDocument(slides = slides))
    return ImportedOffice(NoteFormat.POWERPOINT, parseCoreTitle(entries) ?: fallbackTitle, document)
}

private fun parsePptxSlide(xml: String): SlideData {
    val titleParts = mutableListOf<String>()
    val bodyParts = mutableListOf<String>()
    Regex("<p:sp\\b[^>]*>.*?</p:sp>", DotAll).findAll(xml).forEach { shapeMatch ->
        val shape = shapeMatch.value
        val placeholderTag = Regex("<p:ph\\b[^>]*>").find(shape)?.value
        val placeholderType = placeholderTag?.let { attr(it, "type") } ?: ""
        val paragraphs = Regex("<a:p\\b[^>]*/>|<a:p\\b[^>]*>.*?</a:p>", DotAll).findAll(shape).map { paragraph ->
            Regex("<a:t\\b[^>]*>(.*?)</a:t>", DotAll).findAll(paragraph.value).joinToString("") {
                xmlUnescape(it.groupValues[1])
            }
        }.toList()
        if (placeholderType == "title" || placeholderType == "ctrTitle") {
            titleParts += paragraphs
        } else {
            bodyParts += paragraphs
        }
    }
    var title = titleParts.map { it.trim() }.filter { it.isNotEmpty() }.joinToString(" ")
    val bodyLines = bodyParts.map { it.trimEnd() }.filter { it.isNotBlank() }.toMutableList()
    if (title.isEmpty() && bodyLines.isNotEmpty()) {
        title = bodyLines.removeAt(0).trim()
    }
    return SlideData(title = title, body = bodyLines.joinToString("\n"))
}
