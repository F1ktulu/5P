package com.cincop.ui.theme
import androidx.compose.material3.*; import androidx.compose.runtime.Composable; import androidx.compose.ui.graphics.Color
private val AppColors = lightColorScheme(primary=Color(0xFF1B6EF3), secondary=Color(0xFF16A34A), error=Color(0xFFD92D20), surface=Color(0xFFF6F7F9), background=Color(0xFFFFFFFF), onPrimary=Color.White, onSecondary=Color.White, onSurface=Color(0xFF1F2937), onBackground=Color(0xFF1F2937))
@Composable fun AppTheme(content:@Composable ()->Unit){ MaterialTheme(colorScheme = AppColors, content = content) }