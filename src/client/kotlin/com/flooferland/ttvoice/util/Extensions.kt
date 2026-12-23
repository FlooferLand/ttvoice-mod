package com.flooferland.ttvoice.util

import net.minecraft.client.Minecraft
import net.minecraft.client.gui.screens.Screen
import com.flooferland.ttvoice.compat.CompatExtensions.setScreenCompat
import com.flooferland.ttvoice.ui.canvas.Canvas
import com.flooferland.ttvoice.ui.canvas.CanvasScreen
import kotlin.math.roundToInt

object Extensions {
    /** Changes the sample rate of an audio buffer */
    public fun ShortArray.resampleRate(input: Int, output: Int): ShortArray {
        val ratio = output.toDouble() / input
        val outSize = (size * ratio).roundToInt()
        return ShortArray(outSize) { v ->
            val srcPos = v / ratio
            val i0 = srcPos.toInt().coerceIn(indices)
            val i1 = (i0 + 1).coerceAtMost(lastIndex)
            Utils.lerp(this[i0], this[i1], srcPos - i0)
        }
    }

    //region Screen
    public fun Minecraft.setCanvas(canvas: Canvas) {
        val screen = CanvasScreen(canvas)
        canvas.innerScreen = screen
        setScreenCompat(screen)
    }

    // TEMP
    public fun Minecraft.setCanvas(screen: Screen?) {
        setScreenCompat(screen)
    }
    //endregion
}