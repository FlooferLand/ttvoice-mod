package com.flooferland.ttvoice.registry

import com.flooferland.ttvoice.data.ModState
import com.flooferland.ttvoice.speech.ISpeaker
import com.flooferland.ttvoice.speech.SpeechUtil
import com.flooferland.ttvoice.util.SatisfyingNoises
import com.flooferland.ttvoice.util.Utils.noAudioMixerError
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents
import net.minecraft.network.chat.Component
import com.flooferland.espeak.Espeak
import com.flooferland.espeak.EspeakLibNative
import com.flooferland.ttvoice.util.Extensions.sendInfo

object ModEvents {
    fun register() {
        ClientPlayConnectionEvents.JOIN.register() { handler, sender, client ->
            val player = client.player ?: return@register
            SpeechUtil.load(ISpeaker.WorldContext(player, client.level ?: return@register))

            // Load errors
            val fails = EspeakLibNative.loadLog.formatFailures()
            if (fails != null) player.sendInfo(fails)

            // Missing audio mixer error
            if (ModState.config.audio.device == -1 && ModState.config.general.routeThroughDevice) {
                player.sendInfo(Component.literal(noAudioMixerError()))
                SatisfyingNoises.playDeny()
            }
        }

        ClientPlayConnectionEvents.DISCONNECT.register() { handler, sender ->
            SpeechUtil.unload()
        }

        ClientLifecycleEvents.CLIENT_STOPPING.register { client ->
            SpeechUtil.unload()
            ModConfig.save()
        }
    }
}