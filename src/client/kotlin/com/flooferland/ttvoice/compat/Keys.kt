package com.flooferland.ttvoice.compat

import com.mojang.blaze3d.platform.InputConstants

private typealias K = //? if <26.3 {
org.lwjgl.glfw.GLFW
//?} else {
/*InputConstants
*///?}

object Keys {
    const val GRAVE_ACCENT =
        //? if <26.3 {
        K.GLFW_KEY_GRAVE_ACCENT
        //?} else {
        /*K.KEY_GRAVE
        *///?}

    const val KEY_UP =
        //? if <26.3 {
        K.GLFW_KEY_UP
        //?} else {
        /*K.KEY_UP
        *///?}

    const val KEY_DOWN =
        //? if <26.3 {
        K.GLFW_KEY_DOWN
        //?} else {
        /*K.KEY_DOWN
        *///?}

    const val KEY_ENTER =
        //? if <26.3 {
        K.GLFW_KEY_ENTER
        //?} else {
        /*K.KEYCODE_RETURN
        *///?}
}