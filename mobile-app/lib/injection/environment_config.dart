import 'package:injectable/injectable.dart';

import 'package:finance_tracker_mobile/injection/build_config.dart';

@module
abstract class EnvironmentConfig {
  @Environment(Env.dev)
  @singleton
  BuildConfig get devConfig => DevConfig();

  @Environment(Env.prod)
  @singleton
  BuildConfig get prodConfig => ProdConfig();

  @singleton
  BuildConfig config(@Named('environment') String env) {
    switch (env) {
      case Env.prod:
        return prodConfig;
      case Env.dev:
      default:
        return devConfig;
    }
  }
}