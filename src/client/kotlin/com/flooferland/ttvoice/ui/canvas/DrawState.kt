package com.flooferland.ttvoice.ui.canvas

import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Font
import net.minecraft.network.chat.Component
import com.flooferland.ttvoice.compat.GuiGraphicsCompat

data class DrawState(
    val graphics: GuiGraphicsCompat
) {
    fun text(text: Component, x: Int, y: Int, color: Int) {
        //? if >=26 {
        /*graphics.text(font, text, x, y, color)
        *///?} else {
        graphics.drawString(font, text, x, y, color)
        //?}
    }

    companion object {
        val mc: Minecraft get() = Minecraft.getInstance()
        val font: Font get() = mc.font

        fun from(graphics: GuiGraphicsCompat) = DrawState(
            graphics = graphics
        )
    }
}