package com.flashcard.notification

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.flashcard.notification.data.repository.SettingsRepository
import com.flashcard.notification.data.repository.WordRepository
import com.flashcard.notification.domain.model.Word
import com.flashcard.notification.notification.NotificationHelper
import com.flashcard.notification.notification.SchedulerHelper
import com.flashcard.notification.notification.TimerScheduler
import com.flashcard.notification.notification.SchedulerHelperTimerScheduler
import com.flashcard.notification.ui.settings.SettingsScreen
import com.flashcard.notification.ui.settings.SettingsViewModel
import com.flashcard.notification.ui.main.MainScreen
import com.flashcard.notification.ui.main.MainViewModel
import com.flashcard.notification.ui.wordedit.WordEditScreen
import com.flashcard.notification.ui.wordedit.WordEditViewModel
import com.flashcard.notification.ui.wordedit.WordEditEvent
import com.flashcard.notification.ui.wordlist.WordListScreen
import com.flashcard.notification.ui.wordlist.WordListViewModel
import com.flashcard.notification.ui.wordlist.WordListEvent
import com.flashcard.notification.ui.components.WeightBadge
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.UUID

sealed class Screen(val route: String) {
    data object WordList : Screen("word_list")
    data object Main : Screen("main")
    data object FlashCard : Screen("flash_card/{wordId}") {
        fun createRoute(wordId: String): String = "flash_card/$wordId"
    }
    data object WordEdit : Screen("word_edit/{wordId}") {
        fun createRoute(wordId: String? = null): String {
            return if (wordId != null) "word_edit/$wordId" else "word_edit/-1"
        }
    }
    data object Settings : Screen("settings")
}

@Composable
fun FlashCardNavHost(
    initialWordId: String? = null
) {
    val navController = rememberNavController()
    val context = LocalContext.current
    val application = context.applicationContext as FlashCardApp
    val wordRepository = WordRepository(application.database.wordDao())
    val settingsRepository = SettingsRepository(application.sharedPreferences)

    NavHost(
        navController = navController,
        startDestination = Screen.Main.route
    ) {
        composable(Screen.Main.route) {
            val viewModel: MainViewModel = viewModel(
                factory = MainViewModel.Factory(wordRepository)
            )

            // This will recompose when initialWordId changes
            LaunchedEffect(initialWordId) {
                initialWordId?.let { wordId ->
                    val uuid = try {
                        UUID.fromString(wordId)
                    } catch (e: IllegalArgumentException) {
                        null
                    }
                    if (uuid != null) {
                        viewModel.loadCardById(uuid)
                    } else {
                        viewModel.loadRandomCard()
                    }
                } ?: run {
                    viewModel.loadRandomCard()
                }
            }

            MainScreen(
                viewModel = viewModel,
                onNavigateToWordList = {
                    navController.navigate(Screen.WordList.route)
                },
                onNavigateToSettings = {
                    navController.navigate(Screen.Settings.route)
                }
            )
        }

        composable(Screen.WordList.route) {
            val viewModel: WordListViewModel = viewModel(
                factory = WordListViewModel.Factory(wordRepository)
            )
            WordListScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToEdit = { word ->
                    if (word != null) {
                        navController.navigate(Screen.WordEdit.createRoute(word.id.toString()))
                    } else {
                        navController.navigate(Screen.WordEdit.createRoute(null))
                    }
                },
                onNavigateToSettings = {
                    navController.navigate(Screen.Settings.route)
                }
            )
        }

        composable(
            route = Screen.FlashCard.route,
            arguments = listOf(
                navArgument("wordId") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val wordIdString = backStackEntry.arguments?.getString("wordId")
            val wordId = wordIdString?.let {
                try {
                    UUID.fromString(it)
                } catch (e: IllegalArgumentException) {
                    null
                }
            }

            FlashCardScreen(
                wordId = wordId,
                wordRepository = wordRepository,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToEdit = { wordId ->
                    navController.navigate(Screen.WordEdit.createRoute(wordId.toString()))
                },
                onNavigateToList = {
                    navController.navigate(Screen.Main.route) {
                        popUpTo(Screen.Main.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Settings.route) {
            val timerScheduler = SchedulerHelperTimerScheduler(context)
            val scope = rememberCoroutineScope()
            val viewModel = SettingsViewModel(settingsRepository, timerScheduler, scope)
            SettingsScreen(
                viewModel = viewModel,
                wordRepository = wordRepository,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.WordEdit.route,
            arguments = listOf(
                navArgument("wordId") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val wordIdString = backStackEntry.arguments?.getString("wordId")
            val wordId = try {
                if (wordIdString != "-1") UUID.fromString(wordIdString) else null
            } catch (e: IllegalArgumentException) {
                null
            }

            val viewModel: WordEditViewModel = viewModel(
                factory = WordEditViewModel.Factory(wordRepository)
            )

            var wordToEdit by remember { mutableStateOf<Word?>(null) }

            LaunchedEffect(wordId) {
                if (wordId != null) {
                    viewModel.loadWordById(wordId)
                } else {
                    viewModel.onEvent(WordEditEvent.ClearFields)
                }
            }

            WordEditScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() },
                wordToEdit = wordToEdit
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FlashCardScreen(
    wordId: UUID?,
    wordRepository: WordRepository,
    onNavigateBack: () -> Unit,
    onNavigateToEdit: (UUID) -> Unit,
    onNavigateToList: () -> Unit
) {
    var word by remember { mutableStateOf<Word?>(null) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(wordId) {
        if (wordId != null) {
            word = wordRepository.getWordById(wordId)
        }
        isLoading = false
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Flash Card") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Voltar"
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentAlignment = Alignment.Center
        ) {
            if (isLoading) {
                Text("Carregando...")
            } else if (word == null) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Palavra não encontrada",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Voltar para lista",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.clickable { onNavigateToList() }
                    )
                }
            } else {
                FlashCardContent(
                    word = word!!,
                    onEdit = { onNavigateToEdit(word!!.id) },
                    onShowMore = { newWeight ->
                        word!!.let {
                            val updated = it.withNewWeight(newWeight)
                            word = updated
                        }
                    },
                    onShowLess = { newWeight ->
                        word!!.let {
                            val updated = it.withNewWeight(newWeight)
                            word = updated
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun FlashCardContent(
    word: Word,
    onEdit: () -> Unit,
    onShowMore: (Int) -> Unit,
    onShowLess: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = word.word,
            style = MaterialTheme.typography.displayMedium,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = word.translation,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center
        )
        if (word.examples.isNotBlank()) {
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = word.examples,
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.height(32.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Mostrar mais",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.clickable {
                    val newWeight = (word.weight + 1).coerceAtMost(Word.MAX_WEIGHT)
                    onShowMore(newWeight)
                }
            )
            WeightBadge(weight = word.weight)
            Text(
                text = "Mostrar menos",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.clickable {
                    val newWeight = (word.weight - 1).coerceAtLeast(Word.MIN_WEIGHT)
                    onShowLess(newWeight)
                }
            )
        }
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "Editar",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.clickable { onEdit() }
        )
    }
}