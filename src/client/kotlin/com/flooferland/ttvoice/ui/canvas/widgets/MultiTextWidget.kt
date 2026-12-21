package com.flooferland.ttvoice.ui.canvas.widgets

import net.minecraft.client.gui.components.MultiLineTextWidget
import com.flooferland.ttvoice.ui.canvas.Canvas
import com.flooferland.ttvoice.ui.canvas.BaseWidgetSetup
import com.flooferland.ttvoice.ui.canvas.WrapperCanvasWidget

/** Multi-line text widget */
class MultiTextWidget(canvas: Canvas, setup: BaseWidgetSetup) : WrapperCanvasWidget<MultiLineTextWidget>(canvas, setup) {
    override val widget = MultiLineTextWidget(setup.x, setup.y, setup.message, font)
}