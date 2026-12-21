package com.flooferland.ttvoice.ui.canvas

import net.minecraft.client.gui.components.AbstractWidget
import net.minecraft.client.gui.components.Tooltip
import com.flooferland.ttvoice.util.Text
import com.flooferland.ttvoice.util.Text.Companion.text

abstract class WrapperCanvasWidget<T: AbstractWidget>(canvas: Canvas, setup: BaseWidgetSetup) : BaseCanvasWidget(canvas, setup) {
    protected abstract val widget: T

    var text: Text
        get() = widget.message.text
        set(value) { widget.message = value.comp }

    override fun updateDimensions() {
        super.updateDimensions()
        widget.width = width
    }
}