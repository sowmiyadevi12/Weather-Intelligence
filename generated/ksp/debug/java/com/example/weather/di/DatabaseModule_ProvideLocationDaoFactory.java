package com.example.weather.di;

import com.example.weather.data.local.WeatherDatabase;
import com.example.weather.data.local.dao.LocationDao;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata("javax.inject.Singleton")
@QualifierMetadata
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
public final class DatabaseModule_ProvideLocationDaoFactory implements Factory<LocationDao> {
  private final Provider<WeatherDatabase> databaseProvider;

  private DatabaseModule_ProvideLocationDaoFactory(Provider<WeatherDatabase> databaseProvider) {
    this.databaseProvider = databaseProvider;
  }

  @Override
  public LocationDao get() {
    return provideLocationDao(databaseProvider.get());
  }

  public static DatabaseModule_ProvideLocationDaoFactory create(
      Provider<WeatherDatabase> databaseProvider) {
    return new DatabaseModule_ProvideLocationDaoFactory(databaseProvider);
  }

  public static LocationDao provideLocationDao(WeatherDatabase database) {
    return Preconditions.checkNotNullFromProvides(DatabaseModule.INSTANCE.provideLocationDao(database));
  }
}
