package com.flooferland.espeak

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.ClassOrderer
import org.junit.jupiter.api.MethodOrderer
import org.junit.jupiter.api.Order
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestClassOrder
import org.junit.jupiter.api.TestMethodOrder

@TestMethodOrder(MethodOrderer.OrderAnnotation::class)
@TestClassOrder(ClassOrderer.OrderAnnotation::class)
@Order(1)
class EspeakLibTest {
    val expectedChunks = 11

    @Test
    @Order(1)
    fun initial() {
        val result = Espeak.initialize()
        result.getOrThrow()
        result.onSuccess { sampleRate ->
            assertTrue(sampleRate > 1)
        }
        Espeak.terminate()
    }

    @Test
    @Order(2)
    fun listVoices() {
        val result = Espeak.initialize(Espeak.AudioOutput.Synchronous)
        assertTrue((result.getOrNull() ?: -1) > 1)

        var voices = Espeak.listVoices()
        for (voice in voices) {
            println("- Voice: (name=${voice.name}) (lang=${voice.language}) (gender=${voice.gender}) (age=${voice.age})")
        }
        assertTrue(voices.isNotEmpty())
        Espeak.terminate()
    }

    @Test
    @Order(3)
    fun speak() {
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
}
