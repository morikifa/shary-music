package com.example.sharedmusic.design.components

import androidx.compose.ui.unit.Dp
import com.example.sharedmusic.design.theme.SharyDimens

// Зазор между средней панелью и центральным кругом «+» / Play в нижней панели.
// Алиас в пакете компонентов: чтобы ссылка на MiddleToAddButtonGap без префикса
// SharyDimens (и импорт com.example.sharedmusic.design.components.MiddleToAddButtonGap)
// разрешалась в любом файле пакета, включая SharyMiddleArea.
val MiddleToAddButtonGap: Dp get() = SharyDimens.MiddleToAddButtonGap
