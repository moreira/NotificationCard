package com.flashcard.notification.ui.main

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.flashcard.notification.domain.model.Word
import com.flashcard.notification.ui.components.WeightBadge

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    viewModel: MainViewModel,
    onNavigateToWordList: () -> Unit,
    onNavigateToSettings: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

//    LaunchedEffect(Unit) {
//        viewModel.loadRandomCard()
//    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Flash Card") },
                actions = {
                    IconButton(onClick = onNavigateToWordList) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Editar Vocabulário"
                        )
                    }
                    IconButton(onClick = onNavigateToSettings) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Configurações"
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            when {
                uiState.isLoading -> {
                    CircularProgressIndicator()
                }
                uiState.isEmpty -> {
                    EmptyStateContent(onNavigateToWordList = onNavigateToWordList)
                }
                else -> {
                    MainContent(
                        word = uiState.flashCardWord!!,
                        isRevealed = uiState.isRevealed,
                        onToggleReveal = { viewModel.onEvent(MainEvent.ToggleReveal) },
                        onRefreshCard = { viewModel.loadRandomCard() },
                        onShowMore = { viewModel.onEvent(MainEvent.ShowMore) },
                        onShowLess = { viewModel.onEvent(MainEvent.ShowLess) }
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyStateContent(
    onNavigateToWordList: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Adicione palavras para começar",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(24.dp))
        Button(onClick = onNavigateToWordList) {
            Icon(
                imageVector = Icons.Default.Edit,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.size(8.dp))
            Text("Editar Vocabulário")
        }
    }
}

@Composable
private fun MainContent(
    word: Word,
    isRevealed: Boolean,
    onToggleReveal: () -> Unit,
    onRefreshCard: () -> Unit,
    onShowMore: () -> Unit,
    onShowLess: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        FlashCardBox(
            word = word,
            isRevealed = isRevealed,
            onToggleReveal = onToggleReveal,
            modifier = Modifier.heightIn(max = 400.dp)
        )

        Spacer(modifier = Modifier.height(32.dp))

        RevealedActions(
            weight = word.weight,
            onShowMore = onShowMore,
            onShowLess = onShowLess
        )

        Spacer(modifier = Modifier.height(24.dp))

        RefreshButton(onClick = onRefreshCard)

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
private fun FlashCardBox(
    word: Word,
    isRevealed: Boolean,
    onToggleReveal: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize()
            .clickable(onClick = onToggleReveal),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            if (isRevealed) {
                RevealedContent(word = word)
            } else {
                HiddenContent(word = word)
            }
        }
    }
}

@Composable
private fun HiddenContent(word: Word) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = word.word,
            style = MaterialTheme.typography.displaySmall,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Toque para revelar",
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
        )
    }
}

@Composable
private fun RevealedContent(word: Word) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(scrollState),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = word.word,
            style = MaterialTheme.typography.displaySmall,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "─────",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = word.translation,
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.primary
        )
        if (word.examples.isNotBlank()) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = word.examples,
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        WeightBadge(weight = word.weight)
    }
}

@Composable
private fun RevealedActions(
    weight: Int,
    onShowMore: () -> Unit,
    onShowLess: () -> Unit
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(24.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TextButton(onClick = onShowLess) {
            Text("Mostrar menos")
        }
        WeightBadge(weight = weight)
        TextButton(onClick = onShowMore) {
            Text("Mostrar mais")
        }
    }
}

@Composable
private fun RefreshButton(
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        )
    ) {
        Icon(
            imageVector = Icons.Default.Refresh,
            contentDescription = null,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.size(8.dp))
        Text(text = "Próxima Palavra")
    }
}