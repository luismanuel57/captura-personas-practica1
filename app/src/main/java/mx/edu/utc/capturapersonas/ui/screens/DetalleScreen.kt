package mx.edu.utc.capturapersonas.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import mx.edu.utc.capturapersonas.data.Persona
import mx.edu.utc.capturapersonas.ui.components.AppShapes

/**
 * PANTALLA DE DETALLES
 * Muestra la informaciÃ³n completa capturada de la persona
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetalleScreen(
    persona: Persona,
    onNavigateBack: () -> Unit
) {
    val scrollState = rememberScrollState()
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalles del Registro", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // FotografÃ­a
            if (persona.fotoUrl.isNotEmpty()) {
                AsyncImage(
                    model = persona.fotoUrl,
                    contentDescription = "Foto de ${persona.nombres}",
                    modifier = Modifier
                        .size(250.dp)
                        .clip(AppShapes.extraLarge),
                    contentScale = ContentScale.Crop
                )
            }
            
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = AppShapes.large
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("INFORMACIÃ“N PERSONAL", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    HorizontalDivider()
                    DetalleItem("Nombres", persona.nombres)
                    DetalleItem("Primer Apellido", persona.primerApellido)
                    DetalleItem("Segundo Apellido", persona.segundoApellido)
                    DetalleItem("GÃ©nero", persona.genero)
                    DetalleItem("Edad", "${persona.edad} aÃ±os")
                    DetalleItem("Fecha de Nacimiento", persona.fechaNacimiento)
                    DetalleItem("Estado Civil", persona.estadoCivil)
                    DetalleItem("MÃ¡ximo Grado de Estudios", persona.maxGradoEstudios)
                    DetalleItem("Hobbies", persona.hobbies.joinToString(", "))
                    DetalleItem("EstaciÃ³n Preferida", persona.estacionPreferida)
                }
            }
            
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = AppShapes.large
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("UBICACIÃ“N Y SENSORES", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    HorizontalDivider()
                    DetalleItem("Latitud", persona.latitud.toString())
                    DetalleItem("Longitud", persona.longitud.toString())
                    DetalleItem("Altitud", "${persona.altitud} msnm")
                    DetalleItem("Localidad", persona.localidad)
                }
            }
            
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = AppShapes.large
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("REGISTRO", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    HorizontalDivider()
                    DetalleItem("Fecha de Guardado", persona.fechaGuardado)
                    DetalleItem("Hora de Guardado", persona.horaGuardado)
                    DetalleItem("Estado", persona.estado)
                }
            }
        }
    }
}

@Composable
fun DetalleItem(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "$label:",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f, fill = false)
        )
    }
}

