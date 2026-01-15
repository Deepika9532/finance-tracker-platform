import 'package:finance_tracker_mobile/app/theme/colors.dart';
import 'package:flutter/material.dart';

import 'package:finance_tracker_mobile/app/theme/dimensions.dart';

class AppTextStyles {
  // Font Family
  static const String fontFamily = 'Inter';
  static const String fontFamilySecondary = 'Roboto';

  // Display Styles
  static const TextStyle displayLarge = TextStyle(
    fontFamily: fontFamily,
    fontSize: 57.0,
    fontWeight: FontWeight.w700,
    letterSpacing: AppDimensions.letterSpacingTight,
    height: AppDimensions.lineHeightTight,
    color: AppColors.textPrimary,
  );

  static const TextStyle displayMedium = TextStyle(
    fontFamily: fontFamily,
    fontSize: 45.0,
    fontWeight: FontWeight.w700,
    letterSpacing: AppDimensions.letterSpacingNormal,
    height: AppDimensions.lineHeightTight,
    color: AppColors.textPrimary,
  );

  static const TextStyle displaySmall = TextStyle(
    fontFamily: fontFamily,
    fontSize: 36.0,
    fontWeight: FontWeight.w600,
    letterSpacing: AppDimensions.letterSpacingNormal,
    height: AppDimensions.lineHeightTight,
    color: AppColors.textPrimary,
  );

  // Headline Styles
  static const TextStyle headlineLarge = TextStyle(
    fontFamily: fontFamily,
    fontSize: 32.0,
    fontWeight: FontWeight.w600,
    letterSpacing: AppDimensions.letterSpacingNormal,
    height: AppDimensions.lineHeightNormal,
    color: AppColors.textPrimary,
  );

  static const TextStyle headlineMedium = TextStyle(
    fontFamily: fontFamily,
    fontSize: 28.0,
    fontWeight: FontWeight.w600,
    letterSpacing: AppDimensions.letterSpacingNormal,
    height: AppDimensions.lineHeightNormal,
    color: AppColors.textPrimary,
  );

  static const TextStyle headlineSmall = TextStyle(
    fontFamily: fontFamily,
    fontSize: 24.0,
    fontWeight: FontWeight.w600,
    letterSpacing: AppDimensions.letterSpacingNormal,
    height: AppDimensions.lineHeightNormal,
    color: AppColors.textPrimary,
  );

  // Title Styles
  static const TextStyle titleLarge = TextStyle(
    fontFamily: fontFamily,
    fontSize: 22.0,
    fontWeight: FontWeight.w500,
    letterSpacing: AppDimensions.letterSpacingNormal,
    height: AppDimensions.lineHeightNormal,
    color: AppColors.textPrimary,
  );

  static const TextStyle titleMedium = TextStyle(
    fontFamily: fontFamily,
    fontSize: 16.0,
    fontWeight: FontWeight.w500,
    letterSpacing: AppDimensions.letterSpacingWide,
    height: AppDimensions.lineHeightNormal,
    color: AppColors.textPrimary,
  );

  static const TextStyle titleSmall = TextStyle(
    fontFamily: fontFamily,
    fontSize: 14.0,
    fontWeight: FontWeight.w500,
    letterSpacing: AppDimensions.letterSpacingWide,
    height: AppDimensions.lineHeightNormal,
    color: AppColors.textPrimary,
  );

  // Body Styles
  static const TextStyle bodyLarge = TextStyle(
    fontFamily: fontFamily,
    fontSize: 16.0,
    fontWeight: FontWeight.w400,
    letterSpacing: AppDimensions.letterSpacingNormal,
    height: AppDimensions.lineHeightRelaxed,
    color: AppColors.textPrimary,
  );

  static const TextStyle bodyMedium = TextStyle(
    fontFamily: fontFamily,
    fontSize: 14.0,
    fontWeight: FontWeight.w400,
    letterSpacing: AppDimensions.letterSpacingNormal,
    height: AppDimensions.lineHeightRelaxed,
    color: AppColors.textPrimary,
  );

  static const TextStyle bodySmall = TextStyle(
    fontFamily: fontFamily,
    fontSize: 12.0,
    fontWeight: FontWeight.w400,
    letterSpacing: AppDimensions.letterSpacingNormal,
    height: AppDimensions.lineHeightRelaxed,
    color: AppColors.textSecondary,
  );

  // Label Styles
  static const TextStyle labelLarge = TextStyle(
    fontFamily: fontFamily,
    fontSize: 14.0,
    fontWeight: FontWeight.w500,
    letterSpacing: AppDimensions.letterSpacingWide,
    height: AppDimensions.lineHeightNormal,
    color: AppColors.textPrimary,
  );

  static const TextStyle labelMedium = TextStyle(
    fontFamily: fontFamily,
    fontSize: 12.0,
    fontWeight: FontWeight.w500,
    letterSpacing: AppDimensions.letterSpacingWide,
    height: AppDimensions.lineHeightNormal,
    color: AppColors.textPrimary,
  );

  static const TextStyle labelSmall = TextStyle(
    fontFamily: fontFamily,
    fontSize: 11.0,
    fontWeight: FontWeight.w500,
    letterSpacing: AppDimensions.letterSpacingWide,
    height: AppDimensions.lineHeightNormal,
    color: AppColors.textSecondary,
  );

  // Button Styles
  static const TextStyle button = TextStyle(
    fontFamily: fontFamily,
    fontSize: 14.0,
    fontWeight: FontWeight.w600,
    letterSpacing: AppDimensions.letterSpacingWider,
    height: 1.0,
    color: AppColors.white,
  );

  static const TextStyle buttonLarge = TextStyle(
    fontFamily: fontFamily,
    fontSize: 16.0,
    fontWeight: FontWeight.w600,
    letterSpacing: AppDimensions.letterSpacingWider,
    height: 1.0,
    color: AppColors.white,
  );

  static const TextStyle buttonSmall = TextStyle(
    fontFamily: fontFamily,
    fontSize: 12.0,
    fontWeight: FontWeight.w600,
    letterSpacing: AppDimensions.letterSpacingWider,
    height: 1.0,
    color: AppColors.white,
  );

  // Caption Styles
  static const TextStyle caption = TextStyle(
    fontFamily: fontFamily,
    fontSize: 12.0,
    fontWeight: FontWeight.w400,
    letterSpacing: AppDimensions.letterSpacingNormal,
    height: AppDimensions.lineHeightNormal,
    color: AppColors.textSecondary,
  );

  static const TextStyle overline = TextStyle(
    fontFamily: fontFamily,
    fontSize: 10.0,
    fontWeight: FontWeight.w500,
    letterSpacing: AppDimensions.letterSpacingWider,
    height: AppDimensions.lineHeightNormal,
    color: AppColors.textSecondary,
  );

  // Special Styles
  static const TextStyle link = TextStyle(
    fontFamily: fontFamily,
    fontSize: 14.0,
    fontWeight: FontWeight.w500,
    letterSpacing: AppDimensions.letterSpacingNormal,
    height: AppDimensions.lineHeightNormal,
    color: AppColors.primary,
    decoration: TextDecoration.underline,
  );

  static const TextStyle code = TextStyle(
    fontFamily: 'monospace',
    fontSize: 14.0,
    fontWeight: FontWeight.w400,
    letterSpacing: AppDimensions.letterSpacingNormal,
    height: AppDimensions.lineHeightRelaxed,
    color: AppColors.textPrimary,
    backgroundColor: AppColors.gray100,
  );

  static const TextStyle error = TextStyle(
    fontFamily: fontFamily,
    fontSize: 12.0,
    fontWeight: FontWeight.w400,
    letterSpacing: AppDimensions.letterSpacingNormal,
    height: AppDimensions.lineHeightNormal,
    color: AppColors.error,
  );
}
