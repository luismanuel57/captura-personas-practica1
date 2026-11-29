package mx.edu.utc.capturapersonas.data

import android.content.Context
import android.net.Uri
import android.util.Log
import mx.edu.utc.capturapersonas.util.SupabaseClient
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.InputStream
import java.util.UUID

/**
 * REPOSITORIO DE SUPABASE
 * 
 * EXPLICACIÃ“N DETALLADA DEL GUARDADO DE FOTOGRAFÃA:
 * 1. Se verifica/usa el bucket "fotos-personas" (puede ser pÃºblico o privado segÃºn configuraciÃ³n en panel de Supabase)
 * 2. Se genera un nombre Ãºnico con UUID para evitar colisiones
 * 3. Se lee el archivo desde el Uri (galerÃ­a o cÃ¡mara) como ByteArray
 * 4. Se sube con client.storage.from("fotos-personas").upload(nombre, bytes)
 * 5. Se obtiene la URL pÃºblica o firmada con getPublicUrl / createSignedUrl segÃºn sea pÃºblico/privado
 *    - Si el bucket es PÃšBLICO: getPublicUrl() devuelve URL directa accesible
 *    - Si el bucket es PRIVADO: se recomienda createSignedUrl() con expiraciÃ³n
 * 6. Esa URL se guarda en el campo foto_url de la tabla "personas"
 * 
 * EXPLICACIÃ“N DEL GUARDADO EN BD:
 * - Tabla: personas (Postgrest)
 * - Se inserta el objeto Persona serializable con todos los campos obligatorios
 * - Se consultan todos los registros y se ordenan por primer_apellido desde la UI
 */
class SupabaseRepository {

    private val client = SupabaseClient.client

    fun isConfigured(): Boolean = SupabaseClient.isConfigured && client != null

    /**
     * Subir fotografÃ­a a Supabase Storage
     * @param context Contexto para leer el archivo desde Uri
     * @param uri Uri de la imagen seleccionada/tomada
     * @param bucketName Nombre del bucket (recomendado: fotos-personas)
     * @param isPublic Indica si el bucket es pÃºblico
     * @return URL de la imagen subida, o null si falla
     */
    suspend fun subirFoto(
        context: Context,
        uri: Uri,
        bucketName: String = "fotos-personas",
        isPublic: Boolean = true
    ): String? = withContext(Dispatchers.IO) {
        val supabase = client ?: return@withContext null
        try {
            Log.d("SUPABASE", "Intentando subir foto")
            val inputStream: InputStream = context.contentResolver.openInputStream(uri) ?: return@withContext null
            val bytes = inputStream.readBytes()
            inputStream.close()

            if (bytes.isEmpty()) {
                Log.e("SUPABASE", "No se pudieron leer bytes de la imagen")
                return@withContext null
            }

            val extension = obtenerExtension(context, uri)
            val fileName = "${UUID.randomUUID()}$extension"

            val storage = supabase.storage.from(bucketName)
            storage.upload(fileName, bytes) {
                upsert = true
            }
            Log.d("SUPABASE", "Foto subida: $fileName")

            return@withContext if (isPublic) {
                storage.publicUrl(fileName)
            } else {
                storage.createSignedUrl(fileName, expiresIn = kotlin.time.Duration.parse("3600s"))
            }
        } catch (e: Exception) {
            Log.e("SUPABASE", "Error al subir foto: ${e.message}", e)
            null
        }
    }

    /**
     * Obtener extensiÃ³n del archivo
     */
    private fun obtenerExtension(context: Context, uri: Uri): String {
        val mimeType = context.contentResolver.getType(uri)
        return when (mimeType) {
            "image/png" -> ".png"
            "image/webp" -> ".webp"
            "image/jpeg", "image/jpg" -> ".jpg"
            else -> ".jpg"
        }
    }

    /**
     * Guardar registro de persona en Supabase Postgrest
     * @param persona Objeto con toda la informaciÃ³n
     * @return true si se guardÃ³ correctamente, false si fallÃ³
     */
    suspend fun guardarPersona(persona: Persona): Boolean = withContext(Dispatchers.IO) {
        val supabase = client ?: return@withContext false
        try {
            supabase.from("personas").insert(persona)
            true
        } catch (e: Exception) {
            Log.e("SUPABASE", "Error al guardar: ${e.message}", e)
            false
        }
    }

    suspend fun obtenerPersonas(): List<Persona> = withContext(Dispatchers.IO) {
        val supabase = client ?: return@withContext emptyList()
        try {
            supabase.from("personas").select()
                .decodeList<Persona>()
                .sortedBy { it.primerApellido.lowercase() }
        } catch (e: Exception) {
            Log.e("SUPABASE", "Error al obtener: ${e.message}", e)
            emptyList()
        }
    }

    suspend fun eliminarPersona(id: Long): Boolean = withContext(Dispatchers.IO) {
        val supabase = client ?: return@withContext false
        try {
            supabase.from("personas").delete {
                filter { eq("id", id) }
            }
            true
        } catch (e: Exception) {
            Log.e("SUPABASE", "Error al eliminar: ${e.message}", e)
            false
        }
    }
}

