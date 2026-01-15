// app_localizations.dart
abstract class AppLocalizations {
  // General
  String get appName;
  String get appTagline;

  // Common Actions
  String get ok;
  String get cancel;
  String get confirm;
  String get yes;
  String get no;
  String get save;
  String get delete;
  String get edit;
  String get submit;
  String get retry;
  String get back;
  String get next;
  String get skip;
  String get done;
  String get close;
  String get search;
  String get filter;
  String get sort;
  String get apply;
  String get reset;
  String get share;
  String get download;
  String get upload;
  String get refresh;
  String get loading;
  String get pleaseWait;

  // Authentication
  String get login;
  String get logout;
  String get register;
  String get signUp;
  String get signIn;
  String get email;
  String get password;
  String get confirmPassword;
  String get forgotPassword;
  String get resetPassword;
  String get rememberMe;
  String get dontHaveAccount;
  String get alreadyHaveAccount;
  String get createAccount;
  String get welcomeBack;
  String get getStarted;

  // Profile
  String get profile;
  String get editProfile;
  String get settings;
  String get notifications;
  String get privacy;
  String get security;
  String get help;
  String get about;
  String get termsOfService;
  String get privacyPolicy;
  String get changePassword;
  String get deleteAccount;

  // User Information
  String get name;
  String get firstName;
  String get lastName;
  String get username;
  String get phoneNumber;
  String get dateOfBirth;
  String get gender;
  String get address;
  String get city;
  String get state;
  String get country;
  String get zipCode;
  String get bio;

  // Validation Messages
  String get emailRequired;
  String get emailInvalid;
  String get passwordRequired;
  String get passwordInvalid;
  String get passwordTooShort;
  String get passwordMismatch;
  String get nameRequired;
  String get phoneRequired;
  String get phoneInvalid;
  String get fieldRequired;
  String get urlInvalid;

  // Error Messages
  String get errorGeneric;
  String get networkError;
  String get timeoutError;
  String get serverError;
  String get notFoundError;
  String get unauthorizedError;
  String get validationError;
  String get unknownError;

  // Success Messages
  String get successGeneric;
  String get saveSuccess;
  String get updateSuccess;
  String get deleteSuccess;
  String get uploadSuccess;
  String get sendSuccess;
  String get loginSuccess;
  String get registerSuccess;
  String get logoutSuccess;

  // Confirmation Messages
  String get deleteConfirmation;
  String get logoutConfirmation;
  String get discardConfirmation;
  String get exitConfirmation;

  // Empty States
  String get noData;
  String get noResults;
  String get noItems;
  String get emptyList;
  String get noNotifications;
  String get noMessages;

  // Posts/Content
  String get posts;
  String get createPost;
  String get editPost;
  String get deletePost;
  String get likePost;
  String get unlikePost;
  String get comment;
  String get comments;
  String get addComment;
  String get viewComments;
  String get likes;
  String get shares;

  // Time & Date
  String get today;
  String get yesterday;
  String get tomorrow;
  String get now;
  String get justNow;
  String get minutesAgo;
  String get hoursAgo;
  String get daysAgo;
  String get weeksAgo;
  String get monthsAgo;
  String get yearsAgo;

  // Days of Week
  String get monday;
  String get tuesday;
  String get wednesday;
  String get thursday;
  String get friday;
  String get saturday;
  String get sunday;

  // Months
  String get january;
  String get february;
  String get march;
  String get april;
  String get may;
  String get june;
  String get july;
  String get august;
  String get september;
  String get october;
  String get november;
  String get december;
}