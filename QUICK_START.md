# Quick Start Guide - Weather App

## 🚀 Get Started in 5 Minutes

### Step 1: Get Your API Key
1. Visit: https://openweathermap.org/api/one-call-4
2. Sign up (free account)
3. Copy your API key

### Step 2: Configure API Key
Edit `/Users/gavsmacpcb/AndroidStudioProjects/Weather/app/src/main/java/com/example/weather/data/repository/WeatherRepositoryImpl.kt`

Find this line (around line 27):
```kotlin
private const val API_KEY = "YOUR_OPENWEATHERMAP_API_KEY"
```

Replace with your actual API key:
```kotlin
private const val API_KEY = "abc123xyz456..."
```

### Step 3: Build & Install
```bash
# Terminal commands
cd /Users/gavsmacpcb/AndroidStudioProjects/Weather

# Build APK
./gradlew clean assembleDebug

# Install to device (requires ADB and connected device/emulator)
adb install -r app/build/outputs/apk/debug/app-debug.apk

# Or manually install:
# 1. Copy app/build/outputs/apk/debug/app-debug.apk to device
# 2. Open file manager on device
# 3. Tap the APK file to install
```

### Step 4: Run the App
1. Open "Weather" app on your device
2. App will load with New York as default city
3. Pull down to refresh weather data
4. Navigate through tabs to see hourly & weekly forecasts

---

## 📍 Change Default Location

Edit `/Users/gavsmacpcb/AndroidStudioProjects/Weather/app/src/main/java/com/example/weather/MainActivity.kt`

Change these values:
```kotlin
CurrentWeatherScreen(
    latitude = 40.7128,      // Your latitude
    longitude = -74.0060,    // Your longitude
    locationName = "New York" // Your city name
)
```

**Example coordinates**:
- London: 51.5074, -0.1278
- Tokyo: 35.6762, 139.6503
- Sydney: -33.8688, 151.2093
- San Francisco: 37.7749, -122.4194

---

## 🎨 Features to Try

### Current Weather Screen
- See temperature, humidity, wind speed, UV index
- Pull down to refresh
- Watch colors change with weather conditions

### Hourly Forecast
- Swipe through hourly predictions
- See temperature trends
- Check precipitation probability

### 7-Day Forecast  
- Scroll down for weekly outlook
- View high/low temperatures
- Plan your week ahead

---

## 🐛 Troubleshooting

| Issue | Solution |
|-------|----------|
| APK won't install | Enable "Unknown Sources" in Settings → Security |
| App crashes on start | Check API key is set correctly |
| Weather shows "Failed to load" | Check internet connection |
| Offline mode doesn't work | Open app once with internet to cache data |

---

## 📚 Next Steps

1. **Save Locations**: Add your favorite cities
2. **Customize**: Change default location in code
3. **Monitor**: Check weather alerts in notification panel
4. **Offline**: Use cached data when offline

---

## 🔗 Helpful Resources

- **API Docs**: https://openweathermap.org/api/one-call-4
- **Compose Docs**: https://developer.android.com/jetpack/compose
- **Room Docs**: https://developer.android.com/topic/libraries/architecture/room
- **Retrofit Docs**: https://square.github.io/retrofit/

---

## ✨ What's Working

✅ Real weather data from OpenWeatherMap  
✅ Offline caching with 30-min TTL  
✅ Beautiful Compose UI  
✅ Dynamic theme colors  
✅ Background data sync  
✅ Weather alerts  
✅ Multiple location support  

---

**Questions?** Check README.md for detailed documentation!

