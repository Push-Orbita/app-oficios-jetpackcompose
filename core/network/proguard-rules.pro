# Preserva atributos de reflexión genérica usados por Retrofit y kotlinx.serialization (p. ej. PaginatedResponseDto<T>).
-keepattributes Signature, InnerClasses, EnclosingMethod, RuntimeVisibleAnnotations, RuntimeVisibleParameterAnnotations, AnnotationDefault

# Mantiene interfaces Retrofit y sus métodos @retrofit2.http.* para proxy dinámico bajo R8 full mode.
-if interface com.cocido.oficios.core.network.api.** { @retrofit2.http.* <methods>; }
-keep,allowobfuscation interface <1> {
    @retrofit2.http.* <methods>;
}

# Mantiene metadatos @Serializable, Companion.serializer(...) y serializers generados de DTOs de red sin frenar su ofuscación.
-if @kotlinx.serialization.Serializable class com.cocido.oficios.core.network.**
-keep,allowshrinking,allowoptimization,allowobfuscation class <1>
-if @kotlinx.serialization.Serializable class com.cocido.oficios.core.network.** {
    static **$* *;
}
-keepclassmembers class <2>$<3> {
    kotlinx.serialization.KSerializer serializer(...);
}
-keepclassmembers,allowshrinking,allowoptimization class com.cocido.oficios.core.network.**$$serializer {
    private ** descriptor;
}

# Conserva serializers custom (object : KSerializer) referenciados desde anotaciones @Serializable(with = ...).
-keepclassmembers,allowshrinking class * implements kotlinx.serialization.KSerializer {
    public static ** INSTANCE;
}
