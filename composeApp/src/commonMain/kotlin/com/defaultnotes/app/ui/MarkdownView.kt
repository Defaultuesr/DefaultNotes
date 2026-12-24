package com.defaultnotes.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import com.defaultnotes.app.model.MdBlock
import com.defaultnotes.app.model.NoteFormat
import com.defaultnotes.app.model.parseMarkdown
import top.yukonga.miuix.kmp.basic.HorizontalDivider
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

private data class InlinePalette(
    val codeBackground: Color,
    val codeText: Color,
    val link: Color,
)

private fun buildInline(text: String, base: SpanStyle, palette: InlinePalette): AnnotatedString {
    val builder = AnnotatedString.Builder()
    builder.appendInlineText(text, base, palette)
    return builder.toAnnotatedString()
}

private fun AnnotatedString.Builder.appendInlineText(
    text: String,
    style: SpanStyle,
    palette: InlinePalette,
) {
    val plain = StringBuilder()
    fun flush() {
        if (plain.isNotEmpty()) {
            pushStyle(style)
            append(plain.toString())
            pop()
            plain.clear()
        }
    }

    var index = 0
    while (index < text.length) {
        val char = text[index]
        when {
            char == '[' && text.startsWith("[[", index) -> {
                val close = text.indexOf("]]", index + 2)
                if (close > index + 2) {
                    flush()
                    val inner = text.substring(index + 2, close)
                    val parts = inner.split('|', limit = 2)
                    val target = parts[0].trim()
                    val label = if (parts.size == 2) parts[1].trim() else target
                    if (target.isNotEmpty() && label.isNotEmpty()) {
                        pushStringAnnotation(tag = "WIKI", annotation = target)
                        pushStyle(style.merge(SpanStyle(color = palette.link, textDecoration = TextDecoration.Underline, fontWeight = FontWeight.Medium)))
                        append(label)
                        pop()
                        pop()
                    } else {
                        plain.append(text.substring(index, close + 2))
                    }
                    index = close + 2
                } else {
                    plain.append(char)
                    index++
                }
            }

            char == '`' -> {
                val end = text.indexOf('`', index + 1)
                if (end > index) {
                    flush()
                    pushStyle(
                        style.merge(
                            SpanStyle(
                                fontFamily = FontFamily.Monospace,
                                background = palette.codeBackground,
                                color = palette.codeText,
                            ),
                        ),
                    )
                    append(text.substring(index + 1, end))
                    pop()
                    index = end + 1
                } else {
                    plain.append(char)
                    index++
                }
            }

            (char == '*' || char == '_') && index + 1 < text.length && text[index + 1] == char -> {
                val marker = text.substring(index, index + 2)
                val end = text.indexOf(marker, index + 2)
                if (end > index) {
                    flush()
                    appendInlineText(
                        text.substring(index + 2, end),
                        style.merge(SpanStyle(fontWeight = FontWeight.Bold)),
                        palette,
                    )
                    index = end + 2
                } else {
                    plain.append(char)
                    index++
                }
            }

            char == '~' && index + 1 < text.length && text[index + 1] == '~' -> {
                val end = text.indexOf("~~", index + 2)
                if (end > index) {
                    flush()
                    appendInlineText(
                        text.substring(index + 2, end),
                        style.merge(SpanStyle(textDecoration = TextDecoration.LineThrough)),
                        palette,
                    )
                    index = end + 2
                } else {
                    plain.append(char)
                    index++
                }
            }

            char == '*' || char == '_' -> {
                val end = text.indexOf(char, index + 1)
                if (end > index + 1) {
                    flush()
                    appendInlineText(
                        text.substring(index + 1, end),
                        style.merge(SpanStyle(fontStyle = FontStyle.Italic)),
                        palette,
                    )
                    index = end + 1
                } else {
                    plain.append(char)
                    index++
                }
            }

            char == '[' -> {
                val close = text.indexOf("](", index + 1)
                val endParen = if (close > index) text.indexOf(')', close + 2) else -1
                if (close > index && endParen > close) {
                    flush()
                    pushStyle(
                        style.merge(
                            SpanStyle(
                                color = palette.link,
                                textDecoration = TextDecoration.Underline,
                            ),
                        ),
                    )
                    append(text.substring(index + 1, close))
                    pop()
                    index = endParen + 1
                } else {
                    plain.append(char)
                    index++
                }
            }

            else -> {
                plain.append(char)
                index++
            }
        }
    }
    flush()
}


@Composable
private fun WikiAwareText(
    text: String,
    style: androidx.compose.ui.text.TextStyle,
    color: Color,
    paper: ResolvedPaper,
    palette: InlinePalette,
    onOpenWikiLink: ((String) -> Unit)?,
    modifier: Modifier = Modifier,
) {
    if (onOpenWikiLink == null || !text.contains("[[")) {
        Text(
            text = buildInline(text, SpanStyle(color = color), palette),
            style = style,
            color = color,
            modifier = modifier,
        )
        return
    }
    val annotated = remember(text, color, palette) {
        buildInline(text, SpanStyle(color = color), palette)
    }
    var layoutResult by remember { mutableStateOf<TextLayoutResult?>(null) }
    androidx.compose.material3.Text(
        text = annotated,
        style = style,
        color = color,
        modifier = modifier.pointerInput(annotated) {
            detectTapGestures { pos ->
                val layout = layoutResult ?: return@detectTapGestures
                val offset = layout.getOffsetForPosition(pos)
                val annotations = annotated.getStringAnnotations("WIKI", offset, offset)
                annotations.firstOrNull()?.let { onOpenWikiLink(it.item) }
            }
        },
        onTextLayout = { layoutResult = it },
    )
}

@Composable
fun MarkdownContent(
    content: String,
    format: NoteFormat,
    fontScale: Float,
    paper: ResolvedPaper,
    modifier: Modifier = Modifier,
    onToggleTask: ((Int) -> Unit)? = null,
    onOpenWikiLink: ((String) -> Unit)? = null,
) {
    val baseSize = (MiuixTheme.textStyles.paragraph.fontSize.value * fontScale).sp
    val palette = remember(paper) {
        InlinePalette(
            codeBackground = paper.content.copy(alpha = 0.08f),
            codeText = paper.accent,
            link = paper.accent,
        )
    }

    if (content.isBlank()) {
        Text(
            text = com.defaultnotes.app.i18n.appStrings().emptyPreview,
            style = MiuixTheme.textStyles.paragraph.copy(
                fontSize = baseSize,
                lineHeight = baseSize * 1.6f,
                color = paper.secondary,
            ),
            modifier = modifier.fillMaxWidth(),
        )
        return
    }

    if (format == NoteFormat.PLAIN) {
        Text(
            text = content,
            style = MiuixTheme.textStyles.paragraph.copy(
                fontSize = baseSize,
                lineHeight = baseSize * 1.65f,
                color = paper.content,
            ),
            modifier = modifier.fillMaxWidth(),
        )
        return
    }

    val blocks = remember(content) { parseMarkdown(content) }
    if (blocks.isEmpty()) {
        Text(
            text = com.defaultnotes.app.i18n.appStrings().emptyPreview,
            style = MiuixTheme.textStyles.paragraph.copy(
                fontSize = baseSize,
                lineHeight = baseSize * 1.6f,
                color = paper.secondary,
            ),
            modifier = modifier.fillMaxWidth(),
        )
        return
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(9.dp),
    ) {
        blocks.forEach { block ->
            when (block) {
                is MdBlock.Heading -> {
                    val factor = when (block.level) {
                        1 -> 1.5f
                        2 -> 1.28f
                        3 -> 1.12f
                        else -> 1f
                    }
                    val size = baseSize * factor
                    Text(
                        text = buildInline(
                            block.text,
                            SpanStyle(color = paper.content, fontWeight = FontWeight.Bold),
                            palette,
                        ),
                        style = MiuixTheme.textStyles.title3.copy(
                            fontSize = size,
                            lineHeight = size * 1.35f,
                        ),
                        color = paper.content,
                    )
                }

                is MdBlock.Paragraph -> {
                    WikiAwareText(
                        text = block.text,
                        style = MiuixTheme.textStyles.paragraph.copy(
                            fontSize = baseSize,
                            lineHeight = baseSize * 1.65f,
                        ),
                        color = paper.content,
                        paper = paper,
                        palette = palette,
                        onOpenWikiLink = onOpenWikiLink,
                    )
                }

                is MdBlock.Bullet -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = (block.depth * 16).dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Text(
                            text = "•",
                            style = MiuixTheme.textStyles.paragraph.copy(
                                fontSize = baseSize,
                                lineHeight = baseSize * 1.65f,
                            ),
                            color = paper.accent,
                            modifier = Modifier.width(16.dp),
                        )
                        Text(
                            text = buildInline(block.text, SpanStyle(color = paper.content), palette),
                            style = MiuixTheme.textStyles.paragraph.copy(
                                fontSize = baseSize,
                                lineHeight = baseSize * 1.65f,
                            ),
                            color = paper.content,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                is MdBlock.Numbered -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = (block.depth * 16).dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Text(
                            text = "${block.number}.",
                            style = MiuixTheme.textStyles.paragraph.copy(
                                fontSize = baseSize,
                                lineHeight = baseSize * 1.65f,
                            ),
                            color = paper.accent,
                            modifier = Modifier.width(24.dp),
                        )
                        Text(
                            text = buildInline(block.text, SpanStyle(color = paper.content), palette),
                            style = MiuixTheme.textStyles.paragraph.copy(
                                fontSize = baseSize,
                                lineHeight = baseSize * 1.65f,
                            ),
                            color = paper.content,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                is MdBlock.Task -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = (block.depth * 16).dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(enabled = onToggleTask != null) {
                                onToggleTask?.invoke(block.lineIndex)
                            }
                            .padding(vertical = 3.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .size(21.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (block.checked) paper.accent else Color.Transparent)
                                .border(
                                    width = 1.5.dp,
                                    color = if (block.checked) paper.accent else paper.secondary.copy(alpha = 0.55f),
                                    shape = RoundedCornerShape(6.dp),
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (block.checked) {
                                Icon(
                                    imageVector = AppIcons.Check,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(15.dp),
                                )
                            }
                        }
                        Spacer(Modifier.width(10.dp))
                        val taskStyle = SpanStyle(
                            color = if (block.checked) paper.secondary else paper.content,
                            textDecoration = if (block.checked) TextDecoration.LineThrough else null,
                        )
                        Text(
                            text = buildInline(block.text, taskStyle, palette),
                            style = MiuixTheme.textStyles.paragraph.copy(
                                fontSize = baseSize,
                                lineHeight = baseSize * 1.55f,
                            ),
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                is MdBlock.Quote -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min),
                    ) {
                        Box(
                            modifier = Modifier
                                .width(3.dp)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(2.dp))
                                .background(paper.accent.copy(alpha = 0.7f)),
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = buildInline(
                                block.text,
                                SpanStyle(color = paper.secondary, fontStyle = FontStyle.Italic),
                                palette,
                            ),
                            style = MiuixTheme.textStyles.paragraph.copy(
                                fontSize = baseSize,
                                lineHeight = baseSize * 1.6f,
                            ),
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                is MdBlock.Code -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(paper.content.copy(alpha = 0.07f))
                            .horizontalScroll(rememberScrollState())
                            .padding(14.dp),
                    ) {
                        Text(
                            text = block.code.ifEmpty { " " },
                            fontFamily = FontFamily.Monospace,
                            fontSize = baseSize * 0.88f,
                            lineHeight = baseSize * 1.45f,
                            color = paper.content,
                        )
                    }
                }

                is MdBlock.Table -> {
                    val cellWidth = 132.dp
                    val cols = block.headers.size
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .border(1.dp, paper.secondary.copy(alpha = 0.22f), RoundedCornerShape(10.dp))
                            .clip(RoundedCornerShape(10.dp)),
                    ) {
                        Column {
                            Row(modifier = Modifier.background(paper.content.copy(alpha = 0.08f))) {
                                for (c in 0 until cols) {
                                    TableCell(
                                        text = block.headers[c],
                                        width = cellWidth,
                                        align = block.alignments.getOrElse(c) { 0 },
                                        fontSize = baseSize * 0.92f,
                                        color = paper.content,
                                        paper = paper,
                                        palette = palette,
                                        bold = true,
                                        onOpenWikiLink = onOpenWikiLink,
                                    )
                                }
                            }
                            block.rows.forEachIndexed { rIdx, row ->
                                Row(
                                    modifier = Modifier
                                        .background(if (rIdx % 2 == 1) paper.content.copy(alpha = 0.035f) else Color.Transparent),
                                ) {
                                    for (c in 0 until cols) {
                                        TableCell(
                                            text = row.getOrElse(c) { "" },
                                            width = cellWidth,
                                            align = block.alignments.getOrElse(c) { 0 },
                                            fontSize = baseSize * 0.92f,
                                            color = paper.content,
                                            paper = paper,
                                            palette = palette,
                                            bold = false,
                                            onOpenWikiLink = onOpenWikiLink,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                MdBlock.Divider -> {
                    HorizontalDivider(color = paper.secondary.copy(alpha = 0.2f))
                }
            }
        }
    }
}


@Composable
private fun TableCell(
    text: String,
    width: androidx.compose.ui.unit.Dp,
    align: Int,
    fontSize: androidx.compose.ui.unit.TextUnit,
    color: Color,
    paper: ResolvedPaper,
    palette: InlinePalette,
    bold: Boolean,
    onOpenWikiLink: ((String) -> Unit)?,
) {
    Box(
        modifier = Modifier
            .width(width)
            .padding(horizontal = 10.dp, vertical = 9.dp),
    ) {
        val textStyle = MiuixTheme.textStyles.paragraph.copy(
            fontSize = fontSize,
            lineHeight = fontSize * 1.4f,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
            textAlign = when (align) {
                1 -> TextAlign.Center
                2 -> TextAlign.Right
                else -> TextAlign.Left
            },
        )
        if (onOpenWikiLink == null || !text.contains("[[")) {
            Text(
                text = buildInline(text, SpanStyle(color = color, fontWeight = textStyle.fontWeight), palette),
                style = textStyle,
                color = color,
                modifier = Modifier.fillMaxWidth(),
            )
        } else {
            WikiAwareText(
                text = text,
                style = textStyle,
                color = color,
                paper = paper,
                palette = palette,
                onOpenWikiLink = onOpenWikiLink,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
