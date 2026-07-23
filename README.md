# 🌤️ Weather Intelligence App

A production-ready Android weather application built with **MVVM Clean Architecture**, **Jetpack Compose**, and **Material 3**. Features real-time weather data, offline caching, dynamic theming, background sync, weather alerts with push notifications, and comprehensive unit test coverage.

---

## 📱 Features

| Screen | Description |
|---|---|
| **Current Weather** | Live temperature, conditions, feels-like, humidity, wind, UV, pressure, visibility |
| **Hourly Forecast** | Today's 24-hour breakdown with temperature line chart |
| **7-Day Forecast** | Weekly min/max chart with daily detail cards |
| **Weather Alerts** | Severity-coded alerts with unread badge and mark-as-read |

**Additional capabilities:**
- 📍 Auto-detects device GPS location with reverse geocoding
- 📶 Offline-first — serves cached data when no network is available
- 🎨 Dynamic gradient backgrounds that change with the weather condition
- 🔔 Push notifications for high-severity weather alerts
- ⏰ Background sync every 30 minutes via WorkManager
- 🌗 Light/dark top bar and card text that adapts to background luminance

---

## 🏗️ Architecture

The app follows **Clean Architecture** with three distinct layers:

```
┌─────────────────────────────────────┐
│         Presentation Layer          │
│  (Screens · ViewModels · NavGraph)  │
├─────────────────────────────────────┤
│           Domain Layer              │
│    (Repository Interface · Models)  │
├─────────────────────────────────────┤
│            Data Layer               │
│  (Repository Impl · API · Room DB)  │
└─────────────────────────────────────┘
```

### Design Patterns
- **MVVM** — ViewModels expose `StateFlow<UiState>` consumed by Compose screens
- **Repository Pattern** — single source of truth; screens never touch the network or DB directly
- **Offline-First** — cached data served immediately; network fetch runs when cache is stale

---

## 📂 Project Structure

```
app/src/main/java/com/example/weather/
│
├── MainActivity.kt                     # Entry point, WorkManager scheduling
├── WeatherApplication.kt               # Application class (Hilt entry point)
│
├── data/
│   ├── local/
│   │   ├── WeatherDatabase.kt          # Room database (version 1)
│   │   ├── dao/
│   │   │   ├── WeatherDao.kt           # Cached weather CRUD
│   │   │   ├── AlertDao.kt             # Alert CRUD + deduplication queries
│   │   │   └── LocationDao.kt          # Saved location CRUD
│   │   └── entity/
│   │       ├── WeatherEntity.kt        # CachedWeatherEntity, WeatherAlertEntity, SavedLocationEntity
│   │       └── ForecastModels.kt       # HourlyForecastItem, DailyForecastItem (Serializable)
│   ├── remote/
│   │   └── WeatherApiService.kt        # Retrofit interface (WeatherAPI.com)
│   ├── repository/
│   │   └── WeatherRepositoryImpl.kt    # Full repository implementation
│   └── worker/
│       └── WeatherWorkers.kt           # WeatherSyncWorker, WeatherAlertWorker
│
├── domain/
│   ├── model/
│   │   └── Weather.kt                  # WeatherResponse, CurrentWeather, ForecastDay, HourlyWeather, etc.
│   └── repository/
│       └── WeatherRepository.kt        # Repository interface (contract)
│
├── presentation/
│   ├── navigation/
│   │   └── WeatherNavGraph.kt          # NavHost with 4 routes: Current, Hourly, Weekly, Alerts
│   ├── screen/
│   │   ├── CurrentWeatherScreen.kt     # Main weather screen
│   │   ├── ForecastScreen.kt           # HourlyForecastScreen + WeeklyForecastScreen
│   │   └── AlertsScreen.kt             # Weather alerts list screen
│   └── viewmodel/
│       ├── WeatherViewModel.kt         # Weather loading & state management
│       ├── AlertViewModel.kt           # Alert list + unread count
│       └── LocationViewModel.kt        # Saved location management
│
├── ui/
│   └── theme/
│       ├── Color.kt                    # Named colour constants (WeatherCard*, gradient colours)
│       ├── Theme.kt                    # Material 3 light/dark colour schemes
│       ├── Type.kt                     # Typography scale
│       └── WeatherCardColor.kt         # Shared utility: weatherCardColor(), weatherGradientColors(),
│                                       #   weatherEmoji(), weatherIsLightBackground()
│
└── util/
    ├── LocationManager.kt              # GPS + reverse-geocoding via Google Play Services
    └── NetworkMonitor.kt               # Connectivity check + reactive Flow<Boolean>
```

---

## 🌐 API — WeatherAPI.com

**Base URL:** `https://api.weatherapi.com/v1/`

| Endpoint | Used for |
|---|---|
| `GET forecast.json` | Current conditions + 7-day forecast + hourly data per day |

**Request parameters:** `key` (API key), `q` (lat,lon string), `days=7`, `aqi=yes`, `alerts=yes`

**Response mapping** (`convertResponseToEntity` in repository):
- `current.*` → `CachedWeatherEntity` fields
- `forecast.forecastday[].day` → `DailyForecastItem` list → JSON string
- `forecast.forecastday[].hour[]` → `HourlyForecastItem` list → JSON string

---

## 🗄️ Local Database — Room

**Version:** 1 | **Tables:** 3

| Table | Entity | Key fields |
|---|---|---|
| `cached_weather` | `CachedWeatherEntity` | `locationKey` (PK), temperature, humidity, wind, UV, visibility, `dailyForecast` (JSON), `hourlyForecast` (JSON), `timestamp`, `ttl` |
| `weather_alerts` | `WeatherAlertEntity` | `id` (PK auto), `locationKey`, `alertType`, `message`, `severity`, `timestamp`, `isRead` |
| `saved_locations` | `SavedLocationEntity` | `locationKey` (PK), lat, lon, name, `isDefault`, `addedAt` |

**Caching strategy:**
- Default TTL: **30 minutes**
- **Cache hit (valid):** serve immediately + evaluate alerts in background
- **Cache miss (stale/missing, online):** fetch from API → save → evaluate alerts → serve
- **Offline + cache:** serve stale cache with offline banner
- **Offline + no cache:** return failure → show "no data" screen

---

## 🖥️ Screens

### 1. Current Weather (`CurrentWeatherScreen.kt`)

**Top bar:**
- Fixed title `"Weather Intelligence"` with live weather emoji (e.g. ☀️ 🌧️ ⛈️ ❄️)
- Refresh icon button
- 🔔 Bell icon with red badge showing unread alert count → navigates to Alerts screen
- Background colour matches the weather gradient top colour
- Text/icon colour flips dark on light backgrounds (mist, snow, cloud)

**Screen content (overlaid on gradient background):**
- `📍 Current Location` label + location name in bold white/dark
- **Main temperature card** — large temperature, feels-like, condition text; card background = `weatherCardColor(condition)`
- **Detail grid (2×3):** Humidity, Pressure, Wind Speed, Visibility, Cloud Cover, UV Index
- **Forecast nav cards (full-width, stacked):**
  - `⏱ Hourly Forecast` · `Today · 24-hour breakdown`
  - `📅 7-Day Forecast` · `Weekly outlook`
  - Frosted-glass style with emoji icon box and `›` chevron
  - Card overlay and text colour adapt to light/dark background

**States handled:**
- Loading spinner (initial load)
- Offline + no cache ("no data" message)
- Offline + stale cache (orange banner at top)
- Error (Snackbar)

### 2. Hourly Forecast (`HourlyForecastScreen`)

- **Filtering:** Items filtered to today's date only using `timeEpoch` (primary) or date-string prefix (fallback); capped at 24 entries; falls back to first 24 if no today items found
- **Top bar:** Two-line — `"Hourly Forecast"` + `"Thursday, 24 July 2026"`
- **Temperature line chart** with time labels
- **Horizontal scrollable cards** per hour: time (HH:mm), temperature, condition, 💧 humidity, 🌧 rain chance, 💨 wind speed
- Each card background = `weatherCardColor(item.condition)` — adapts per-hour

### 3. Weekly Forecast (`WeeklyForecastScreen`)

- **Min/Max bar chart** visualising temperature range per day
- **Daily cards (full-width):** date, condition, humidity, rain chance, wind speed, colour-coded Low/High temps (blue / red)

### 4. Alerts Screen (`AlertsScreen.kt`)

- Loads alerts via `AlertViewModel.loadAlertsForLocation(locationKey)`
- **Empty state:** ✅ emoji + "No alerts · Everything looks good!"
- **Alert cards** sorted newest first; colour-coded by severity:
  - 🔴 `HIGH` — red tinted card with elevated shadow
  - 🟡 `MEDIUM` — amber tinted card
  - 🟢 `LOW` — green tinted card
- **NEW** pill badge on unread alerts
- `Mark as read` text button → calls `AlertViewModel.markAlertAsRead()`
- Timestamp: `d MMM yyyy, HH:mm` format

---

## 🎨 Dynamic Theming

All weather-driven colours live in `WeatherCardColor.kt` and `Color.kt` — never hardcoded in screens.

### Screen gradient — `weatherGradientColors(condition): Pair<Color, Color>`

| Condition keywords | Top colour | Bottom colour |
|---|---|---|
| rain / drizzle / shower | Deep blue `#1565C0` | Light blue `#90CAF9` |
| snow / sleet / blizzard | Steel blue `#90A4AE` | Icy white `#E3F2FD` |
| thunder / storm | Dark slate `#37474F` | Purple `#7E57C2` |
| mist / fog / haze / smoke / dust | Grey-blue `#78909C` | Light grey `#CFD8DC` |
| hot | Deep red `#BF360C` | Light red `#FFCDD2` |
| clear / sunny | Sky blue `#0277BD` | Golden yellow `#FFF176` |
| cloud / overcast | Slate `#546E7A` | Blue-grey `#ECEFF1` |
| wind | Forest green `#2E7D32` | Light green `#DCEDC8` |
| (default) | Sky blue `#0288D1` | Pale yellow `#FFF9C4` |

### Card background — `weatherCardColor(condition): Color`

Named constants: `WeatherCardRain`, `WeatherCardSnow`, `WeatherCardThunder`, `WeatherCardMist`, `WeatherCardClear`, `WeatherCardCloudy`, `WeatherCardWind`, `WeatherCardDefault`

Used in: main temperature card (`CurrentWeatherScreen`) + each hourly card (`ForecastScreen`)

### Top bar emoji — `weatherEmoji(condition): String`

| Condition | Emoji |
|---|---|
| Thunder / Storm | ⛈️ |
| Drizzle | 🌦️ |
| Rain / Shower | 🌧️ |
| Snow / Blizzard | ❄️ |
| Sleet | 🌨️ |
| Mist / Fog | 🌫️ |
| Haze / Smoke | 🌁 |
| Dust / Sand | 🌪️ |
| Hot | 🌡️ |
| Clear / Sunny | ☀️ |
| Partly cloudy | ⛅ |
| Cloudy / Overcast | ☁️ |
| Wind | 💨 |
| Default | 🌤️ |

### Adaptive content colour — `weatherIsLightBackground(condition): Boolean`

Returns `true` for: mist, fog, haze, smoke, dust, sand, snow, sleet, blizzard, cloud, overcast, wind.

When `true`, the top-bar text, location labels, forecast card text, and card overlays switch from **white** to **dark navy `#1A1A2E`** — ensuring readability on light-toned gradients.

---

## ⚠️ Alert System

### Evaluation

`checkAndCreateAlerts(weather)` is called:
1. When fresh data is fetched from the API
2. When valid cached data is served (cache-hit path)
3. Every 30 minutes by `WeatherAlertWorker`

### Thresholds

| Alert Type | Trigger condition | Severity |
|---|---|---|
| `EXTREME_HEAT` | Temperature **> 35°C** | HIGH |
| `FREEZING` | Temperature **< 0°C** | HIGH |
| `EXTREME_COLD` | Temperature **< -15°C** | HIGH (additional to FREEZING) |
| `STRONG_WIND` | Wind speed **> 20 m/s** (≈72 km/h) | HIGH |
| `THUNDERSTORM` | `weatherMain` contains "thunder" or "storm" (case-insensitive) | HIGH |
| `HIGH_UV` | UV index **> 6** | MEDIUM; HIGH if > 10 |
| `LOW_VISIBILITY` | Visibility **< 2000 m** | MEDIUM |
| `HIGH_HUMIDITY` | Humidity **> 85%** | LOW |

### Deduplication

Before inserting, `alertDao.countRecentAlerts(locationKey, alertType, sixHoursAgo)` is called. If a matching alert already exists within the last **6 hours**, insertion is skipped — preventing flood on every sync cycle.

### Notification

`WeatherAlertWorker` queries all saved locations, filters for unread HIGH-severity alerts, and sends a push notification per alert via `NotificationManager` (channel: `weather_alert_channel`, importance HIGH).

---

## ⚙️ Background Workers

Both workers are plain `CoroutineWorker` (no Hilt). They build their own `WeatherRepositoryImpl` instance (Retrofit + Room) inside `doWork()`. Scheduled from `MainActivity.onCreate()` using `WorkManager.enqueueUniquePeriodicWork` with `ExistingPeriodicWorkPolicy.KEEP`.

### `WeatherSyncWorker`

```
Runs every 30 minutes · Requires network · KEEP policy
```
1. `cleanupExpiredCache()` — deletes weather entries older than 24 hours
2. Fetches all saved locations from Room
3. Calls `refreshWeather(lat, lon, name)` for each
4. On failure: retry up to 3 times → then send low-priority "sync failed" notification

### `WeatherAlertWorker`

```
Runs every 30 minutes · Requires network · KEEP policy
```
1. Fetches all saved locations
2. For each location, loads alerts from Room
3. Sends a push notification for every unread HIGH-severity alert

---

## 🧪 Unit Tests

**107 tests · 0 failures · 0 skipped**

### Test Results by File

| Test File | Tests | What's covered |
|---|---|---|
| `WeatherRepositoryImplTest` | 7 | `refreshWeather` success/failure, `saveLocation` with/without default, `checkAndCreateAlerts` heat + wind, `cleanupExpiredCache` |
| `AlertSystemTest` | 27 | All 8 alert thresholds with boundary values, deduplication (blocks/allows), alert content (locationKey, severity, message, timestamp, isRead), `markAlertAsRead` field preservation |
| `WeatherViewModelTest` | 3 | `loadWeather` success/error, `clearError` |
| `WeatherViewModelExtendedTest` | 9 | `refreshWeather` success/failure/loading cleared, `loadWeather` offline-no-cache, stale cache (`isOfflineCached`), fresh cache, non-offline error |
| `AlertViewModelTest` | 10 | Initial state, list population, unread count calculation, order preservation, reactive update on flow re-emission, `markAlertAsRead` delegation |
| `WeatherCardColorTest` | 26 | All `weatherCardColor` mappings, `weatherGradientColors` consistency, `weatherEmoji` all conditions, `weatherIsLightBackground` light/dark conditions |
| `ForecastScreenHelpersTest` | 13 | JSON serialisation round-trip, empty/null/malformed JSON, `isTodayEpoch` (today/yesterday/tomorrow), `isTodayString`, `todayDateLabel`, default model field values |
| `ExampleUnitTest` | 1 | Sanity check |


### Test Infrastructure

```kotlin
// ViewModel tests — fix Android Looper crash in JVM tests
@Before fun setup() { Dispatchers.setMain(testDispatcher) }
@After fun tearDown() { Dispatchers.resetMain() }

// Repository tests — mock full ConnectivityManager chain
every { context.getSystemService(CONNECTIVITY_SERVICE) } returns connectivityManager
every { connectivityManager.activeNetwork } returns activeNetwork
every { connectivityManager.getNetworkCapabilities(activeNetwork) } returns networkCapabilities
every { networkCapabilities.hasCapability(NET_CAPABILITY_INTERNET) } returns true
every { networkCapabilities.hasCapability(NET_CAPABILITY_VALIDATED) } returns true

// alertDao is relaxed=true; weatherApiService is NOT relaxed (forces explicit stubs)
// coEvery { api.getWeatherForecast(...) } answers { mockResponse }
```

---

## 📦 Dependencies

| Library | Version | Purpose |
|---|---|---|
| **Kotlin** | 2.2.10 | Language |
| **Jetpack Compose BOM** | 2024.09.00 | Declarative UI framework |
| **Material 3** | (BOM) | Design system, components, theming |
| **Navigation Compose** | 2.9.0 | Screen-to-screen navigation |
| **Lifecycle / ViewModel** | 2.10.0 | `StateFlow`, `viewModelScope` |
| **Room** | 2.8.4 | SQLite ORM — 3 tables, KSP codegen |
| **Retrofit** | 2.11.0 | Type-safe REST client |
| **OkHttp** | 4.12.0 | HTTP client (30s timeouts, retry) |
| **kotlinx.serialization** | 1.6.3 | JSON parsing for API + forecast models |
| **Coroutines** | 1.8.0 | `suspend`, `Flow`, `StateFlow` |
| **WorkManager** | 2.9.1 | Periodic background sync + alerts |
| **Coil Compose** | 2.6.0 | Async image loading |
| **Hilt** | 2.60.1 | Dependency injection (KSP) |
| **Play Services Location** | 21.1.0 | Fused location + geocoding |
| **MockK** | 1.13.10 | Coroutine-safe unit test mocking |
| **Turbine** | 1.1.0 | Flow testing utility |
| **kotlinx-coroutines-test** | 1.8.0 | `StandardTestDispatcher`, `runTest` |

---

## 🚀 Getting Started

### Prerequisites
- Android Studio Ladybug (2024.2) or newer
- Android SDK API 24+ (minSdk) / API 35 (targetSdk)
- A free API key from [WeatherAPI.com](https://www.weatherapi.com/signup.aspx)

### Setup

**1. Clone the repository**
```bash
git clone https://github.com/your-username/weather-intelligence.git
cd weather-intelligence
```

**2. Add your API key**

In `app/src/main/java/com/example/weather/data/repository/WeatherRepositoryImpl.kt`:
```kotlin
private const val API_KEY = "your_weatherapi_key_here"
```

**3. Build and run**
```bash
./gradlew assembleDebug
# Install on connected device:
adb install app/build/outputs/apk/debug/app-debug.apk
```

**4. Run all unit tests**
```bash
./gradlew testDebugUnitTest
# HTML report: app/build/reports/tests/testDebugUnitTest/index.html
```


### Required Permissions

| Permission | Reason |
|---|---|
| `INTERNET` | Fetch weather data from WeatherAPI.com |
| `ACCESS_FINE_LOCATION` | Precise GPS for current location |
| `ACCESS_COARSE_LOCATION` | Coarse location fallback |
| `POST_NOTIFICATIONS` | Push notifications for weather alerts |

---

## 🔄 Data Flow

```
MainActivity.onCreate()
  ├─ setupViewModel()       → builds Retrofit + Room + Repository + ViewModels
  ├─ scheduleWorkers()      → enqueues WeatherSyncWorker + WeatherAlertWorker (30 min)
  └─ requestLocationPermission()
              │
              ▼ GPS obtained (or default: New York)
              │
WeatherViewModel.loadWeather(lat, lon, name)
              │
WeatherRepositoryImpl.getWeatherForLocation()
  ├─ Offline + no cache   → emit Failure("offline, no cache")
  ├─ Offline + cache      → emit Success(staleCache)
  ├─ Cache valid          → checkAndCreateAlerts(cache) → emit Success(cache)
  └─ Fetch fresh
        ├─ API.getWeatherForecast()
        ├─ convertResponseToEntity()
        ├─ weatherDao.insertOrUpdate()
        ├─ checkAndCreateAlerts()    ← dedup via 6h window
        └─ emit Success(entity)
              │
              ▼
CurrentWeatherScreen (Compose)
  ├─ gradient = weatherGradientColors(condition)
  ├─ emoji   = weatherEmoji(condition)
  ├─ cardBg  = weatherCardColor(condition)
  ├─ textCol = if (weatherIsLightBackground()) darkNavy else white
  └─ badge   = alertViewModel.uiState.unreadCount
```

---

## 🧹 Key Decisions

| Decision | Rationale |
|---|---|
| `WeatherConverter` removed | Forecasts stored as JSON strings — no Room type converter needed |
| `hilt-work` dependency removed | Workers use plain `CoroutineWorker`, no Hilt injection in workers |
| `weatherCardColor()` in shared util | Reused across `CurrentWeatherScreen` and `ForecastScreen` — single source of truth |
| Alert deduplication via DAO `countRecentAlerts` | Prevents duplicate alert rows on every 30-min sync |
| Non-relaxed mock for `WeatherApiService` | Forces explicit stub per test; avoids silent success when testing failure paths |
| `Dispatchers.setMain` in all ViewModel tests | `viewModelScope.launch` runs on Main dispatcher — crashes in JVM tests without this |
| Adaptive `onGradientColor` in `CurrentWeatherScreen` | Light-background conditions (mist, snow, cloud) get dark text; dark-background get white text |

---

## 📄 Licence

```
MIT Licence — free to use, modify, and distribute with attribution.
```
