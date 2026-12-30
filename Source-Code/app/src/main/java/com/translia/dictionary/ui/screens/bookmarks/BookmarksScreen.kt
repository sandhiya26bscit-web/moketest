package com.translia.dictionary.ui.screens.bookmarks

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.translia.dictionary.di.AppContainer
import com.translia.dictionary.ui.components.BilingualSearchField
import com.translia.dictionary.ui.components.EmptyStatePanel
import com.translia.dictionary.ui.components.WordCard
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun BookmarksScreen(
    appContainer: AppContainer,
    onOpenWord: (Int) -> Unit,
    onExploreSearch: () -> Unit
) {
    val vm: BookmarksViewModel = viewModel(
        factory = BookmarksViewModel.factory(
            repository = appContainer.dictionaryRepository,
            speechManager = appContainer.speechManager
        )
    )
    val state by vm.uiState.collectAsStateWithLifecycle()
    var showClearDialog by remember { mutableStateOf(false) }

    val dateFormatter = remember { SimpleDateFormat("MMM d, h:mm a", Locale.getDefault()) }

    if (showClearDialog) {
        val clearingSaved = state.selectedTab == 0
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text(if (clearingSaved) "Clear saved words?" else "Clear lookup history?") },
            text = {
                Text(
                    if (clearingSaved) {
                        "This removes all bookmarked words from your personal vocabulary list."
                    } else {
                        "This removes all recently viewed entries from your history."
                    }
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (clearingSaved) vm.clearBookmarks() else vm.clearHistory()
                        showClearDialog = false
                    }
                ) {
                    Text("Clear", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 12.dp, top = 18.dp, bottom = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Your Library",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            val canClear = (state.selectedTab == 0 && state.bookmarks.isNotEmpty()) ||
                (state.selectedTab == 1 && state.history.isNotEmpty())
            if (canClear) {
                IconButton(onClick = { showClearDialog = true }) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Clear list",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        TabRow(
            selectedTabIndex = state.selectedTab,
            containerColor = MaterialTheme.colorScheme.background
        ) {
            Tab(
                selected = state.selectedTab == 0,
                onClick = { vm.selectTab(0) },
                text = { Text("Saved (${state.bookmarks.size})") }
            )
            Tab(
                selected = state.selectedTab == 1,
                onClick = { vm.selectTab(1) },
                text = { Text("History (${state.history.size})") }
            )
        }

        BilingualSearchField(
            query = state.filterQuery,
            onQueryChange = vm::onFilterChange,
            placeholder = if (state.selectedTab == 0) "Filter saved words…" else "Filter history…",
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
        )

        if (state.selectedTab == 0) {
            if (state.bookmarks.isEmpty()) {
                EmptyStatePanel(
                    icon = Icons.Outlined.BookmarkBorder,
                    title = "No saved words yet",
                    message = "Tap the bookmark icon on any word to build your personal Tamil ↔ English collection.",
                    action = {
                        Button(onClick = onExploreSearch) {
                            Text("Explore dictionary")
                        }
                    }
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(state.bookmarks, key = { it.id }) { entry ->
                        WordCard(
                            entry = entry,
                            onClick = { onOpenWord(entry.id) },
                            onToggleBookmark = { vm.toggleBookmark(entry.id) },
                            onSpeakTamil = { vm.speakTamil(entry) }
                        )
                    }
                }
            }
        } else {
            if (state.history.isEmpty()) {
                EmptyStatePanel(
                    icon = Icons.Rounded.History,
                    title = "No lookup history",
                    message = "Words you open will automatically appear here for quick revision."
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(state.history, key = { it.entry.id }) { item ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onOpenWord(item.entry.id) },
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.History,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${item.entry.englishWord} — ${item.entry.tamilWord}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "${item.entry.transliteration} • ${dateFormatter.format(Date(item.viewedAtMillis))}",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontStyle = FontStyle.Italic
                                        ),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(
                                    onClick = { vm.removeHistoryItem(item.entry.id) },
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Remove from history",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                    item { Spacer(modifier = Modifier.height(8.dp)) }
                }
            }
        }
    }
}
