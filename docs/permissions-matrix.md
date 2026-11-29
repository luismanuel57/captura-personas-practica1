# Matriz de Justificación de Permisos

| Permiso | Uso visible para el usuario | Datos/función | Requerido | Alternativa si se niega |
|---|---|---|---|---|
| `android.permission.INTERNET` | Guardar y consultar registros en Supabase | Envío/lectura de datos por HTTPS | Sí | La app no puede sincronizar registros |
| `android.permission.CAMERA` | Botón "Cámara" para tomar foto | Captura de foto del registro | Opcional | Usar galería |
| `android.permission.READ_MEDIA_IMAGES` (API 33+) | Botón "Galería" para seleccionar foto | Selección de imagen | Opcional | Usar cámara |
| `android.permission.READ_EXTERNAL_STORAGE` (<=32) | Seleccionar imagen en Android antiguos | Selección de imagen | Opcional | Usar cámara |
| `android.permission.ACCESS_FINE_LOCATION` | Campos automáticos de ubicación | Lat/lon/alt/localidad | Opcional | Registro sin ubicación precisa |
| `android.permission.ACCESS_COARSE_LOCATION` | Fallback de ubicación | Ubicación aproximada | Opcional | Registro sin ubicación |

## Cumplimiento
- Permisos solicitados en contexto, tras consentimiento de privacidad.
- No se solicitan permisos fuera de la funcionalidad visible.
