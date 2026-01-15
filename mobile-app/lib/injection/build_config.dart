abstract class Env {
  static const dev = 'dev';
  static const prod = 'prod';
}

abstract class BuildConfig {
  String get baseUrl;
  bool get debugMode;
  bool get enableLogging;
}

class DevConfig implements BuildConfig {
  @override
  String get baseUrl => 'https://dev-api.financetracker.com';

  @override
  bool get debugMode => true;

  @override
  bool get enableLogging => true;
}

class ProdConfig implements BuildConfig {
  @override
  String get baseUrl => 'https://api.financetracker.com';

  @override
  bool get debugMode => false;

  @override
  bool get enableLogging => false;
}
