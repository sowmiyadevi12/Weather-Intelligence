package com.example.weather.ui.theme

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WeatherCardColorTest {

    // ── weatherCardColor ─────────────────────────────────────────────────────

    @Test
    fun `weatherCardColor returns rain color for Rain`() {
        assertEquals(WeatherCardRain, weatherCardColor("Rain"))
    }

    @Test
    fun `weatherCardColor returns rain color for Drizzle`() {
        assertEquals(WeatherCardRain, weatherCardColor("Drizzle"))
    }

    @Test
    fun `weatherCardColor returns rain color for shower (case insensitive)`() {
        assertEquals(WeatherCardRain, weatherCardColor("Heavy Shower"))
    }

    @Test
    fun `weatherCardColor returns snow color for Snow`() {
        assertEquals(WeatherCardSnow, weatherCardColor("Snow"))
    }

    @Test
    fun `weatherCardColor returns snow color for Blizzard`() {
        assertEquals(WeatherCardSnow, weatherCardColor("Blizzard"))
    }

    @Test
    fun `weatherCardColor returns thunder color for Thunderstorm`() {
        assertEquals(WeatherCardThunder, weatherCardColor("Thunderstorm"))
    }

    @Test
    fun `weatherCardColor returns mist color for Mist`() {
        assertEquals(WeatherCardMist, weatherCardColor("Mist"))
    }

    @Test
    fun `weatherCardColor returns mist color for Fog`() {
        assertEquals(WeatherCardMist, weatherCardColor("Fog"))
    }

    @Test
    fun `weatherCardColor returns mist color for Haze`() {
        assertEquals(WeatherCardMist, weatherCardColor("Haze"))
    }

    @Test
    fun `weatherCardColor returns clear color for Clear`() {
        assertEquals(WeatherCardClear, weatherCardColor("Clear"))
    }

    @Test
    fun `weatherCardColor returns clear color for Sunny`() {
        assertEquals(WeatherCardClear, weatherCardColor("Sunny"))
    }

    @Test
    fun `weatherCardColor returns cloudy color for Clouds`() {
        assertEquals(WeatherCardCloudy, weatherCardColor("Clouds"))
    }

    @Test
    fun `weatherCardColor returns wind color for Windy`() {
        assertEquals(WeatherCardWind, weatherCardColor("Windy"))
    }

    @Test
    fun `weatherCardColor returns default for unknown condition`() {
        assertEquals(WeatherCardDefault, weatherCardColor("Unknown Condition"))
    }

    @Test
    fun `weatherCardColor is case insensitive`() {
        assertEquals(weatherCardColor("rain"), weatherCardColor("RAIN"))
        assertEquals(weatherCardColor("snow"), weatherCardColor("SNOW"))
    }

    // ── weatherGradientColors ────────────────────────────────────────────────

    @Test
    fun `weatherGradientColors returns a pair of two different colors`() {
        val (top, bottom) = weatherGradientColors("Clear")
        assertNotEquals(top, bottom)
    }

    @Test
    fun `weatherGradientColors rain top is darker than bottom`() {
        val (top, bottom) = weatherGradientColors("Rain")
        // Rain: deep blue top → light blue bottom; blue component should increase
        assertTrue(top.blue < bottom.blue || top.red < bottom.red)
    }

    @Test
    fun `weatherGradientColors returns consistent results for same condition`() {
        assertEquals(weatherGradientColors("Clear"), weatherGradientColors("Clear"))
        assertEquals(weatherGradientColors("Mist"), weatherGradientColors("Mist"))
    }

    @Test
    fun `weatherGradientColors returns different pairs for different conditions`() {
        assertNotEquals(weatherGradientColors("Rain"), weatherGradientColors("Clear"))
        assertNotEquals(weatherGradientColors("Snow"), weatherGradientColors("Thunderstorm"))
    }

    // ── weatherEmoji ─────────────────────────────────────────────────────────

    @Test
    fun `weatherEmoji returns sun for Clear`() {
        assertEquals("☀️", weatherEmoji("Clear"))
    }

    @Test
    fun `weatherEmoji returns rain for Rain`() {
        assertEquals("🌧️", weatherEmoji("Rain"))
    }

    @Test
    fun `weatherEmoji returns snow for Snow`() {
        assertEquals("❄️", weatherEmoji("Snow"))
    }

    @Test
    fun `weatherEmoji returns fog for Fog`() {
        assertEquals("🌫️", weatherEmoji("Fog"))
    }

    @Test
    fun `weatherEmoji returns storm for Thunderstorm`() {
        assertEquals("⛈️", weatherEmoji("Thunderstorm"))
    }

    @Test
    fun `weatherEmoji returns drizzle emoji for Drizzle`() {
        assertEquals("🌦️", weatherEmoji("Drizzle"))
    }

    @Test
    fun `weatherEmoji returns fallback for unknown condition`() {
        assertEquals("🌤️", weatherEmoji("Unknown"))
    }

    @Test
    fun `weatherEmoji is case insensitive`() {
        assertEquals(weatherEmoji("clear"), weatherEmoji("CLEAR"))
        assertEquals(weatherEmoji("rain"), weatherEmoji("RAIN"))
    }

    // ── weatherIsLightBackground ─────────────────────────────────────────────

    @Test
    fun `weatherIsLightBackground returns true for Mist`() {
        assertTrue(weatherIsLightBackground("Mist"))
    }

    @Test
    fun `weatherIsLightBackground returns true for Fog`() {
        assertTrue(weatherIsLightBackground("Fog"))
    }

    @Test
    fun `weatherIsLightBackground returns true for Snow`() {
        assertTrue(weatherIsLightBackground("Snow"))
    }

    @Test
    fun `weatherIsLightBackground returns true for Clouds`() {
        assertTrue(weatherIsLightBackground("Clouds"))
    }

    @Test
    fun `weatherIsLightBackground returns true for Wind`() {
        assertTrue(weatherIsLightBackground("Wind"))
    }

    @Test
    fun `weatherIsLightBackground returns false for Rain`() {
        assertFalse(weatherIsLightBackground("Rain"))
    }

    @Test
    fun `weatherIsLightBackground returns false for Clear`() {
        assertFalse(weatherIsLightBackground("Clear"))
    }

    @Test
    fun `weatherIsLightBackground returns false for Thunderstorm`() {
        assertFalse(weatherIsLightBackground("Thunderstorm"))
    }

    @Test
    fun `weatherIsLightBackground is case insensitive`() {
        assertEquals(weatherIsLightBackground("mist"), weatherIsLightBackground("MIST"))
    }
}

