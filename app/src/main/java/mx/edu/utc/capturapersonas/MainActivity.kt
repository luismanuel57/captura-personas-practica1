package mx.edu.utc.capturapersonas

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import mx.edu.utc.capturapersonas.navigation.Screen
import mx.edu.utc.capturapersonas.ui.screens.DetalleScreen
import mx.edu.utc.capturapersonas.ui.screens.FormularioCompleto
import mx.edu.utc.capturapersonas.ui.screens.ListaRegistrosCompleto
import mx.edu.utc.capturapersonas.ui.screens.PrivacyScreen
import mx.edu.utc.capturapersonas.ui.theme.CapturaPersonasTheme
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.net.URLDecoder
import java.net.URLEncoder
import androidx.navigation.NavType
import androidx.navigation.navArgument
import mx.edu.utc.capturapersonas.data.Persona
import kotlinx.coroutines.launch

/**
 * MAIN ACTIVITY
 * Implementa menÃº con dos vistas:
 * 1. Formulario para capturar informaciÃ³n
 * 2. Lista de registros almacenados
 * Usa Navigation Component para navegaciÃ³n entre pantallas
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CapturaPersonasTheme {
                AppNavigation()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    
    // Snackbar para mensajes globales
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    
    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (currentRoute?.startsWith("detalle_registro") == true) return@Scaffold
            // MENÃš CON DOS VISTAS
            NavigationBar {
                NavigationBarItem(
                    icon = { Icon(Icons.Default.PersonAdd, contentDescription = "Formulario") },
                    label = { Text("Formulario") },
                    selected = currentRoute == Screen.Formulario.route,
                    onClick = {
                        navController.navigate(Screen.Formulario.route) {
                            popUpTo(Screen.Formulario.route) { inclusive = true }
                        }
                    }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.List, contentDescription = "Registros") },
                    label = { Text("Registros") },
                    selected = currentRoute == Screen.ListaRegistros.route,
                    onClick = {
                        navController.navigate(Screen.ListaRegistros.route) {
                            popUpTo(Screen.Formulario.route)
                        }
                    }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.PrivacyTip, contentDescription = "Privacidad") },
                    label = { Text("Privacidad") },
                    selected = currentRoute == Screen.Privacidad.route,
                    onClick = {
                        navController.navigate(Screen.Privacidad.route) {
                            popUpTo(Screen.Formulario.route)
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Formulario.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Formulario.route) {
                FormularioCompleto(
                    onGuardarExitoso = {
                        scope.launch {
                            snackbarHostState.showSnackbar(
                                message = "Información guardada correctamente",
                                duration = SnackbarDuration.Short
                            )
                        }
                        navController.navigate(Screen.ListaRegistros.route)
                    },
                    onGuardarError = {
                        scope.launch {
                            snackbarHostState.showSnackbar(
                                message = "Error: La información no se guardó en la base de datos",
                                duration = SnackbarDuration.Long
                            )
                        }
                    }
                )
            }
            composable(Screen.ListaRegistros.route) {
                ListaRegistrosCompleto(
                    onVerDetalles = { persona ->
                        val json = Json.encodeToString(persona)
                        val encoded = URLEncoder.encode(json, "UTF-8")
                        navController.navigate("detalle_registro/$encoded")
                    }
                )
            }
            composable(Screen.Privacidad.route) {
                PrivacyScreen()
            }
            composable(
                route = Screen.DetalleRegistro.route,
                arguments = listOf(navArgument("personaJson") { type = NavType.StringType })
            ) { backStackEntry ->
                val encodedJson = backStackEntry.arguments?.getString("personaJson") ?: ""
                val json = URLDecoder.decode(encodedJson, "UTF-8")
                val persona = Json.decodeFromString<Persona>(json)
                DetalleScreen(
                    persona = persona,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }
    }
}

