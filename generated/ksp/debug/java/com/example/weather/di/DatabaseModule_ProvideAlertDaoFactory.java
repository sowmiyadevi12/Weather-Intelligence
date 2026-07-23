package com.example.weather.di;

import com.example.weather.data.local.WeatherDatabase;
import com.example.weather.data.local.dao.AlertDao;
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
public final class DatabaseModule_ProvideAlertDaoFactory implements Factory<AlertDao> {
  private final Provider<WeatherDatabase> databaseProvider;

  private DatabaseModule_ProvideAlertDaoFactory(Provider<WeatherDatabase> databaseProvider) {
    this.databaseProvider = databaseProvider;
  }

  @Override
  public AlertDao get() {
    return provideAlertDao(databaseProvider.get());
  }

  public static DatabaseModule_ProvideAlertDaoFactory create(
      Provider<WeatherDatabase> databaseProvider) {
    return new DatabaseModule_ProvideAlertDaoFactory(databaseProvider);
  }

  public static AlertDao provideAlertDao(WeatherDatabase database) {
    return Preconditions.checkNotNullFromProvides(DatabaseModule.INSTANCE.provideAlertDao(database));
  }
}
