package com.example.weather.presentation.viewmodel;

import com.example.weather.domain.repository.WeatherRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata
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
public final class LocationViewModel_Factory implements Factory<LocationViewModel> {
  private final Provider<WeatherRepository> repositoryProvider;

  private LocationViewModel_Factory(Provider<WeatherRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public LocationViewModel get() {
    return newInstance(repositoryProvider.get());
  }

  public static LocationViewModel_Factory create(Provider<WeatherRepository> repositoryProvider) {
    return new LocationViewModel_Factory(repositoryProvider);
  }

  public static LocationViewModel newInstance(WeatherRepository repository) {
    return new LocationViewModel(repository);
  }
}
