package com.flooferland.ttvoice.ui.canvas

import net.minecraft.client.Minecraft

abstract class BaseCanvasWidget(protected val canvas: Canvas, setup: BaseWidgetSetup) {
    protected val font get() = Minecraft.getInstance().font!!

    // Position
    var x: Int = setup.x
        get() = field
        set(value) {
            field = value
            updatePlacement()
        }
    var y: Int = setup.y
        get() = field
        set(value) {
            field = value
            updatePlacement()
        }

    // Size
    var width: Int = setup.width
        get() = field
        set(value) {
            field = value
            updateDimensions()
        }
    var height: Int = setup.height
        get() = field
        set(value) {
            field = value
            updateDimensions()
        }

    open fun init() {}
    open fun updateDimensions() {}
    open fun updatePlacement() {}
}