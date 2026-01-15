import 'package:finance_tracker_mobile/app/localization/app_localizations.dart';

/// English localizations
class EnLocalizations implements AppLocalizations {
  // General
  @override
  String get appName => 'Personal Finance Tracker';

  @override
  String get appTagline => 'Turn spending into savings.';

  // Common Actions
  @override
  String get ok => 'OK';

  @override
  String get cancel => 'Cancel';

  @override
  String get confirm => 'Confirm';

  @override
  String get yes => 'Yes';

  @override
  String get no => 'No';

  @override
  String get save => 'Save';

  @override
  String get delete => 'Delete';

  @override
  String get edit => 'Edit';

  @override
  String get submit => 'Submit';

  @override
  String get retry => 'Retry';

  @override
  String get back => 'Back';

  @override
  String get next => 'Next';

  @override
  String get skip => 'Skip';

  @override
  String get done => 'Done';

  @override
  String get close => 'Close';

  @override
  String get search => 'Search';

  @override
  String get filter => 'Filter';

  @override
  String get sort => 'Sort';

  @override
  String get apply => 'Apply';

  @override
  String get reset => 'Reset';

  @override
  String get share => 'Share';

  @override
  String get download => 'Download';

  @override
  String get upload => 'Upload';

  @override
  String get refresh => 'Refresh';

  @override
  String get loading => 'Loading...';

  @override
  String get pleaseWait => 'Please wait...';

  // Authentication
  @override
  String get login => 'Login';

  @override
  String get logout => 'Logout';

  @override
  String get register => 'Register';

  @override
  String get signUp => 'Sign Up';

  @override
  String get signIn => 'Sign In';

  @override
  String get email => 'Email';

  @override
  String get password => 'Password';

  @override
  String get confirmPassword => 'Confirm Password';

  @override
  String get forgotPassword => 'Forgot Password?';

  @override
  String get resetPassword => 'Reset Password';

  @override
  String get rememberMe => 'Remember Me';

  @override
  String get dontHaveAccount => "Don't have an account?";

  @override
  String get alreadyHaveAccount => 'Already have an account?';

  @override
  String get createAccount => 'Create Account';

  @override
  String get welcomeBack => 'Welcome Back!';

  @override
  String get getStarted => 'Get Started';

  // Profile
  @override
  String get profile => 'Profile';

  @override
  String get editProfile => 'Edit Profile';

  @override
  String get settings => 'Settings';

  @override
  String get notifications => 'Notifications';

  @override
  String get privacy => 'Privacy';

  @override
  String get security => 'Security';

  @override
  String get help => 'Help';

  @override
  String get about => 'About';

  @override
  String get termsOfService => 'Terms of Service';

  @override
  String get privacyPolicy => 'Privacy Policy';

  @override
  String get changePassword => 'Change Password';

  @override
  String get deleteAccount => 'Delete Account';

  // User Information
  @override
  String get name => 'Name';

  @override
  String get firstName => 'First Name';

  @override
  String get lastName => 'Last Name';

  @override
  String get username => 'Username';

  @override
  String get phoneNumber => 'Phone Number';

  @override
  String get dateOfBirth => 'Date of Birth';

  @override
  String get gender => 'Gender';

  @override
  String get address => 'Address';

  @override
  String get city => 'City';

  @override
  String get state => 'State';

  @override
  String get country => 'Country';

  @override
  String get zipCode => 'Zip Code';

  @override
  String get bio => 'Bio';

  // Validation Messages
  @override
  String get emailRequired => 'Email is required';

  @override
  String get emailInvalid => 'Please enter a valid email';

  @override
  String get passwordRequired => 'Password is required';

  @override
  String get passwordInvalid =>
      'Password must contain uppercase, lowercase, number and special character';

  @override
  String get passwordTooShort => 'Password must be at least 8 characters';

  @override
  String get passwordMismatch => 'Passwords do not match';

  @override
  String get nameRequired => 'Name is required';

  @override
  String get phoneRequired => 'Phone number is required';

  @override
  String get phoneInvalid => 'Please enter a valid phone number';

  @override
  String get fieldRequired => 'This field is required';

  @override
  String get urlInvalid => 'Please enter a valid URL';

  // Error Messages
  @override
  String get errorGeneric => 'Something went wrong';

  @override
  String get networkError => 'No internet connection';

  @override
  String get timeoutError => 'Request timeout. Please try again';

  @override
  String get serverError => 'Server error occurred';

  @override
  String get notFoundError => 'Not found';

  @override
  String get unauthorizedError => 'Unauthorized access';

  @override
  String get validationError => 'Validation failed';

  @override
  String get unknownError => 'An unknown error occurred';

  // Success Messages
  @override
  String get successGeneric => 'Success!';

  @override
  String get saveSuccess => 'Saved successfully';

  @override
  String get updateSuccess => 'Updated successfully';

  @override
  String get deleteSuccess => 'Deleted successfully';

  @override
  String get uploadSuccess => 'Uploaded successfully';

  @override
  String get sendSuccess => 'Sent successfully';

  @override
  String get loginSuccess => 'Login successful';

  @override
  String get registerSuccess => 'Registration successful';

  @override
  String get logoutSuccess => 'Logged out successfully';

  // Confirmation Messages
  @override
  String get deleteConfirmation => 'Are you sure you want to delete?';

  @override
  String get logoutConfirmation => 'Are you sure you want to logout?';

  @override
  String get discardConfirmation => 'Discard changes?';

  @override
  String get exitConfirmation => 'Are you sure you want to exit?';

  // Empty States
  @override
  String get noData => 'No data available';

  @override
  String get noResults => 'No results found';

  @override
  String get noItems => 'No items to display';

  @override
  String get emptyList => 'List is empty';

  @override
  String get noNotifications => 'No notifications';

  @override
  String get noMessages => 'No messages';

  // Posts/Content
  @override
  String get posts => 'Posts';

  @override
  String get createPost => 'Create Post';

  @override
  String get editPost => 'Edit Post';

  @override
  String get deletePost => 'Delete Post';

  @override
  String get likePost => 'Like';

  @override
  String get unlikePost => 'Unlike';

  @override
  String get comment => 'Comment';

  @override
  String get comments => 'Comments';

  @override
  String get addComment => 'Add Comment';

  @override
  String get viewComments => 'View Comments';

  @override
  String get likes => 'Likes';

  @override
  String get shares => 'Shares';

  // Time & Date
  @override
  String get today => 'Today';

  @override
  String get yesterday => 'Yesterday';

  @override
  String get tomorrow => 'Tomorrow';

  @override
  String get now => 'Now';

  @override
  String get justNow => 'Just now';

  @override
  String get minutesAgo => 'minutes ago';

  @override
  String get hoursAgo => 'hours ago';

  @override
  String get daysAgo => 'days ago';

  @override
  String get weeksAgo => 'weeks ago';

  @override
  String get monthsAgo => 'months ago';

  @override
  String get yearsAgo => 'years ago';

  // Days of Week
  @override
  String get monday => 'Monday';

  @override
  String get tuesday => 'Tuesday';

  @override
  String get wednesday => 'Wednesday';

  @override
  String get thursday => 'Thursday';

  @override
  String get friday => 'Friday';

  @override
  String get saturday => 'Saturday';

  @override
  String get sunday => 'Sunday';

  // Months
  @override
  String get january => 'January';

  @override
  String get february => 'February';

  @override
  String get march => 'March';

  @override
  String get april => 'April';

  @override
  String get may => 'May';

  @override
  String get june => 'June';

  @override
  String get july => 'July';

  @override
  String get august => 'August';

  @override
  String get september => 'September';

  @override
  String get october => 'October';

  @override
  String get november => 'November';

  @override
  String get december => 'December';
}
