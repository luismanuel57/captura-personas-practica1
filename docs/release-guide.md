# Guía de Release, Firebase App Distribution y Modo Privado

## 1) Preparar secretos locales
En `local.properties` (no versionar):
```properties
SUPABASE_URL=https://TU_PROYECTO.supabase.co
SUPABASE_ANON_KEY=TU_ANON_KEY
```

## 2) Generar keystore release
```powershell
keytool -genkeypair -v -keystore release-keystore.jks -alias release -keyalg RSA -keysize 2048 -validity 10000
```
Crear `keystore.properties` (no versionar) basado en `keystore.properties.example`.

## 3) Generar AAB/APK release
```powershell
.\gradlew :app:bundleRelease
.\gradlew :app:assembleRelease
```
Salida: `app/build/outputs/bundle/release/` y `app/build/outputs/apk/release/`.

## 4) Firebase App Distribution (Canal Interno)
1. Crear proyecto Firebase y registrar app Android `mx.edu.utc.capturapersonas`.
2. Descargar `google-services.json` en `app/` (no versionar si el repo es público).
3. Subir AAB/APK a App Distribution, agregar release notes, invitar 3 testers.
4. Capturar evidencia: correo/invitación, instalación y app abierta.

## 5) Plan Modo Privado (resumen)
- **Canal**: Google Play (pruebas internas/cerradas) para Android; Apple Business Manager/MDM para iOS empresarial; MDM (Intune/Jamf) para control total.
- **Acceso**: correos institucionales / grupos administrados.
- **Firma**: AAB firmado con Play App Signing; IPA con certificados Apple enterprise/ABM.
- **Actualizaciones**: versiones escalonadas, release notes, rollback por versión anterior.
