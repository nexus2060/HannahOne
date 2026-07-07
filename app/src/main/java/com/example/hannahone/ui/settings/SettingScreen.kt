package com.example.hannahone.ui.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.hannahone.ui.localization.AppStrings

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = viewModel()
) {
    val currentLanguage by viewModel.currentLanguage.collectAsState()
    val currentThemeMode by viewModel.currentThemeMode.collectAsState()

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

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = AppStrings.get("settings", currentLanguage),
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
                    .padding(24.dp),
                verticalArrangement = Arrangement.Top,
                horizontalAlignment = Alignment.Start
            ) {
                // Section 1: App Language
                Text(
                    text = AppStrings.get("app_language", currentLanguage),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = if (isDark) Color.White else Color(0xFF0F0C20)
                    )
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = AppStrings.get("lang_desc", currentLanguage),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = Color.Gray
                    )
                )
                Spacer(modifier = Modifier.height(12.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isDark) Color(0xFF1E1C38).copy(alpha = 0.5f) else Color.White.copy(alpha = 0.9f)
                    ),
                    border = if (!isDark) BorderStroke(1.dp, Color.Black.copy(alpha = 0.05f)) else null
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        LanguageItem(
                            label = AppStrings.get("english", currentLanguage),
                            isSelected = currentLanguage == AppLanguage.ENGLISH,
                            isDark = isDark,
                            onClick = { viewModel.changeLanguage(AppLanguage.ENGLISH) }
                        )
                        HorizontalDivider(color = if (isDark) Color.White.copy(alpha = 0.05f) else Color.Black.copy(alpha = 0.05f))
                        LanguageItem(
                            label = AppStrings.get("thai", currentLanguage),
                            isSelected = currentLanguage == AppLanguage.THAI,
                            isDark = isDark,
                            onClick = { viewModel.changeLanguage(AppLanguage.THAI) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Section 2: Theme Settings
                Text(
                    text = AppStrings.get("theme_setting", currentLanguage),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = if (isDark) Color.White else Color(0xFF0F0C20)
                    )
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = AppStrings.get("theme_desc", currentLanguage),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = Color.Gray
                    )
                )
                Spacer(modifier = Modifier.height(12.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isDark) Color(0xFF1E1C38).copy(alpha = 0.5f) else Color.White.copy(alpha = 0.9f)
                    ),
                    border = if (!isDark) BorderStroke(1.dp, Color.Black.copy(alpha = 0.05f)) else null
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        ThemeItem(
                            label = AppStrings.get("system_default", currentLanguage),
                            isSelected = currentThemeMode == ThemeMode.SYSTEM,
                            isDark = isDark,
                            onClick = { viewModel.changeThemeMode(ThemeMode.SYSTEM) }
                        )
                        HorizontalDivider(color = if (isDark) Color.White.copy(alpha = 0.05f) else Color.Black.copy(alpha = 0.05f))
                        ThemeItem(
                            label = AppStrings.get("dark_mode", currentLanguage),
                            isSelected = currentThemeMode == ThemeMode.DARK,
                            isDark = isDark,
                            onClick = { viewModel.changeThemeMode(ThemeMode.DARK) }
                        )
                        HorizontalDivider(color = if (isDark) Color.White.copy(alpha = 0.05f) else Color.Black.copy(alpha = 0.05f))
                        ThemeItem(
                            label = AppStrings.get("light_mode", currentLanguage),
                            isSelected = currentThemeMode == ThemeMode.LIGHT,
                            isDark = isDark,
                            onClick = { viewModel.changeThemeMode(ThemeMode.LIGHT) }
                        )
                    }
                }
            }

            Text(
                text = AppStrings.get("footer_text", currentLanguage),
                style = MaterialTheme.typography.labelMedium.copy(
                    color = if (isDark) Color.DarkGray else Color.Gray
                ),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 24.dp)
            )
        }
    }
}

@Composable
fun LanguageItem(
    label: String,
    isSelected: Boolean,
    isDark: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 18.dp, horizontal = 20.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge.copy(
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                color = if (isDark) {
                    if (isSelected) Color.White else Color.White.copy(alpha = 0.6f)
                } else {
                    if (isSelected) Color(0xFF0F0C20) else Color(0xFF0F0C20).copy(alpha = 0.6f)
                }
            )
        )

        if (isSelected) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = "Selected",
                tint = if (isDark) Color(0xFF00c6ff) else Color(0xFF0072ff),
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
fun ThemeItem(
    label: String,
    isSelected: Boolean,
    isDark: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 18.dp, horizontal = 20.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge.copy(
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                color = if (isDark) {
                    if (isSelected) Color.White else Color.White.copy(alpha = 0.6f)
                } else {
                    if (isSelected) Color(0xFF0F0C20) else Color(0xFF0F0C20).copy(alpha = 0.6f)
                }
            )
        )

        if (isSelected) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = "Selected",
                tint = if (isDark) Color(0xFF00c6ff) else Color(0xFF0072ff),
                modifier = Modifier.size(24.dp)
            )
        }
    }
}
