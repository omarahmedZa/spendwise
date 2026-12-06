package com.myexpenseslite.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import com.myexpenseslite.ui.components.GlassCard
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.myexpenseslite.presentation.settings.ThemeViewModel
import com.myexpenseslite.ui.LocalRestartApp
import com.myexpenseslite.ui.components.GlassPageSurface
import com.myexpenseslite.ui.components.isGlassTheme
import com.myexpenseslite.ui.components.SpendwiseLogo
import com.myexpenseslite.ui.theme.ThemeMode
import com.myexpenseslite.ui.theme.ThemePalette
import com.myexpenseslite.ui.theme.ThemeSettings
import com.myexpenseslite.ui.theme.ThemeStyle

private val ThemeSettingsSaver = listSaver<ThemeSettings, Any>(
    save = {
        listOf(
            it.style.name,
            it.palette.name,
            it.mode.name,
            it.chosen,
            it.reduceEffects,
            it.highContrast,
            it.glassClear,
        )
    },
    restore = {
        ThemeSettings(
            style = ThemeStyle.valueOf(it[0] as String),
            palette = ThemePalette.valueOf(it[1] as String),
            mode = ThemeMode.valueOf(it[2] as String),
            chosen = it[3] as Boolean,
            reduceEffects = it[4] as Boolean,
            highContrast = it[5] as Boolean,
            glassClear = it[6] as Boolean,
        )
    },
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThemeSetupScreen(
    isInitial: Boolean,
    onDone: () -> Unit,
    onBack: () -> Unit = {},
    viewModel: ThemeViewModel = hiltViewModel(),
) {
    val saved = remember { viewModel.persistedSettings() }
    val running = remember { viewModel.runningSettings() }
    var draft by rememberSaveable(stateSaver = ThemeSettingsSaver) { mutableStateOf(saved) }
    var showRestart by rememberSaveable { mutableStateOf(false) }
    val restart = LocalRestartApp.current
    val previewDark = when (draft.mode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val previewAccent = if (previewDark) draft.palette.darkPrimary else draft.palette.lightPrimary

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets(0),
        topBar = {
            if (!isInitial) {
                TopAppBar(
                    title = { Text("Appearance") },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = if (isGlassTheme()) Color.Transparent else MaterialTheme.colorScheme.surface,
                    ),
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    },
                )
            }
        },
    ) { innerPadding ->
        GlassPageSurface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            if (isInitial) {
                Text(
                    "Make Spendwise yours",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    "Choose a design and a color palette. You can change this later from More.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                SpendwiseLogo(size = 64.dp)
                Spacer(Modifier.width(14.dp))
                Column {
                    Text("Spendwise", style = MaterialTheme.typography.titleLarge)
                    Text(
                        "Local-first money tracking",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Text("Design", style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ThemeStyle.entries.forEach { style ->
                    val selected = draft.style == style
                    GlassCard(
                        onClick = { draft = draft.copy(style = style) },
                        modifier = Modifier
                            .weight(1f)
                            .semantics {
                                this.selected = selected
                                role = Role.RadioButton
                                contentDescription = "${style.label} design"
                            },
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (selected) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerHigh
                            },
                        ),
                        border = if (selected) {
                            BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
                        } else {
                            BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                        },
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(style.label, style = MaterialTheme.typography.titleSmall)
                            Text(
                                when (style) {
                                    ThemeStyle.MATERIAL -> "Clean Material 3 surfaces"
                                    ThemeStyle.LIQUID_GLASS -> "Translucent glass and motion"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            if (draft.style == ThemeStyle.LIQUID_GLASS) {
                Text("Glass style", style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = !draft.glassClear,
                        onClick = { draft = draft.copy(glassClear = false) },
                        label = { Text("Regular") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        ),
                    )
                    FilterChip(
                        selected = draft.glassClear,
                        onClick = { draft = draft.copy(glassClear = true) },
                        label = { Text("Clear") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        ),
                    )
                }
                Text(
                    if (draft.glassClear) {
                        "Thin, highly transparent lens. Best over photos, charts, or colourful content."
                    } else {
                        "Frosted, milky glass. Adapts to any content and keeps labels readable."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Text("Color palette", style = MaterialTheme.typography.titleMedium)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                ThemePalette.entries.forEach { palette ->
                    val selected = draft.palette == palette
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .selectable(
                                selected = selected,
                                role = Role.RadioButton,
                                onClick = { draft = draft.copy(palette = palette) },
                            )
                            .padding(vertical = 4.dp, horizontal = 3.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(palette.lightPrimary)
                                .border(
                                    width = if (selected) 3.dp else 1.dp,
                                    color = if (selected) {
                                        MaterialTheme.colorScheme.onSurface
                                    } else {
                                        MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                                    },
                                    shape = CircleShape,
                                ),
                        )
                        Text(
                            palette.label,
                            fontSize = 10.sp,
                            color = if (selected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            maxLines = 1,
                        )
                    }
                }
            }

            Text("Mode", style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ThemeMode.entries.forEach { mode ->
                    FilterChip(
                        selected = draft.mode == mode,
                        onClick = { draft = draft.copy(mode = mode) },
                        label = { Text(mode.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        ),
                    )
                }
            }

            if (draft.style == ThemeStyle.LIQUID_GLASS) {
                Text("Accessibility", style = MaterialTheme.typography.titleMedium)
                ThemeToggleRow(
                    title = "Reduce effects",
                    description = "Solid navigation bar, static background, and less motion.",
                    checked = draft.reduceEffects,
                    onCheckedChange = { draft = draft.copy(reduceEffects = it) },
                )
                ThemeToggleRow(
                    title = "High contrast",
                    description = "Stronger borders and ink for easier reading.",
                    checked = draft.highContrast,
                    onCheckedChange = { draft = draft.copy(highContrast = it) },
                )
            }

            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                ),
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    SpendwiseLogo(size = 52.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Preview", style = MaterialTheme.typography.labelMedium)
                        Text(
                            "Your palette, your icon",
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }
                    Text(
                        "0.00",
                        style = MaterialTheme.typography.titleLarge,
                        color = previewAccent,
                    )
                }
            }

            Button(
                onClick = {
                    if (isInitial) {
                        // Relaunch so the activity starts under the matching launcher alias.
                        viewModel.applyNow(draft.copy(chosen = true))
                        restart()
                    } else if (draft == running) {
                        // Done means no change: discard any pending save that was never applied.
                        if (saved != running) viewModel.savePending(running.copy(chosen = true))
                        onDone()
                    } else {
                        // Save only. The running theme stays untouched until the user
                        // explicitly restarts from the dialog below.
                        viewModel.savePending(draft.copy(chosen = true))
                        showRestart = true
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(if (isInitial) "Continue" else "Done")
            }

            if (isInitial) {
                Text(
                    "You can restore a backup from the welcome screen if you are moving from an old phone.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        }
    }

    if (showRestart) {
        AlertDialog(
            onDismissRequest = { showRestart = false },
            title = { Text("Restart required") },
            text = {
                Text(
                    "Your new look is saved. Restart Spendwise to apply the design, " +
                        "colors, and launcher icon.",
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showRestart = false
                        restart()
                    },
                ) { Text("Restart app") }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showRestart = false
                        onDone()
                    },
                ) { Text("Later") }
            },
        )
    }
}

@Composable
private fun ThemeToggleRow(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(
                value = checked,
                role = Role.Switch,
                onValueChange = onCheckedChange,
            )
            .semantics(mergeDescendants = true) { },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(
                description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(checked = checked, onCheckedChange = null)
    }
}
