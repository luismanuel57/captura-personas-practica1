package mx.edu.utc.capturapersonas.navigation

/**
 * RUTAS DE NAVEGACIÃ“N
 * Define las dos vistas solicitadas:
 * 1. Formulario para capturar informaciÃ³n
 * 2. Lista de registros almacenados
 */
sealed class Screen(val route: String) {
    object Formulario : Screen("formulario")
    object ListaRegistros : Screen("lista_registros")
    object Privacidad : Screen("privacidad")
    object DetalleRegistro : Screen("detalle_registro/{personaJson}") {
        fun createRoute(personaJson: String) = "detalle_registro/$personaJson"
    }
}

