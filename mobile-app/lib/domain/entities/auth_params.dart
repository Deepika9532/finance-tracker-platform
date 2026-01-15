import 'package:equatable/equatable.dart';

/// --------------------
/// Login Params
/// --------------------
class LoginParams extends Equatable {

  const LoginParams({
    required this.email,
    required this.password,
    this.rememberMe = false,
  });
  final String email;
  final String password;
  final bool rememberMe;

  @override
  List<Object?> get props => [email, password, rememberMe];
}

/// --------------------
/// Register Params
/// --------------------
class RegisterParams extends Equatable {

  const RegisterParams({
    required this.name,
    required this.email,
    required this.password,
    required this.confirmPassword,
    this.phone,
    this.acceptTerms = false,
    this.subscribeToNewsletter = false,
  });
  final String name;
  final String email;
  final String password;
  final String confirmPassword;
  final String? phone;
  final bool acceptTerms;
  final bool subscribeToNewsletter;

  @override
  List<Object?> get props => [
    name,
    email,
    password,
    confirmPassword,
    phone,
    acceptTerms,
    subscribeToNewsletter,
  ];
}

/// --------------------
/// Logout Params
/// --------------------
class LogoutParams extends Equatable {

  const LogoutParams({
    this.clearCache = true,
    this.revokeTokens = true,
  });
  final bool clearCache;
  final bool revokeTokens;

  @override
  List<Object?> get props => [clearCache, revokeTokens];
}

/// --------------------
/// Forgot Password Params
/// --------------------
class ForgotPasswordParams extends Equatable {

  const ForgotPasswordParams({required this.email});
  final String email;

  @override
  List<Object?> get props => [email];
}

/// --------------------
/// Reset Password Params
/// --------------------
class ResetPasswordParams extends Equatable {

  const ResetPasswordParams({
    required this.token,
    required this.newPassword,
    required this.confirmPassword,
  });
  final String token;
  final String newPassword;
  final String confirmPassword;

  @override
  List<Object?> get props => [token, newPassword, confirmPassword];
}

/// --------------------
/// Verify Email Params
/// --------------------
class VerifyEmailParams extends Equatable {

  const VerifyEmailParams({required this.token});
  final String token;

  @override
  List<Object?> get props => [token];
}

/// --------------------
/// Update User Profile Params
/// --------------------
class UpdateUserProfileParams extends Equatable {

  const UpdateUserProfileParams({
    required this.name,
    this.phone,
    this.avatarUrl,
  });
  final String name;
  final String? phone;
  final String? avatarUrl;

  @override
  List<Object?> get props => [name, phone, avatarUrl];
}

/// --------------------
/// Change Password Params
/// --------------------
class ChangePasswordParams extends Equatable {

  const ChangePasswordParams({
    required this.currentPassword,
    required this.newPassword,
    required this.confirmPassword,
  });
  final String currentPassword;
  final String newPassword;
  final String confirmPassword;

  @override
  List<Object?> get props =>
      [currentPassword, newPassword, confirmPassword];
}

/// --------------------
/// Delete Account Params
/// --------------------
class DeleteAccountParams extends Equatable {

  const DeleteAccountParams({
    required this.password,
    this.reason = '',
    this.confirmDelete = false,
  });
  final String password;
  final String reason;
  final bool confirmDelete;

  @override
  List<Object?> get props => [password, reason, confirmDelete];
}