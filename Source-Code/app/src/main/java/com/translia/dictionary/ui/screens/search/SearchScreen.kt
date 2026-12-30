package com.translia.dictionary.ui.screens.search

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.translia.dictionary.di.AppContainer
import com.translia.dictionary.domain.model.LanguageDirection
import com.translia.dictionary.domain.model.PartOfSpeech
import com.translia.dictionary.ui.components.BilingualSearchField
import com.translia.dictionary.ui.components.DirectionSelectorRow
import com.translia.dictionary.ui.components.EmptyStatePanel
import com.translia.dictionary.ui.components.WordCard

private val quickSuggestions = listOf("வணக்கம்", "anbu", "Water", "Wisdom", "mazhai", "Thank you", "Peace")

@Composable
fun SearchScreen(
    appContainer: AppContainer,
    defaultDirection: LanguageDirection,
    initialQuery: String,
    onOpenWord: (Int) -> Unit
) {
    val vm: SearchViewModel = viewModel(
        key = "search_${initialQuery}_$defaultDirection",
        factory = SearchViewModel.factory(
            repository = appContainer.dictionaryRepository,
            speechManager = appContainer.speechManager,
            initialDirection = defaultDirection,
            initialQuery = initialQuery
        )
    )
    val state by vm.uiState.collectAsStateWithLifecycle()

    val posFilters = listOf(
        PartOfSpeech.NOUN,
        PartOfSpeech.VERB,
        PartOfSpeech.ADJECTIVE,
        PartOfSpeech.ADVERB,
        PartOfSpeech.PHRASE,
        PartOfSpeech.INTERJECTION,
        PartOfSpeech.NUMBER
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Dictionary Search",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            BilingualSearchField(
                query = state.query,
                onQueryChange = vm::onQueryChange
            )
            DirectionSelectorRow(
                selected = state.direction,
                onSelect = vm::onDirectionChange
            )
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                FilterChip(
                    selected = state.selectedPos == null,
                    onClick = { vm.onPosSelected(null) },
                    label = { Text("All") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                )
            }
            items(posFilters) { pos ->
                FilterChip(
                    selected = state.selectedPos == pos,
                    onClick = { vm.onPosSelected(pos) },
                    label = { Text(pos.displayName) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                )
            }
        }

        if (state.query.isBlank()) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(quickSuggestions) { suggestion ->
                    SuggestionChip(
                        onClick = { vm.onQueryChange(suggestion) },
                        label = { Text(suggestion, style = MaterialTheme.typography.labelMedium) }
                    )
                }
            }
        }

        Text(
            text = if (state.query.isBlank()) {
                "${state.results.size} entries (A–Z)"
            } else {
                "${state.results.size} match${if (state.results.size == 1) "" else "es"} for \"${state.query.trim()}\""
            },
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
        )

        if (state.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (state.results.isEmpty()) {
            EmptyStatePanel(
                icon = Icons.Rounded.SearchOff,
                title = "No matching words found",
                message = "Try typing in English, Tamil script (தமிழ்), or phonetic transliteration like \"vanakkam\" or \"mazhai\"."
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(state.results, key = { it.id }) { entry ->
                    WordCard(
                        entry = entry,
                        onClick = { onOpenWord(entry.id) },
                        onToggleBookmark = { vm.toggleBookmark(entry.id) },
                        onSpeakTamil = { vm.speakTamil(entry) }
                    )
                }
                item { Spacer(modifier = Modifier.height(12.dp)) }
            }
        }
    }
}
