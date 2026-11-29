package mx.edu.utc.capturapersonas.util

import java.util.Calendar
import java.util.Date
import java.util.TimeZone
import kotlin.math.abs

object RegistroValidator {

    fun calcularEdad(fechaNacimientoMillis: Long, ahoraMillis: Long = System.currentTimeMillis()): Int {
        val nacimientoUtc = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            timeInMillis = fechaNacimientoMillis
        }
        val hoyLocal = Calendar.getInstance().apply { timeInMillis = ahoraMillis }
        var edad = hoyLocal.get(Calendar.YEAR) - nacimientoUtc.get(Calendar.YEAR)
        val mesHoy = hoyLocal.get(Calendar.MONTH)
        val mesNac = nacimientoUtc.get(Calendar.MONTH)
        val diaHoy = hoyLocal.get(Calendar.DAY_OF_MONTH)
        val diaNac = nacimientoUtc.get(Calendar.DAY_OF_MONTH)
        if (mesHoy < mesNac || (mesHoy == mesNac && diaHoy < diaNac)) {
            edad--
        }
        return edad.coerceAtLeast(0)
    }

    fun esFechaNacimientoValida(fechaNacimientoMillis: Long, ahoraMillis: Long = System.currentTimeMillis()): Boolean {
        return fechaNacimientoMillis <= ahoraMillis
    }

    fun coincideEdadConFechaNacimiento(
        edadIngresada: Int,
        fechaNacimientoMillis: Long,
        ahoraMillis: Long = System.currentTimeMillis(),
        tolerancia: Float = 0.5f
    ): Boolean {
        val edadCalculada = calcularEdad(fechaNacimientoMillis, ahoraMillis)
        return abs(edadCalculada.toFloat() - edadIngresada.toFloat()) <= tolerancia
    }

    fun validarCamposObligatorios(
        nombres: String,
        primerApellido: String,
        segundoApellido: String,
        estadoCivil: String,
        genero: String,
        gradoEstudios: String,
        estacion: String,
        hobbies: List<String>,
        fechaNacimientoMillis: Long?,
        fotoUriPresente: Boolean,
        consentimiento: Boolean
    ): List<String> {
        val errores = mutableListOf<String>()
        if (!consentimiento) errores.add("consentimiento")
        if (!fotoUriPresente) errores.add("foto")
        if (nombres.isBlank() || primerApellido.isBlank() || segundoApellido.isBlank()) errores.add("nombre")
        if (hobbies.isEmpty()) errores.add("hobbies")
        if (estadoCivil.isBlank()) errores.add("estadoCivil")
        if (genero.isBlank()) errores.add("genero")
        if (gradoEstudios.isBlank()) errores.add("gradoEstudios")
        if (fechaNacimientoMillis == null) errores.add("fechaNacimiento")
        if (estacion.isBlank()) errores.add("estacion")
        return errores
    }
}
