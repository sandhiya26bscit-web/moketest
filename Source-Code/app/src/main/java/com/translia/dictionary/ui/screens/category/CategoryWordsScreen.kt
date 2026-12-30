package com.translia.dictionary.ui.screens.category

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.translia.dictionary.di.AppContainer
import com.translia.dictionary.ui.components.BilingualSearchField
import com.translia.dictionary.ui.components.EmptyStatePanel
import com.translia.dictionary.ui.components.WordCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryWordsScreen(
    categoryName: String,
    appContainer: AppContainer,
    onBack: () -> Unit,
    onOpenWord: (Int) -> Unit
) {
    val vm: CategoryWordsViewModel = viewModel(
        key = "category_$categoryName",
        factory = CategoryWordsViewModel.factory(
            categoryName = categoryName,
            repository = appContainer.dictionaryRepository,
            speechManager = appContainer.speechManager
        )
    )
    val state by vm.uiState.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                ),
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                title = {
                    Column {
                        Text(categoryName, style = MaterialTheme.typography.titleLarge)
                        Text(
                            text = "${state.words.size} entries",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            BilingualSearchField(
                query = state.filter,
                onQueryChange = vm::onFilterChange,
                placeholder = "Filter inside $categoryName…",
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
            )
            if (state.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else if (state.words.isEmpty()) {
                EmptyStatePanel(
                    icon = Icons.Rounded.SearchOff,
                    title = "No matching entries",
                    message = "Clear the filter to see all words in $categoryName."
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(state.words, key = { it.id }) { entry ->
                        WordCard(
                            entry = entry,
                            onClick = { onOpenWord(entry.id) },
                            onToggleBookmark = { vm.toggleBookmark(entry.id) },
                            onSpeakTamil = { vm.speakTamil(entry) }
                        )
                    }
                }
            }
        }
    }
}
