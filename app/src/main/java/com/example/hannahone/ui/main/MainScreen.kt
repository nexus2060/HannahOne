package com.example.hannahone.ui.main

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import com.example.hannahone.Main
import com.example.hannahone.RandomWheel
import com.example.hannahone.ScoreBoard
import com.example.hannahone.Settings
import com.example.hannahone.ui.localization.AppStrings
import com.example.hannahone.ui.settings.SettingsViewModel

@Composable
fun MainScreen(
    onItemClick: (NavKey) -> Unit,
    modifier: Modifier = Modifier,
    settingsViewModel: SettingsViewModel = viewModel()
) {
    val currentLanguage by settingsViewModel.currentLanguage.collectAsState()

    val isDark = MaterialTheme.colorScheme.background == Color(0xFF0F0C20)
    val backgroundBrush = if (isDark) {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFF0F0C20), // Very dark navy
                Color(0xFF15102A), // Dark violet
                Color(0xFF06040A)  // Black
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFFF4F3F8), // Soft Light Lavender
                Color(0xFFE5E2ED),
                Color(0xFFD4D0E0)
            )
        )
    }

    ConstraintLayout(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundBrush)
            .safeDrawingPadding() // Ensures elements respect physical notches and system bars
            .padding(horizontal = 24.dp, vertical = 16.dp) // Main container horizontal padding
    ) {
        val (settingsBtn, header, cards, footer) = createRefs()

        // Settings Button in Top-Right
        IconButton(
            onClick = { onItemClick(Settings) },
            modifier = Modifier.constrainAs(settingsBtn) {
                top.linkTo(parent.top, margin = 8.dp)
                end.linkTo(parent.end, margin = 8.dp)
            }
        ) {
            Icon(
                imageVector = Icons.Default.Settings,
                contentDescription = AppStrings.get("settings", currentLanguage),
                tint = if (isDark) Color.White else Color(0xFF0F0C20),
                modifier = Modifier.size(28.dp)
            )
        }

        // Header Section
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.constrainAs(header) {
                top.linkTo(parent.top, margin = 24.dp)
                start.linkTo(parent.start)
                end.linkTo(parent.end)
            }
        ) {
            Text(
                text = "HannahOne", // Remains in English verbatim
                style = MaterialTheme.typography.displayMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = if (isDark) Color.White else Color(0xFF0F0C20),
                    letterSpacing = 2.sp
                ),
                textAlign = TextAlign.Center
            )
        }

        // Central Navigation Cards
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .constrainAs(cards) {
                    top.linkTo(header.bottom)
                    bottom.linkTo(footer.top)
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                },
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            DashboardCard(
                title = AppStrings.get("random_wheel", currentLanguage),
                description = AppStrings.get("random_wheel_desc", currentLanguage),
                icon = Icons.Default.Casino,
                gradientColors = listOf(Color(0xFF8E2DE2), Color(0xFF4A00E0)), // Vibrant purple to blue (purple experience card)
                onClick = { onItemClick(RandomWheel) }
            )

            Spacer(modifier = Modifier.height(24.dp))

            DashboardCard(
                title = AppStrings.get("scoreboard", currentLanguage),
                description = AppStrings.get("scoreboard_desc", currentLanguage),
                icon = Icons.Default.Leaderboard,
                gradientColors = listOf(Color(0xFF00c6ff), Color(0xFF0072ff)), // Vibrant sky blue to dark blue
                onClick = { onItemClick(ScoreBoard) }
            )
        }

        // Footer Section
        Text(
            text = AppStrings.get("footer_text", currentLanguage),
            style = MaterialTheme.typography.labelMedium.copy(
                color = if (isDark) Color.DarkGray else Color.Gray
            ),
            modifier = Modifier
                .padding(bottom = 16.dp)
                .constrainAs(footer) {
                    bottom.linkTo(parent.bottom)
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                }
        )
    }
}

@Composable
fun DashboardCard(
    title: String,
    description: String,
    icon: ImageVector,
    gradientColors: List<Color>,
    onClick: () -> Unit
) {
    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "ScaleAnimation"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(150.dp)
            .scale(scale)
            .shadow(
                elevation = 12.dp,
                shape = RoundedCornerShape(24.dp),
                clip = false,
                ambientColor = gradientColors[0],
                spotColor = gradientColors[1]
            )
            .clip(RoundedCornerShape(24.dp))
            .clickable {
                onClick()
            },
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.linearGradient(colors = gradientColors))
                .padding(start = 24.dp, end = 20.dp, top = 20.dp, bottom = 20.dp) // Generous internal padding (extra on the left)
        ) {
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Glass-like container for the icon
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .background(Color.White.copy(alpha = 0.15f), RoundedCornerShape(16.dp))
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = Color.White,
                        modifier = Modifier.size(36.dp)
                    )
                }

                Spacer(modifier = Modifier.width(20.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = Color.White.copy(alpha = 0.8f)
                        ),
                        maxLines = 3
                    )
                }
            }
        }
    }
}
