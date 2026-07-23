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
public final class AlertViewModel_Factory implements Factory<AlertViewModel> {
  private final Provider<WeatherRepository> repositoryProvider;

  private AlertViewModel_Factory(Provider<WeatherRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public AlertViewModel get() {
    return newInstance(repositoryProvider.get());
  }

  public static AlertViewModel_Factory create(Provider<WeatherRepository> repositoryProvider) {
    return new AlertViewModel_Factory(repositoryProvider);
  }

  public static AlertViewModel newInstance(WeatherRepository repository) {
    return new AlertViewModel(repository);
  }
}
