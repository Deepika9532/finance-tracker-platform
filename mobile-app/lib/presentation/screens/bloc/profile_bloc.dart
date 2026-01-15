import 'dart:io';
import 'package:flutter_bloc/flutter_bloc.dart';
import 'package:equatable/equatable.dart';
import '../models/profile.dart';
import '../models/user_settings.dart';

abstract class ProfileEvent extends Equatable {
  const ProfileEvent();

  @override
  List<Object> get props => [];
}

abstract class ProfileState extends Equatable {
  const ProfileState();

  @override
  List<Object> get props => [];
}

class ProfileInitial extends ProfileState {}

class ProfileLoading extends ProfileState {}

class ProfileLoaded extends ProfileState {
  final Profile profile;
  final UserSettings settings;

  const ProfileLoaded({required this.profile, required this.settings});

  @override
  List<Object> get props => [profile, settings];
}

class ProfileUpdateSuccess extends ProfileState {
  final String message;

  const ProfileUpdateSuccess({required this.message});

  @override
  List<Object> get props => [message];
}

class ProfileError extends ProfileState {
  final String message;

  const ProfileError({required this.message});

  @override
  List<Object> get props => [message];
}

// Events
class LoadProfile extends ProfileEvent {}

class RefreshProfile extends ProfileEvent {}

class UpdateProfile extends ProfileEvent {
  final Profile profile;

  const UpdateProfile(this.profile);

  @override
  List<Object> get props => [profile];
}

class UploadAvatar extends ProfileEvent {
  final File imageFile;

  const UploadAvatar(this.imageFile);

  @override
  List<Object> get props => [imageFile];
}

class ToggleNotifications extends ProfileEvent {
  final bool enabled;

  const ToggleNotifications(this.enabled);

  @override
  List<Object> get props => [enabled];
}

class ToggleBiometricLogin extends ProfileEvent {
  final bool enabled;

  const ToggleBiometricLogin(this.enabled);

  @override
  List<Object> get props => [enabled];
}

class ToggleTwoFactor extends ProfileEvent {
  final bool enabled;

  const ToggleTwoFactor(this.enabled);

  @override
  List<Object> get props => [enabled];
}

class UpdateLanguage extends ProfileEvent {
  final String language;

  const UpdateLanguage(this.language);

  @override
  List<Object> get props => [language];
}

class UpdateCurrency extends ProfileEvent {
  final String currency;

  const UpdateCurrency(this.currency);

  @override
  List<Object> get props => [currency];
}

class ExportProfileData extends ProfileEvent {}

class SignOut extends ProfileEvent {}

class DeleteAccount extends ProfileEvent {}

// Bloc
class ProfileBloc extends Bloc<ProfileEvent, ProfileState> {
  ProfileBloc() : super(ProfileInitial()) {
    on<LoadProfile>(_onLoadProfile);
    on<UpdateProfile>(_onUpdateProfile);
    on<ToggleNotifications>(_onToggleNotifications);
    on<UpdateLanguage>(_onUpdateLanguage);
    on<UpdateCurrency>(_onUpdateCurrency);
    on<SignOut>(_onSignOut);
  }

  Future<void> _onLoadProfile(
    LoadProfile event,
    Emitter<ProfileState> emit,
  ) async {
    emit(ProfileLoading());
    await Future.delayed(const Duration(seconds: 1));

    final profile = Profile(
      id: '1',
      name: 'John Doe',
      email: 'john.doe@example.com',
      phone: '+1 (555) 123-4567',
      bio: 'Finance enthusiast and investor',
      avatarUrl: '',
      memberSince: DateTime(2023, 1, 15),
      verificationLevel: 'Verified',
      rating: 4.5,
      badges: ['Early Adopter', 'Premium User'],
    );

    final settings = UserSettings(
      id: '1',
      language: 'English',
      currency: 'USD',
      notificationsEnabled: true,
      biometricEnabled: false,
      twoFactorEnabled: false,
      connectedDevices: 2,
    );

    emit(ProfileLoaded(profile: profile, settings: settings));
  }

  Future<void> _onUpdateProfile(
    UpdateProfile event,
    Emitter<ProfileState> emit,
  ) async {
    final currentState = state;
    if (currentState is ProfileLoaded) {
      emit(ProfileLoading());
      await Future.delayed(const Duration(seconds: 1));

      emit(ProfileUpdateSuccess(message: 'Profile updated successfully'));
      emit(
        ProfileLoaded(profile: event.profile, settings: currentState.settings),
      );
    }
  }

  Future<void> _onToggleNotifications(
    ToggleNotifications event,
    Emitter<ProfileState> emit,
  ) async {
    final currentState = state;
    if (currentState is ProfileLoaded) {
      final updatedSettings = currentState.settings.copyWith(
        notificationsEnabled: event.enabled,
      );

      emit(
        ProfileLoaded(profile: currentState.profile, settings: updatedSettings),
      );
    }
  }

  Future<void> _onUpdateLanguage(
    UpdateLanguage event,
    Emitter<ProfileState> emit,
  ) async {
    final currentState = state;
    if (currentState is ProfileLoaded) {
      final updatedSettings = currentState.settings.copyWith(
        language: event.language,
      );

      emit(
        ProfileLoaded(profile: currentState.profile, settings: updatedSettings),
      );
    }
  }

  Future<void> _onUpdateCurrency(
    UpdateCurrency event,
    Emitter<ProfileState> emit,
  ) async {
    final currentState = state;
    if (currentState is ProfileLoaded) {
      final updatedSettings = currentState.settings.copyWith(
        currency: event.currency,
      );

      emit(
        ProfileLoaded(profile: currentState.profile, settings: updatedSettings),
      );
    }
  }

  Future<void> _onSignOut(SignOut event, Emitter<ProfileState> emit) async {
    emit(ProfileLoading());
    await Future.delayed(const Duration(seconds: 1));
    emit(ProfileInitial());
  }
}
