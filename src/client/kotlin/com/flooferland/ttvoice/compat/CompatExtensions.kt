package com.flooferland.ttvoice.compat

import net.minecraft.client.Minecraft
import net.minecraft.client.gui.components.AbstractWidget
import net.minecraft.client.gui.screens.Screen
import net.minecraft.network.chat.Component
import net.minecraft.world.entity.player.Player

object CompatExtensions {
    fun Player.sendInfo(text: Component) {
        //? if >= 26 {
        /*sendSystemMessage(text)
        *///?} else {
        displayClientMessage(text, false)
        //?}
    }

    var AbstractWidget.visibleCompat: Boolean
        get() {
            //? if >=26.4 {
            /*return isVisible
            *///?} else {
            return visible
            //?}
        }
        set(value) {
            //? if >=26.4 {
            /*isVisible = value
            *///?} else {
            visible = value
            //?}
        }

    fun Minecraft.getScreenCompat(): Screen? {
        //? if >=26.2 {
        /*return gui.screen()
        *///?} else {
        return screen
        //?}
    }
    fun Minecraft.setScreenCompat(screen: Screen?) {
        //? if >=26.2 {
        /*if (screen == null) {
            gui.setScreen(null)
        } else {
            setScreenAndShow(screen)
        }
        *///?} else {
        setScreen(screen)
        //?}
    }
}