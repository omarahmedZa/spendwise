package com.myexpenseslite.presentation.settings

import android.content.Context
import android.net.Uri
import androidx.documentfile.provider.DocumentFile
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.myexpenseslite.data.backup.BackupFileNames
import com.myexpenseslite.data.backup.BackupManager
import com.myexpenseslite.data.backup.BackupPreferences
import com.myexpenseslite.data.backup.BackupResult
import com.myexpenseslite.data.backup.BackupRetention
import com.myexpenseslite.data.backup.RestoreRestartState
import com.myexpenseslite.data.preferences.UserPreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class RestoreBackupUiState(
    val isRestoring: Boolean = false,
    val hasPrivateBackup: Boolean = false,
    val pendingName: String? = null,
    val pendingUri: String? = null,
    val message: String? = null,
    val isError: Boolean = false,
)

@HiltViewModel
class RestoreBackupViewModel @Inject constructor(
    private val backupManager: BackupManager,
    private val backupPreferences: BackupPreferences,
    private val userPreferencesRepository: UserPreferencesRepository,
    @ApplicationContext private val context: Context,
) : ViewModel() {

    private val _uiState = MutableStateFlow(RestoreBackupUiState())
    val uiState: StateFlow<RestoreBackupUiState> = _uiState.asStateFlow()

    fun refresh() {
        val hasPrivate = BackupFileNames.latestPrivateBackup(context.filesDir) != null
        _uiState.update { it.copy(hasPrivateBackup = hasPrivate) }
    }

    fun prepareLatestPrivateBackup() {
        val file = BackupFileNames.latestPrivateBackup(context.filesDir)
        if (file == null) {
            _uiState.update {
                it.copy(message = "No app-private backup found.", isError = true)
            }
            return
        }
        _uiState.update {
            it.copy(
                pendingName = file.name,
                pendingUri = Uri.fromFile(file).toString(),
                message = null,
                isError = false,
            )
        }
    }

    fun prepareFolder(treeUri: Uri) {
        viewModelScope.launch {
            val flags = android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION or
                android.content.Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            runCatching { context.contentResolver.takePersistableUriPermission(treeUri, flags) }
            backupPreferences.folderUri = treeUri.toString()
            val folder = withContext(Dispatchers.IO) {
                runCatching { DocumentFile.fromTreeUri(context, treeUri) }.getOrNull()
            }
            if (folder == null) {
                _uiState.update {
                    it.copy(message = "The selected folder is not available.", isError = true)
                }
                return@launch
            }
            val candidate = withContext(Dispatchers.IO) {
                folder.listFiles()
                    .filter {
                        it.isFile &&
                            it.name?.startsWith(BackupRetention.FILE_PREFIX) == true &&
                            it.name?.endsWith(BackupRetention.FILE_SUFFIX) == true
                    }
                    .maxByOrNull { it.name.orEmpty() }
            }
            if (candidate == null) {
                _uiState.update {
                    it.copy(message = "No Spendwise backup found in that folder.", isError = true)
                }
            } else {
                _uiState.update {
                    it.copy(
                        pendingName = candidate.name,
                        pendingUri = candidate.uri.toString(),
                        message = null,
                        isError = false,
                    )
                }
            }
        }
    }

    fun prepareFile(uri: Uri) {
        _uiState.update {
            it.copy(
                pendingName = uri.lastPathSegment ?: "backup file",
                pendingUri = uri.toString(),
                message = null,
                isError = false,
            )
        }
    }

    fun cancelPending() {
        _uiState.update { it.copy(pendingName = null, pendingUri = null) }
    }

    fun confirmRestore() {
        val uri = _uiState.value.pendingUri ?: return
        _uiState.update { it.copy(isRestoring = true, pendingName = null, pendingUri = null) }
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) { backupManager.restoreBackup(Uri.parse(uri)) }
            when (result) {
                BackupResult.Success -> {
                    // The backup contains the database, not the onboarding flag. Mark it
                    // complete so the restarted app opens on Transactions instead of
                    // staying on the welcome page with restored data behind it.
                    userPreferencesRepository.setOnboardingCompleted(
                        userPreferencesRepository.getCurrencyCode(),
                    )
                    // The restored database may contain emoji icons or a flat category tree.
                    // Invalidate the one-time repairs so the next launch fixes them again.
                    userPreferencesRepository.categorySymbolVersion = 0
                    userPreferencesRepository.categoryRepairVersion = 0
                    RestoreRestartState.markRestartRequired()
                    _uiState.update {
                        it.copy(
                            isRestoring = false,
                            message = "Backup restored. Restart the app before using it.",
                            isError = false,
                        )
                    }
                }
                is BackupResult.Error -> {
                    _uiState.update {
                        it.copy(isRestoring = false, message = result.message, isError = true)
                    }
                }
            }
        }
    }

    fun clearMessage() {
        _uiState.update { it.copy(message = null, isError = false) }
    }
}
