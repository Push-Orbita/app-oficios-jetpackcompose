# Changelog

Todos los cambios relevantes de la app Oficios se documentan en este archivo.
El formato sigue [Keep a Changelog](https://keepachangelog.com/es-ES/1.1.0/) y el versionado usa [Semantic Versioning](https://semver.org/lang/es/).

## [1.0.0] - 2026-12-02

### Agregado
- Primera versión de producción (`com.cocido.oficios`, `versionCode 1000000`) preparada para Google Play (AAB con R8 y shrink de recursos).
- Flujos completos para clientes y trabajadores: autenticación, recuperación de contraseña, wizard de registro por rol, onboarding y verificación de identidad/documentación, búsqueda con filtros y mapas, detalle de ficha y galería con zoom, solicitudes/pedidos, agenda y disponibilidad, perfil, favoritos y notificaciones.
- Versionado centralizado en `version.properties`, configuración de firma release externa (`keystore.properties` / variables de entorno) y variante `releaseQa` para validación local con R8.
