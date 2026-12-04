package com.myexpenseslite.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.myexpenseslite.presentation.settings.RestoreBackupViewModel
import com.myexpenseslite.ui.components.isGlassTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RestoreBackupScreen(
    onBack: () -> Unit = {},
    viewModel: RestoreBackupViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) { viewModel.refresh() }

    val folderLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree(),
    ) { uri -> if (uri != null) viewModel.prepareFolder(uri) }

    val fileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri -> if (uri != null) viewModel.prepareFile(uri) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets(0),
        topBar = {
            TopAppBar(
                title = { Text("Restore backup") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = if (isGlassTheme()) Color.Transparent else MaterialTheme.colorScheme.surface,
                ),
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                "Restoring replaces the current local data. The app will restart before the restored data is used.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Button(
                onClick = viewModel::prepareLatestPrivateBackup,
                enabled = !state.isRestoring,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    if (state.hasPrivateBackup) {
                        "Restore latest app backup"
                    } else {
                        "No app-private backup found"
                    },
                    maxLines = 1,
                )
            }

            OutlinedButton(
                onClick = { folderLauncher.launch(null) },
                enabled = !state.isRestoring,
                modifier = Modifier.fillMaxWidth(),
            ) { Text("Restore from backup folder") }

            OutlinedButton(
                onClick = { fileLauncher.launch(arrayOf("*/*")) },
                enabled = !state.isRestoring,
                modifier = Modifier.fillMaxWidth(),
            ) { Text("Restore from file") }

            state.message?.let { message ->
                Text(
                    message,
                    color = if (state.isError) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.primary
                    },
                    style = MaterialTheme.typography.bodyMedium,
                )
                TextButton(onClick = viewModel::clearMessage) { Text("Dismiss") }
            }
        }
    }

    state.pendingUri?.let {
        AlertDialog(
            onDismissRequest = viewModel::cancelPending,
            title = { Text("Restore backup") },
            text = {
                Text(
                    "Restore ${state.pendingName ?: "this backup"}? " +
                        "Current local data will be replaced.",
                )
            },
            confirmButton = {
                TextButton(onClick = viewModel::confirmRestore) { Text("Restore") }
            },
            dismissButton = {
                TextButton(onClick = viewModel::cancelPending) { Text("Cancel") }
            },
        )
    }
}
