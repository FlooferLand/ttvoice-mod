package com.flooferland.ttvoice.ui.canvas

import net.minecraft.client.gui.screens.Screen
import com.flooferland.ttvoice.compat.GuiGraphicsCompat

/** Trying to keep rendering things working the same between a ton of Minecraft versions */
internal class CanvasScreen(val canvas: Canvas) : Screen(canvas.title) {
    override fun init() {
        canvas.init()
    }

    override fun tick() {
        canvas.width = width
        canvas.height = height
    }

    //? if >=26.4 {
    /*override fun extractRenderState(graphics: GuiGraphicsCompat) {
        super.extractRenderState(graphics)
        val state = DrawState.from(graphics)
        canvas.draw(state, graphics.mouseX(), graphics.mouseY())
    }
    *///?} elif >26 {
    /*override fun extractRenderState(graphics: GuiGraphicsCompat, mouseX: Int, mouseY: Int, a: Float) {
        super.extractRenderState(graphics, mouseX, mouseY, a)
        val state = DrawState.from(graphics)
        canvas.draw(state, mouseX, mouseY)
    }
    *///?} else {
    override fun render(graphics: GuiGraphicsCompat, mouseX: Int, mouseY: Int, f: Float) {
        super.render(graphics, mouseX, mouseY, f)
        val state = DrawState.from(graphics)
        canvas.draw(state, mouseX, mouseY)
    }
    //?}
}