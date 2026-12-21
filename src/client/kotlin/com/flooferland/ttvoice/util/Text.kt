package com.flooferland.ttvoice.util

import net.minecraft.ChatFormatting
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.HoverEvent
import net.minecraft.network.chat.MutableComponent

data class Text(val comp: MutableComponent) {
    val white get() = formats(ChatFormatting.WHITE)
    val black get() = formats(ChatFormatting.BLACK)
    val red get() = formats(ChatFormatting.RED)
    val green get() = formats(ChatFormatting.GREEN)
    val blue get() = formats(ChatFormatting.BLUE)
    val yellow get() = formats(ChatFormatting.YELLOW)

    fun formats(vararg formats: ChatFormatting): Text {
        return comp.copy().withStyle(*formats).text
    }

    fun hoverTooltip(tooltip: Component): Text {
        val result = comp
            //? if <1.21.7 {
            .withStyle { s -> s.withHoverEvent(HoverEvent(HoverEvent.Action.SHOW_TEXT, tooltip)) }
            //?} else {
            /*.withStyle { s -> s.withHoverEvent(HoverEvent.ShowText(tooltip)) }
            *///?}
        return result.text
    }

    //region Operators
    operator fun plus(other: Text): Text =
        this + other.comp
    operator fun plus(other: Component): Text =
        this.comp.copy().append(other).text
    operator fun plus(other: String): Text =
        this.comp.copy().append(other).text

    operator fun plusAssign(other: Text) {
        comp.append(other.comp)
    }
    operator fun plusAssign(other: Component) {
        comp.append(other)
    }
    operator fun plusAssign(other: String) {
        comp.append(other)
    }
    //endregion

    companion object {
        val String.text get() = literal(this)
        val Component.text get() = Text(this.copy())

        fun literal(text: String) = Text(Component.literal(text))
    }
}
