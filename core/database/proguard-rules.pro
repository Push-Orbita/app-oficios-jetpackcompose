# Room instancia AppDatabase_Impl por reflexión vía Room.databaseBuilder.
-keep class com.cocido.oficios.core.database.AppDatabase_Impl { <init>(); }

# Conserva entidades Room referenciadas por consultas y migraciones.
-keep,allowobfuscation,allowshrinking @androidx.room.Entity class com.cocido.oficios.core.database.** {
    <init>(...);
}
