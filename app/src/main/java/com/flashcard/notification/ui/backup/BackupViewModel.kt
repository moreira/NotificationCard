package com.flashcard.notification.ui.backup

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.flashcard.notification.data.backup.BackupRepository
import com.flashcard.notification.data.backup.BackupSerializer
import com.flashcard.notification.data.repository.WordRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class BackupViewModel(
    private val wordRepository: WordRepository
) {
    private val _uiState = kotlinx.coroutines.flow.MutableStateFlow(BackupUiState())
    val uiState: kotlinx.coroutines.flow.StateFlow<BackupUiState> = _uiState.asStateFlow()

    private var _backupRepository: BackupRepository? = null

    fun getBackupRepository(): BackupRepository {
        return _backupRepository ?: BackupRepository(wordRepository).also { _backupRepository = it }
    }

    fun clearMessage() {
        _uiState.value = _uiState.value.copy(message = null)
    }

    suspend fun exportBackup(context: Context, uri: Uri) {
        _uiState.value = _uiState.value.copy(isLoading = true)
        try {
            val words = getBackupRepository().export()
            val json = BackupSerializer.serialize(words)
            withContext(Dispatchers.IO) {
                context.contentResolver.openOutputStream(uri)?.use { outputStream ->
                    outputStream.write(json.toByteArray(Charsets.UTF_8))
                }
            }
            _uiState.value = _uiState.value.copy(
                isLoading = false,
                message = "${words.size} palavras exportadas"
            )
        } catch (e: Exception) {
            _uiState.value = _uiState.value.copy(
                isLoading = false,
                message = "Erro ao exportar: ${e.message}"
            )
        }
    }

    suspend fun importBackup(context: Context, uri: Uri) {
        _uiState.value = _uiState.value.copy(isLoading = true)
        try {
            val json = withContext(Dispatchers.IO) {
                context.contentResolver.openInputStream(uri)?.use { inputStream ->
                    inputStream.bufferedReader().readText()
                } ?: throw IllegalArgumentException("Não foi possível ler o arquivo")
            }
            val count = getBackupRepository().import(json)
            _uiState.value = _uiState.value.copy(
                isLoading = false,
                message = "$count palavras importadas"
            )
        } catch (e: Exception) {
            _uiState.value = _uiState.value.copy(
                isLoading = false,
                message = "Erro ao importar: arquivo inválido"
            )
        }
    }

    fun getExportFileName(): String {
        val dateFormat = SimpleDateFormat("yyyyMMdd", Locale.US)
        val date = dateFormat.format(Date())
        return "flashcard_backup_$date.json"
    }
}
