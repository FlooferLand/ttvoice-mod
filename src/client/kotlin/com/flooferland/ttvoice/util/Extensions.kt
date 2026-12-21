package com.flooferland.ttvoice.util

import net.minecraft.client.Minecraft
import net.minecraft.client.gui.screens.Screen
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.HoverEvent
import net.minecraft.network.chat.MutableComponent
import net.minecraft.world.entity.player.Player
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

    public fun Player.sendInfo(text: Component) {
        //? if >= 26 {
        /*sendSystemMessage(text)
        *///?} else {
        displayClientMessage(text, false)
        //?}
    }

    //region Screen
    public fun Minecraft.getScreenCompat(): Screen? {
        //? if >=26.3 {
        /*return gui.screen()
        *///?} else {
        return screen
        //?}
    }
    public fun Minecraft.setScreenCompat(screen: Screen?) {
        //? if >=26.2 {
        /*if (screen == null) {
            gui.setScreen(null)
        } else {
            setScreenAndShow(screen)
        }
        *///?} else {
        setScreen(screen)
        //?}
    }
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