import 'dart:convert';
import 'package:dio/dio.dart';
import 'package:flutter_dotenv/flutter_dotenv.dart';
import 'package:shared_preferences/shared_preferences.dart';

class ApiService {
  static final ApiService _instance = ApiService._internal();
  factory ApiService() => _instance;
  ApiService._internal();

  late Dio _dio;
  String? _token;

  static const String _baseUrl =
      'http://localhost:8080/api'; // Will be loaded from .env

  Future<void> init() async {
    // Load environment variables
    await dotenv.load(fileName: ".env");

    // Get base URL from environment or use default
    String baseUrl = dotenv.env['BACKEND_URL'] ?? _baseUrl;

    _dio = Dio(
      BaseOptions(
        baseUrl: baseUrl,
        connectTimeout: const Duration(seconds: 30),
        receiveTimeout: const Duration(seconds: 30),
        headers: {
          'Content-Type': 'application/json',
          'Accept': 'application/json',
        },
      ),
    );

    // Load stored token
    SharedPreferences prefs = await SharedPreferences.getInstance();
    _token = prefs.getString('auth_token');

    if (_token != null) {
      _dio.options.headers['Authorization'] = 'Bearer $_token';
    }
  }

  Future<void> setToken(String token) async {
    _token = token;
    _dio.options.headers['Authorization'] = 'Bearer $token';

    SharedPreferences prefs = await SharedPreferences.getInstance();
    await prefs.setString('auth_token', token);
  }

  Future<void> clearToken() async {
    _token = null;
    _dio.options.headers.remove('Authorization');

    SharedPreferences prefs = await SharedPreferences.getInstance();
    await prefs.remove('auth_token');
  }

  // Authentication methods
  Future<Map<String, dynamic>> login(String email, String password) async {
    try {
      final response = await _dio.post(
        '/auth/login',
        data: {'emailOrUsername': email, 'password': password},
      );
      return response.data;
    } on DioException catch (e) {
      throw Exception(e.response?.data['message'] ?? 'Login failed');
    }
  }

  Future<Map<String, dynamic>> register(
    String email,
    String password,
    String firstName,
    String lastName,
  ) async {
    try {
      final response = await _dio.post(
        '/auth/register',
        data: {
          'email': email,
          'password': password,
          'firstName': firstName,
          'lastName': lastName,
        },
      );
      return response.data;
    } on DioException catch (e) {
      throw Exception(e.response?.data['message'] ?? 'Registration failed');
    }
  }

  // Transaction methods
  Future<List<dynamic>> getTransactions({
    DateTime? startDate,
    DateTime? endDate,
  }) async {
    try {
      String url = '/mobile/transactions';
      if (startDate != null && endDate != null) {
        url +=
            '?startDate=${startDate.toIso8601String()}&endDate=${endDate.toIso8601String()}';
      }
      final response = await _dio.get(url);
      return response.data;
    } on DioException catch (e) {
      throw Exception(
        e.response?.data['message'] ?? 'Failed to get transactions',
      );
    }
  }

  Future<Map<String, dynamic>> syncTransactions(
    List<Map<String, dynamic>> transactions,
  ) async {
    try {
      final response = await _dio.post('/mobile/sync', data: transactions);
      return response.data;
    } on DioException catch (e) {
      throw Exception(
        e.response?.data['message'] ?? 'Failed to sync transactions',
      );
    }
  }

  // Insights and ML predictions
  Future<Map<String, dynamic>> getInsights() async {
    try {
      final response = await _dio.get('/mobile/insights');
      return response.data;
    } on DioException catch (e) {
      throw Exception(e.response?.data['message'] ?? 'Failed to get insights');
    }
  }

  // Dashboard data
  Future<Map<String, dynamic>> getDashboardData() async {
    try {
      final response = await _dio.get('/mobile/dashboard');
      return response.data;
    } on DioException catch (e) {
      throw Exception(
        e.response?.data['message'] ?? 'Failed to get dashboard data',
      );
    }
  }
}
