package com.example.weather.presentation.screen

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.weather.data.local.entity.CachedWeatherEntity
import com.example.weather.data.local.entity.DailyForecastItem
import com.example.weather.data.local.entity.HourlyForecastItem
import kotlinx.serialization.json.Json
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt
import com.example.weather.ui.theme.weatherCardColor

private val safeJson = Json { ignoreUnknownKeys = true; isLenient = true }

private fun parseHourly(raw: String?): List<HourlyForecastItem> =
    runCatching { safeJson.decodeFromString<List<HourlyForecastItem>>(raw ?: "[]") }.getOrDefault(emptyList())

private fun parseDaily(raw: String?): List<DailyForecastItem> =
    runCatching { safeJson.decodeFromString<List<DailyForecastItem>>(raw ?: "[]") }.getOrDefault(emptyList())

// ── HOURLY FORECAST ──────────────────────────────────────────────────────────

private fun todayDateLabel(): String =
    SimpleDateFormat("EEEE, d MMMM yyyy", Locale.getDefault()).format(Date())

private fun isTodayEpoch(epochSeconds: Long): Boolean {
    val cal = Calendar.getInstance()
    val today = Triple(cal.get(Calendar.YEAR), cal.get(Calendar.DAY_OF_YEAR), cal.get(Calendar.ERA))
    cal.timeInMillis = epochSeconds * 1000L
    return Triple(cal.get(Calendar.YEAR), cal.get(Calendar.DAY_OF_YEAR), cal.get(Calendar.ERA)) == today
}

private fun isTodayString(time: String): Boolean {
    // time format: "2026-07-24 14:00" or "2026-07-24T14:00" etc.
    val todayPrefix = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    return time.startsWith(todayPrefix)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HourlyForecastScreen(
    weather: CachedWeatherEntity,
    onBackClick: () -> Unit = {}
) {
    val allItems = remember(weather.hourlyForecast) { parseHourly(weather.hourlyForecast) }

    // Filter to today's 24 hours; use epoch when available, fall back to date string
    val items = remember(allItems) {
        val todayItems = allItems.filter { item ->
            if (item.timeEpoch > 0L) isTodayEpoch(item.timeEpoch) else isTodayString(item.time)
        }
        // If filtering yields nothing (e.g. data is stale), show first 24 entries
        if (todayItems.isEmpty()) allItems.take(24) else todayItems.take(24)
    }

    val dateLabel = remember { todayDateLabel() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Hourly Forecast", style = MaterialTheme.typography.titleMedium)
                        Text(dateLabel, style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                },
                navigationIcon = { IconButton(onClick = onBackClick) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") } }
            )
        }
    ) { padding ->
        if (items.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("No hourly data available")
            }
            return@Scaffold
        }
        Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState())) {
            Spacer(Modifier.height(8.dp))
            Text("Temperature (°C) · $dateLabel",
                style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 16.dp))
            Spacer(Modifier.height(8.dp))
            TemperatureLineChart(
                temps = items.map { it.temp },
                labels = items.map { it.time.takeLast(5) },
                modifier = Modifier.fillMaxWidth().height(180.dp).padding(horizontal = 16.dp)
            )
            Spacer(Modifier.height(16.dp))
            HorizontalDivider()
            Spacer(Modifier.height(12.dp))
            Text("Hourly Details · ${items.size} hours",
                style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 16.dp))
            Spacer(Modifier.height(8.dp))
            Row(
                Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) { items.forEach { HourlyCard(it) } }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun HourlyCard(item: HourlyForecastItem) {
    Card(
        Modifier.width(90.dp),
        colors = CardDefaults.cardColors(containerColor = weatherCardColor(item.condition))
    ) {
        Column(Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(item.time.takeLast(5), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
            Text("${item.temp.roundToInt()}°", style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Text(item.condition, style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center,
                maxLines = 2, fontSize = 10.sp)
            HorizontalDivider(thickness = 0.5.dp)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("💧", fontSize = 10.sp); Text("${item.humidity}%", style = MaterialTheme.typography.labelSmall)
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("🌧", fontSize = 10.sp); Text("${item.chanceOfRain.roundToInt()}%", style = MaterialTheme.typography.labelSmall)
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("💨", fontSize = 10.sp); Text("${item.windKph.roundToInt()}km/h", style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

// ── WEEKLY FORECAST ──────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeeklyForecastScreen(
    weather: CachedWeatherEntity,
    onBackClick: () -> Unit = {}
) {
    val items = remember(weather.dailyForecast) { parseDaily(weather.dailyForecast) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Weekly Forecast") },
                navigationIcon = { IconButton(onClick = onBackClick) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") } }
            )
        }
    ) { padding ->
        if (items.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("No forecast data available")
            }
            return@Scaffold
        }
        Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState())) {
            Spacer(Modifier.height(8.dp))
            Text("Min / Max Temperature (°C)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 16.dp))
            Spacer(Modifier.height(8.dp))
            DailyTempRangeChart(items = items, modifier = Modifier.fillMaxWidth().height(160.dp).padding(horizontal = 16.dp))
            Spacer(Modifier.height(16.dp))
            HorizontalDivider()
            Spacer(Modifier.height(12.dp))
            Text("Daily Details", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 16.dp))
            Spacer(Modifier.height(8.dp))
            items.forEach { day ->
                DailyForecastCard(day)
                Spacer(Modifier.height(8.dp))
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun DailyForecastCard(item: DailyForecastItem) {
    Card(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1.4f)) {
                Text(formatDate(item.date), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                Text(item.condition, style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            }
            Column(Modifier.weight(0.9f), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("💧 ${item.humidity.roundToInt()}%", style = MaterialTheme.typography.labelSmall)
                Text("🌧 ${item.chanceOfRain}%", style = MaterialTheme.typography.labelSmall)
                Text("🌬 ${item.maxWindKph.roundToInt()}km/h", style = MaterialTheme.typography.labelSmall)
            }
            Row(Modifier.weight(1f), horizontalArrangement = Arrangement.SpaceEvenly) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Low", style = MaterialTheme.typography.labelSmall, color = Color(0xFF4FC3F7))
                    Text("${item.minTemp.roundToInt()}°", style = MaterialTheme.typography.titleMedium,
                        color = Color(0xFF4FC3F7), fontWeight = FontWeight.Bold)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("High", style = MaterialTheme.typography.labelSmall, color = Color(0xFFFF7043))
                    Text("${item.maxTemp.roundToInt()}°", style = MaterialTheme.typography.titleMedium,
                        color = Color(0xFFFF7043), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// ── CHARTS ───────────────────────────────────────────────────────────────────

@Composable
fun TemperatureLineChart(temps: List<Float>, labels: List<String>, modifier: Modifier = Modifier) {
    if (temps.isEmpty()) return
    val primary = MaterialTheme.colorScheme.primary
    val onSurfaceVariant = MaterialTheme.colorScheme.onSurfaceVariant
    val surfaceVariant = MaterialTheme.colorScheme.surfaceVariant

    Column(modifier) {
        Canvas(Modifier.fillMaxWidth().weight(1f)) {
            val minT = temps.min(); val maxT = temps.max()
            val range = (maxT - minT).takeIf { it > 0 } ?: 1f
            val xStep = size.width / (temps.size - 1).coerceAtLeast(1)
            val padV = size.height * 0.1f

            repeat(4) { i -> drawLine(surfaceVariant, Offset(0f, size.height * i / 3f), Offset(size.width, size.height * i / 3f), 1f) }

            fun yFor(t: Float) = size.height - padV - ((t - minT) / range) * (size.height - 2 * padV)

            val fill = Path().apply {
                temps.forEachIndexed { i, t -> if (i == 0) moveTo(0f, yFor(t)) else lineTo(i * xStep, yFor(t)) }
                lineTo((temps.size - 1) * xStep, size.height); lineTo(0f, size.height); close()
            }
            drawPath(fill, primary.copy(alpha = 0.15f))

            val line = Path().apply { temps.forEachIndexed { i, t -> if (i == 0) moveTo(0f, yFor(t)) else lineTo(i * xStep, yFor(t)) } }
            drawPath(line, primary, style = Stroke(3f, cap = StrokeCap.Round))

            temps.forEachIndexed { i, t ->
                val cx = i * xStep; val cy = yFor(t)
                drawCircle(primary, 5f, Offset(cx, cy))
                drawCircle(Color.White, 3f, Offset(cx, cy))
            }
        }
        // Show ~6 evenly-spaced labels
        val step = (labels.size / 6).coerceAtLeast(1)
        Row(Modifier.fillMaxWidth()) {
            labels.filterIndexed { i, _ -> i % step == 0 }.forEach {
                Text(it, style = MaterialTheme.typography.labelSmall, color = onSurfaceVariant,
                    textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
fun DailyTempRangeChart(items: List<DailyForecastItem>, modifier: Modifier = Modifier) {
    if (items.isEmpty()) return
    val allTemps = items.flatMap { listOf(it.minTemp, it.maxTemp) }
    val gMin = allTemps.min(); val gMax = allTemps.max()
    val range = (gMax - gMin).takeIf { it > 0 } ?: 1f
    val cold = Color(0xFF4FC3F7); val hot = Color(0xFFFF7043)
    val surfaceVariant = MaterialTheme.colorScheme.surfaceVariant
    val onSurfaceVariant = MaterialTheme.colorScheme.onSurfaceVariant

    Column(modifier) {
        Canvas(Modifier.fillMaxWidth().weight(1f)) {
            val barW = size.width / items.size
            val pad = barW * 0.3f
            val padV = size.height * 0.1f
            fun yFor(t: Float) = size.height - padV - ((t - gMin) / range) * (size.height - 2 * padV)

            items.forEachIndexed { i, item ->
                val x = i * barW + pad / 2; val w = barW - pad
                val minY = yFor(item.minTemp); val maxY = yFor(item.maxTemp)
                drawRect(surfaceVariant, Offset(x, maxY), Size(w, minY - maxY))
                drawRect(hot, Offset(x, maxY), Size(w, 4f))
                drawRect(cold, Offset(x, minY - 4f), Size(w, 4f))
            }
        }
        Row(Modifier.fillMaxWidth()) {
            items.forEach {
                Text(formatDate(it.date).take(6), style = MaterialTheme.typography.labelSmall,
                    color = onSurfaceVariant, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
            }
        }
    }
}

private fun formatDate(d: String): String = runCatching {
    val p = d.split("-")
    val m = listOf("","Jan","Feb","Mar","Apr","May","Jun","Jul","Aug","Sep","Oct","Nov","Dec")[p[1].toInt()]
    "${p[2]} $m"
}.getOrDefault(d)
