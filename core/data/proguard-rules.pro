# Conserva modelos de dominio @Serializable persistidos en DataStore/EncryptedDraftPrefs/SavedStateHandle.
-if @kotlinx.serialization.Serializable class com.cocido.oficios.domain.**
-keep,allowshrinking,allowoptimization,allowobfuscation class <1>
-if @kotlinx.serialization.Serializable class com.cocido.oficios.domain.** {
    static **$* *;
}
-keepclassmembers class <2>$<3> {
    kotlinx.serialization.KSerializer serializer(...);
}

# Conserva nombres de constantes de enums serializados en JSON o guardados por nombre en SavedStateHandle.
-keepclassmembers,allowshrinking @kotlinx.serialization.Serializable enum com.cocido.oficios.domain.** {
    public static **[] values();
    public static ** valueOf(java.lang.String);
    <fields>;
}
