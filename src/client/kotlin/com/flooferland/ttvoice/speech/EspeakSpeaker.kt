package com.flooferland.ttvoice.speech

import com.flooferland.espeak.Espeak
import com.flooferland.ttvoice.TextToVoiceClient
import com.flooferland.ttvoice.TextToVoiceClient.LOGGER
import com.flooferland.ttvoice.TextToVoiceClient.MOD_ID
import com.flooferland.ttvoice.VcPlugin
import com.flooferland.ttvoice.data.ModState
import com.flooferland.ttvoice.figura.FiguraEventPlugin
import com.flooferland.ttvoice.speech.ISpeaker.Status
import com.flooferland.ttvoice.util.Extensions.resampleRate
import com.flooferland.ttvoice.util.SatisfyingNoises
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import net.minecraft.ChatFormatting
import net.minecraft.network.chat.Component
import com.flooferland.ttvoice.compat.CompatExtensions.sendInfo
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.*
import java.util.concurrent.atomic.AtomicBoolean
import javax.sound.sampled.*

class EspeakSpeaker : ISpeaker {
    var context: ISpeaker.WorldContext? = null
    val activeJobs: MutableList<SpeechJob> = Collections.synchronizedList(mutableListOf<SpeechJob>())
    val speaking = AtomicBoolean(false)
    var defaultVoice: String? = null

    override fun load(context: ISpeaker.WorldContext?): Result<EspeakSpeaker> {
        val result = Espeak.initialize(Espeak.AudioOutput.Synchronous, BUFFER_SIZE)
        if (result.isSuccess) {
            LOGGER.info("Initialized eSpeak-NG v${Espeak.getVersion()}")
            this.context = context
            sampleRate = result.getOrNull() ?: sampleRate
            defaultVoice = Espeak.getVoice()?.name
            SpeechUtil.updateVoice()
            return Result.success(this)
        } else {
            return Result.failure(Error("Error initializing eSpeak-NG v${Espeak.getVersion()}"))
        }
    }

    override fun unload() {
        Espeak.terminate()
    }

    override fun speak(text: String): Status {
        // Adding the callback so I can get the data
        // TODO: Look into streaming the data into SVC directly from the callback
        val buffers = mutableListOf<ByteArray>()
        Espeak.setSynthCallback() { waveData, numberOfSamples, events ->
            if (waveData != null && numberOfSamples > 0) {
                val bytes = waveData.getByteArray(0, numberOfSamples * 2)
                buffers.add(bytes)
            }
            return@setSynthCallback 0
        }
        Espeak.synth(text)

        // Combining the output data, now that we got it
        val bytes = buffers.fold(ByteArray(0)) { acc, chunk -> acc + chunk }

        // Bytes to ShortArray (I hate endianness)
        val rawPcm = ByteBuffer.wrap(bytes)
            .order(ByteOrder.LITTLE_ENDIAN)
            .asShortBuffer()
            .run { ShortArray(remaining()).also(::get) }

        // Resampling because eSpeak has a silly default sample rate
        // TODO: Look into compiling eSpeak myself and changing its sample rate to skip this step
        val pcm = rawPcm.resampleRate(sampleRate, OUTPUT_SAMPLERATE)

        // Starting speech output
        val speech = SpeechJob(pcm, context)
        speech.start() {
            activeJobs.remove(speech)
            speaking.set(false)
        }
        activeJobs.add(speech)
        speaking.set(true)

        return Status.Success
    }

    override fun shutUp() {
        Espeak.cancel()
        activeJobs.forEach { it.cancel() }
    }

    override fun isSpeaking(): Boolean {
        return speaking.get()
    }

    class SpeechJob(val pcm: ShortArray, val context: ISpeaker.WorldContext?) {
        var running = AtomicBoolean(true)
        var playhead = 0
        var endCallback: (() -> Unit)? = null

        fun start(onEnd: (() -> Unit)? = null) {
            endCallback = onEnd
            CoroutineScope(Dispatchers.IO).launch {
                val errHandler = { err: Throwable ->
                    sendError(
                        context,
                        "An error occurred opening the audio device. The audio will still play through Simple Voice Chat, but try changing your main audio device's sample rate or opening an issue on the GitHub repository",
                        (err.message ?: err.cause ?: err.toString()) as String
                    )
                }

                // Voicemeeter
                val externalDeviceInfo =
                    if (ModState.config.general.routeThroughDevice) {
                        AudioSystem.getMixerInfo().getOrNull(ModState.config.audio.device)
                    } else {
                        null
                    }
                val externalDeviceResult = externalDeviceInfo?.let { getDevice(it) }
                externalDeviceResult?.onFailure(errHandler)
                val externalDevice = externalDeviceResult?.getOrNull()

                // Local audio
                val localDeviceResult = getDevice(null)
                localDeviceResult.onFailure(errHandler)
                val localDevice = localDeviceResult.getOrNull()

                // Main loop
                val frameDelayMs = (FRAME_MS - FRAME_MS_STITCH).toLong()
                while (running.get()) {
                    val frame = nextFrame() ?: break
                    val bytes = pcmAsBytes(frame)

                    // Playing through another device (Voicemeeter, etc)
                    if (ModState.config.general.routeThroughDevice) {
                        externalDevice?.write(bytes, 0, bytes.size)
                    }

                    // Streaming the data to Simple Voice Chat
                    if (ModState.config.general.routeThroughVoiceChat && VcPlugin.connected && !SpeechUtil.isTestingArmed()) {
                        VcPlugin.sendFrame(frame)
                    }

                    // Streaming to Figura
                    if (TextToVoiceClient.isFiguraInstalled) {
                        FiguraEventPlugin.sendSpeakingEvent(frame)
                    }

                    // Playing data through main audio device (testing)
                    if (SpeechUtil.isTestingArmed()) {
                        localDevice?.write(bytes, 0, bytes.size)
                    }

                    // Delay
                    delay(frameDelayMs)
                }

                running.set(false)
                externalDevice?.close()
                localDevice?.close()
                endCallback?.invoke()
                playhead = 0
            }
        }

        fun cancel() {
            running.set(false)
        }

        fun nextFrame(): ShortArray? {
            if (playhead >= pcm.size || !running.get()) return null
            val end = (playhead + BUFFER_SIZE).coerceAtMost(pcm.size)
            val chunk = pcm.sliceArray(playhead until end)
            playhead += BUFFER_SIZE

            if (chunk.size < BUFFER_SIZE) {
                val padded = ShortArray(BUFFER_SIZE)
                System.arraycopy(chunk, 0, padded, 0, chunk.size)
                return padded
            }
            return chunk
        }

        /** Gets the source data line; Will return an error if Java's audio system is acting up, as it always does */
        fun getDevice(device: Mixer.Info? = null): Result<SourceDataLine> {
            val bestFormat = AudioFormat(
                OUTPUT_SAMPLERATE.toFloat(), 16, 1,
                true, false
            )


            // Finding a line
            val result = runCatching {
                val info = DataLine.Info(SourceDataLine::class.java, bestFormat)
                if (device == null) {
                    (AudioSystem.getLine(info) as SourceDataLine)
                } else {
                    AudioSystem.getMixer(device).getLine(info) as SourceDataLine
                }
            }
            result.onFailure { err ->
                return Result.failure(err)
            }

            // Starting the line
            val line = result.getOrNull()!!
            val lineResult = runCatching {
                line.open(bestFormat, BUFFER_SIZE * 2)
                line.start()
            }
            lineResult.onSuccess {
                return Result.success(line)
            }
            lineResult.onFailure { err ->
                return Result.failure(Error("Error opening line: $err"))
            }
            return Result.failure(Error("Unknown"))
        }

        fun pcmAsBytes(data: ShortArray): ByteArray {
            return ByteBuffer.allocate(data.size * Short.SIZE_BYTES)
                .order(ByteOrder.LITTLE_ENDIAN)
                .also { buf -> data.forEach { buf.putShort(it) } }
                .array()
        }

        fun sendError(context: ISpeaker.WorldContext?, text: String, details: String) {
            context?.player?.sendInfo(
                Component.literal("$MOD_ID error: $text")
                    .withStyle(ChatFormatting.RED, ChatFormatting.BOLD, ChatFormatting.UNDERLINE),
            )
            LOGGER.error("$text ($details)")
            SatisfyingNoises.playDeny()
        }
    }

    companion object {
        /** Target sample rate for SVC: https://modrepo.de/minecraft/voicechat/api/examples */
        const val OUTPUT_SAMPLERATE = 48_000

        // TODO: Separate SVC from this value by manually re-chunking the data once it reaches SVC
        /** How long each frame should last; Must be 20 for SVC to work correctly */
        const val FRAME_MS = 20

        /** Stitch frames to prevent harsh cuts due to timing inaccuracies; Should be way less than FRAME_MS */
        const val FRAME_MS_STITCH = 1

        /** The size of one audio chunk */
        const val BUFFER_SIZE = (OUTPUT_SAMPLERATE * FRAME_MS) / 1_000

        /** Input sample rate, filled by eSpeak */
        var sampleRate = 22050
    }
}