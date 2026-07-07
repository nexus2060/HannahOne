package com.example.hannahone.ui.score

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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.hannahone.ui.localization.AppStrings
import com.example.hannahone.ui.settings.SettingsViewModel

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

    // Dialog state variables
    var newPlayerName by remember { mutableStateOf("") }
    var selectedColorHex by remember { mutableStateOf(viewModel.availableColors.first()) }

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
                actions = {
                    if (state.players.isNotEmpty()) {
                        IconButton(onClick = { viewModel.resetScores() }) {
                            Icon(
                                imageVector = Icons.Default.Restore,
                                contentDescription = AppStrings.get("reset_scores", currentLanguage),
                                tint = if (isDark) Color.White else Color(0xFF0F0C20)
                            )
                        }
                        IconButton(onClick = { viewModel.clearAllPlayers() }) {
                            Icon(
                                imageVector = Icons.Default.DeleteSweep,
                                contentDescription = AppStrings.get("clear_board", currentLanguage),
                                tint = Color.Red.copy(alpha = 0.8f)
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    newPlayerName = ""
                    selectedColorHex = viewModel.availableColors.first()
                    viewModel.openAddPlayerDialog()
                },
                containerColor = Color(0xFF0072ff),
                contentColor = Color.White,
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = AppStrings.get("add_new_player", currentLanguage),
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    ) { paddingValues ->
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(backgroundBrush)
        ) {
            if (state.players.isEmpty()) {
                // Empty State Screen
                Column(
                    modifier = Modifier
                        .fillMaxSize()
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
                }
            } else {
                // Scrollable list of players, centered with limited max-width for landscape view (vertical stacking)
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxHeight()
                            .widthIn(max = 600.dp)
                            .padding(horizontal = 20.dp),
                        contentPadding = PaddingValues(top = 16.dp, bottom = 88.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(state.players, key = { it.id }) { player ->
                            PlayerCard(
                                player = player,
                                onIncrement = { viewModel.incrementScore(player.id) },
                                onDecrement = { viewModel.decrementScore(player.id) }
                            )
                        }
                    }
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
                                    focusedBorderColor = if (isDark) Color(0xFF0072ff) else Color(0xFF0072ff),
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

                            // Color selection row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                viewModel.availableColors.forEach { colorVal ->
                                    val isSelected = selectedColorHex == colorVal
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(Color(colorVal))
                                            .border(
                                                width = if (isSelected) 3.dp else 1.dp,
                                                color = if (isSelected) {
                                                    if (isDark) Color.White else Color(0xFF0F0C20)
                                                } else Color.Transparent,
                                                shape = CircleShape
                                            )
                                            .clickable { selectedColorHex = colorVal },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (isSelected) {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = AppStrings.get("selected", currentLanguage),
                                                tint = Color.DarkGray,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                if (newPlayerName.isNotBlank()) {
                                    viewModel.addPlayer(newPlayerName, selectedColorHex)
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
        }
    }
}

@Composable
fun PlayerCard(
    player: Player,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit
) {
    val themeColor = Color(player.colorHex)
    val textContrastColor = Color(0xFF0F0C20) // Deep Navy for premium contrast on light pastel backgrounds

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(themeColor) // Color the entire card frame of the player fully
            .border(
                width = 1.dp,
                color = Color.Black.copy(alpha = 0.1f),
                shape = RoundedCornerShape(24.dp)
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Player info (Name)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Spacer(modifier = Modifier.width(4.dp))

                Text(
                    text = player.name,
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = textContrastColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    ),
                    maxLines = 1
                )
            }

            // Score details and controllers
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Minus button (translucent dark background with dark icon)
                IconButton(
                    onClick = onDecrement,
                    modifier = Modifier
                        .size(36.dp)
                        .background(textContrastColor.copy(alpha = 0.1f), CircleShape)
                        .border(1.dp, textContrastColor.copy(alpha = 0.2f), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.Remove,
                        contentDescription = "Decrease score",
                        tint = textContrastColor,
                        modifier = Modifier.size(18.dp)
                    )
                }

                // Score text (dark contrast text)
                Text(
                    text = player.score.toString(),
                    style = MaterialTheme.typography.displaySmall.copy(
                        color = textContrastColor,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 32.sp
                    ),
                    modifier = Modifier.padding(horizontal = 16.dp),
                    textAlign = TextAlign.Center
                )

                // Plus button (solid dark navy container with white icon)
                IconButton(
                    onClick = onIncrement,
                    modifier = Modifier
                        .size(36.dp)
                        .background(textContrastColor, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Increase score",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
