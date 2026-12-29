package dev.glyph.haptics

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

class AndroidHapticEngine(context: Context) : HapticEngine {
    private val vibrator: Vibrator? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            context.getSystemService(VibratorManager::class.java)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }

    override fun tick() = play(VibrationEffect.EFFECT_TICK)
    override fun detent() = play(VibrationEffect.EFFECT_CLICK)
    override fun lockToggle() = play(VibrationEffect.EFFECT_HEAVY_CLICK)

    private fun play(effectId: Int) {
        val v = vibrator?.takeIf { it.hasVibrator() } ?: return
        v.vibrate(VibrationEffect.createPredefined(effectId))
    }
}
