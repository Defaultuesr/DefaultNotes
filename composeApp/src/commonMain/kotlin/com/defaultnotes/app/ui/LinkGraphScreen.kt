package com.defaultnotes.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.defaultnotes.app.i18n.appStrings
import com.defaultnotes.app.i18n.tr
import com.defaultnotes.app.model.GraphPoint
import com.defaultnotes.app.model.LinkGraph
import com.defaultnotes.app.model.Note
import com.defaultnotes.app.model.buildLinkGraph
import com.defaultnotes.app.model.layoutLinkGraphNodes
import com.defaultnotes.app.model.linkGraphRelatedIds

@Composable
fun LinkGraphScreen(
    notes: List<Note>,
    onOpenNote: (String) -> Unit,
    onBack: () -> Unit,
) {
    val strings = appStrings()
    val palette = appColors()
    val styles = appTextStyles()
    val graph = remember(notes) { buildLinkGraph(notes) }
    val points = remember(graph) { layoutLinkGraphNodes(graph) }
    val pointById = remember(points) { points.associateBy { it.id } }
    var selectedId by remember { mutableStateOf<String?>(graph.hubs.firstOrNull()?.id) }
    val selectedNode = graph.nodes.firstOrNull { it.id == selectedId }
    val related = remember(graph, selectedId) {
        selectedId?.let { linkGraphRelatedIds(graph, it) } ?: emptyList()
    }

    AppScaffold(
        topBar = {
            AppSmallTopBar(
                title = strings.graphTitle,
                navigationIcon = {
                    AppIconButton(onClick = onBack) {
                        AppIcon(imageVector = AppIcons.Back, contentDescription = strings.back)
                    }
                },
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxWidth().padding(padding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                AppText(
                    text = strings.graphSummary,
                    style = styles.body2,
                    color = palette.onSurfaceVariant,
                )
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GraphBadge(
                        text = tr(strings.graphLinkedCount, graph.linkedCount.toString()),
                        color = palette.primary,
                        modifier = Modifier.weight(1f),
                    )
                    GraphBadge(
                        text = tr(strings.graphOrphanCount, graph.orphans.size.toString()),
                        color = palette.onSurfaceVariant,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            item {
                AppCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 24.dp,
                    contentPadding = PaddingValues(0.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(300.dp)
                            .pointerInput(points) {
                                detectTapGestures { offset ->
                                    val w = size.width.toFloat()
                                    val h = size.height.toFloat()
                                    val hit = points.firstOrNull { p ->
                                        val dx = p.x * w - offset.x
                                        val dy = p.y * h - offset.y
                                        dx * dx + dy * dy <= 34f * 34f
                                    }
                                    if (hit != null) selectedId = hit.id
                                }
                            },
                    ) {
                        GraphCanvas(
                            graph = graph,
                            points = points,
                            selectedId = selectedId,
                            accent = palette.primary,
                            surface = palette.surface,
                            onSurface = palette.onSurface,
                            outline = palette.outline,
                        )
                        if (graph.nodes.isEmpty()) {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                AppText(
                                    text = strings.graphEmpty,
                                    style = styles.body2,
                                    color = palette.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 24.dp),
                                )
                            }
                        }
                    }
                }
            }
            if (selectedNode != null) {
                item {
                    AppCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier
                                    .size(12.dp)
                                    .clip(CircleShape)
                                    .background(palette.primary),
                            )
                            Spacer(Modifier.width(10.dp))
                            AppText(
                                text = selectedNode.title,
                                style = styles.title4,
                                color = palette.onSurface,
                                modifier = Modifier.weight(1f),
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        AppText(
                            text = tr(strings.graphBacklinks, selectedNode.incoming.size.toString()) +
                                " · " + tr(strings.graphOutgoing, selectedNode.outgoing.size.toString()),
                            style = styles.body2,
                            color = palette.onSurfaceVariant,
                        )
                        if (related.isNotEmpty()) {
                            Spacer(Modifier.height(8.dp))
                            AppText(
                                text = related.mapNotNull { pointById[it]?.title }.joinToString(" · "),
                                style = styles.body2,
                                color = palette.onSurfaceVariant,
                                maxLines = 2,
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        AppButton(
                            onClick = { onOpenNote(selectedNode.id) },
                            primary = true,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            AppText(text = strings.graphOpenBtn, color = palette.onPrimary)
                        }
                    }
                }
            }
            if (graph.hubs.any { it.incoming.isNotEmpty() }) {
                item { AppSectionTitle(text = strings.graphHubsTitle) }
                item {
                    AppCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp) {
                        graph.hubs.filter { it.incoming.isNotEmpty() }.forEach { node ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { selectedId = node.id }
                                    .padding(vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                AppText(
                                    text = node.title,
                                    style = styles.main,
                                    color = palette.onSurface,
                                    modifier = Modifier.weight(1f),
                                    maxLines = 1,
                                )
                                Spacer(Modifier.width(8.dp))
                                AppText(
                                    text = tr(strings.graphBacklinks, node.incoming.size.toString()),
                                    style = styles.body2,
                                    color = palette.primary,
                                )
                            }
                        }
                    }
                }
            }
            if (graph.orphans.isNotEmpty()) {
                item { AppSectionTitle(text = strings.graphOrphansTitle) }
                item {
                    AppCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp) {
                        graph.orphans.take(12).forEach { node ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { selectedId = node.id }
                                    .padding(vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                AppText(
                                    text = node.title,
                                    style = styles.main,
                                    color = palette.onSurface,
                                    modifier = Modifier.weight(1f),
                                    maxLines = 1,
                                )
                                AppIconButton(onClick = { onOpenNote(node.id) }) {
                                    AppIcon(
                                        imageVector = AppIcons.Back,
                                        contentDescription = strings.graphOpenBtn,
                                        tint = palette.onSurfaceVariant,
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GraphBadge(text: String, color: Color, modifier: Modifier = Modifier) {
    val styles = appTextStyles()
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(color.copy(alpha = 0.14f))
            .padding(horizontal = 14.dp, vertical = 10.dp),
    ) {
        AppText(
            text = text,
            style = styles.body2.copy(fontWeight = FontWeight.Bold),
            color = color,
        )
    }
}

@Composable
private fun GraphCanvas(
    graph: LinkGraph,
    points: List<GraphPoint>,
    selectedId: String?,
    accent: Color,
    surface: Color,
    onSurface: Color,
    outline: Color,
) {
    val byId = points.associateBy { it.id }
    val neighbors = remember(graph, selectedId) {
        val out = HashSet<String>()
        if (selectedId != null) {
            out.add(selectedId)
            graph.nodes.firstOrNull { it.id == selectedId }?.let { node ->
                out.addAll(node.outgoing)
                out.addAll(node.incoming)
            }
        }
        out
    }
    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        graph.edges.forEach { edge ->
            val a = byId[edge.fromId] ?: return@forEach
            val b = byId[edge.toId] ?: return@forEach
            val active = selectedId == null || (neighbors.contains(a.id) && neighbors.contains(b.id))
            drawLine(
                color = if (active) accent.copy(alpha = 0.55f) else outline.copy(alpha = 0.35f),
                start = Offset(a.x * w, a.y * h),
                end = Offset(b.x * w, b.y * h),
                strokeWidth = if (active) 2.2f else 1.2f,
            )
        }
        points.forEach { p ->
            val center = Offset(p.x * w, p.y * h)
            val radius = (10f + p.degree * 1.6f).coerceIn(10f, 24f)
            val isSelected = p.id == selectedId
            val dimmed = selectedId != null && !neighbors.contains(p.id)
            val fill = when {
                isSelected -> accent
                p.degree == 0 -> outline.copy(alpha = if (dimmed) 0.25f else 0.65f)
                else -> accent.copy(alpha = if (dimmed) 0.22f else 0.72f)
            }
            drawCircle(color = surface, radius = radius + 2f, center = center)
            drawCircle(color = fill, radius = radius, center = center)
            if (isSelected) {
                drawCircle(color = accent.copy(alpha = 0.25f), radius = radius + 8f, center = center)
            }
        }
    }
}
