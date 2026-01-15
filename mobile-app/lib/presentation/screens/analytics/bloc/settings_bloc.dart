import 'dart:async';
import 'package:bloc/bloc.dart';
import 'package:equatable/equatable.dart';
import 'package:finance_tracker_mobile/data/repositories/settings_repository.dart';
import 'package:finance_tracker_mobile/presentation/screens/analytics/models/settings.dart';
import 'package:finance_tracker_mobile/presentation/screens/analytics/models/profile.dart';

// Events
abstract class SettingsEvent extends Equatable {
  const SettingsEvent();

  @override
  List<Object> get props => [];
}

class LoadSettings extends SettingsEvent {}

class RefreshSettings extends SettingsEvent {}

class UpdateSettings extends SettingsEvent {
  const UpdateSettings(this.settings);
  final Settings settings;
  @override
  List<Object> get props => [settings];
}

class ToggleDarkMode extends SettingsEvent {
  const ToggleDarkMode(this.enabled);
  final bool enabled;
  @override
  List<Object> get props => [enabled];
}

class ToggleBiometric extends SettingsEvent {
  const ToggleBiometric(this.enabled);
  final bool enabled;
  @override
  List<Object> get props => [enabled];
}

// States
abstract class SettingsState extends Equatable {
  const SettingsState();

  @override
  List<Object> get props => [];
}

class SettingsInitial extends SettingsState {}

class SettingsLoading extends SettingsState {}

class SettingsLoaded extends SettingsState {
  const SettingsLoaded(this.settings, this.profile);
  final Settings settings;
  final Profile? profile;
  @override
  List<Object> get props => [settings];
}

class SettingsError extends SettingsState {
  const SettingsError(this.message);
  final String message;
  @override
  List<Object> get props => [message];
}

// Bloc
class SettingsBloc extends Bloc<SettingsEvent, SettingsState> {

  SettingsBloc(this._repository) : super(SettingsInitial()) {
    on<LoadSettings>(_onLoadSettings);
    on<RefreshSettings>(_onRefreshSettings);
    on<UpdateSettings>(_onUpdateSettings);
    on<ToggleDarkMode>(_onToggleDarkMode);
  }
  final SettingsRepository _repository;

  Future<void> _onLoadSettings(
      LoadSettings event,
      Emitter<SettingsState> emit,
      ) async {
    emit(SettingsLoading());
    try {
      final settings = await _repository.getSettings();
      final profile = await _repository.getProfile();
      emit(SettingsLoaded(settings, profile));
    } catch (e) {
      emit(SettingsError(e.toString()));
    }
  }

  Future<void> _onRefreshSettings(
      RefreshSettings event,
      Emitter<SettingsState> emit,
      ) async {
    try {
      final settings = await _repository.getSettings();
      final profile = await _repository.getProfile();
      emit(SettingsLoaded(settings, profile));
    } catch (e) {
      emit(SettingsError(e.toString()));
    }
  }

  Future<void> _onUpdateSettings(
      UpdateSettings event,
      Emitter<SettingsState> emit,
      ) async {
    final currentState = state;
    if (currentState is SettingsLoaded) {
      await _repository.saveSettings(event.settings);
      emit(SettingsLoaded(event.settings, currentState.profile));
    }
  }

  Future<void> _onToggleDarkMode(
      ToggleDarkMode event,
      Emitter<SettingsState> emit,
      ) async {
    final currentState = state;
    if (currentState is SettingsLoaded) {
      final newSettings = currentState.settings.copyWith(
        darkModeEnabled: event.enabled,
      );
      await _repository.saveSettings(newSettings);
      emit(SettingsLoaded(newSettings, currentState.profile));
    }
  }
}