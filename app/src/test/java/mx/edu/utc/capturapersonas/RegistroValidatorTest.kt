package mx.edu.utc.capturapersonas

import mx.edu.utc.capturapersonas.util.RegistroValidator
import org.junit.Assert.*
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class RegistroValidatorTest {

    @Test
    fun calcularEdad_fechaPasada_retornaEdadCorrecta() {
        val ahora = Calendar.getInstance().apply {
            set(2026, Calendar.NOVEMBER, 28, 12, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val nacimiento = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            set(2000, Calendar.NOVEMBER, 28, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val edad = RegistroValidator.calcularEdad(nacimiento, ahora)
        assertEquals(26, edad)
    }

    @Test
    fun validarCamposObligatorios_faltantes_retornaErrores() {
        val errores = RegistroValidator.validarCamposObligatorios(
            nombres = "",
            primerApellido = "Perez",
            segundoApellido = "",
            estadoCivil = "",
            genero = "",
            gradoEstudios = "",
            estacion = "",
            hobbies = emptyList(),
            fechaNacimientoMillis = null,
            fotoUriPresente = false,
            consentimiento = false
        )

        assertTrue(errores.contains("consentimiento"))
        assertTrue(errores.contains("foto"))
        assertTrue(errores.contains("nombre"))
        assertTrue(errores.contains("hobbies"))
        assertTrue(errores.contains("estadoCivil"))
        assertTrue(errores.contains("genero"))
        assertTrue(errores.contains("gradoEstudios"))
        assertTrue(errores.contains("fechaNacimiento"))
        assertTrue(errores.contains("estacion"))
    }

    @Test
    fun coincideEdadConFechaNacimiento_fechaFuturaOIncoherente_esInvalida() {
        val ahora = Calendar.getInstance().apply {
            set(2026, Calendar.NOVEMBER, 28, 12, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val futura = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            set(2027, Calendar.JANUARY, 1, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val nacimiento2000 = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            set(2000, Calendar.JUNE, 10, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        assertFalse(RegistroValidator.esFechaNacimientoValida(futura, ahora))
        assertFalse(RegistroValidator.coincideEdadConFechaNacimiento(18, nacimiento2000, ahora))
        assertTrue(RegistroValidator.coincideEdadConFechaNacimiento(26, nacimiento2000, ahora))
    }
}
