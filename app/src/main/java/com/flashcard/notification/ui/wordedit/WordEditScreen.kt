package com.flashcard.notification.ui.wordedit

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.flashcard.notification.domain.model.Word
import com.flashcard.notification.ui.theme.WeightHigh
import com.flashcard.notification.ui.theme.WeightLow
import com.flashcard.notification.ui.theme.WeightMedium

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WordEditScreen(
    viewModel: WordEditViewModel,
    onNavigateBack: () -> Unit,
    wordToEdit: Word? = null
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(wordToEdit) {
        wordToEdit?.let {
            viewModel.onEvent(WordEditEvent.LoadWord(it))
        }
    }

    LaunchedEffect(uiState.saveSuccess) {
        if (uiState.saveSuccess) {
            viewModel.onEvent(WordEditEvent.ResetSaveSuccess)
            onNavigateBack()
        }
    }

    val title = if (uiState.isEditing) "Editar Palavra" else "Adicionar Palavra"

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Voltar"
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { viewModel.onEvent(WordEditEvent.Save) },
                        enabled = uiState.isValid && !uiState.isSaving
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Salvar"
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .imePadding()
                .verticalScroll(rememberScrollState())
        ) {
            OutlinedTextField(
                value = uiState.word,
                onValueChange = { viewModel.onEvent(WordEditEvent.UpdateWord(it)) },
                label = { Text("Palavra *") },
                modifier = Modifier.fillMaxWidth(),
                isError = uiState.wordError != null,
                supportingText = uiState.wordError?.let { { Text(it) } },
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = uiState.translation,
                onValueChange = { viewModel.onEvent(WordEditEvent.UpdateTranslation(it)) },
                label = { Text("Tradução *") },
                modifier = Modifier.fillMaxWidth(),
                isError = uiState.translationError != null,
                supportingText = uiState.translationError?.let { { Text(it) } },
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = uiState.examples,
                onValueChange = { viewModel.onEvent(WordEditEvent.UpdateExamples(it)) },
                label = { Text("Exemplos") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                placeholder = { Text("Um exemplo por linha...") }
            )

            Spacer(modifier = Modifier.height(24.dp))

            WeightSlider(
                weight = uiState.weight,
                onWeightChange = { viewModel.onEvent(WordEditEvent.UpdateWeight(it)) }
            )
        }
    }
}

@Composable
private fun WeightSlider(
    weight: Int,
    onWeightChange: (Int) -> Unit
) {
    Column {
        Text(
            text = "Peso: ${weight}",
            style = MaterialTheme.typography.bodyLarge
        )

        Spacer(modifier = Modifier.height(8.dp))

        val sliderColor = when {
            weight <= 16 -> WeightLow
            weight <= 32 -> WeightMedium
            else -> WeightHigh
        }

        Slider(
            value = weight.toFloat(),
            onValueChange = { onWeightChange(it.toInt()) },
            valueRange = Word.MIN_WEIGHT.toFloat()..Word.MAX_WEIGHT.toFloat(),
            steps = Word.MAX_WEIGHT - Word.MIN_WEIGHT - 1,
            colors = SliderDefaults.colors(
                thumbColor = sliderColor,
                activeTrackColor = sliderColor
            )
        )

        Text(
            text = "Quanto maior o peso, mais a palavra aparece nas notificações",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}