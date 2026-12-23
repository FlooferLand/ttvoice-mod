package com.flooferland.espeak

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.result.shouldBeSuccess
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue

class EspeakLibTest : FunSpec({
    val expectedChunks = 11

    test("initial") {
        val result = Espeak.initialize()
        result.shouldBeSuccess()
        result.onSuccess { sampleRate ->
            assertTrue(sampleRate > 1)
        }
        Espeak.terminate()
    }

    test("speak") {
        var chunkCount = 0
        Espeak.initialize(Espeak.AudioOutput.Synchronous, 300)
        Espeak.setSynthCallback { wav, numberOfSamples, events ->
            chunkCount += 1
            if (chunkCount != expectedChunks) {
                println("CHUNK[$chunkCount]:\t(wav[1]=${wav?.getShortArray(0, numberOfSamples)[0]},\tnumberOfSamples=$numberOfSamples,\tevents=$events)")
            } else {
                println("CHUNK: end")
            }
            return@setSynthCallback 0
        }
        Espeak.synth("Hello guys and welcome back to Minecraft!")
        assertTrue(chunkCount > 0, "No chunks")
        assertEquals(chunkCount, expectedChunks, "Wrong number of chunks")
        println("Total: $chunkCount chunks")
        Espeak.terminate()
    }

    test("list voices") {
        val result = Espeak.initialize(Espeak.AudioOutput.Synchronous)
        assertTrue((result.getOrNull() ?: -1) > 1)

        var voices = Espeak.listVoices()
        for (voice in voices) {
            println("- Voice: (name=${voice.name}) (lang=${voice.language}) (gender=${voice.gender}) (age=${voice.age})")
        }
        assertTrue(voices.isNotEmpty())
        Espeak.terminate()
    }
})