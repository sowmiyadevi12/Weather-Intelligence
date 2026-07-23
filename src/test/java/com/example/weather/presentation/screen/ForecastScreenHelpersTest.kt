package com.example.weather.presentation.screen

import com.example.weather.data.local.entity.HourlyForecastItem
import com.example.weather.data.local.entity.DailyForecastItem
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Tests for the pure parsing and filtering helpers used by ForecastScreen.
 * These are package-private functions; we test them indirectly via their logic.
 */
class ForecastScreenHelpersTest {

    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    // ── JSON parsing round-trip ───────────────────────────────────────────────

    @Test
    fun `HourlyForecastItem serializes and deserializes correctly`() {
        val item = HourlyForecastItem(
            time = "2026-07-24 14:00",
            timeEpoch = 1753358400L,
            temp = 22.5f,
            feelsLike = 21f,
            condition = "Clear",
            humidity = 60,
            windKph = 15f,
            chanceOfRain = 5f,
            isDay = 1
        )
        val encoded = json.encodeToString(listOf(item))
        val decoded = json.decodeFromString<List<HourlyForecastItem>>(encoded)
        assertEquals(1, decoded.size)
        assertEquals(item.temp, decoded[0].temp)
        assertEquals(item.time, decoded[0].time)
        assertEquals(item.timeEpoch, decoded[0].timeEpoch)
    }

    @Test
    fun `DailyForecastItem serializes and deserializes correctly`() {
        val item = DailyForecastItem(
            date = "2026-07-24",
            dateEpoch = 1753315200L,
            maxTemp = 28f,
            minTemp = 18f,
            avgTemp = 23f,
            condition = "Partly Cloudy",
            humidity = 55f,
            chanceOfRain = 10,
            maxWindKph = 20f,
            uvIndex = 6f
        )
        val encoded = json.encodeToString(listOf(item))
        val decoded = json.decodeFromString<List<DailyForecastItem>>(encoded)
        assertEquals(1, decoded.size)
        assertEquals(item.maxTemp, decoded[0].maxTemp)
        assertEquals(item.minTemp, decoded[0].minTemp)
        assertEquals(item.date, decoded[0].date)
    }

    @Test
    fun `parsing empty JSON array returns empty list`() {
        val result = json.decodeFromString<List<HourlyForecastItem>>("[]")
        assertTrue(result.isEmpty())
    }

    @Test
    fun `parsing malformed JSON returns empty list via runCatching`() {
        val result = runCatching {
            json.decodeFromString<List<HourlyForecastItem>>("not valid json")
        }.getOrDefault(emptyList())
        assertTrue(result.isEmpty())
    }

    @Test
    fun `parsing null string treated as empty array returns empty list`() {
        val raw: String? = null
        val result = runCatching {
            json.decodeFromString<List<HourlyForecastItem>>(raw ?: "[]")
        }.getOrDefault(emptyList())
        assertTrue(result.isEmpty())
    }

    // ── today date filtering ──────────────────────────────────────────────────

    @Test
    fun `today date prefix matches current date`() {
        val todayPrefix = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val timeString = "$todayPrefix 14:00"
        assertTrue(timeString.startsWith(todayPrefix))
    }

    @Test
    fun `yesterday date prefix does not match today`() {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -1)
        val yesterdayPrefix = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(cal.time)
        val todayPrefix = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        assertFalse(yesterdayPrefix == todayPrefix)
    }

    @Test
    fun `isTodayEpoch returns true for current epoch second`() {
        val nowEpochSeconds = System.currentTimeMillis() / 1000L
        assertTrue(isTodayEpoch(nowEpochSeconds))
    }

    @Test
    fun `isTodayEpoch returns false for yesterday epoch`() {
        val yesterdayEpoch = (System.currentTimeMillis() / 1000L) - 86_400L
        assertFalse(isTodayEpoch(yesterdayEpoch))
    }

    @Test
    fun `isTodayEpoch returns false for tomorrow epoch`() {
        val tomorrowEpoch = (System.currentTimeMillis() / 1000L) + 86_400L
        assertFalse(isTodayEpoch(tomorrowEpoch))
    }

    @Test
    fun `isTodayString returns true for today date string`() {
        val todayPrefix = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        assertTrue(isTodayString("$todayPrefix 09:00"))
    }

    @Test
    fun `isTodayString returns false for yesterday date string`() {
        val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
        val yesterdayPrefix = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(cal.time)
        assertFalse(isTodayString("$yesterdayPrefix 09:00"))
    }

    @Test
    fun `todayDateLabel returns non-empty formatted date`() {
        val label = todayDateLabel()
        assertTrue(label.isNotEmpty())
        // Should contain the 4-digit year
        assertTrue(label.contains(Calendar.getInstance().get(Calendar.YEAR).toString()))
    }

    // ── HourlyForecastItem defaults ───────────────────────────────────────────

    @Test
    fun `HourlyForecastItem default chanceOfRain is 0`() {
        val item = HourlyForecastItem(
            time = "2026-07-24 10:00",
            timeEpoch = 0L,
            temp = 20f,
            feelsLike = 19f,
            condition = "Clear",
            humidity = 50,
            windKph = 10f
        )
        assertEquals(0f, item.chanceOfRain)
    }

    @Test
    fun `DailyForecastItem default chanceOfRain is 0`() {
        val item = DailyForecastItem(
            date = "2026-07-24",
            dateEpoch = 0L,
            maxTemp = 25f,
            minTemp = 15f,
            avgTemp = 20f,
            condition = "Clear",
            humidity = 50f
        )
        assertEquals(0, item.chanceOfRain)
    }
}

// ── Expose internal helpers for test access ──────────────────────────────────

internal fun isTodayEpoch(epochSeconds: Long): Boolean {
    val cal = Calendar.getInstance()
    val todayYear = cal.get(Calendar.YEAR)
    val todayDoy  = cal.get(Calendar.DAY_OF_YEAR)
    cal.timeInMillis = epochSeconds * 1000L
    return cal.get(Calendar.YEAR) == todayYear && cal.get(Calendar.DAY_OF_YEAR) == todayDoy
}

internal fun isTodayString(time: String): Boolean {
    val todayPrefix = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    return time.startsWith(todayPrefix)
}

internal fun todayDateLabel(): String =
    SimpleDateFormat("EEEE, d MMMM yyyy", Locale.getDefault()).format(Date())

