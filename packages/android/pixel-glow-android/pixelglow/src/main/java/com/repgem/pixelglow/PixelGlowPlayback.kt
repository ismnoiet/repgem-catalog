//
//  PixelGlowPlayback.kt
//  PixelGlow
//
//  Author: ismnoiet
//  Minimum supported: Android 7.0 (API 24)
//
package com.repgem.pixelglow

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

/** When the glow moves and when it holds still. */
enum class PixelGlowPlayback {
    /** Moves, but holds a calm still frame when animations are off or Battery Saver is on. The default. */
    Automatic,

    /** Always moves, whatever the system settings say. */
    Always,

    /** Never moves: always one still frame. */
    Still;

    /** Whether the glow should hold still, given the two system settings. */
    fun isStill(reduceMotion: Boolean, powerSave: Boolean): Boolean = when (this) {
        Automatic -> reduceMotion || powerSave
        Always -> false
        Still -> true
    }
}

/** True when the person has turned animations off (the system "Remove animations" setting). */
@Composable
internal fun rememberReduceMotion(): State<Boolean> {
    val context = LocalContext.current
    val state = remember { mutableStateOf(readReduceMotion(context)) }
    DisposableEffect(context) {
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) { state.value = readReduceMotion(context) }
        }
        context.contentResolver.registerContentObserver(Settings.Global.getUriFor(Settings.Global.ANIMATOR_DURATION_SCALE), false, observer)
        onDispose { context.contentResolver.unregisterContentObserver(observer) }
    }
    return state
}

private fun readReduceMotion(context: Context): Boolean =
    Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f

/** True while Battery Saver is on. */
@Composable
internal fun rememberPowerSave(): State<Boolean> {
    val context = LocalContext.current
    val power = remember { context.getSystemService(Context.POWER_SERVICE) as PowerManager }
    val state = remember { mutableStateOf(power.isPowerSaveMode) }
    DisposableEffect(context) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(c: Context?, intent: Intent?) { state.value = power.isPowerSaveMode }
        }
        context.registerReceiver(receiver, IntentFilter(PowerManager.ACTION_POWER_SAVE_MODE_CHANGED))
        onDispose { context.unregisterReceiver(receiver) }
    }
    return state
}
