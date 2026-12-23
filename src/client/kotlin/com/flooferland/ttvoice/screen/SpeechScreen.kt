package com.flooferland.ttvoice.screen

import com.flooferland.ttvoice.data.ModState
import com.flooferland.ttvoice.screen.widgets.SpeechInfoLabelWidget
import com.flooferland.ttvoice.screen.widgets.SpeechTextInputWidget
import com.flooferland.ttvoice.speech.SpeechUtil
import com.flooferland.ttvoice.util.SatisfyingNoises
import com.flooferland.ttvoice.util.math.Vector2Int
import net.minecraft.ChatFormatting
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.gui.components.*
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.Style
import com.flooferland.ttvoice.compat.CompatExtensions.visibleCompat
import com.flooferland.ttvoice.compat.GuiGraphicsCompat
import com.flooferland.ttvoice.util.Extensions.setCanvas
import org.joml.Vector2i
import kotlin.math.max

class SpeechScreen() : Screen(Component.literal("Speech screen")) {
    private lateinit var textBox: SpeechTextInputWidget
    private lateinit var speakButton: Button
    private lateinit var stopButton: Button
    private lateinit var historyToggleButton: Button
    private lateinit var infoLabel: SpeechInfoLabelWidget
    private lateinit var historyTextWidget: MultiLineTextWidget
    var historyPointer: Int
    var error: Error? = null
        get() = field
        set(value) {
            field = value
            infoLabel.update()
        }

    var debugTestStart: Long = 0

    var historyScroll: Int = 0
    var historyScrollMax: Int = 0

    init {
        historyPointer = if (SpeechScreen.history.isNotEmpty()) SpeechScreen.history.lastIndex else 0
    }

    override fun init() {
        val edgePad = Vector2i((width * 0.05).toInt(), (height * 0.05).toInt())

        // History
        run {
            historyTextWidget = MultiLineTextWidget(
                Component.literal("History"),
                font
            )
            this.addRenderableWidget(historyTextWidget)
            updateHistoryWidget()
        }
        /*run {
            val size = Vector2Int((width * 0.5).toInt(), 200)
            historyWidget = HistoryWidget(
                this,
                Minecraft.getInstance(),
                size.x, size.y,
                20, size.y - 30,
                50
            )
            this.addSelectableChild(historyWidget)
        }*/

        // Button row
        run {
            val baseSize = Vector2Int(70, 30)
            val basePosition = Vector2Int(0, height - 80)
            val widgets = ArrayList<AbstractButton>()

            // Speak button
            run {
                speakButton = Button.builder(Component.literal("Speak"))
                    { b -> speakActionTriggered() }
                    .size(baseSize.x, baseSize.y)
                    .build()
                widgets.add(speakButton)
            }
            // Stop speaking button
            run {
                stopButton = Button.builder(Component.literal("Stop"))
                    { b -> stopActionTriggered() }
                    .size(baseSize.x, baseSize.y)
                    .build()
                widgets.add(stopButton)
            }
            // Toggle history button
            run {
                historyToggleButton = Button.builder(Component.literal("Hide history"))
                    { b -> setHistoryVisible(!ModState.config.ui.viewHistory) }
                    .size((baseSize.x * 1.3).toInt(), baseSize.y)
                    .build()
                widgets.add(historyToggleButton)
                setHistoryVisible(ModState.config.ui.viewHistory)
            }
            // Info label
            run {
                infoLabel = SpeechInfoLabelWidget(this, font)
                widgets.add(infoLabel)
                infoLabel.update()
            }

            // Placement
            var offset = edgePad.x + basePosition.x
            for ((i, widget) in widgets.withIndex()) {
                val pad = 10
                widget.x = offset
                widget.y = basePosition.y + (if (widget is SpeechInfoLabelWidget) (baseSize.y / 2) else 0 )
                offset += widget.width + pad
                addRenderableWidget(widget)
            }
        }

        // Adding the voice text input textbox
        run {
            val size = Vector2Int((width * 0.95).toInt(), 20)
            textBox = SpeechTextInputWidget(
                this,
                font,
                edgePad.x,
                (height - size.y) - edgePad.y,
                size.x - edgePad.x,
                size.y,
                Component.literal("Input text here"),
                { speakActionTriggered(); }
            )
            addRenderableWidget(textBox)
        }

        // Initialization thingies
        setInitialFocus(textBox)
    }

    // Gets called when the history is updated
    fun updateHistoryWidget(clear: Boolean = false) {
        val historyBottomY = (height * 0.75).toInt()
        val historyTopY = (height * 0.1).toInt()
        val maxRows = ((historyBottomY - historyTextWidget.y) / (font.lineHeight+2)).coerceAtLeast(1)

        historyScrollMax = max(0, history.size - maxRows)
        historyScroll = historyScroll.coerceIn(0, historyScrollMax)

        val sliceEnd = history.size - historyScroll
        val sliceStart = (sliceEnd - maxRows).coerceAtLeast(0)

        // Setting history text
        val text = Component.literal("")
        for (i in sliceStart until sliceEnd) {
            val history = SpeechScreen.history[i]
            val isCurrent = (i == historyPointer) && !clear
            val style = Style.EMPTY
                .withBold(isCurrent)
                .withUnderlined(isCurrent)
            text.append(
                Component.literal(history)
                    .setStyle(style)
            )
            if (isCurrent) {
                text.append(
                    Component.literal(" (${i})")
                        .setStyle(Style.EMPTY.applyFormats(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC))
                )
            }
            text.append("\n")
        }
        historyTextWidget.message = text

        // Setting history size stuff
        historyTextWidget.x = (width * 0.5).toInt() - (historyTextWidget.width / 2)
        historyTextWidget.y = historyTopY
        historyTextWidget.setMaxRows(maxRows)
        historyTextWidget.setCentered(true)
    }

    fun setHistoryVisible(visible: Boolean) {
        ModState.config.ui.viewHistory = visible
        historyTextWidget.visibleCompat = visible
        historyToggleButton.message = when (visible) {
            true -> Component.literal("Hide history")
            false -> Component.literal("Show history")
        }
    }

    //? if >=26.4 {
    /*override fun extractRenderState(context: GuiGraphicsCompat) {
    *///?} elif >=26 {
    /*override fun extractRenderState(context: GuiGraphicsCompat, mouseX: Int, mouseY: Int, delta: Float) {
    *///?} else {
    override fun render(context: GuiGraphicsCompat, mouseX: Int, mouseY: Int, delta: Float) {
    //?}
        context.fillGradient(0, 0, this.width, this.height, -1072689136, -804253680)
        if (historyTextWidget.visibleCompat) {
            val pad = 16

            //? if >=26.4 {
            /*val pipeline = net.minecraft.client.gui.GuiPipeline.DEFAULT
            *///?} elif >1.21.1 {
            /*val pipeline = net.minecraft.client.renderer.RenderPipelines.GUI
            *///?}

            //? if >1.21.1 {
            /*context.fill(
                pipeline,
                pad,
                historyTextWidget.y - pad,
                this.width - pad,
                (height * 0.75).toInt() - pad,
                -1072689136
            )
            *///?} else {
            context.fill(
                pad,
                historyTextWidget.y - pad,
                this.width - pad,
                (height * 0.75).toInt() - pad,
                0,
                -1072689136
            )//?}
        }
        //historyWidget.render(context, mouseX, mouseY, delta);

        //? if >=26.4 {
        /*super.extractRenderState(context)
        *///?} elif >=26 {
        /*super.extractRenderState(context, mouseX, mouseY, delta)
        *///?} else {
        super.render(context, mouseX, mouseY, delta)
        //?}
    }

    fun speakActionTriggered() {
        var text = textBox.value.trim()
        if (text.isEmpty()) {
            SatisfyingNoises.playDeny()
            return
        }
        error = null

        // Debug
        if (debugDelay) {
            text = "We are number one."
        }

        // Commands
        if (text.firstOrNull() == '/') {
            var args = text.split(" ")
            var command = args.firstOrNull()
            if (command == null) {
                SatisfyingNoises.playDeny()
                return
            }
            command = command.removePrefix("/")

            var commandSucceeded = true
            var resetScreen = false
            args = args.subList(1, args.size)
            when (command) {
                RecognizedCommands.ClearHistory.command -> {
                    SpeechScreen.history.clear()
                    updateHistoryWidget()
                    resetScreen = true
                }
                RecognizedCommands.ToggleHistory.command -> {
                    setHistoryVisible(!ModState.config.ui.viewHistory)
                    resetScreen = true
                }
                RecognizedCommands.JumpHistory.command -> {
                    val index = (args.firstOrNull() ?: "").toIntOrNull()
                    if (index == null || index < 0 || index > SpeechScreen.history.lastIndex) {
                        error = Error("Invalid index")
                        SatisfyingNoises.playDeny()
                        return
                    }
                    historyPointer = index
                    updateHistoryWidget()
                }
                else -> {
                    SatisfyingNoises.playDeny()
                    error = Error("Command '${command}' not found")
                    commandSucceeded = false
                }
            }
            if (commandSucceeded) {
                SatisfyingNoises.playSuccess()
                if (resetScreen) Minecraft.getInstance().setCanvas(SpeechScreen());
            }
            return
        }
        if (text.length >= 2 && text.substring(0..1) == "./") {
            text = text.substring(1, text.length)
        }

        // History
        val closestIndex = if (historyPointer > 0) historyPointer - 1 else 0
        if (SpeechScreen.history.isEmpty() || SpeechScreen.history[closestIndex] != text) {
            history.add(text)
            updateHistoryWidget()
        }

        // Speaking
        SpeechUtil.speak(text)
        if (debugDelay) {
            debugTestStart = System.currentTimeMillis()
        } else {
            Minecraft.getInstance().setCanvas(null);
        }
        SatisfyingNoises.playConfirm()
    }

    override fun tick() {
        val speaking = SpeechUtil.isSpeaking()
        stopButton.active = speaking

        @Suppress("SimplifyBooleanWithConstants", "KotlinConstantConditions")
        if (debugDelay && !speaking && debugTestStart.toInt() != 0) {
            val endTime = System.currentTimeMillis()
            infoLabel.setBenchmarkResult(startMillis = debugTestStart, endMillis = endTime)
            debugTestStart = 0
        }
    }

    fun stopActionTriggered() {
        SpeechUtil.shutUp()
    }

    override fun isPauseScreen() = false

    /// Speech history widget
    private abstract class HistoryWidget : AbstractSelectionList<SpeechScreen.HistoryWidget.Entry> {
        val screen: SpeechScreen
        //? if >1.20.1 {
        /*constructor(screen: SpeechScreen, client: Minecraft, width: Int, height: Int, top: Int, bottom: Int)
                : super(client, width, height, top, bottom) {
            this.screen = screen
        }
        *///?} else {
        constructor(screen: SpeechScreen, client: Minecraft, width: Int, height: Int, top: Int, bottom: Int, itemHeight: Int)
                : super(client, width, height, top, bottom, itemHeight) {
            this.screen = screen
        }
        //?}
        private class Entry(screen: SpeechScreen, parent: HistoryWidget) : AbstractSelectionList.Entry<HistoryWidget.Entry>() {
            val widgets: ArrayList<AbstractWidget> = arrayListOf()
            init {
                for (historyElem in SpeechScreen.history) {
                    val label = StringWidget(0, 0, parent.width / 2, 20, Component.literal(historyElem), screen.font)
                    widgets.add(label)
                }
            }

            //? if >=26.4 {
            /*override fun extractContent(graphics: GuiGraphicsCompat, hovered: Boolean) {}
            *///?} elif >26 {
            /*override fun extractContent(graphics: GuiGraphicsCompat, mouseX: Int, mouseY: Int, hovered: Boolean, a: Float) {}
            *///?} elif >1.21.7 {
            /*override fun renderContent(context: GuiGraphicsCompat, mouseX: Int, mouseY: Int, hovered: Boolean, deltaTicks: Float) {}
            *///?} else {
            override fun render(context: GuiGraphicsCompat, index: Int, y: Int, x: Int, entryWidth: Int, entryHeight: Int, mouseX: Int, mouseY: Int, hovered: Boolean, delta: Float) {}
            //?}
        }
    }

    enum class RecognizedCommands(val command: String) {
        ClearHistory("clearhist"),
        ToggleHistory("togglehist"),
        JumpHistory("hist");

        companion object {
            fun commands(): Array<String> {
                return SpeechScreen.RecognizedCommands.entries.map { e -> e.command }.toTypedArray()
            }
        }
    }

    companion object {
        val history = arrayListOf<String>()
        const val debugDelay = false
    }
}