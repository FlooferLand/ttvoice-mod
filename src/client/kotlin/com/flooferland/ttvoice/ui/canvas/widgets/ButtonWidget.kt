package com.flooferland.ttvoice.ui.canvas.widgets

import net.minecraft.client.gui.components.Button
import com.flooferland.ttvoice.ui.canvas.Canvas
import com.flooferland.ttvoice.ui.canvas.BaseWidgetSetup
import com.flooferland.ttvoice.ui.canvas.ButtonWidgetSetup
import com.flooferland.ttvoice.ui.canvas.WrapperCanvasWidget
import com.flooferland.ttvoice.util.Text
import com.flooferland.ttvoice.util.Text.Companion.text

class ButtonWidget(canvas: Canvas, setup: ButtonWidgetSetup) : WrapperCanvasWidget<Button>(canvas, setup) {
    protected override val widget =
        Button.builder(setup.message)
            { onPress(this) }
            .size(width, height)
            .build()!!

    var onPress: (button: ButtonWidget) -> Unit = setup.onPress
}