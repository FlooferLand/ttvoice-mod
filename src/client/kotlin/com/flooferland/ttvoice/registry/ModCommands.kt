package com.flooferland.ttvoice.registry

import net.minecraft.network.chat.*
import com.flooferland.espeak.Espeak
import com.flooferland.ttvoice.TextToVoiceClient.MOD_ID
import com.flooferland.ttvoice.data.ModState
import com.flooferland.ttvoice.speech.SpeechUtil
import com.flooferland.ttvoice.util.SatisfyingNoises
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
        MixerSet("mixer set"),
        ;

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
        val voiceName = getString(context, "voice").trim()
        val voice = Espeak.listVoices().firstOrNull { it.name.equals(voiceName, ignoreCase = true) } ?: return 0

        ModState.config.voice.espeak.id = voice.identifier
        SpeechUtil.updateVoice(ModState.config.voice.espeak.id)
        context.source.sendFeedback(Component.literal("New voice set as '${voice.name}'! (${voice.identifier})"))
        return 1
    }

    fun setMixer(context: CommandContext<FabricClientCommandSource>): Int {
        val mixerName = getString(context, "mixer").trim()
        val mixer = AudioSystem.getMixerInfo().indexOfFirst { it.name.equals(mixerName, ignoreCase = true) }

        SatisfyingNoises.playSuccess()
        ModState.config.audio.device = mixer
        context.source.sendFeedback(
            Component.literal("\nAudio mixer was successfully set to ").append(mixerName)
        )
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
                                Cmd.literal(Commands.MixerSet.subcommand).then(
                                    Cmd.argument("mixer", greedyString())
                                        .executes(ModCommands::setMixer)
                                        .suggests({ context, builder ->
                                            val mixers = AudioSystem.getMixerInfo().map { it.name }
                                            suggestStrings(builder, mixers)
                                        })
                                )
                            )
                    )
                    .then(
                        Cmd.literal(Commands.VoiceSet.command)
                            .then(
                                Cmd.literal(Commands.VoiceSet.subcommand).then(
                                    Cmd.argument("voice", greedyString())
                                        .executes(ModCommands::setVoice)
                                        .suggests({ context, builder ->
                                            val voices = SpeechUtil.getVoices().map { it.name }
                                            suggestStrings(builder, voices)
                                        })
                                )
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