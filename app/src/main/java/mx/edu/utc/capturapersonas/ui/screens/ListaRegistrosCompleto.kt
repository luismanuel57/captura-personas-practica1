package mx.edu.utc.capturapersonas.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import mx.edu.utc.capturapersonas.data.Persona
import mx.edu.utc.capturapersonas.data.SupabaseRepository
import mx.edu.utc.capturapersonas.ui.components.AppShapes
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListaRegistrosCompleto(
    onVerDetalles: (Persona) -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val repository = remember { SupabaseRepository() }

    var registros by remember { mutableStateOf<List<Persona>>(emptyList()) }
    var cargando by remember { mutableStateOf(true) }
    var eliminandoId by remember { mutableStateOf<Long?>(null) }
    var confirmarEliminacion by remember { mutableStateOf<Persona?>(null) }

    fun cargarRegistros() {
        scope.launch {
            cargando = true
            registros = repository.obtenerPersonas()
            cargando = false
        }
    }

    LaunchedEffect(Unit) { cargarRegistros() }

    if (confirmarEliminacion != null) {
        val persona = confirmarEliminacion!!
        AlertDialog(
            onDismissRequest = { confirmarEliminacion = null },
            title = { Text("Eliminar registro") },
            text = { Text("Se eliminará el registro de ${persona.nombres} ${persona.primerApellido}. Esta acción no se puede deshacer.") },
            confirmButton = {
                TextButton(onClick = {
                    val id = persona.id
                    confirmarEliminacion = null
                    if (id == null) {
                        scope.launch { snackbarHostState.showSnackbar("El registro no tiene id para eliminar") }
                    } else {
                        scope.launch {
                            eliminandoId = id
                            val ok = repository.eliminarPersona(id)
                            eliminandoId = null
                            snackbarHostState.showSnackbar(if (ok) "Registro eliminado" else "No se pudo eliminar el registro")
                            if (ok) cargarRegistros()
                        }
                    }
                }) { Text("Eliminar") }
            },
            dismissButton = {
                TextButton(onClick = { confirmarEliminacion = null }) { Text("Cancelar") }
            }
        )
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Registros Almacenados", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = { cargarRegistros() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Actualizar")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { paddingValues ->
        when {
            cargando -> {
                Box(modifier = Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            registros.isEmpty() -> {
                Box(modifier = Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(64.dp))
                        Text("No hay registros almacenados", style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(paddingValues),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(registros.sortedBy { it.primerApellido.lowercase() }, key = { it.id ?: it.hashCode().toLong() }) { persona ->
                        Card(modifier = Modifier.fillMaxWidth(), shape = AppShapes.medium, elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                if (persona.fotoUrl.isNotEmpty()) {
                                    AsyncImage(
                                        model = persona.fotoUrl,
                                        contentDescription = "Foto",
                                        modifier = Modifier.size(60.dp).clip(AppShapes.small),
                                        contentScale = ContentScale.Crop
                                    )
                                } else {
                                    Surface(modifier = Modifier.size(60.dp).clip(AppShapes.small), color = MaterialTheme.colorScheme.primaryContainer) {
                                        Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.fillMaxSize().padding(12.dp))
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${persona.nombres} ${persona.primerApellido} ${persona.segundoApellido}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text("Edad: ${persona.edad} años | ${persona.genero}", style = MaterialTheme.typography.bodySmall)
                                    Text("Estado: ${persona.estado}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Button(onClick = { onVerDetalles(persona) }, shape = AppShapes.small) {
                                        Icon(Icons.Default.Info, null)
                                        Spacer(Modifier.width(4.dp))
                                        Text("DETALLES")
                                    }
                                    OutlinedButton(
                                        onClick = { confirmarEliminacion = persona },
                                        enabled = eliminandoId != persona.id,
                                        shape = AppShapes.small
                                    ) {
                                        Icon(Icons.Default.Delete, null)
                                        Spacer(Modifier.width(4.dp))
                                        Text(if (eliminandoId == persona.id) "..." else "BORRAR")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
