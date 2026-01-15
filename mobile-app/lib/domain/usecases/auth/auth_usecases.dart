class LoginParams {

  LoginParams({required this.email, required this.password});
  final String email;
  final String password;
}

class RegisterParams {

  RegisterParams({
    required this.name,
    required this.email,
    required this.password,
    this.phone,
  });
  final String name;
  final String email;
  final String password;
  final String? phone;
}
