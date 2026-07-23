package com.example.weather.data.repository;

import android.content.Context;
import com.example.weather.data.local.dao.AlertDao;
import com.example.weather.data.local.dao.LocationDao;
import com.example.weather.data.local.dao.WeatherDao;
import com.example.weather.data.remote.WeatherApiService;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata
@QualifierMetadata("dagger.hilt.android.qualifiers.ApplicationContext")
@DaggerGenerated
@Generated(
    value = "dagger.internal.codegen.ComponentProcessor",
    comments = "https://dagger.dev"
)
@SuppressWarnings({
    "unchecked",
    "rawtypes",
    "KotlinInternal",
    "KotlinInternalInJava",
    "cast",
    "deprecation",
    "nullness:initialization.field.uninitialized"
})
public final class WeatherRepositoryImpl_Factory implements Factory<WeatherRepositoryImpl> {
  private final Provider<Context> contextProvider;

  private final Provider<WeatherApiService> weatherApiServiceProvider;

  private final Provider<WeatherDao> weatherDaoProvider;

  private final Provider<AlertDao> alertDaoProvider;

  private final Provider<LocationDao> locationDaoProvider;

  private WeatherRepositoryImpl_Factory(Provider<Context> contextProvider,
      Provider<WeatherApiService> weatherApiServiceProvider,
      Provider<WeatherDao> weatherDaoProvider, Provider<AlertDao> alertDaoProvider,
      Provider<LocationDao> locationDaoProvider) {
    this.contextProvider = contextProvider;
    this.weatherApiServiceProvider = weatherApiServiceProvider;
    this.weatherDaoProvider = weatherDaoProvider;
    this.alertDaoProvider = alertDaoProvider;
    this.locationDaoProvider = locationDaoProvider;
  }

  @Override
  public WeatherRepositoryImpl get() {
    return newInstance(contextProvider.get(), weatherApiServiceProvider.get(), weatherDaoProvider.get(), alertDaoProvider.get(), locationDaoProvider.get());
  }

  public static WeatherRepositoryImpl_Factory create(Provider<Context> contextProvider,
      Provider<WeatherApiService> weatherApiServiceProvider,
      Provider<WeatherDao> weatherDaoProvider, Provider<AlertDao> alertDaoProvider,
      Provider<LocationDao> locationDaoProvider) {
    return new WeatherRepositoryImpl_Factory(contextProvider, weatherApiServiceProvider, weatherDaoProvider, alertDaoProvider, locationDaoProvider);
  }

  public static WeatherRepositoryImpl newInstance(Context context,
      WeatherApiService weatherApiService, WeatherDao weatherDao, AlertDao alertDao,
      LocationDao locationDao) {
    return new WeatherRepositoryImpl(context, weatherApiService, weatherDao, alertDao, locationDao);
  }
}
