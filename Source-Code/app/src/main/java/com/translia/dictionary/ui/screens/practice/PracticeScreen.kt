package com.translia.dictionary.ui.screens.practice

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.translia.dictionary.di.AppContainer
import com.translia.dictionary.ui.components.PartOfSpeechBadge
import com.translia.dictionary.ui.theme.SuccessSage
import com.translia.dictionary.ui.theme.SuccessSageDark

@Composable
fun PracticeScreen(
    appContainer: AppContainer,
    onOpenWord: (Int) -> Unit
) {
    val vm: PracticeViewModel = viewModel(
        factory = PracticeViewModel.factory(
            repository = appContainer.dictionaryRepository,
            preferences = appContainer.userPreferencesRepository,
            speechManager = appContainer.speechManager
        )
    )
    val state by vm.uiState.collectAsStateWithLifecycle()

    if (state.isLoading) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Column {
            Text(
                text = "Practice Studio",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "Strengthen Tamil ↔ English recall daily",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Stats strip
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            PracticeStatCard(
                label = "Best streak",
                value = state.bestStreak.toString(),
                modifier = Modifier.weight(1f)
            )
            PracticeStatCard(
                label = "Answered",
                value = state.totalAnswered.toString(),
                modifier = Modifier.weight(1f)
            )
            val accuracy = if (state.totalAnswered == 0) 0 else {
                (state.totalCorrect * 100) / state.totalAnswered
            }
            PracticeStatCard(
                label = "Accuracy",
                value = "$accuracy%",
                modifier = Modifier.weight(1f)
            )
        }

        // Mode switcher
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ModePill(
                label = "Flashcards",
                selected = state.mode == PracticeMode.FLASHCARDS,
                onClick = { vm.selectMode(PracticeMode.FLASHCARDS) },
                modifier = Modifier.weight(1f)
            )
            ModePill(
                label = "Multiple-Choice Quiz",
                selected = state.mode == PracticeMode.QUIZ,
                onClick = { vm.selectMode(PracticeMode.QUIZ) },
                modifier = Modifier.weight(1f)
            )
        }

        if (state.mode == PracticeMode.FLASHCARDS) {
            FlashcardSection(
                state = state,
                onFlip = vm::flipCard,
                onSwap = vm::toggleCardFrontLanguage,
                onPrev = vm::previousCard,
                onNext = vm::nextCard,
                onShuffle = vm::shuffleDeck,
                onSpeak = vm::speakEntry,
                onOpenWord = onOpenWord
            )
        } else {
            QuizSection(
                state = state,
                onAnswer = vm::answerQuestion,
                onNext = vm::nextQuestion,
                onRestart = vm::restartQuiz
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun PracticeStatCard(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun ModePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
        border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Box(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun FlashcardSection(
    state: PracticeUiState,
    onFlip: () -> Unit,
    onSwap: () -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onShuffle: () -> Unit,
    onSpeak: (com.translia.dictionary.domain.model.DictionaryEntry) -> Unit,
    onOpenWord: (Int) -> Unit
) {
    val card = state.deck.getOrNull(state.cardIndex) ?: return

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Card ${state.cardIndex + 1} of ${state.deck.size}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton(onClick = onSwap) {
                    Icon(Icons.Rounded.SwapHoriz, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (state.tamilOnFront) "TA → EN" else "EN → TA")
                }
                IconButton(onClick = onShuffle) {
                    Icon(Icons.Rounded.Shuffle, contentDescription = "Shuffle deck")
                }
            }
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
                .clip(RoundedCornerShape(24.dp))
                .clickable(onClick = onFlip),
            shape = RoundedCornerShape(24.dp),
            color = if (state.isCardFlipped) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surface
            },
            border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            AnimatedContent(targetState = state.isCardFlipped, label = "flashcardFlip") { flipped ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    PartOfSpeechBadge(pos = card.partOfSpeech)
                    Spacer(modifier = Modifier.height(14.dp))

                    val showTamil = (state.tamilOnFront && !flipped) || (!state.tamilOnFront && flipped)
                    if (showTamil) {
                        Text(
                            text = card.tamilWord,
                            style = MaterialTheme.typography.displaySmall,
                            color = MaterialTheme.colorScheme.primary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = card.transliteration,
                            style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                            color = MaterialTheme.colorScheme.secondary
                        )
                    } else {
                        Text(
                            text = card.englishWord,
                            style = MaterialTheme.typography.displaySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )
                    }

                    if (flipped) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = card.englishDefinition,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            textAlign = TextAlign.Center,
                            maxLines = 3
                        )
                    } else {
                        Spacer(modifier = Modifier.height(20.dp))
                        Text(
                            text = "Tap card to reveal meaning",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(onClick = onPrev, shape = RoundedCornerShape(14.dp)) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Prev")
            }
            Row {
                IconButton(onClick = { onSpeak(card) }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = "Pronounce Tamil word",
                        tint = MaterialTheme.colorScheme.tertiary
                    )
                }
                TextButton(onClick = { onOpenWord(card.id) }) {
                    Text("Details")
                }
            }
            Button(onClick = onNext, shape = RoundedCornerShape(14.dp)) {
                Text("Next")
                Spacer(modifier = Modifier.width(4.dp))
                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun QuizSection(
    state: PracticeUiState,
    onAnswer: (Int) -> Unit,
    onNext: () -> Unit,
    onRestart: () -> Unit
) {
    if (state.questions.isEmpty()) {
        Text("Not enough dictionary entries to generate a quiz yet.")
        return
    }

    if (state.quizCompleted) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.tertiaryContainer
        ) {
            Column(
                modifier = Modifier.padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.EmojiEvents,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.size(48.dp)
                )
                Text(
                    text = "Round complete!",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
                Text(
                    text = "You scored ${state.sessionScore} out of ${state.questions.size}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
                Button(onClick = onRestart, shape = RoundedCornerShape(14.dp)) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Play new round")
                }
            }
        }
        return
    }

    val question = state.questions[state.questionIndex]
    val progress = (state.questionIndex + 1).toFloat() / state.questions.size.toFloat()

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Question ${state.questionIndex + 1} / ${state.questions.size}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "Score: ${state.sessionScore}  •  Streak: ${state.currentStreak}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.secondary
            )
        }
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(50)),
            color = MaterialTheme.colorScheme.secondary
        )

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = if (question.askTamilMeaning) {
                        "Choose the Tamil word for:"
                    } else {
                        "Choose the English meaning for:"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = if (question.askTamilMeaning) {
                        question.promptEntry.englishWord
                    } else {
                        question.promptEntry.tamilWord
                    },
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center
                )
                if (!question.askTamilMeaning) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = question.promptEntry.transliteration,
                        style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }
        }

        question.options.forEachIndexed { index, optionText ->
            val answered = state.selectedOption != null
            val isCorrect = index == question.correctOptionIndex
            val isSelected = index == state.selectedOption

            val successColor = if (MaterialTheme.colorScheme.background.luminance() < 0.5f) {
                SuccessSageDark
            } else {
                SuccessSage
            }
            val bgColor = when {
                !answered -> MaterialTheme.colorScheme.surface
                isCorrect -> successColor.copy(alpha = 0.18f)
                isSelected && !isCorrect -> MaterialTheme.colorScheme.error.copy(alpha = 0.16f)
                else -> MaterialTheme.colorScheme.surface
            }
            val borderColor = when {
                !answered -> MaterialTheme.colorScheme.outlineVariant
                isCorrect -> successColor
                isSelected && !isCorrect -> MaterialTheme.colorScheme.error
                else -> MaterialTheme.colorScheme.outlineVariant
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(enabled = !answered) { onAnswer(index) },
                shape = RoundedCornerShape(14.dp),
                color = bgColor,
                border = BorderStroke(1.2.dp, borderColor)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = optionText,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (answered && isCorrect) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Correct",
                            tint = successColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        if (state.selectedOption != null) {
            Button(
                onClick = onNext,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    if (state.questionIndex + 1 == state.questions.size) "See results" else "Next question"
                )
            }
        }
    }
}
