import 'package:finance_tracker_mobile/app/localization/app_localizations.dart';

/// Spanish localizations
class EsLocalizations implements AppLocalizations {
  // General
  @override
  String get appName => 'Rastreador de Finanzas Personales';

  @override
  String get appTagline => 'Convierte los gastos en ahorros.';

  // Common Actions
  @override
  String get ok => 'OK';

  @override
  String get cancel => 'Cancelar';

  @override
  String get confirm => 'Confirmar';

  @override
  String get yes => 'Sí';

  @override
  String get no => 'No';

  @override
  String get save => 'Guardar';

  @override
  String get delete => 'Eliminar';

  @override
  String get edit => 'Editar';

  @override
  String get submit => 'Enviar';

  @override
  String get retry => 'Reintentar';

  @override
  String get back => 'Atrás';

  @override
  String get next => 'Siguiente';

  @override
  String get skip => 'Omitir';

  @override
  String get done => 'Hecho';

  @override
  String get close => 'Cerrar';

  @override
  String get search => 'Buscar';

  @override
  String get filter => 'Filtrar';

  @override
  String get sort => 'Ordenar';

  @override
  String get apply => 'Aplicar';

  @override
  String get reset => 'Restablecer';

  @override
  String get share => 'Compartir';

  @override
  String get download => 'Descargar';

  @override
  String get upload => 'Subir';

  @override
  String get refresh => 'Actualizar';

  @override
  String get loading => 'Cargando...';

  @override
  String get pleaseWait => 'Por favor espere...';

  // Authentication
  @override
  String get login => 'Iniciar sesión';

  @override
  String get logout => 'Cerrar sesión';

  @override
  String get register => 'Registrarse';

  @override
  String get signUp => 'Crear cuenta';

  @override
  String get signIn => 'Ingresar';

  @override
  String get email => 'Correo electrónico';

  @override
  String get password => 'Contraseña';

  @override
  String get confirmPassword => 'Confirmar contraseña';

  @override
  String get forgotPassword => '¿Olvidaste tu contraseña?';

  @override
  String get resetPassword => 'Restablecer contraseña';

  @override
  String get rememberMe => 'Recordarme';

  @override
  String get dontHaveAccount => '¿No tienes una cuenta?';

  @override
  String get alreadyHaveAccount => '¿Ya tienes una cuenta?';

  @override
  String get createAccount => 'Crear cuenta';

  @override
  String get welcomeBack => '¡Bienvenido de nuevo!';

  @override
  String get getStarted => 'Comenzar';

  // Profile
  @override
  String get profile => 'Perfil';

  @override
  String get editProfile => 'Editar perfil';

  @override
  String get settings => 'Configuración';

  @override
  String get notifications => 'Notificaciones';

  @override
  String get privacy => 'Privacidad';

  @override
  String get security => 'Seguridad';

  @override
  String get help => 'Ayuda';

  @override
  String get about => 'Acerca de';

  @override
  String get termsOfService => 'Términos de servicio';

  @override
  String get privacyPolicy => 'Política de privacidad';

  @override
  String get changePassword => 'Cambiar contraseña';

  @override
  String get deleteAccount => 'Eliminar cuenta';

  // User Information
  @override
  String get name => 'Nombre';

  @override
  String get firstName => 'Nombre';

  @override
  String get lastName => 'Apellido';

  @override
  String get username => 'Usuario';

  @override
  String get phoneNumber => 'Número de teléfono';

  @override
  String get dateOfBirth => 'Fecha de nacimiento';

  @override
  String get gender => 'Género';

  @override
  String get address => 'Dirección';

  @override
  String get city => 'Ciudad';

  @override
  String get state => 'Estado';

  @override
  String get country => 'País';

  @override
  String get zipCode => 'Código postal';

  @override
  String get bio => 'Biografía';

  // Validation Messages
  @override
  String get emailRequired => 'El correo electrónico es obligatorio';

  @override
  String get emailInvalid => 'Por favor ingresa un correo electrónico válido';

  @override
  String get passwordRequired => 'La contraseña es obligatoria';

  @override
  String get passwordInvalid =>
      'La contraseña debe contener mayúsculas, minúsculas, números y caracteres especiales';

  @override
  String get passwordTooShort =>
      'La contraseña debe tener al menos 8 caracteres';

  @override
  String get passwordMismatch => 'Las contraseñas no coinciden';

  @override
  String get nameRequired => 'El nombre es obligatorio';

  @override
  String get phoneRequired => 'El número de teléfono es obligatorio';

  @override
  String get phoneInvalid => 'Por favor ingresa un número de teléfono válido';

  @override
  String get fieldRequired => 'Este campo es obligatorio';

  @override
  String get urlInvalid => 'Por favor ingresa una URL válida';

  // Error Messages
  @override
  String get errorGeneric => 'Algo salió mal';

  @override
  String get networkError => 'Sin conexión a internet';

  @override
  String get timeoutError =>
      'Tiempo de espera agotado. Por favor intenta de nuevo';

  @override
  String get serverError => 'Error del servidor';

  @override
  String get notFoundError => 'No encontrado';

  @override
  String get unauthorizedError => 'Acceso no autorizado';

  @override
  String get validationError => 'Validación fallida';

  @override
  String get unknownError => 'Ocurrió un error desconocido';

  // Success Messages
  @override
  String get successGeneric => '¡Éxito!';

  @override
  String get saveSuccess => 'Guardado exitosamente';

  @override
  String get updateSuccess => 'Actualizado exitosamente';

  @override
  String get deleteSuccess => 'Eliminado exitosamente';

  @override
  String get uploadSuccess => 'Subido exitosamente';

  @override
  String get sendSuccess => 'Enviado exitosamente';

  @override
  String get loginSuccess => 'Inicio de sesión exitoso';

  @override
  String get registerSuccess => 'Registro exitoso';

  @override
  String get logoutSuccess => 'Sesión cerrada exitosamente';

  // Confirmation Messages
  @override
  String get deleteConfirmation => '¿Estás seguro de que quieres eliminar?';

  @override
  String get logoutConfirmation =>
      '¿Estás seguro de que quieres cerrar sesión?';

  @override
  String get discardConfirmation => '¿Descartar cambios?';

  @override
  String get exitConfirmation => '¿Estás seguro de que quieres salir?';

  // Empty States
  @override
  String get noData => 'No hay datos disponibles';

  @override
  String get noResults => 'No se encontraron resultados';

  @override
  String get noItems => 'No hay elementos para mostrar';

  @override
  String get emptyList => 'La lista está vacía';

  @override
  String get noNotifications => 'No hay notificaciones';

  @override
  String get noMessages => 'No hay mensajes';

  // Posts/Content
  @override
  String get posts => 'Publicaciones';

  @override
  String get createPost => 'Crear publicación';

  @override
  String get editPost => 'Editar publicación';

  @override
  String get deletePost => 'Eliminar publicación';

  @override
  String get likePost => 'Me gusta';

  @override
  String get unlikePost => 'Ya no me gusta';

  @override
  String get comment => 'Comentar';

  @override
  String get comments => 'Comentarios';

  @override
  String get addComment => 'Agregar comentario';

  @override
  String get viewComments => 'Ver comentarios';

  @override
  String get likes => 'Me gusta';

  @override
  String get shares => 'Compartir';

  // Time & Date
  @override
  String get today => 'Hoy';

  @override
  String get yesterday => 'Ayer';

  @override
  String get tomorrow => 'Mañana';

  @override
  String get now => 'Ahora';

  @override
  String get justNow => 'Justo ahora';

  @override
  String get minutesAgo => 'minutos atrás';

  @override
  String get hoursAgo => 'horas atrás';

  @override
  String get daysAgo => 'días atrás';

  @override
  String get weeksAgo => 'semanas atrás';

  @override
  String get monthsAgo => 'meses atrás';

  @override
  String get yearsAgo => 'años atrás';

  // Days of Week
  @override
  String get monday => 'Lunes';

  @override
  String get tuesday => 'Martes';

  @override
  String get wednesday => 'Miércoles';

  @override
  String get thursday => 'Jueves';

  @override
  String get friday => 'Viernes';

  @override
  String get saturday => 'Sábado';

  @override
  String get sunday => 'Domingo';

  // Months
  @override
  String get january => 'Enero';

  @override
  String get february => 'Febrero';

  @override
  String get march => 'Marzo';

  @override
  String get april => 'Abril';

  @override
  String get may => 'Mayo';

  @override
  String get june => 'Junio';

  @override
  String get july => 'Julio';

  @override
  String get august => 'Agosto';

  @override
  String get september => 'Septiembre';

  @override
  String get october => 'Octubre';

  @override
  String get november => 'Noviembre';

  @override
  String get december => 'Diciembre';
}
