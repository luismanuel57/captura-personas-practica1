# Data Safety / Seguridad de Datos (borrador Play Console)

## Resumen
- ¿Recopila datos? **Sí**
- ¿Datos cifrados en tránsito? **Sí (HTTPS/TLS)**
- ¿El usuario puede solicitar eliminación? **Sí** (en app y por correo)

## Tipos de datos
| Categoría | Datos | Recopilado | Compartido | Obligatorio | Finalidad | Cifrado en tránsito | Eliminación |
|---|---|---:|---:|---:|---|---:|---:|
| Información personal | Nombre, apellidos, fecha nacimiento, edad, género | Sí | No (solo procesador Supabase) | Sí | Función de la app | Sí | Sí |
| Fotos y videos | Foto de persona | Sí | No (solo procesador Supabase) | Sí | Función de la app | Sí | Sí |
| Ubicación | Ubicación aproximada/precisa según permiso, localidad | Sí | No (solo procesador Supabase) | Sí | Función de la app | Sí | Sí |
| Información de la app | Hobbies, estado civil, estudios, estación, metadatos de registro | Sí | No (solo procesador Supabase) | Sí | Función de la app | Sí | Sí |

## Notas
- Supabase actúa como procesador de infraestructura; no se usa para publicidad.
- La app no vende datos.
