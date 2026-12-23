package com.flooferland.espeak

import net.minecraft.ChatFormatting
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import com.flooferland.ttvoice.TextToVoiceClient.LOGGER

data class EspeakEventLog(
    val fatal: Set = Set { LOGGER.error("eSpeak fatal error: ", it) },
    val errors: Set = Set { LOGGER.error("eSpeak: ", it) },
    val warnings: Set = Set { LOGGER.warn("eSpeak: ", it) },
    val info: Set = Set { LOGGER.info("eSpeak: ${it.message}") },
) {
    data class Set(
        private val inner: MutableSet<Throwable> = mutableSetOf(),
        private val react: (Throwable) -> Unit,
    ) {
        val isEmpty get() = inner.isEmpty()
        fun clear() = inner.clear()
        fun format(): MutableComponent? {
            if (isEmpty) return null
            val comp = Component.empty()
            for (elem in inner) {
                val string = elem.message ?: elem.toString()
                comp.append(Component.literal(string))
                comp.append("\n\n")
            }
            return comp
        }

        operator fun plusAssign(err: Throwable) {
            inner += err
            react(err)
        }
        operator fun plusAssign(err: String) {
            this += Error(err)
        }
    }

    fun clear() {
        clearFailures()
        info.clear()
    }

    fun clearFailures() {
        fatal.clear()
        errors.clear()
        warnings.clear()
    }

    fun formatFailures(): MutableComponent? {
        if (fatal.isEmpty && errors.isEmpty) return null

        val comp = Component.empty()
        fatal.format()?.let { comp.append(it.withStyle(ChatFormatting.RED)) }
        errors.format()?.let { comp.append(it.withStyle(ChatFormatting.DARK_RED)) }
        return if (comp.string.isNotEmpty()) comp else null
    }
}
