package com.defaultnotes.app.model

sealed interface MdBlock {
    data class Heading(val level: Int, val text: String) : MdBlock
    data class Paragraph(val text: String) : MdBlock
    data class Bullet(val text: String, val depth: Int) : MdBlock
    data class Numbered(val number: Int, val text: String, val depth: Int) : MdBlock
    data class Task(
        val text: String,
        val checked: Boolean,
        val lineIndex: Int,
        val depth: Int,
    ) : MdBlock

    data class Quote(val text: String) : MdBlock
    data class Code(val language: String, val code: String) : MdBlock
    data object Divider : MdBlock
}

private val headingRegex = Regex("""^(#{1,6})\s+(.*)$""")
private val bulletRegex = Regex("""^(\s*)[-*+]\s+(.*)$""")
private val taskRegex = Regex("""^(\s*)[-*+]\s+\[( |x|X)]\s?(.*)$""")
private val numberedRegex = Regex("""^(\s*)(\d+)[.)]\s+(.*)$""")
private val quoteRegex = Regex("""^(\s*)>\s?(.*)$""")
private val dividerRegex = Regex("""^\s*(-{3,}|\*{3,}|_{3,})\s*$""")
private val fenceRegex = Regex("""^\s*```(.*)$""")
private val toggleTaskRegex = Regex("""^(\s*[-*+] \[)( |x|X)(\].*)$""")

private fun startsBlock(raw: String): Boolean {
    val line = raw.trim()
    return line.isEmpty() ||
        headingRegex.matches(line) ||
        dividerRegex.matches(line) ||
        taskRegex.matches(raw) ||
        quoteRegex.matches(raw) ||
        bulletRegex.matches(raw) ||
        numberedRegex.matches(raw) ||
        fenceRegex.matches(raw)
}

fun parseMarkdown(content: String): List<MdBlock> {
    val lines = content.split("\n")
    val blocks = mutableListOf<MdBlock>()
    var index = 0
    while (index < lines.size) {
        val raw = lines[index]
        val line = raw.trim()
        if (line.isEmpty()) {
            index++
            continue
        }

        val fence = fenceRegex.matchEntire(raw)
        if (fence != null) {
            val language = fence.groupValues[1].trim()
            val code = mutableListOf<String>()
            index++
            while (index < lines.size && !lines[index].trim().startsWith("```")) {
                code.add(lines[index])
                index++
            }
            if (index < lines.size) index++
            blocks.add(MdBlock.Code(language, code.joinToString("\n")))
            continue
        }

        val heading = headingRegex.matchEntire(line)
        if (heading != null) {
            blocks.add(MdBlock.Heading(heading.groupValues[1].length, heading.groupValues[2].trim()))
            index++
            continue
        }

        if (dividerRegex.matches(line)) {
            blocks.add(MdBlock.Divider)
            index++
            continue
        }

        val task = taskRegex.matchEntire(raw)
        if (task != null) {
            blocks.add(
                MdBlock.Task(
                    text = task.groupValues[3].trim(),
                    checked = task.groupValues[2] != " ",
                    lineIndex = index,
                    depth = task.groupValues[1].length / 2,
                ),
            )
            index++
            continue
        }

        val quote = quoteRegex.matchEntire(raw)
        if (quote != null) {
            val parts = mutableListOf(quote.groupValues[2].trim())
            index++
            while (index < lines.size) {
                val next = quoteRegex.matchEntire(lines[index]) ?: break
                parts.add(next.groupValues[2].trim())
                index++
            }
            blocks.add(MdBlock.Quote(parts.joinToString("\n")))
            continue
        }

        val bullet = bulletRegex.matchEntire(raw)
        if (bullet != null) {
            blocks.add(MdBlock.Bullet(bullet.groupValues[2].trim(), bullet.groupValues[1].length / 2))
            index++
            continue
        }

        val numbered = numberedRegex.matchEntire(raw)
        if (numbered != null) {
            blocks.add(
                MdBlock.Numbered(
                    number = numbered.groupValues[2].toIntOrNull() ?: 1,
                    text = numbered.groupValues[3].trim(),
                    depth = numbered.groupValues[1].length / 2,
                ),
            )
            index++
            continue
        }

        val paragraph = mutableListOf(line)
        index++
        while (index < lines.size && !startsBlock(lines[index])) {
            paragraph.add(lines[index].trim())
            index++
        }
        blocks.add(MdBlock.Paragraph(paragraph.joinToString("\n")))
    }
    return blocks
}

fun toggleTaskLine(content: String, lineIndex: Int): String {
    val lines = content.split("\n").toMutableList()
    if (lineIndex !in lines.indices) return content
    val match = toggleTaskRegex.matchEntire(lines[lineIndex]) ?: return content
    val nextMark = if (match.groupValues[2] == " ") "x" else " "
    lines[lineIndex] = match.groupValues[1] + nextMark + match.groupValues[3]
    return lines.joinToString("\n")
}

fun detectNoteFormat(text: String): NoteFormat {
    val lines = text.lines()
    if (lines.any { isTaskLine(it) }) return NoteFormat.CHECKLIST
    val hasMarkdown = lines.any { line ->
        val trimmed = line.trim()
        trimmed.startsWith("# ") ||
            trimmed.startsWith("## ") ||
            trimmed.startsWith("> ") ||
            trimmed.startsWith("- ") ||
            trimmed.startsWith("* ") ||
            trimmed.startsWith("```") ||
            trimmed.contains("**") ||
            trimmed.contains("`")
    }
    return if (hasMarkdown) NoteFormat.MARKDOWN else NoteFormat.PLAIN
}
