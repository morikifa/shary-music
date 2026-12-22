package com.example.sharedmusic.logic.player

internal fun seekRotation(from: Float, to: Float): Float =
    (to.coerceIn(0f, 1f) - from.coerceIn(0f, 1f)) * 360f
