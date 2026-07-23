package dagger.hilt.internal.aggregatedroot.codegen;

import dagger.hilt.android.HiltAndroidApp;
import dagger.hilt.internal.aggregatedroot.AggregatedRoot;
import javax.annotation.processing.Generated;

/**
 * This class should only be referenced by generated code! This class aggregates information across multiple compilations.
 */
@AggregatedRoot(
    root = "com.example.weather.WeatherApplication",
    rootPackage = "com.example.weather",
    originatingRoot = "com.example.weather.WeatherApplication",
    originatingRootPackage = "com.example.weather",
    rootAnnotation = HiltAndroidApp.class,
    rootComponentPackage = "dagger.hilt.components",
    rootSimpleNames = "WeatherApplication",
    originatingRootSimpleNames = "WeatherApplication",
    rootComponentSimpleNames = "SingletonComponent"
)
@Generated("dagger.hilt.processor.internal.root.AggregatedRootGenerator")
public class _com_example_weather_WeatherApplication {
}
