package com.example.sharedmusic.logic.player

import android.media.audiofx.BassBoost
import android.media.audiofx.Equalizer
import androidx.media3.exoplayer.ExoPlayer
import com.example.sharedmusic.logic.settings.AppSettingsState
import com.example.sharedmusic.logic.viewmodel.MusicViewModel
import java.util.IdentityHashMap
import kotlin.math.roundToInt

internal class AudioFxHolder {
    private var equalizer: Equalizer? = null
    private var bassBoost: BassBoost? = null

    fun attach(sessionId: Int) {
        runCatching {
            equalizer = Equalizer(0, sessionId)
        }
        runCatching {
            bassBoost = BassBoost(0, sessionId)
        }
    }

    fun apply(settings: AppSettingsState) {
        val eq = equalizer
        if (eq != null) {
            runCatching {
                val active = settings.equalizerEnabled
                eq.enabled = active
                if (active) {
                    val bandCount = eq.numberOfBands.toInt()
                    val range = eq.bandLevelRange
                    val minMb = range.getOrNull(0)?.toInt() ?: -1500
                    val maxMb = range.getOrNull(1)?.toInt() ?: 1500
                    val uiBands = settings.eqBandLevelsDb

                    for (b in 0 until bandCount) {
                        val pos = if (bandCount <= 1) {
                            0f
                        } else {
                            b.toFloat() * (uiBands.size - 1).coerceAtLeast(1) / (bandCount - 1).toFloat()
                        }
                        val i0 = pos.toInt().coerceIn(0, uiBands.lastIndex)
                        val i1 = (i0 + 1).coerceIn(0, uiBands.lastIndex)
                        val frac = pos - i0
                        val db = uiBands[i0] + (uiBands[i1] - uiBands[i0]) * frac
                        val targetMb = (db * 100f).roundToInt().coerceIn(minMb, maxMb).toShort()
                        eq.setBandLevel(b.toShort(), targetMb)
                    }
                }
            }
        }

        val bb = bassBoost
        if (bb != null) {
            runCatching {
                val boostActive = settings.equalizerEnabled && settings.bassBoostPercent > 0
                bb.enabled = boostActive
                if (boostActive && bb.strengthSupported) {
                    val strength = (settings.bassBoostPercent.coerceIn(0, 100) * 10).toShort()
                    bb.setStrength(strength)
                }
            }
        }
    }

    fun release() {
        runCatching { equalizer?.release() }
        runCatching { bassBoost?.release() }
        equalizer = null
        bassBoost = null
    }
}

internal fun extractExoPlayerSafely(viewModel: MusicViewModel): ExoPlayer? {
    return try {
        val mpField = MusicViewModel::class.java.getDeclaredField("musicPlayer").apply {
            isAccessible = true
        }
        val musicPlayerObj = mpField.get(viewModel) ?: return null
        val exoField = musicPlayerObj.javaClass.getDeclaredField("player").apply {
            isAccessible = true
        }
        exoField.get(musicPlayerObj) as? ExoPlayer
    } catch (_: Exception) {
        null
    }
}

// Включает в DefaultExtractorsFactory внутри ExoPlayer режим ConstantBitrateSeeking,
// чтобы MP3/AAC-файлы без таблицы TOC в заголовке Xing/VBRI перематывались в любую точку, а не сбрасывались на 0:00.
internal fun enableAccurateMp3SeekingSafely(player: ExoPlayer) {
    runCatching {
        val visited = IdentityHashMap<Any, Boolean>()

        fun walk(target: Any?, depth: Int) {
            if (target == null || depth > 4) return
            if (visited.put(target, true) != null) return

            val clsName = target.javaClass.name
            if (clsName == "androidx.media3.extractor.DefaultExtractorsFactory") {
                val boolType = Boolean::class.javaPrimitiveType ?: Boolean::class.java
                runCatching {
                    target.javaClass
                        .getMethod("setConstantBitrateSeekingEnabled", boolType)
                        .invoke(target, true)
                }
                runCatching {
                    target.javaClass
                        .getMethod("setConstantBitrateSeekingAlwaysEnabled", boolType)
                        .invoke(target, true)
                }
                return
            }

            if (
                !clsName.startsWith("androidx.media3.")
            ) {
                return
            }

            var cls: Class<*>? = target.javaClass
            while (cls != null && cls.name.startsWith("androidx.media3.")) {
                for (field in cls.declaredFields) {
                    if (java.lang.reflect.Modifier.isStatic(field.modifiers)) continue
                    if (field.type.isPrimitive) continue
                    runCatching {
                        field.isAccessible = true
                        val child = field.get(target)
                        walk(child, depth + 1)
                    }
                }
                cls = cls.superclass
            }
        }

        walk(player, 0)
    }
}

internal fun readAudioSessionIdSafely(player: ExoPlayer): Int {
    return try {
        val method = ExoPlayer::class.java.getMethod("getAudioSessionId")
        (method.invoke(player) as? Int) ?: 0
    } catch (_: Exception) {
        0
    }
}
