package com.flooferland.ttvoice.registry

import com.flooferland.ttvoice.TextToVoiceClient.MOD_ID
import com.flooferland.ttvoice.screen.SpeechScreen
import com.flooferland.ttvoice.util.rl
import com.mojang.blaze3d.platform.InputConstants
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.minecraft.client.KeyMapping
import net.minecraft.client.Minecraft
import com.flooferland.ttvoice.compat.Keys
import com.flooferland.ttvoice.util.Extensions.setCanvas

enum class ModKeybinds(translationKey: String, key: Int) {
    SpeakBinding(
        "key.${MOD_ID}.speak",
        Keys.GRAVE_ACCENT
    );

    val code = //? if <26.3 {
    InputConstants.Type.KEYSYM
    //?} else {
    /*InputConstants.Type.KEYBOARD
    *///?}

    val bind = registerBind(
        //? if >1.21.7 {
        /*KeyMapping(translationKey, code, key, KeyMapping.Category.register(rl("general")))
        *///?} else {
        KeyMapping(translationKey, code, key, "category.${MOD_ID}.general")
        //?}
    )

    private fun registerBind(map: KeyMapping): KeyMapping =
        //? if >26 {
        /*net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper.registerKeyMapping(map)
        *///?} else {
        net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper.registerKeyBinding(map)
        //?}

    companion object {
        fun registerKeybinds() {
            ClientTickEvents.END_CLIENT_TICK.register(ClientTickEvents.EndTick { client ->
                // Opening the speak screen
                while (ModKeybinds.SpeakBinding.bind.consumeClick()) {
                    Minecraft.getInstance().setCanvas(SpeechScreen())
                }
            })
        }
    }
}