package com.flooferland.ttvoice.ui.canvas

import net.minecraft.client.gui.screens.Screen
import net.minecraft.network.chat.Component
import com.flooferland.ttvoice.ui.canvas.widgets.ButtonWidget
import com.flooferland.ttvoice.ui.canvas.widgets.MultiTextWidget
import com.flooferland.ttvoice.util.Text

private typealias SetupBlock<T> = (setup: T) -> Unit
private typealias WidgetConstructor<T, S> = (Canvas, S) -> T

abstract class Canvas(val title: Component) {
    val widgets = WidgetManager(this)
    var innerScreen: Screen? = null

    var width: Int = 0
    var height: Int = 0

    open fun init() {}
    open fun tick() {}
    open fun draw(state: DrawState, mouseX: Int, mouseY: Int) {}

    class WidgetManager(private val canvas: Canvas, private val children: MutableSet<BaseCanvasWidget> = mutableSetOf()) {
         private inline fun <reified T : BaseCanvasWidget, reified S : BaseWidgetSetup> add(constructor: WidgetConstructor<T, S>, configure: SetupBlock<S>, setup: () -> S): T {
             val setup = setup().also(configure)
             val widget = constructor(canvas, setup)
             children += widget
             return widget
         }

         fun multiLineText(text: Text, configure: SetupBlock<BaseWidgetSetup> = {}) = add(::MultiTextWidget, configure) { BaseWidgetSetup() }.also {
             it.text = text
         }

         fun button(text: Text, configure: SetupBlock<ButtonWidgetSetup> = {}) = add(::ButtonWidget, configure) { ButtonWidgetSetup() }.also {
             it.text = text
         }
    }
}