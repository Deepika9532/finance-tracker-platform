import 'package:flutter/material.dart';

/// Application-wide constants
class AppConstants {
  // Private constructor to prevent instantiation
  AppConstants._();

  // App Information
  static const String appName = 'Finance Tracker';
  static const String appTagline = 'Track your finances easily';
  static const String appDescription = 'A modern finance tracking application';

  // Asset Paths
  static const String assetsPath = 'assets';
  static const String imagesPath = '$assetsPath/images';
  static const String iconsPath = '$assetsPath/icons';
  static const String fontsPath = '$assetsPath/fonts';
  static const String animationsPath = '$assetsPath/animations';
  static const String svgPath = '$assetsPath/svg';

  // Common Images
  static const String logoImage = '$imagesPath/logo.png';
  static const String splashImage = '$imagesPath/splash.png';
  static const String placeholderImage = '$imagesPath/placeholder.png';
  static const String avatarPlaceholder = '$imagesPath/avatar_placeholder.png';
  static const String emptyStateImage = '$imagesPath/empty_state.png';
  static const String errorImage = '$imagesPath/error.png';

  // Icons
  static const String appIcon = '$iconsPath/app_icon.png';

  // Date & Time Formats
  static const String dateFormat = 'dd/MM/yyyy';
  static const String timeFormat = 'HH:mm';
  static const String dateTimeFormat = 'dd/MM/yyyy HH:mm';
  static const String fullDateFormat = 'EEEE, MMMM dd, yyyy';
  static const String monthYearFormat = 'MMMM yyyy';
  static const String shortDateFormat = 'dd MMM yyyy';
  static const String iso8601Format = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'";

  // Regular Expressions
  static final RegExp emailRegex = RegExp(
    r'^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$',
  );
  static final RegExp phoneRegex = RegExp(r'^\+?[\d\s-()]+$');
  static final RegExp urlRegex = RegExp(
    r'^https?:\/\/(www\.)?[-a-zA-Z0-9@:%._\+~#=]{1,256}\.[a-zA-Z0-9()]{1,6}\b([-a-zA-Z0-9()@:%_\+.~#?&//=]*)$',
  );
  static final RegExp passwordRegex = RegExp(
    r'^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[@$!%*?&])[A-Za-z\d@$!%*?&]{8,}$',
  );
  static final RegExp alphanumericRegex = RegExp(r'^[a-zA-Z0-9]+$');
  static final RegExp numericRegex = RegExp(r'^[0-9]+$');

  // Validation Messages
  static const String emailRequired = 'Email is required';
  static const String emailInvalid = 'Please enter a valid email';
  static const String passwordRequired = 'Password is required';
  static const String passwordInvalid =
      'Password must be at least 8 characters';
  static const String passwordMismatch = 'Passwords do not match';
  static const String nameRequired = 'Name is required';
  static const String phoneRequired = 'Phone number is required';
  static const String phoneInvalid = 'Please enter a valid phone number';
  static const String fieldRequired = 'This field is required';
  static const String urlInvalid = 'Please enter a valid URL';

  // Success Messages
  static const String successGeneric = 'Success!';
  static const String saveSuccess = 'Saved successfully';
  static const String updateSuccess = 'Updated successfully';
  static const String deleteSuccess = 'Deleted successfully';
  static const String uploadSuccess = 'Uploaded successfully';
  static const String sendSuccess = 'Sent successfully';

  // Error Messages
  static const String errorGeneric = 'Something went wrong';
  static const String networkError = 'No internet connection';
  static const String timeoutError = 'Request timeout';
  static const String serverError = 'Server error occurred';
  static const String notFoundError = 'Not found';
  static const String unauthorizedError = 'Unauthorized access';
  static const String validationError = 'Validation failed';
  static const String unknownError = 'An unknown error occurred';

  // Action Labels
  static const String ok = 'OK';
  static const String cancel = 'Cancel';
  static const String confirm = 'Confirm';
  static const String yes = 'Yes';
  static const String no = 'No';
  static const String save = 'Save';
  static const String delete = 'Delete';
  static const String edit = 'Edit';
  static const String submit = 'Submit';
  static const String retry = 'Retry';
  static const String back = 'Back';
  static const String next = 'Next';
  static const String skip = 'Skip';
  static const String done = 'Done';
  static const String close = 'Close';
  static const String search = 'Search';
  static const String filter = 'Filter';
  static const String sort = 'Sort';
  static const String apply = 'Apply';
  static const String reset = 'Reset';
  static const String share = 'Share';
  static const String download = 'Download';
  static const String upload = 'Upload';
  static const String refresh = 'Refresh';

  // Loading Messages
  static const String loading = 'Loading...';
  static const String pleaseWait = 'Please wait...';
  static const String processing = 'Processing...';
  static const String sending = 'Sending...';
  static const String uploading = 'Uploading...';
  static const String downloading = 'Downloading...';

  // Empty State Messages
  static const String noData = 'No data available';
  static const String noResults = 'No results found';
  static const String noItems = 'No items to display';
  static const String emptyList = 'List is empty';
  static const String noNotifications = 'No notifications';
  static const String noMessages = 'No messages';

  // Confirmation Messages
  static const String deleteConfirmation = 'Are you sure you want to delete?';
  static const String logoutConfirmation = 'Are you sure you want to logout?';
  static const String discardConfirmation = 'Discard changes?';
  static const String exitConfirmation = 'Are you sure you want to exit?';

  // Numeric Constants
  static const int maxUsernameLength = 30;
  static const int minUsernameLength = 3;
  static const int maxPasswordLength = 50;
  static const int minPasswordLength = 8;
  static const int maxBioLength = 500;
  static const int maxCommentLength = 1000;
  static const int maxPostTitleLength = 100;
  static const int maxPostContentLength = 5000;

  // File Size Limits (in bytes)
  static const int maxImageSize = 5 * 1024 * 1024; // 5 MB
  static const int maxVideoSize = 100 * 1024 * 1024; // 100 MB
  static const int maxFileSize = 10 * 1024 * 1024; // 10 MB

  // Animation Durations
  static const Duration shortAnimation = Duration(milliseconds: 150);
  static const Duration mediumAnimation = Duration(milliseconds: 300);
  static const Duration longAnimation = Duration(milliseconds: 500);

  // Debounce Durations
  static const Duration searchDebounce = Duration(milliseconds: 500);
  static const Duration tapDebounce = Duration(milliseconds: 300);

  // Timeouts
  static const Duration shortTimeout = Duration(seconds: 10);
  static const Duration mediumTimeout = Duration(seconds: 30);
  static const Duration longTimeout = Duration(seconds: 60);

  // Pagination
  static const int defaultPageSize = 20;
  static const int minPageSize = 10;
  static const int maxPageSize = 100;

  // Social Media Patterns
  static final RegExp facebookUrlPattern = RegExp(
    r'(?:https?:\/\/)?(?:www\.)?facebook\.com\/(?:(?:\w)*#!\/)?(?:pages\/)?(?:[\w\-]*\/)*([\w\-\.]*)',
  );
  static final RegExp twitterUrlPattern = RegExp(
    r'(?:https?:\/\/)?(?:www\.)?twitter\.com\/([a-zA-Z0-9_]+)',
  );
  static final RegExp instagramUrlPattern = RegExp(
    r'(?:https?:\/\/)?(?:www\.)?instagram\.com\/([a-zA-Z0-9_\.]+)',
  );

  // HTTP Status Messages
  static const Map<int, String> httpStatusMessages = {
    200: 'OK',
    201: 'Created',
    204: 'No Content',
    400: 'Bad Request',
    401: 'Unauthorized',
    403: 'Forbidden',
    404: 'Not Found',
    405: 'Method Not Allowed',
    408: 'Request Timeout',
    409: 'Conflict',
    422: 'Unprocessable Entity',
    429: 'Too Many Requests',
    500: 'Internal Server Error',
    502: 'Bad Gateway',
    503: 'Service Unavailable',
    504: 'Gateway Timeout',
  };

  // File Extensions
  static const List<String> imageExtensions = [
    'jpg',
    'jpeg',
    'png',
    'gif',
    'bmp',
    'webp',
  ];
  static const List<String> videoExtensions = [
    'mp4',
    'mov',
    'avi',
    'mkv',
    'flv',
    'wmv',
  ];
  static const List<String> documentExtensions = [
    'pdf',
    'doc',
    'docx',
    'txt',
    'xls',
    'xlsx',
    'ppt',
    'pptx',
  ];
  static const List<String> audioExtensions = [
    'mp3',
    'wav',
    'aac',
    'flac',
    'm4a',
    'ogg',
  ];

  // Currencies
  static const String defaultCurrency = 'USD';
  static const Map<String, String> currencySymbols = {
    'USD': '\$',
    'EUR': '€',
    'GBP': '£',
    'JPY': '¥',
    'INR': '₹',
    'AUD': 'A\$',
    'CAD': 'C\$',
  };

  // Countries (sample)
  static const List<String> countries = [
    'United States',
    'United Kingdom',
    'Canada',
    'Australia',
    'Germany',
    'France',
    'Spain',
    'Italy',
    'India',
    'Japan',
  ];

  // Language Codes
  static const Map<String, String> languageCodes = {
    'English': 'en',
    'Spanish': 'es',
    'French': 'fr',
    'German': 'de',
    'Italian': 'it',
    'Portuguese': 'pt',
    'Japanese': 'ja',
    'Chinese': 'zh',
    'Hindi': 'hi',
    'Arabic': 'ar',
  };

  // Default Values
  static const String defaultAvatarUrl =
      'https://ui-avatars.com/api/?name=User';
  static const String defaultImageUrl = 'https://via.placeholder.com/400';
}

/// Icon constants
class AppIcons {
  AppIcons._();

  static const IconData home = Icons.home;
  static const IconData search = Icons.search;
  static const IconData profile = Icons.person;
  static const IconData settings = Icons.settings;
  static const IconData notifications = Icons.notifications;
  static const IconData favorite = Icons.favorite;
  static const IconData share = Icons.share;
  static const IconData edit = Icons.edit;
  static const IconData delete = Icons.delete;
  static const IconData add = Icons.add;
  static const IconData close = Icons.close;
  static const IconData back = Icons.arrow_back;
  static const IconData forward = Icons.arrow_forward;
  static const IconData check = Icons.check;
  static const IconData error = Icons.error;
  static const IconData warning = Icons.warning;
  static const IconData info = Icons.info;
  static const IconData menu = Icons.menu;
  static const IconData more = Icons.more_vert;
  static const IconData filter = Icons.filter_list;
  static const IconData sort = Icons.sort;
  static const IconData download = Icons.download;
  static const IconData upload = Icons.upload;
  static const IconData camera = Icons.camera_alt;
  static const IconData gallery = Icons.photo_library;
  static const IconData location = Icons.location_on;
  static const IconData email = Icons.email;
  static const IconData phone = Icons.phone;
  static const IconData lock = Icons.lock;
  static const IconData visibility = Icons.visibility;
  static const IconData visibilityOff = Icons.visibility_off;
  static const IconData logout = Icons.logout;
  static const IconData login = Icons.login;
}

/// Animation constants
class AppAnimations {
  AppAnimations._();

  static const Duration fast = Duration(milliseconds: 150);
  static const Duration normal = Duration(milliseconds: 300);
  static const Duration slow = Duration(milliseconds: 500);

  static const Curve defaultCurve = Curves.easeInOut;
  static const Curve bounceCurve = Curves.bounceOut;
  static const Curve elasticCurve = Curves.elasticOut;
}
