// Fixture data for User-related tests
// This file provides sample data for testing purposes

class UserFixture {
  static Map<String, dynamic> createUser({
    String? id,
    String? email,
    String? firstName,
    String? lastName,
    String? username,
    DateTime? createdAt,
    bool? isActive,
  }) {
    return {
      'id': id ?? 'user_1',
      'email': email ?? 'user@example.com',
      'firstName': firstName ?? 'John',
      'lastName': lastName ?? 'Doe',
      'username': username ?? 'johndoe',
      'createdAt': createdAt ?? DateTime.now(),
      'isActive': isActive ?? true,
    };
  }

  static Map<String, dynamic> createAuthCredentials({
    String? email,
    String? password,
  }) {
    return {
      'email': email ?? 'user@example.com',
      'password': password ?? 'SecurePassword123!',
    };
  }
}
