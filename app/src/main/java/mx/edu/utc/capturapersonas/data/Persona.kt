package mx.edu.utc.capturapersonas.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * MODELO DE DATOS PARA PERSONA
 * Representa toda la informaciÃ³n capturada en el formulario.
 * Todos los campos son obligatorios segÃºn requerimientos.
 */
@Serializable
data class Persona(
    val id: Long? = null,
    
    // FotografÃ­a
    @SerialName("foto_url")
    val fotoUrl: String = "",
    
    // Datos personales
    val nombres: String = "",
    @SerialName("primer_apellido")
    val primerApellido: String = "",
    @SerialName("segundo_apellido")
    val segundoApellido: String = "",
    
    // Hobbies (5 hobbies)
    val hobbies: List<String> = emptyList(),
    
    // Estado civil
    @SerialName("estado_civil")
    val estadoCivil: String = "",
    
    // GÃ©nero
    val genero: String = "",
    
    // Estudios
    @SerialName("max_grado_estudios")
    val maxGradoEstudios: String = "",
    
    // Edad y fecha de nacimiento
    val edad: Int = 0,
    @SerialName("fecha_nacimiento")
    val fechaNacimiento: String = "",
    
    // EstaciÃ³n preferida
    @SerialName("estacion_preferida")
    val estacionPreferida: String = "",
    
    // Campos automÃ¡ticos por sensores/ubicaciÃ³n
    val latitud: Double = 0.0,
    val longitud: Double = 0.0,
    val altitud: Double = 0.0,
    val localidad: String = "",
    
    // Campos automÃ¡ticos de fecha/hora de guardado
    @SerialName("fecha_guardado")
    val fechaGuardado: String = "",
    @SerialName("hora_guardado")
    val horaGuardado: String = "",
    
    // Estado
    val estado: String = "activo"
)

