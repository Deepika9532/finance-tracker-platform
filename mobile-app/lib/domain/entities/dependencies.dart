// dependencies.dart
import 'package:dio/dio.dart';
import 'package:shared_preferences/shared_preferences.dart';
import 'package:hive/hive.dart';
import 'package:path_provider/path_provider.dart';

class DataSourcesDependencies {
  static Future<Dio> provideDio() async {
    final dio = Dio(
      BaseOptions(
        connectTimeout: const Duration(seconds: 30),
        receiveTimeout: const Duration(seconds: 30),
        sendTimeout: const Duration(seconds: 30),
      ),
    );

    // Add interceptors
    dio.interceptors.add(
      LogInterceptor(
        request: true,
        requestBody: true,
        responseBody: true,
        error: true,
      ),
    );

    return dio;
  }

  static Future<SharedPreferences> provideSharedPreferences() async {
    return await SharedPreferences.getInstance();
  }

  static Future<void> initHive() async {
    final appDocumentDir = await getApplicationDocumentsDirectory();
    Hive.init(appDocumentDir.path);
  }

  static Future<Box<Map<String, dynamic>>> provideTransactionsBox() async {
    return await Hive.openBox<Map<String, dynamic>>('transactions');
  }

  static Future<Box<Map<String, dynamic>>> provideBudgetsBox() async {
    return await Hive.openBox<Map<String, dynamic>>('budgets');
  }
}
