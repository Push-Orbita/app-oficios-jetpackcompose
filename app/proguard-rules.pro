# Atributos necesarios para reflexión de tipos genéricos, Retrofit, kotlinx.serialization y Compose.
-keepattributes Signature, InnerClasses, EnclosingMethod, RuntimeVisibleAnnotations, RuntimeVisibleParameterAnnotations, AnnotationDefault

# Puntos de entrada del Manifest instanciados por Android/FCM/Hilt (complementa aapt_rules.txt).
-keep class com.cocido.oficios.OficiosApplication { <init>(); }
-keep class com.cocido.oficios.MainActivity { <init>(); }
-keep class com.cocido.oficios.push.OficiosFirebaseMessagingService { <init>(); }
-keep class com.cocido.oficios.tracking.BookingTrackingService { <init>(); }

# Constructores de ViewModels que reciben SavedStateHandle (argumentos de navegación / process death).
-keepclassmembers,allowobfuscation class * extends androidx.lifecycle.ViewModel {
    <init>(androidx.lifecycle.SavedStateHandle);
}

# Implementaciones Parcelable si algún argumento de navegación/estado del sistema las usa.
-keepclassmembers class * implements android.os.Parcelable {
    public static final ** CREATOR;
}

# Enums serializados por nombre (JSON o SavedStateHandle) conservan sus constantes.
-keepclassmembers,allowshrinking @kotlinx.serialization.Serializable enum com.cocido.oficios.** {
    public static **[] values();
    public static ** valueOf(java.lang.String);
    <fields>;
}

# Respeta anotaciones @Keep puntuales sin abrir paquetes completos.
-keep @androidx.annotation.Keep class * { *; }
-keepclassmembers class * {
    @androidx.annotation.Keep <init>(...);
    @androidx.annotation.Keep <methods>;
    @androidx.annotation.Keep <fields>;
}

# Elimina logs de diagnóstico (v/d/i) en release para reducir tamaño y evitar exposición accidental.
-assumenosideeffects class android.util.Log {
    public static boolean isLoggable(java.lang.String, int);
    public static int v(...);
    public static int d(...);
    public static int i(...);
}
