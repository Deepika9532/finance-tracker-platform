import 'dart:io';
import 'package:flutter/material.dart';
import 'package:flutter_bloc/flutter_bloc.dart';
import 'package:image_picker/image_picker.dart';
import 'package:finance_tracker_mobile/presentation/screens/bloc/profile_bloc.dart';
import 'package:finance_tracker_mobile/presentation/screens/models/profile.dart';
import 'package:finance_tracker_mobile/presentation/screens/models/user_settings.dart';

class ProfileController {

  ProfileController(this.context);
  final BuildContext context;

  ProfileBloc get bloc => BlocProvider.of<ProfileBloc>(context);

  void loadProfile() {
    bloc.add(LoadProfile());
  }

  void refreshProfile() {
    bloc.add(RefreshProfile());
  }

  void updateProfile(Profile profile) {
    bloc.add(UpdateProfile(profile));
  }

  void uploadAvatar(ImageSource source) async {
    try {
      final picker = ImagePicker();
      final pickedFile = await picker.pickImage(source: source);

      if (pickedFile != null) {
        final file = File(pickedFile.path);
        bloc.add(UploadAvatar(file));
      }
    } catch (e) {
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(
          content: Text('Failed to upload avatar: ${e.toString()}'),
          backgroundColor: Colors.red,
        ),
      );
    }
  }

  void toggleNotifications(bool enabled) {
    bloc.add(ToggleNotifications(enabled));
  }

  void toggleBiometricLogin(bool enabled) {
    bloc.add(ToggleBiometricLogin(enabled));
  }

  void toggleTwoFactor(bool enabled) {
    bloc.add(ToggleTwoFactor(enabled));
  }

  void updateLanguage(String language) {
    bloc.add(UpdateLanguage(language));
  }

  void updateCurrency(String currency) {
    bloc.add(UpdateCurrency(currency));
  }

  void exportProfileData() async {
    try {
      bloc.add(ExportProfileData());
      // Export logic here
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(
          content: Text('Profile data exported successfully'),
          backgroundColor: Colors.green,
        ),
      );
    } catch (e) {
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(
          content: Text('Export failed: ${e.toString()}'),
          backgroundColor: Colors.red,
        ),
      );
    }
  }

  void signOut() {
    bloc.add(SignOut());
  }

  void deleteAccount() {
    bloc.add(DeleteAccount());
  }

  Profile? getCurrentProfile() {
    final state = bloc.state;
    if (state is ProfileLoaded) {
      return state.profile;
    }
    return null;
  }

  UserSettings? getCurrentSettings() {
    final state = bloc.state;
    if (state is ProfileLoaded) {
      return state.settings;
    }
    return null;
  }

  Future<bool> checkBiometricSupport() async {
    // Implement biometric support check
    return false;
  }
}
