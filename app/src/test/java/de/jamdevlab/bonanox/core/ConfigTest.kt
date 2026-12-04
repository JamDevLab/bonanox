package de.jamdevlab.bonanox.core

import org.junit.Assert.assertEquals
import org.junit.Test

class ConfigTest {

    @Test
    fun presetsParseAndNormalize() {
        assertEquals(listOf(10, 20, 45), Presets.parse("45, 10,20,10"))
        assertEquals(Presets.DEFAULT, Presets.parse(""))
        assertEquals(Presets.DEFAULT, Presets.parse(null))
        assertEquals(Presets.DEFAULT, Presets.parse("abc,0,-5"))
        assertEquals(listOf(5, 1440), Presets.parse("5,1440,1441"))
        assertEquals(6, Presets.parse("1,2,3,4,5,6,7,8").size)
    }

    @Test
    fun presetsRoundTrip() {
        val list = listOf(15, 30, 120)
        assertEquals(list, Presets.parse(Presets.format(list)))
    }

    @Test
    fun buttonsParseKeepOrderAndStop() {
        assertEquals(listOf(-10, 10, 0), TimerButtons.parse("-10,10,0"))
        assertEquals(listOf(5, 15), TimerButtons.parse("5,15"))
        assertEquals(TimerButtons.DEFAULT, TimerButtons.parse("x"))
        assertEquals(listOf(5, 10, 15), TimerButtons.parse("5,10,15,20"))
        assertEquals(listOf(120), TimerButtons.parse("500,120"))
    }

    @Test
    fun buttonStep() {
        assertEquals(5, TimerButtons.step(0, up = true))
        assertEquals(-5, TimerButtons.step(0, up = false))
        assertEquals(0, TimerButtons.step(5, up = false))
        assertEquals(120, TimerButtons.step(120, up = true))
        assertEquals(-120, TimerButtons.step(-120, up = false))
    }
}
