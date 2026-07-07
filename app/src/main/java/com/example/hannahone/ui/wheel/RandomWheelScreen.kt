package com.example.hannahone.ui.wheel

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.hannahone.ui.localization.AppStrings
import com.example.hannahone.ui.settings.SettingsViewModel
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RandomWheelScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: WheelViewModel = viewModel(),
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

    // Animate rotation angle using EaseOutCubic for realistic slow-down
    val rotationAngle by animateFloatAsState(
        targetValue = state.targetRotationAngle,
        animationSpec = tween(
            durationMillis = 4000,
            easing = EaseOutCubic
        ),
        finishedListener = {
            if (state.isSpinning) {
                viewModel.finishSpinning()
            }
        },
        label = "WheelRotation"
    )

    // Calculate cycling letters based on rotation angle to show rapid changes in the center
    val displayLetter = if (state.isSpinning && state.activeLetters.isNotEmpty()) {
        val index = (rotationAngle / 15f).toInt() % state.activeLetters.size
        state.activeLetters[index]
    } else {
        state.selectedLetter ?: "?"
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = AppStrings.get("wheel_title", currentLanguage),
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
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(backgroundBrush)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(16.dp))

                // Selector for Character Set
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(if (isDark) Color.White.copy(alpha = 0.05f) else Color.Black.copy(alpha = 0.05f), RoundedCornerShape(12.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TabButton(
                        text = AppStrings.get("english_set", currentLanguage),
                        isSelected = state.charSet == CharSet.ENGLISH,
                        isDark = isDark,
                        onClick = { viewModel.setCharSet(CharSet.ENGLISH) },
                        modifier = Modifier.weight(1f)
                    )
                    TabButton(
                        text = AppStrings.get("thai_set", currentLanguage),
                        isSelected = state.charSet == CharSet.THAI,
                        isDark = isDark,
                        onClick = { viewModel.setCharSet(CharSet.THAI) },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Visual Wheel Container
                Box(
                    modifier = Modifier
                        .size(240.dp)
                        .align(Alignment.CenterHorizontally),
                    contentAlignment = Alignment.Center
                ) {
                    // Glowing outer ring and wheel spokes
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer { rotationZ = rotationAngle }
                    ) {
                        val radius = size.minDimension / 2
                        val center = Offset(size.width / 2, size.height / 2)
                        val arcRadius = radius - 12f
                        val arcSize = Size(arcRadius * 2, arcRadius * 2)
                        val arcTopLeft = Offset(center.x - arcRadius, center.y - arcRadius)

                        // Draw colorful glowing neon sectors
                        val divisions = 12
                        val anglePerSector = 360f / divisions
                        val sectorColors = listOf(
                            Color(0xFFFF007F).copy(alpha = 0.45f), // Neon Pink
                            Color(0xFF8E2DE2).copy(alpha = 0.45f), // Deep Purple
                            Color(0xFF00F2FE).copy(alpha = 0.45f), // Cyan
                            Color(0xFFFFD700).copy(alpha = 0.45f), // Gold
                            Color(0xFF4FACFE).copy(alpha = 0.45f), // Soft Blue
                            Color(0xFFFF8C00).copy(alpha = 0.45f), // Orange
                            Color(0xFF39FF14).copy(alpha = 0.45f), // Neon Green
                            Color(0xFFC71585).copy(alpha = 0.45f), // Magenta
                            Color(0xFF00FFCC).copy(alpha = 0.45f), // Mint
                            Color(0xFFFF4500).copy(alpha = 0.45f), // Flame Orange
                            Color(0xFF9400D3).copy(alpha = 0.45f), // Violet
                            Color(0xFF00E5FF).copy(alpha = 0.45f)  // Aqua
                        )

                        for (i in 0 until divisions) {
                            val startAngle = i * anglePerSector
                            drawArc(
                                color = sectorColors[i % sectorColors.size],
                                startAngle = startAngle,
                                sweepAngle = anglePerSector,
                                useCenter = true,
                                topLeft = arcTopLeft,
                                size = arcSize
                            )
                        }

                        // Base outer neon ring
                        drawCircle(
                            brush = Brush.sweepGradient(
                                colors = listOf(
                                    Color(0xFF8E2DE2),
                                    Color(0xFF4A00E0),
                                    Color(0xFF00c6ff),
                                    Color(0xFF8E2DE2)
                                )
                            ),
                            radius = radius - 8f,
                            style = Stroke(width = 6f)
                        )

                        // Spokes separating divisions
                        for (i in 0 until divisions) {
                            val angleRad = (i * 360f / divisions) * (Math.PI / 180f)
                            val endX = center.x + arcRadius * cos(angleRad).toFloat()
                            val endY = center.y + arcRadius * sin(angleRad).toFloat()
                            drawLine(
                                color = Color.White.copy(alpha = 0.25f),
                                start = center,
                                end = Offset(endX, endY),
                                strokeWidth = 3f
                            )
                        }
                    }

                    // Selection Pointer (Static, pointing from top)
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .align(Alignment.TopCenter)
                    ) {
                        val pointerWidth = 24.dp.toPx()
                        val pointerHeight = 20.dp.toPx()
                        val path = Path().apply {
                            moveTo(size.width / 2 - pointerWidth / 2, 0f)
                            lineTo(size.width / 2 + pointerWidth / 2, 0f)
                            lineTo(size.width / 2, pointerHeight)
                            close()
                        }
                        drawPath(
                            path = path,
                            color = Color(0xFFFF007F) // Hot Pink indicator
                        )
                    }

                    // Central Glowing Hub
                    Box(
                        modifier = Modifier
                            .size(90.dp)
                            .shadow(16.dp, CircleShape, ambientColor = Color(0xFF8E2DE2))
                            .background(Color(0xFF1E1C38), CircleShape)
                            .border(3.dp, Color(0xFF8E2DE2), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = displayLetter,
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                fontSize = 36.sp
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Control Action Buttons OR Prominent Result Panel
                if (state.showResultPanel && state.selectedLetter != null) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isDark) Color(0xFF1E1C38).copy(alpha = 0.8f) else Color.White.copy(alpha = 0.9f)
                        ),
                        border = BorderStroke(1.dp, Color(0xFF8E2DE2).copy(alpha = 0.4f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "${AppStrings.get("selected_letter", currentLanguage)}: ${state.selectedLetter}",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = if (isDark) Color.White else Color(0xFF0F0C20),
                                    fontSize = 22.sp
                                )
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = AppStrings.get("eliminate_prompt", currentLanguage).format(state.selectedLetter),
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = if (isDark) Color.White.copy(alpha = 0.7f) else Color(0xFF0F0C20).copy(alpha = 0.7f)
                                ),
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(16.dp))

                            // Two Dedicated Action Buttons Directly Below
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Button(
                                    onClick = { viewModel.confirmRemoval() },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFFFF007F), // Hot Pink
                                        contentColor = Color.White
                                    ),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text(
                                        text = AppStrings.get("eliminate", currentLanguage),
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                OutlinedButton(
                                    onClick = { viewModel.dismissResultPanel() },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        contentColor = if (isDark) Color.White else Color(0xFF0F0C20)
                                    ),
                                    border = BorderStroke(1.dp, if (isDark) Color.White.copy(alpha = 0.2f) else Color(0xFF0F0C20).copy(alpha = 0.2f)),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text(
                                        text = AppStrings.get("keep", currentLanguage),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Button(
                            onClick = { viewModel.spinWheel() },
                            enabled = !state.isSpinning && state.activeLetters.isNotEmpty(),
                            modifier = Modifier
                                .weight(2f)
                                .height(56.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF8E2DE2),
                                contentColor = Color.White,
                                disabledContainerColor = Color(0xFF8E2DE2).copy(alpha = 0.4f)
                            ),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text(
                                text = if (state.isSpinning) AppStrings.get("spinning", currentLanguage) else AppStrings.get("spin_wheel", currentLanguage),
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }

                        Button(
                            onClick = { viewModel.resetWheel() },
                            enabled = !state.isSpinning,
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isDark) Color.White.copy(alpha = 0.1f) else Color.Black.copy(alpha = 0.05f),
                                contentColor = if (isDark) Color.White else Color(0xFF0F0C20),
                                disabledContainerColor = if (isDark) Color.White.copy(alpha = 0.05f) else Color.Black.copy(alpha = 0.02f)
                            ),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Reset"
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Status message info
                val activeCount = state.activeLetters.size
                val totalCount = activeCount + state.eliminatedLetters.size
                Text(
                    text = AppStrings.get("active_pool", currentLanguage).format(activeCount, totalCount),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = if (isDark) Color.Gray else Color(0xFF0F0C20).copy(alpha = 0.6f),
                        fontWeight = FontWeight.SemiBold
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Grid representation of the alphabet
                val letters = if (state.charSet == CharSet.ENGLISH) {
                    ('A'..'Z').map { it.toString() }
                } else {
                    listOf(
                        "ก", "ข", "ฃ", "ค", "ฅ", "ฆ", "ง", "จ", "ฉ", "ช", "ซ", "ฌ", "ญ",
                        "ฎ", "ฏ", "ฐ", "ฑ", "ฒ", "ณ", "ด", "ต", "ถ", "ท", "ธ", "น", "บ",
                        "ป", "ผ", "ฝ", "พ", "ฟ", "ภ", "ม", "ย", "ร", "ล", "ว", "ศ", "ษ",
                        "ส", "ห", "ฬ", "อ", "ฮ"
                    )
                }

                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 48.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(letters) { letter ->
                        val isActive = state.activeLetters.contains(letter)
                        LetterCard(
                            letter = letter,
                            isActive = isActive,
                            isDark = isDark
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TabButton(
    text: String,
    isSelected: Boolean,
    isDark: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (isSelected) Color(0xFF8E2DE2) else Color.Transparent)
            .clickable { onClick() }
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.Bold,
                color = if (isSelected) {
                    Color.White
                } else {
                    if (isDark) Color.Gray else Color(0xFF0F0C20).copy(alpha = 0.5f)
                }
            )
        )
    }
}

@Composable
fun LetterCard(
    letter: String,
    isActive: Boolean,
    isDark: Boolean
) {
    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (isActive) {
                    if (isDark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.05f)
                } else {
                    if (isDark) Color.White.copy(alpha = 0.02f) else Color.Black.copy(alpha = 0.01f)
                }
            )
            .border(
                width = 1.dp,
                color = if (isActive) {
                    if (isDark) Color.White.copy(alpha = 0.15f) else Color.Black.copy(alpha = 0.1f)
                } else {
                    if (isDark) Color.White.copy(alpha = 0.03f) else Color.Black.copy(alpha = 0.02f)
                },
                shape = RoundedCornerShape(12.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = letter,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                color = if (isActive) {
                    if (isDark) Color.White else Color(0xFF0F0C20)
                } else {
                    if (isDark) Color.White.copy(alpha = 0.2f) else Color(0xFF0F0C20).copy(alpha = 0.2f)
                },
                fontSize = 18.sp
            )
        )
    }
}
