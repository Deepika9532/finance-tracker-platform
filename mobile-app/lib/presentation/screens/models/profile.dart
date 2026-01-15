import 'package:equatable/equatable.dart';

class Profile extends Equatable {
  final String id;
  final String name;
  final String email;
  final String phone;
  final String bio;
  final String avatarUrl;
  final DateTime memberSince;
  final String verificationLevel;
  final double rating;
  final List<String> badges;

  const Profile({
    required this.id,
    required this.name,
    required this.email,
    required this.phone,
    required this.bio,
    required this.avatarUrl,
    required this.memberSince,
    required this.verificationLevel,
    required this.rating,
    required this.badges,
  });

  @override
  List<Object?> get props => [
    id,
    name,
    email,
    phone,
    bio,
    avatarUrl,
    memberSince,
    verificationLevel,
    rating,
    badges,
  ];

  Profile copyWith({
    String? id,
    String? name,
    String? email,
    String? phone,
    String? bio,
    String? avatarUrl,
    DateTime? memberSince,
    String? verificationLevel,
    double? rating,
    List<String>? badges,
  }) {
    return Profile(
      id: id ?? this.id,
      name: name ?? this.name,
      email: email ?? this.email,
      phone: phone ?? this.phone,
      bio: bio ?? this.bio,
      avatarUrl: avatarUrl ?? this.avatarUrl,
      memberSince: memberSince ?? this.memberSince,
      verificationLevel: verificationLevel ?? this.verificationLevel,
      rating: rating ?? this.rating,
      badges: badges ?? this.badges,
    );
  }
}
