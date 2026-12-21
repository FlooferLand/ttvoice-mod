package com.flooferland.ttvoice.ui.canvas

import net.minecraft.network.chat.Component
import com.flooferland.ttvoice.ui.canvas.widgets.ButtonWidget

open class BaseWidgetSetup(
    var x: Int = 0,
    var y: Int = 0,
    var width: Int = 40,
    var height: Int = 40,
    var message: Component = Component.empty()
)

data class ButtonWidgetSetup(
    var onPress: (button: ButtonWidget) -> Unit = {}
) : BaseWidgetSetup()