import 'package:get_it/get_it.dart';
import 'package:injectable/injectable.dart';

import 'package:finance_tracker_mobile/injection/injection.config.dart';

final getIt = GetIt.instance;

@InjectableInit(
  initializerName: 'init', // default
  preferRelativeImports: true, // default
  asExtension: true, // default
)
void configureDependencies() => getIt.init();