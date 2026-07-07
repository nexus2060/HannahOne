package com.example.hannahone.ui.score

import android.content.res.Configuration
import android.view.SoundEffectConstants
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.hannahone.ui.localization.AppStrings
import com.example.hannahone.ui.settings.AppLanguage
import com.example.hannahone.ui.settings.SettingsViewModel

sealed class ColorPickerTarget {
    object NewPlayer : ColorPickerTarget()
    data class ExistingPlayer(val playerId: String) : ColorPickerTarget()
}

// Global gradient definition for Rainbow option
private val rainbowBrush = Brush.linearGradient(
    colors = listOf(
        Color(0xFFFF3B30), // Red
        Color(0xFFFF9500), // Orange
        Color(0xFFFFCC00), // Yellow
        Color(0xFF34C759), // Green
        Color(0xFF007AFF), // Blue
        Color(0xFFAF52DE)  // Purple
    )
)

// Helper function to decide contrast color based on luminance
private fun getContrastColor(player: Player): Color {
    if (player.colorHex == 0x00000001L) {
        return Color.White // White is best on Rainbow with shadow
    }
    val color = Color(player.colorHex)
    val l = 0.299f * color.red + 0.587f * color.green + 0.114f * color.blue
    return if (l > 0.5f) Color.Black else Color.White
}

// Helper function to get correct background brush for player
@Composable
private fun getPlayerBackgroundBrush(player: Player): Brush {
    return if (player.colorHex == 0x00000001L) {
        rainbowBrush
    } else {
        Brush.linearGradient(colors = listOf(Color(player.colorHex), Color(player.colorHex)))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScoreBoardScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ScoreViewModel = viewModel(),
    settingsViewModel: SettingsViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val currentLanguage by settingsViewModel.currentLanguage.collectAsState()

    val isDark = MaterialTheme.colorScheme.background == Color(0xFF0F0C20)
    val backgroundBrush = if (isDark) {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFF0F0C20),
                Color(0xFF15102A),
                Color(0xFF06040A)
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFFF4F3F8),
                Color(0xFFE5E2ED),
                Color(0xFFD4D0E0)
            )
        )
    }

    // Orientation detection
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    // Dialog state variables
    var newPlayerName by remember { mutableStateOf("") }
    var selectedColorHex by remember { mutableStateOf(viewModel.availableColors.first()) }
    var colorPickerTarget by remember { mutableStateOf<ColorPickerTarget?>(null) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundBrush)
    ) {
        if (state.players.isEmpty()) {
            // Empty State Screen
            Scaffold(
                topBar = {
                    TopAppBar(
                        title = {
                            Text(
                                text = AppStrings.get("scoreboard", currentLanguage),
                                color = if (isDark) Color.White else Color(0xFF0F0C20),
                                fontWeight = FontWeight.Bold
                            )
                        },
                        navigationIcon = {
                            IconButton(onClick = onBackClick) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = AppStrings.get("back", currentLanguage),
                                    tint = if (isDark) Color.White else Color(0xFF0F0C20)
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = Color.Transparent
                        )
                    )
                },
                containerColor = Color.Transparent
            ) { paddingValues ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = AppStrings.get("no_players", currentLanguage),
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = Color.Gray,
                            fontWeight = FontWeight.Bold
                        ),
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = AppStrings.get("add_player_prompt", currentLanguage),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = Color.DarkGray
                        ),
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(
                        onClick = {
                            // Immediately open general settings popup to add player
                            viewModel.openSettingsDialog()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0072ff)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = "Add")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = AppStrings.get("add_new_player", currentLanguage))
                    }
                }
            }
        } else {
            // Adaptive full-screen layout for player blocks
            if (isLandscape) {
                Row(
                    modifier = Modifier.fillMaxSize()
                ) {
                    state.players.forEach { player ->
                        PlayerBlock(
                            player = player,
                            isLandscape = true,
                            onIncrement = { viewModel.incrementScore(player.id) },
                            onDecrement = { viewModel.decrementScore(player.id) },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            enableSound = state.enableSound,
                            enableVibration = state.enableVibration
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxSize()
                ) {
                    state.players.forEach { player ->
                        PlayerBlock(
                            player = player,
                            isLandscape = false,
                            onIncrement = { viewModel.incrementScore(player.id) },
                            onDecrement = { viewModel.decrementScore(player.id) },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            enableSound = state.enableSound,
                            enableVibration = state.enableVibration
                        )
                    }
                }
            }

            // Back button and Gear Icon overlaid at Top corners
            val firstPlayerContrast = getContrastColor(state.players.first())
            val lastPlayerContrast = if (isLandscape) getContrastColor(state.players.last()) else firstPlayerContrast

            IconButton(
                onClick = onBackClick,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(16.dp)
                    .statusBarsPadding()
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = AppStrings.get("back", currentLanguage),
                    tint = firstPlayerContrast.copy(alpha = 0.85f),
                    modifier = Modifier.size(32.dp)
                )
            }

            IconButton(
                onClick = { viewModel.openSettingsDialog() },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp)
                    .statusBarsPadding()
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = AppStrings.get("scoreboard_settings", currentLanguage),
                    tint = lastPlayerContrast.copy(alpha = 0.85f),
                    modifier = Modifier.size(32.dp)
                )
            }
        }

        // Add Player Dialog
        if (state.showAddPlayerDialog) {
            AlertDialog(
                onDismissRequest = { viewModel.closeAddPlayerDialog() },
                title = {
                    Text(
                        text = AppStrings.get("add_new_player", currentLanguage),
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Column(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = newPlayerName,
                            onValueChange = { newPlayerName = it },
                            label = { Text(AppStrings.get("player_name", currentLanguage)) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF0072ff),
                                unfocusedBorderColor = if (isDark) Color.White.copy(alpha = 0.2f) else Color.Black.copy(alpha = 0.2f),
                                focusedLabelColor = Color(0xFF0072ff),
                                unfocusedLabelColor = Color.Gray,
                                focusedTextColor = if (isDark) Color.White else Color(0xFF0F0C20),
                                unfocusedTextColor = if (isDark) Color.White else Color(0xFF0F0C20)
                            )
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        Text(
                            text = AppStrings.get("select_theme_color", currentLanguage),
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = if (isDark) Color.White else Color(0xFF0F0C20)
                            )
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // Color selection trigger
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(
                                    if (selectedColorHex == 0x00000001L) rainbowBrush
                                    else Brush.linearGradient(listOf(Color(selectedColorHex), Color(selectedColorHex)))
                                )
                                .border(
                                    width = 2.dp,
                                    color = if (isDark) Color.White else Color.Black,
                                    shape = CircleShape
                                )
                                .clickable { colorPickerTarget = ColorPickerTarget.NewPlayer }
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (newPlayerName.isNotBlank()) {
                                viewModel.addPlayer(newPlayerName, selectedColorHex)
                                newPlayerName = ""
                            }
                        },
                        enabled = newPlayerName.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0072ff))
                    ) {
                        Text(AppStrings.get("add_player", currentLanguage))
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { viewModel.closeAddPlayerDialog() }
                    ) {
                        Text(
                            text = AppStrings.get("cancel", currentLanguage),
                            color = if (isDark) Color.White.copy(alpha = 0.8f) else Color(0xFF0F0C20).copy(alpha = 0.8f)
                        )
                    }
                },
                shape = RoundedCornerShape(20.dp),
                containerColor = if (isDark) Color(0xFF1E1C38) else Color.White,
                titleContentColor = if (isDark) Color.White else Color(0xFF0F0C20),
                textContentColor = if (isDark) Color.White.copy(alpha = 0.8f) else Color(0xFF0F0C20).copy(alpha = 0.8f)
            )
        }

        // Scoreboard General Settings Dialog
        if (state.showSettingsDialog) {
            ScoreboardSettingsDialog(
                state = state,
                viewModel = viewModel,
                currentLanguage = currentLanguage,
                isDark = isDark,
                onColorCircleClick = { colorPickerTarget = it },
                onDismiss = { viewModel.closeSettingsDialog() }
            )
        }

        // Color Picker Grid Dialog (Image 3 implementation)
        if (colorPickerTarget != null) {
            val currentTarget = colorPickerTarget!!
            val currentColor = when (currentTarget) {
                is ColorPickerTarget.NewPlayer -> selectedColorHex
                is ColorPickerTarget.ExistingPlayer -> {
                    state.players.firstOrNull { it.id == currentTarget.playerId }?.colorHex ?: viewModel.availableColors.first()
                }
            }

            PlayerColorDialog(
                currentColorHex = currentColor,
                onColorSelected = { selectedColor ->
                    when (currentTarget) {
                        is ColorPickerTarget.NewPlayer -> {
                            selectedColorHex = selectedColor
                        }
                        is ColorPickerTarget.ExistingPlayer -> {
                            val player = state.players.firstOrNull { it.id == currentTarget.playerId }
                            if (player != null) {
                                viewModel.updatePlayer(currentTarget.playerId, player.name, selectedColor)
                            }
                        }
                    }
                    colorPickerTarget = null
                },
                onDismiss = { colorPickerTarget = null },
                currentLanguage = currentLanguage,
                isDark = isDark
            )
        }

        // Winner Overlay (Confetti + Scores Summary)
        if (state.winnerPlayer != null) {
            WinnerOverlay(
                winner = state.winnerPlayer!!,
                players = state.players,
                onReset = {
                    viewModel.resetScores()
                },
                onClose = {
                    viewModel.dismissWinner()
                },
                currentLanguage = currentLanguage,
                isDark = isDark
            )
        }

        // Tooltip Tip overlay
        if (state.players.isNotEmpty() && state.showTip) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 48.dp)
                    .padding(horizontal = 24.dp)
                    .background(Color.Black.copy(alpha = 0.75f), RoundedCornerShape(12.dp))
                    .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = AppStrings.get("score_tip", currentLanguage),
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                    IconButton(
                        onClick = { viewModel.dismissTip() },
                        modifier = Modifier.size(18.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close Tip",
                            tint = Color.White.copy(alpha = 0.7f),
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PlayerBlock(
    player: Player,
    isLandscape: Boolean,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    modifier: Modifier = Modifier,
    enableSound: Boolean,
    enableVibration: Boolean
) {
    val contrastColor = getContrastColor(player)
    val bgBrush = getPlayerBackgroundBrush(player)

    val view = LocalView.current
    val haptic = LocalHapticFeedback.current

    val shadowStyle = TextStyle(
        shadow = Shadow(
            color = Color.Black.copy(alpha = 0.5f),
            offset = Offset(2f, 2f),
            blurRadius = 4f
        )
    )
    val textStyle = if (player.colorHex == 0x00000001L) shadowStyle else TextStyle.Default

    CompositionLocalProvider(
        LocalContentColor provides contrastColor
    ) {
        Column(
            modifier = modifier
                .background(bgBrush),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Upper Area clickable to Increment Score
            Box(
                modifier = Modifier
                    .weight(3f)
                    .fillMaxWidth()
                    .clickable {
                        if (enableSound) {
                            view.playSoundEffect(SoundEffectConstants.CLICK)
                        }
                        if (enableVibration) {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        }
                        onIncrement()
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = player.score.toString(),
                    fontSize = if (isLandscape) 105.sp else 120.sp,
                    fontWeight = FontWeight.Normal,
                    color = contrastColor,
                    style = textStyle
                )
            }

            // Lower Area clickable to Decrement Score
            Box(
                modifier = Modifier
                    .weight(2f)
                    .fillMaxWidth()
                    .clickable {
                        if (enableSound) {
                            view.playSoundEffect(SoundEffectConstants.CLICK)
                        }
                        if (enableVibration) {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        }
                        onDecrement()
                    },
                contentAlignment = Alignment.TopCenter
            ) {
                Text(
                    text = player.name,
                    fontSize = if (isLandscape) 32.sp else 36.sp,
                    fontWeight = FontWeight.Normal,
                    color = contrastColor,
                    style = textStyle,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun ScoreboardSettingsDialog(
    state: ScoreUiState,
    viewModel: ScoreViewModel,
    currentLanguage: AppLanguage,
    isDark: Boolean,
    onColorCircleClick: (ColorPickerTarget) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = if (isDark) Color(0xFF1E1C38) else Color.White),
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.85f)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .fillMaxSize()
            ) {
                // Header Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = AppStrings.get("scoreboard_settings", currentLanguage),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = if (isDark) Color.White else Color(0xFF0F0C20)
                        )
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = if (isDark) Color.White.copy(alpha = 0.8f) else Color(0xFF0F0C20).copy(alpha = 0.8f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = if (isDark) Color.White.copy(alpha = 0.1f) else Color.Black.copy(alpha = 0.1f))
                Spacer(modifier = Modifier.height(16.dp))

                // Scrollable details list
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Max Score configuration
                        item {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = AppStrings.get("enable_max_score", currentLanguage),
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = if (isDark) Color.White else Color(0xFF0F0C20)
                                        )
                                    )
                                    Switch(
                                        checked = state.maxScore != null,
                                        onCheckedChange = { checked ->
                                            if (checked) {
                                                viewModel.setMaxScore(30) // Default target score is 30
                                            } else {
                                                viewModel.setMaxScore(null)
                                            }
                                        },
                                        colors = SwitchDefaults.colors(
                                            checkedThumbColor = Color(0xFF0072ff),
                                            checkedTrackColor = Color(0xFF0072ff).copy(alpha = 0.5f)
                                        )
                                    )
                                }

                                if (state.maxScore != null) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        IconButton(
                                            onClick = { viewModel.setMaxScore(maxOf(1, state.maxScore - 1)) },
                                            modifier = Modifier
                                                .size(36.dp)
                                                .background(if (isDark) Color.White.copy(alpha = 0.1f) else Color.Black.copy(alpha = 0.05f), CircleShape)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Remove,
                                                contentDescription = "Decrease Max Score",
                                                tint = if (isDark) Color.White else Color(0xFF0F0C20),
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }

                                        Text(
                                            text = state.maxScore.toString(),
                                            style = MaterialTheme.typography.titleLarge.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = if (isDark) Color.White else Color(0xFF0F0C20)
                                            ),
                                            modifier = Modifier.padding(horizontal = 24.dp)
                                        )

                                        IconButton(
                                            onClick = { viewModel.setMaxScore(state.maxScore + 1) },
                                            modifier = Modifier
                                                .size(36.dp)
                                                .background(if (isDark) Color.White.copy(alpha = 0.1f) else Color.Black.copy(alpha = 0.05f), CircleShape)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Add,
                                                contentDescription = "Increase Max Score",
                                                tint = if (isDark) Color.White else Color(0xFF0F0C20),
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            HorizontalDivider(color = if (isDark) Color.White.copy(alpha = 0.1f) else Color.Black.copy(alpha = 0.1f))
                        }

                        // Sound & Vibration controls
                        item {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = AppStrings.get("enable_sound", currentLanguage),
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = if (isDark) Color.White else Color(0xFF0F0C20)
                                        )
                                    )
                                    Switch(
                                        checked = state.enableSound,
                                        onCheckedChange = { viewModel.setSoundEnabled(it) },
                                        colors = SwitchDefaults.colors(
                                            checkedThumbColor = Color(0xFF0072ff),
                                            checkedTrackColor = Color(0xFF0072ff).copy(alpha = 0.5f)
                                        )
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = AppStrings.get("enable_vibration", currentLanguage),
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = if (isDark) Color.White else Color(0xFF0F0C20)
                                        )
                                    )
                                    Switch(
                                        checked = state.enableVibration,
                                        onCheckedChange = { viewModel.setVibrationEnabled(it) },
                                        colors = SwitchDefaults.colors(
                                            checkedThumbColor = Color(0xFF0072ff),
                                            checkedTrackColor = Color(0xFF0072ff).copy(alpha = 0.5f)
                                        )
                                    )
                                }
                            }
                        }

                        item {
                            HorizontalDivider(color = if (isDark) Color.White.copy(alpha = 0.1f) else Color.Black.copy(alpha = 0.1f))
                        }

                        // Existing Players list
                        if (state.players.isNotEmpty()) {
                            items(state.players, key = { it.id }) { player ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Theme color preview circle
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (player.colorHex == 0x00000001L) rainbowBrush
                                                else Brush.linearGradient(listOf(Color(player.colorHex), Color(player.colorHex)))
                                            )
                                            .border(
                                                width = 1.dp,
                                                color = if (isDark) Color.White.copy(alpha = 0.2f) else Color.Black.copy(alpha = 0.2f),
                                                shape = CircleShape
                                            )
                                            .clickable {
                                                onColorCircleClick(ColorPickerTarget.ExistingPlayer(player.id))
                                            }
                                    )

                                    Spacer(modifier = Modifier.width(12.dp))

                                    // Editable player name
                                    OutlinedTextField(
                                        value = player.name,
                                        onValueChange = { newName ->
                                            viewModel.updatePlayer(player.id, newName, player.colorHex)
                                        },
                                        modifier = Modifier.weight(1f),
                                        singleLine = true,
                                        shape = RoundedCornerShape(8.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedTextColor = if (isDark) Color.White else Color(0xFF0F0C20),
                                            unfocusedTextColor = if (isDark) Color.White else Color(0xFF0F0C20),
                                            focusedBorderColor = Color(0xFF0072ff)
                                        )
                                    )

                                    Spacer(modifier = Modifier.width(8.dp))

                                    // Delete player button
                                    IconButton(onClick = { viewModel.deletePlayer(player.id) }) {
                                        Icon(
                                            imageVector = Icons.Default.DeleteSweep,
                                            contentDescription = "Delete player",
                                            tint = Color.Red.copy(alpha = 0.8f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = if (isDark) Color.White.copy(alpha = 0.1f) else Color.Black.copy(alpha = 0.1f))
                Spacer(modifier = Modifier.height(16.dp))

                // Action controls at bottom of settings sheet
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { viewModel.openAddPlayerDialog() },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0072ff)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = "Add")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = AppStrings.get("add_new_player", currentLanguage),
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = { viewModel.resetScores() },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = if (isDark) Color.White else Color(0xFF0F0C20)
                            ),
                            border = BorderStroke(1.dp, if (isDark) Color.White.copy(alpha = 0.2f) else Color(0xFF0F0C20).copy(alpha = 0.2f)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = AppStrings.get("reset_scores", currentLanguage),
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }

                        Button(
                            onClick = { viewModel.clearAllPlayers() },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Red.copy(alpha = 0.8f)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = AppStrings.get("clear_board", currentLanguage),
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }

                    // OK Button to Dismiss Settings Dialog (Returns to Score Board Screen)
                    Button(
                        onClick = onDismiss,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0072ff)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = AppStrings.get("ok", currentLanguage),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PlayerColorDialog(
    currentColorHex: Long,
    onColorSelected: (Long) -> Unit,
    onDismiss: () -> Unit,
    currentLanguage: AppLanguage,
    isDark: Boolean
) {
    val playerPalette = listOf(
        0xFF1565C0L, 0xFF03A9F4L, 0xFF64B5F6L, 0xFF5C6BC0L, 0xFFAB47BCL,
        0xFFE53935L, 0xFFF4511EL, 0xFFFF9800L, 0xFFFFB74DL, 0xFFEF9A9AL,
        0xFFE91E63L, 0xFF00796BL, 0xFF26A69AL, 0xFF8BC34AL, 0xFF81C784L,
        0xFFFFEB3BL, 0xFFFFF59DL, 0xFFFFCC80L, 0xFF9E9E9EL, 0xFFB0BEC5L,
        0xFF8D6E63L, 0xFF5D4037L, 0xFF000000L, 0xFF212121L, 0x00000001L
    )

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = if (isDark) Color(0xFF1E1C38) else Color.White),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .fillMaxWidth()
            ) {
                // Header Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = AppStrings.get("player_color_title", currentLanguage),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = if (isDark) Color.White else Color(0xFF0F0C20)
                        )
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = if (isDark) Color.White.copy(alpha = 0.8f) else Color(0xFF0F0C20).copy(alpha = 0.8f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Current color row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = AppStrings.get("current_color", currentLanguage) + " ",
                        style = MaterialTheme.typography.bodyLarge.copy(
                            color = if (isDark) Color.White.copy(alpha = 0.9f) else Color(0xFF0F0C20).copy(alpha = 0.9f)
                        )
                    )
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(
                                if (currentColorHex == 0x00000001L) rainbowBrush
                                else Brush.linearGradient(listOf(Color(currentColorHex), Color(currentColorHex)))
                            )
                            .border(
                                width = 1.dp,
                                color = if (isDark) Color.White.copy(alpha = 0.2f) else Color.Black.copy(alpha = 0.2f),
                                shape = CircleShape
                            )
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = if (isDark) Color.White.copy(alpha = 0.1f) else Color.Black.copy(alpha = 0.1f))
                Spacer(modifier = Modifier.height(16.dp))

                // 5x5 Color Picker Grid
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    for (rowIndex in 0 until 5) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            for (colIndex in 0 until 5) {
                                val colorVal = playerPalette[rowIndex * 5 + colIndex]
                                val isSelected = currentColorHex == colorVal

                                Box(
                                    modifier = Modifier.size(44.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isSelected) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .border(
                                                    width = 2.dp,
                                                    color = if (colorVal == 0x00000001L) Color.Gray else Color(colorVal),
                                                    shape = CircleShape
                                                )
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .size(if (isSelected) 34.dp else 40.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (colorVal == 0x00000001L) rainbowBrush
                                                else Brush.linearGradient(listOf(Color(colorVal), Color(colorVal)))
                                            )
                                            .clickable {
                                                onColorSelected(colorVal)
                                            }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

class ConfettiParticle(
    var x: Float,
    var y: Float,
    var speedY: Float,
    var speedX: Float,
    val color: Color,
    val size: Float,
    var rotation: Float,
    var rotationSpeed: Float
)

@Composable
fun ConfettiEffect(modifier: Modifier = Modifier) {
    val particles = remember {
        List(100) {
            ConfettiParticle(
                x = (0..1000).random().toFloat() / 1000f,
                y = -(0..500).random().toFloat() / 500f,
                speedY = (5..15).random().toFloat() / 300f,
                speedX = (-3..3).random().toFloat() / 300f,
                color = listOf(
                    Color(0xFFFF3B30), Color(0xFFFF9500), Color(0xFFFFCC00),
                    Color(0xFF34C759), Color(0xFF007AFF), Color(0xFFAF52DE), Color(0xFFFF2D55)
                ).random(),
                size = (10..24).random().toFloat(),
                rotation = (0..360).random().toFloat(),
                rotationSpeed = (-5..5).random().toFloat()
            )
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "ConfettiTransition")
    val progress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ConfettiProgress"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val frameTrigger = progress // Reference progress to trigger redraws
        particles.forEach { p ->
            p.y += p.speedY
            p.x += p.speedX
            p.rotation += p.rotationSpeed

            if (p.y > 1.05f) {
                p.y = -0.05f
                p.x = (0..1000).random().toFloat() / 1000f
            }
            if (p.x < -0.05f || p.x > 1.05f) {
                p.speedX = -p.speedX
            }

            val drawX = p.x * size.width
            val drawY = p.y * size.height

            rotate(p.rotation, pivot = Offset(drawX, drawY)) {
                drawRect(
                    color = p.color,
                    topLeft = Offset(drawX - p.size / 2, drawY - p.size / 4),
                    size = Size(p.size, p.size / 2)
                )
            }
        }
    }
}

@Composable
fun WinnerOverlay(
    winner: Player,
    players: List<Player>,
    onReset: () -> Unit,
    onClose: () -> Unit,
    currentLanguage: AppLanguage,
    isDark: Boolean
) {
    val sortedPlayers = remember(players) {
        players.sortedByDescending { it.score }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.75f)),
        contentAlignment = Alignment.Center
    ) {
        ConfettiEffect(modifier = Modifier.fillMaxSize())

        Card(
            modifier = Modifier
                .fillMaxWidth(0.85f)
                .padding(16.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = if (isDark) Color(0xFF1E1C38) else Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "🏆",
                    fontSize = 64.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = AppStrings.get("winner_title", currentLanguage),
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isDark) Color.White else Color(0xFF0F0C20)
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                val winnerBrush = getPlayerBackgroundBrush(winner)
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(winnerBrush)
                        .padding(horizontal = 24.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = winner.name,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = getContrastColor(winner),
                            fontSize = 24.sp
                        )
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = AppStrings.get("score_summary", currentLanguage),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = if (isDark) Color.White.copy(alpha = 0.7f) else Color(0xFF0F0C20).copy(alpha = 0.7f)
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    sortedPlayers.forEach { p ->
                        val isCurrentWinner = p.id == winner.id
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isCurrentWinner) (if (isDark) Color.White.copy(alpha = 0.05f) else Color.Black.copy(alpha = 0.03f)) else Color.Transparent)
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (p.colorHex == 0x00000001L) rainbowBrush
                                            else Brush.linearGradient(listOf(Color(p.colorHex), Color(p.colorHex)))
                                        )
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = p.name,
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontWeight = if (isCurrentWinner) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isDark) Color.White else Color(0xFF0F0C20)
                                    )
                                )
                                if (isCurrentWinner) {
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(text = "👑", fontSize = 14.sp)
                                }
                            }
                            Text(
                                text = p.score.toString(),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = if (isDark) Color.White else Color(0xFF0F0C20)
                                )
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onClose,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = if (isDark) Color.White else Color(0xFF0F0C20)
                        ),
                        border = BorderStroke(1.dp, if (isDark) Color.White.copy(alpha = 0.2f) else Color(0xFF0F0C20).copy(alpha = 0.2f)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = AppStrings.get("close", currentLanguage),
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Button(
                        onClick = onReset,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0072ff)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = AppStrings.get("new_game", currentLanguage),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
