package com.defaultnotes.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.defaultnotes.app.data.currentTimeMillis
import com.defaultnotes.app.data.newId
import com.defaultnotes.app.i18n.appStrings
import com.defaultnotes.app.i18n.tr
import com.defaultnotes.app.model.MAX_SNIPPETS
import com.defaultnotes.app.model.Snippet
import com.defaultnotes.app.model.filterSnippets
import com.defaultnotes.app.model.sanitizeSnippet
import com.defaultnotes.app.model.snippetPreview

@Composable
fun SnippetsScreen(
    snippets: List<Snippet>,
    onSaveSnippet: (Snippet) -> Unit,
    onDeleteSnippet: (String) -> Unit,
    onBack: () -> Unit,
) {
    val strings = appStrings()
    val palette = appColors()
    val styles = appTextStyles()
    var query by remember { mutableStateOf("") }
    var editing by remember { mutableStateOf<Snippet?>(null) }
    var showEditor by remember { mutableStateOf(false) }
    var titleInput by remember { mutableStateOf("") }
    var bodyInput by remember { mutableStateOf("") }
    var pendingDelete by remember { mutableStateOf<Snippet?>(null) }
    val visible = remember(snippets, query) { filterSnippets(snippets, query) }

    fun openEditor(snippet: Snippet?) {
        editing = snippet
        titleInput = snippet?.title ?: ""
        bodyInput = snippet?.body ?: ""
        showEditor = true
    }

    AppScaffold(
        topBar = {
            AppSmallTopBar(
                title = strings.snippetTitle,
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
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                AppText(text = strings.snippetSummary, style = styles.body2, color = palette.onSurfaceVariant)
            }
            item {
                Row {
                    AppTextField(
                        value = query,
                        onValueChange = { query = it },
                        modifier = Modifier.weight(1f),
                        label = strings.search,
                        singleLine = true,
                    )
                }
            }
            item {
                AppButton(
                    onClick = { openEditor(null) },
                    primary = true,
                    enabled = snippets.size < MAX_SNIPPETS,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    AppText(
                        text = if (snippets.size < MAX_SNIPPETS) {
                            strings.snippetAddBtn
                        } else {
                            tr(strings.snippetLimitMsg, MAX_SNIPPETS.toString())
                        },
                        color = palette.onPrimary,
                    )
                }
            }
            if (visible.isEmpty()) {
                item {
                    AppCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp) {
                        AppText(
                            text = strings.snippetEmpty,
                            style = styles.main,
                            color = palette.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 22.dp),
                        )
                    }
                }
            }
            visible.forEach { snippet ->
                item(key = snippet.id) {
                    AppCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                AppText(
                                    text = snippet.title.ifBlank { strings.untitledNote },
                                    style = styles.title4,
                                    color = palette.onSurface,
                                    maxLines = 1,
                                )
                                Spacer(Modifier.height(4.dp))
                                AppText(
                                    text = snippetPreview(snippet.body),
                                    style = styles.body2,
                                    color = palette.onSurfaceVariant,
                                    maxLines = 2,
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        AppDivider()
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AppTextButton(text = strings.snippetEditBtn, onClick = { openEditor(snippet) })
                            AppTextButton(text = strings.delete, onClick = { pendingDelete = snippet })
                        }
                    }
                }
            }
        }
    }

    AppDialog(
        show = showEditor,
        title = if (editing == null) strings.snippetAddDialog else strings.snippetEditDialog,
        onDismissRequest = { showEditor = false },
    ) {
        AppTextField(
            value = titleInput,
            onValueChange = { titleInput = it },
            modifier = Modifier.fillMaxWidth(),
            label = strings.snippetTitleLabel,
            singleLine = true,
        )
        Spacer(Modifier.height(12.dp))
        AppTextField(
            value = bodyInput,
            onValueChange = { bodyInput = it },
            modifier = Modifier.fillMaxWidth(),
            label = strings.snippetBodyLabel,
            minLines = 4,
        )
        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            AppTextButton(text = strings.cancel, onClick = { showEditor = false })
            AppButton(
                onClick = {
                    val id = editing?.id ?: newId()
                    val (t, b) = sanitizeSnippet(titleInput, bodyInput)
                    if (t.isNotEmpty() && b.isNotEmpty()) {
                        onSaveSnippet(
                            Snippet(
                                id = id,
                                title = t,
                                body = b,
                                createdAt = editing?.createdAt ?: currentTimeMillis(),
                            )
                        )
                        showEditor = false
                    }
                },
                primary = true,
                modifier = Modifier.weight(1f),
            ) {
                AppText(text = strings.confirm, color = palette.onPrimary)
            }
        }
    }

    AppDialog(
        show = pendingDelete != null,
        title = strings.delete,
        summary = pendingDelete?.title,
        onDismissRequest = { pendingDelete = null },
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            AppTextButton(text = strings.cancel, onClick = { pendingDelete = null })
            AppButton(
                onClick = {
                    pendingDelete?.let { onDeleteSnippet(it.id) }
                    pendingDelete = null
                },
                danger = true,
                modifier = Modifier.weight(1f),
            ) {
                AppText(text = strings.delete, color = palette.error)
            }
        }
    }
}
