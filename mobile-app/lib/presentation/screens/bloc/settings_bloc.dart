import 'package:flutter_bloc/flutter_bloc.dart';
import 'package:equatable/equatable.dart';
import '../models/settings.dart';

// Events
abstract class SettingsEvent extends Equatable {
  @override
  List<Object?> get props => [];
}

class LoadSettings extends SettingsEvent {
  final String userId;

  LoadSettings(this.userId);

  @override
  List<Object?> get props => [userId];
}

class UpdateLanguage extends SettingsEvent {
  final String language;

  UpdateLanguage(this.language);

  @override
  List<Object?> get props => [language];
}

class UpdateCurrency extends SettingsEvent {
  final String currency;

  UpdateCurrency(this.currency);

  @override
  List<Object?> get props => [currency];
}

class ToggleNotifications extends SettingsEvent {
  final bool enabled;

  ToggleNotifications(this.enabled);

  @override
  List<Object?> get props => [enabled];
}

class ToggleBiometric extends SettingsEvent {
  final bool enabled;

  ToggleBiometric(this.enabled);

  @override
  List<Object?> get props => [enabled];
}

class ToggleTwoFactor extends SettingsEvent {
  final bool enabled;

  ToggleTwoFactor(this.enabled);

  @override
  List<Object?> get props => [enabled];
}

class ToggleLocationTracking extends SettingsEvent {
  final bool enabled;

  ToggleLocationTracking(this.enabled);

  @override
  List<Object?> get props => [enabled];
}

class ToggleDataSharing extends SettingsEvent {
  final bool enabled;

  ToggleDataSharing(this.enabled);

  @override
  List<Object?> get props => [enabled];
}

class UpdateThemeMode extends SettingsEvent {
  final ThemeMode themeMode;

  UpdateThemeMode(this.themeMode);

  @override
  List<Object?> get props => [themeMode];
}

class UpdateBackupSettings extends SettingsEvent {
  final String frequency;
  final bool autoBackup;

  UpdateBackupSettings({required this.frequency, required this.autoBackup});

  @override
  List<Object?> get props => [frequency, autoBackup];
}

class ToggleSyncAcrossDevices extends SettingsEvent {
  final bool enabled;

  ToggleSyncAcrossDevices(this.enabled);

  @override
  List<Object?> get props => [enabled];
}

class ResetSettings extends SettingsEvent {
  @override
  List<Object?> get props => [];
}

// States
abstract class SettingsState extends Equatable {
  @override
  List<Object?> get props => [];
}

class SettingsInitial extends SettingsState {}

class SettingsLoading extends SettingsState {}

class SettingsLoaded extends SettingsState {
  final UserSettings settings;

  SettingsLoaded(this.settings);

  @override
  List<Object?> get props => [settings];
}

class SettingsError extends SettingsState {
  final String message;

  SettingsError(this.message);

  @override
  List<Object?> get props => [message];
}

class SettingsUpdated extends SettingsState {
  final UserSettings settings;

  SettingsUpdated(this.settings);

  @override
  List<Object?> get props => [settings];
}

// BLoC
class SettingsBloc extends Bloc<SettingsEvent, SettingsState> {
  SettingsBloc() : super(SettingsInitial()) {
    on<LoadSettings>(_onLoadSettings);
    on<UpdateLanguage>(_onUpdateLanguage);
    on<UpdateCurrency>(_onUpdateCurrency);
    on<ToggleNotifications>(_onToggleNotifications);
    on<ToggleBiometric>(_onToggleBiometric);
    on<ToggleTwoFactor>(_onToggleTwoFactor);
    on<ToggleLocationTracking>(_onToggleLocationTracking);
    on<ToggleDataSharing>(_onToggleDataSharing);
    on<UpdateThemeMode>(_onUpdateThemeMode);
    on<UpdateBackupSettings>(_onUpdateBackupSettings);
    on<ToggleSyncAcrossDevices>(_onToggleSyncAcrossDevices);
    on<ResetSettings>(_onResetSettings);
  }

  Future<void> _onLoadSettings(
    LoadSettings event,
    Emitter<SettingsState> emit,
  ) async {
    emit(SettingsLoading());
    try {
      // In a real app, this would fetch settings from a repository/api
      // For now, we'll return default settings
      final settings = UserSettings.initial().copyWith(userId: event.userId);
      emit(SettingsLoaded(settings));
    } catch (e) {
      emit(SettingsError(e.toString()));
    }
  }

  Future<void> _onUpdateLanguage(
    UpdateLanguage event,
    Emitter<SettingsState> emit,
  ) async {
    if (state is SettingsLoaded) {
      final currentState = state as SettingsLoaded;
      final updatedSettings = currentState.settings.copyWith(
        language: event.language,
      );
      emit(SettingsUpdated(updatedSettings));
      // In a real app, this would save to repository/api
    }
  }

  Future<void> _onUpdateCurrency(
    UpdateCurrency event,
    Emitter<SettingsState> emit,
  ) async {
    if (state is SettingsLoaded) {
      final currentState = state as SettingsLoaded;
      final updatedSettings = currentState.settings.copyWith(
        currency: event.currency,
      );
      emit(SettingsUpdated(updatedSettings));
      // In a real app, this would save to repository/api
    }
  }

  Future<void> _onToggleNotifications(
    ToggleNotifications event,
    Emitter<SettingsState> emit,
  ) async {
    if (state is SettingsLoaded) {
      final currentState = state as SettingsLoaded;
      final updatedSettings = currentState.settings.copyWith(
        notificationsEnabled: event.enabled,
      );
      emit(SettingsUpdated(updatedSettings));
      // In a real app, this would save to repository/api
    }
  }

  Future<void> _onToggleBiometric(
    ToggleBiometric event,
    Emitter<SettingsState> emit,
  ) async {
    if (state is SettingsLoaded) {
      final currentState = state as SettingsLoaded;
      final updatedSettings = currentState.settings.copyWith(
        biometricEnabled: event.enabled,
      );
      emit(SettingsUpdated(updatedSettings));
      // In a real app, this would save to repository/api
    }
  }

  Future<void> _onToggleTwoFactor(
    ToggleTwoFactor event,
    Emitter<SettingsState> emit,
  ) async {
    if (state is SettingsLoaded) {
      final currentState = state as SettingsLoaded;
      final updatedSettings = currentState.settings.copyWith(
        twoFactorEnabled: event.enabled,
      );
      emit(SettingsUpdated(updatedSettings));
      // In a real app, this would save to repository/api
    }
  }

  Future<void> _onToggleLocationTracking(
    ToggleLocationTracking event,
    Emitter<SettingsState> emit,
  ) async {
    if (state is SettingsLoaded) {
      final currentState = state as SettingsLoaded;
      final updatedSettings = currentState.settings.copyWith(
        locationTracking: event.enabled,
      );
      emit(SettingsUpdated(updatedSettings));
      // In a real app, this would save to repository/api
    }
  }

  Future<void> _onToggleDataSharing(
    ToggleDataSharing event,
    Emitter<SettingsState> emit,
  ) async {
    if (state is SettingsLoaded) {
      final currentState = state as SettingsLoaded;
      final updatedSettings = currentState.settings.copyWith(
        dataSharing: event.enabled,
      );
      emit(SettingsUpdated(updatedSettings));
      // In a real app, this would save to repository/api
    }
  }

  Future<void> _onUpdateThemeMode(
    UpdateThemeMode event,
    Emitter<SettingsState> emit,
  ) async {
    if (state is SettingsLoaded) {
      final currentState = state as SettingsLoaded;
      final updatedSettings = currentState.settings.copyWith(
        themeMode: event.themeMode,
      );
      emit(SettingsUpdated(updatedSettings));
      // In a real app, this would save to repository/api
    }
  }

  Future<void> _onUpdateBackupSettings(
    UpdateBackupSettings event,
    Emitter<SettingsState> emit,
  ) async {
    if (state is SettingsLoaded) {
      final currentState = state as SettingsLoaded;
      final updatedSettings = currentState.settings.copyWith(
        backupFrequency: event.frequency,
        autoBackup: event.autoBackup,
      );
      emit(SettingsUpdated(updatedSettings));
      // In a real app, this would save to repository/api
    }
  }

  Future<void> _onToggleSyncAcrossDevices(
    ToggleSyncAcrossDevices event,
    Emitter<SettingsState> emit,
  ) async {
    if (state is SettingsLoaded) {
      final currentState = state as SettingsLoaded;
      final updatedSettings = currentState.settings.copyWith(
        syncAcrossDevices: event.enabled,
      );
      emit(SettingsUpdated(updatedSettings));
      // In a real app, this would save to repository/api
    }
  }

  Future<void> _onResetSettings(
    ResetSettings event,
    Emitter<SettingsState> emit,
  ) async {
    final defaultSettings = UserSettings.initial();
    emit(SettingsUpdated(defaultSettings));
    // In a real app, this would save to repository/api
  }
}
