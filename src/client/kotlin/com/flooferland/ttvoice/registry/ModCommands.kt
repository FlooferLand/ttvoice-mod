package com.flooferland.ttvoice.registry

import net.minecraft.network.chat.*
import com.flooferland.espeak.Espeak
import com.flooferland.ttvoice.TextToVoiceClient.MOD_ID
import com.flooferland.ttvoice.data.ModState
import com.flooferland.ttvoice.speech.SpeechUtil
import com.flooferland.ttvoice.util.SatisfyingNoises
import com.mojang.brigadier.arguments.IntegerArgumentType.getInteger
import com.mojang.brigadier.arguments.IntegerArgumentType.integer
import com.mojang.brigadier.arguments.StringArgumentType.getString
import com.mojang.brigadier.arguments.StringArgumentType.greedyString
import com.mojang.brigadier.context.CommandContext
import com.mojang.brigadier.suggestion.Suggestions
import com.mojang.brigadier.suggestion.SuggestionsBuilder
import java.util.concurrent.CompletableFuture
import javax.sound.sampled.AudioSystem
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource

//? if < 26 {
typealias Cmd = net.fabricmc.fabric.api.client.command.v2.ClientCommandManager
//?} else {
/*typealias Cmd = net.fabricmc.fabric.api.client.command.v2.ClientCommands
*///? }

@Suppress("unused")
object ModCommands {
    data class SuggestionEntry(val text: String, val tooltip: String? = null)
    enum class Commands(path: String) {
        Speak("speak"),
        StopSpeaking("stopSpeaking"),
        VoiceSet("voice set"),
        VoiceSetExact("voice setExact"),
        MixerSet("mixer set"),
        MixerSetExact("mixer setExact");

        val command: String
        val subcommand: String
        init {
            val path = path.split(" ");
            command = path[0]
            subcommand = path.getOrNull(1) ?: ""
        }

        fun withParams(vararg params: Any): String {
            val command = getFullPath()
            if (params.isEmpty())
                return command
            return "$command ${params.joinToString(" ")}"
        }
        fun getFullPath(): String {
            return "/$MOD_ID $command" + (if (subcommand != null) " $subcommand" else "")
        }
    }

    fun speakCommand(context: CommandContext<FabricClientCommandSource>): Int {
        val text = getString(context, "text")
        SpeechUtil.speak(text)

        // TODO: Add playing the audio for the client via Minecraft's audio API
        // https://github.com/walksanatora/aeiou-mc/blob/1.20/src/client/java/net/walksanator/aeiou/AeiouModClient.java#L41
        return 1
    }
    fun stopSpeaking(context: CommandContext<FabricClientCommandSource>): Int {
        SpeechUtil.shutUp()
        return 1
    }

    fun setVoice(context: CommandContext<FabricClientCommandSource>): Int {
        val voice = getString(context, "voice")
        val substr = voice.substringAfterLast('(').substringBeforeLast(')')
        val num = substr.toIntOrNull() ?: voice.toIntOrNull()
        if (num == null) {
            context.source.sendError(Component.literal("Argument '$substr' is not a valid voice"))
            return 0
        }

        ModState.config.voice.espeak.name = Espeak.listVoices()[num].name
        SpeechUtil.updateVoice(ModState.config.voice.espeak.name)
        context.source.sendFeedback(Component.literal("New voice set as '${ModState.config.voice.espeak.name}'! ($num)"))
        return 1
    }

    fun setMixer(context: CommandContext<FabricClientCommandSource>): Int {
        val mixer = getInteger(context, "mixer")
        val mixerInfo = AudioSystem.getMixerInfo()
        if (mixer < 0 || mixer > mixerInfo.size - 1) {
            context.source.sendError(Component.literal("Selected device doesn't exist"))
            return 0
        }
        SatisfyingNoises.playSuccess()
        ModState.config.audio.device = mixer
        context.source.sendFeedback(
            Component.literal("\nAudio mixer was successfully set to ")
                //? if <1.21 {
                .append(
                    Component.literal(mixerInfo[mixer].name)
                        .setStyle(Style.EMPTY.withBold(true)
                        .withHoverEvent(HoverEvent( HoverEvent.Action.SHOW_TEXT, Component.literal("Device ID $mixer"))))
                )
                //?}
        )
        return 1
    }

    fun setMixerFromList(context: CommandContext<FabricClientCommandSource>): Int {
        val mixerText = Component.empty()
        val mixerInfo = AudioSystem.getMixerInfo()
        for ((i, mixer) in mixerInfo.withIndex()) {
            val isVoicemeeterOutMixer = mixer.description.lowercase().contains("port mixer")
            mixerText.append(Component.literal("- "));
            mixerText.append(
                Component.literal(mixer.name)
                    .setStyle(
                        Style.EMPTY
                            .withBold(isVoicemeeterOutMixer)
                            //? if <1.21 {
                            .withColor(if (isVoicemeeterOutMixer) net.minecraft.ChatFormatting.GREEN else net.minecraft.ChatFormatting.WHITE)
                            .withHoverEvent(HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.literal("${mixer.description} (Device ID $i)")))
                            .withClickEvent(ClickEvent(ClickEvent.Action.RUN_COMMAND, Commands.MixerSetExact.withParams(i)))
                            //?}
                    )
            )
            mixerText.append(Component.literal("\n"))
        }
        context.source.sendFeedback(mixerText)
        return 1
    }

    fun setVoiceFromList(context: CommandContext<FabricClientCommandSource>): Int {
        val voiceText = Component.empty()
        for ((i, voice) in SpeechUtil.getVoices().withIndex()) {
            voiceText.append(Component.literal("- "));
            voiceText.append(
                Component.literal(voice.name)
                    .setStyle(
                        Style.EMPTY
                            //? if <1.21 {
                            .withColor(net.minecraft.ChatFormatting.WHITE)
                            .withHoverEvent(HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.literal("${voice.name} (id=${voice.identifier})")))
                            .withClickEvent(ClickEvent(ClickEvent.Action.RUN_COMMAND, Commands.VoiceSetExact.withParams(i)))
                            //?}
                    )
            )
            voiceText.append(Component.literal("\n"))
        }
        context.source.sendFeedback(voiceText)
        return 1
    }

    fun suggestStrings(builder: SuggestionsBuilder, values: List<String>): CompletableFuture<Suggestions> {
        return suggest(builder, values.map { SuggestionEntry(it) })
    }
    fun suggest(builder: SuggestionsBuilder, values: List<SuggestionEntry>): CompletableFuture<Suggestions> {
        val lowerPrefix = builder.getRemaining()
        for ((text, tooltip) in values) {
            if (text.startsWith(lowerPrefix, ignoreCase = true)) {
                val tooltip = tooltip?.let { Component.literal(it) }
                if (tooltip != null) {
                    builder.suggest(text, tooltip)
                } else {
                    builder.suggest(text)
                }
            }
        }
        return builder.buildFuture()
    }

    fun register() {
        ClientCommandRegistrationCallback.EVENT.register() { dispatcher, registryAccess ->
            val speakCommandLiteral = Cmd.literal(Commands.Speak.command)
                .executes { context ->
                    context.source.sendError(Component.literal("Provide the text to speak with!"));
                    return@executes 0
                }
                .then(
                    Cmd.argument("text", greedyString())
                        .executes(ModCommands::speakCommand)
                )
            val stopSpeakingCommandLiteral = Cmd.literal(Commands.StopSpeaking.command)
                .executes(ModCommands::stopSpeaking)

            val ttvoice = dispatcher.register(
                Cmd.literal(MOD_ID)
                    .then(speakCommandLiteral)
                    .then(stopSpeakingCommandLiteral)
                    .then(
                        Cmd.literal(Commands.MixerSet.command)
                            .then(
                                Cmd.literal(Commands.MixerSetExact.subcommand).then(
                                    Cmd.argument("mixer", integer())
                                        .executes(ModCommands::setMixer)
                                        .suggests({ context, builder ->
                                            val mixers = AudioSystem.getMixerInfo().mapIndexed { i, mixer -> SuggestionEntry(i.toString(), "($i) ${mixer.name}") }
                                            suggest(builder, mixers)
                                        })
                                )
                            )
                            .then(
                                Cmd.literal(Commands.MixerSet.subcommand)
                                    .executes(ModCommands::setMixerFromList)
                            )
                    )
                    .then(
                        Cmd.literal(Commands.VoiceSet.command)
                            .then(
                                Cmd.literal(Commands.VoiceSetExact.subcommand).then(
                                    Cmd.argument("voice", greedyString())
                                        .executes(ModCommands::setVoice)
                                        .suggests({ context, builder ->
                                            val mixers = SpeechUtil.getVoices().mapIndexed { i, voice -> "${voice.name} ($i)" }
                                            suggestStrings(builder, mixers)
                                        })
                                )
                            )
                            .then(
                                Cmd.literal(Commands.VoiceSet.subcommand)
                                    .executes(ModCommands::setVoiceFromList)
                            )
                    )
            )

            // TODO: Add aliases
            // dispatcher.register(literal("s").redirect(speak.redirect));
            dispatcher.register(speakCommandLiteral)
            dispatcher.register(stopSpeakingCommandLiteral)
        }
    }
}