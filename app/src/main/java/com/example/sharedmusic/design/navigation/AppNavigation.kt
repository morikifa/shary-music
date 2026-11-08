package com.example.sharedmusic.design.navigation

import androidx.compose.runtime.Composable
import com.example.sharedmusic.design.screens.SharyShellScreen
import com.example.sharedmusic.design.theme.SharyTheme

// Точка входа UI-слоя: на шаге 0.1 отображает чистый каркас из 4 областей One UI Blur без кнопок
@Composable
fun AppNavigation() {
    SharyTheme {
        SharyShellScreen()
    }
}
