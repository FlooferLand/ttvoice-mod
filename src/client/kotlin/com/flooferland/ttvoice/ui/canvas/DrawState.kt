package com.flooferland.ttvoice.ui.canvas

import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Font
import net.minecraft.network.chat.Component

data class DrawState(
    //? if >26 {
    /*val graphics: net.minecraft.client.gui.GuiGraphicsExtractor
    *///?} else {
    val graphics: net.minecraft.client.gui.GuiGraphics
    //?}
) {

    fun text(text: Component, x: Int, y: Int, color: Int) {
        //? if >=26 {
        /*graphics.text(font, text, x, y, color)
        *///?} elif >=1.21.11 {
        /*graphics.text(text, x, y, color)
        *///?} else {
        graphics.drawString(font, text, x, y, color)
        //?}
    }

    companion object {
        val mc: Minecraft get() = Minecraft.getInstance()
        val font: Font get() = mc.font

        //? if >26 {
        /*fun from(graphics: net.minecraft.client.gui.GuiGraphicsExtractor) = DrawState(
            graphics = graphics
        )
        *///?} else {
        fun from(graphics: net.minecraft.client.gui.GuiGraphics) = DrawState(
            graphics = graphics
        )
        //?}
    }
}