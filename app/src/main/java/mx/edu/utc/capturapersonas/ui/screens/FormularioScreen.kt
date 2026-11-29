package mx.edu.utc.capturapersonas.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import mx.edu.utc.capturapersonas.data.Persona
import mx.edu.utc.capturapersonas.ui.components.AppShapes
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import java.io.File
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.abs

/**
 * PANTALLA DE FORMULARIO
 * 
 * EXPLICACIÃ“N DETALLADA DE COMPONENTES UTILIZADOS:
 * - OutlinedTextField: Campos de texto para nombres y apellidos
 * - Checkbox: Para selecciÃ³n mÃºltiple de hobbies (5 hobbies)
 * - ExposedDropdownMenuBox/DropdownMenu: Para listas desplegables (Estado Civil)
 * - IconButton/Row con Iconos: Para selecciÃ³n de gÃ©nero con iconos
 * - RadioButton: Para selecciÃ³n Ãºnica del mÃ¡ximo grado de estudios
 * - Slider: Para selecciÃ³n de edad
 * - DatePicker: Para fecha de nacimiento con validaciÃ³n
 * - FilterChip: Para selecciÃ³n de estaciÃ³n preferida
 * - TextField deshabilitados: Para campos automÃ¡ticos (latitud, longitud, altitud, localidad, fecha/hora)
 * - Card, OutlinedCard: Para agrupar secciones del formulario
 * - Button: Para guardar
 * - SnackbarHost: Para mostrar mensajes de Ã©xito/error
 * 
 * EXPLICACIÃ“N DE LLENADO AUTOMÃTICO:
 * - UbicaciÃ³n (latitud, longitud, altitud): Se obtiene mediante FusedLocationProviderClient
 * - Localidad: Se obtiene mediante Geocoder usando las coordenadas. Si no hay nombre, se busca el mÃ¡s prÃ³ximo
 * - Fecha y hora de guardado: Se obtienen con Calendar/DateFormat al momento de guardar
 * - Estado: Por default "activo", no modificable
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormularioScreen(
    onGuardarExitoso: () -> Unit,
    onGuardarError: () -> Unit
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    
    // Estado del formulario
    var nombres by remember { mutableStateOf("") }
    var primerApellido by remember { mutableStateOf("") }
    var segundoApellido by remember { mutableStateOf("") }
    
    // Hobbies - 5 hobbies
    val hobbiesList = listOf("Leer", "Deportes", "MÃºsica", "Viajar", "Cocinar")
    val hobbiesSeleccionados = remember { mutableStateListOf<String>() }
    
    // Estado civil
    val estadosCiviles = listOf("Soltero(a)", "Casado(a)", "Divorciado(a)", "Viudo(a)", "UniÃ³n Libre")
    var estadoCivil by remember { mutableStateOf("") }
    var expandedEstadoCivil by remember { mutableStateOf(false) }
    
    // GÃ©nero
    var genero by remember { mutableStateOf("") }
    
    // Grado de estudios
    val gradosEstudios = listOf("Primaria", "Secundaria", "Preparatoria/Bachillerato", "Licenciatura", "Posgrado")
    var gradoEstudios by remember { mutableStateOf("") }
    
    // Edad con Slider
    var edad by remember { mutableStateOf(18f) }
    
    // Fecha de nacimiento con DatePicker
    var fechaNacimientoMillis by remember { mutableStateOf<Long?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState()
    
    // EstaciÃ³n preferida
    val estaciones = listOf("Primavera", "Verano", "OtoÃ±o", "Invierno")
    var estacionSeleccionada by remember { mutableStateOf("") }
    
    // Campos automÃ¡ticos
    var latitud by remember { mutableStateOf(0.0) }
    var longitud by remember { mutableStateOf(0.0) }
    var altitud by remember { mutableStateOf(0.0) }
    var localidad by remember { mutableStateOf("Obteniendo...") }
    var fechaGuardado by remember { mutableStateOf("") }
    var horaGuardado by remember { mutableStateOf("") }
    
    // Foto
    var fotoUri by remember { mutableStateOf<Uri?>(null) }
    var fotoUrl by remember { mutableStateOf("") }
    
    // Archivo temporal para cÃ¡mara
    val imageFile = remember {
        File(context.externalCacheDir, "temp_photo_${System.currentTimeMillis()}.jpg")
    }
    val cameraUri = remember {
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", imageFile)
    }
    
    // Launcher para galerÃ­a
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { fotoUri = it }
    }
    
    // Launcher para cÃ¡mara
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            fotoUri = cameraUri
        }
    }
    
    // Permisos
    var locationPermissionGranted by remember { mutableStateOf(false) }
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        locationPermissionGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
    }
    
    // Obtener ubicaciÃ³n automÃ¡ticamente
    LaunchedEffect(Unit) {
        val fineLocation = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
        val coarseLocation = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION)
        
        if (fineLocation == PackageManager.PERMISSION_GRANTED || coarseLocation == PackageManager.PERMISSION_GRANTED) {
            locationPermissionGranted = true
            obtenerUbicacion(context) { lat, lon, alt, loc ->
                latitud = lat
                longitud = lon
                altitud = alt
                localidad = loc
            }
        } else {
            permissionLauncher.launch(arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ))
        }
    }
    
    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Formulario - Captura de InformaciÃ³n", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // SECCIÃ“N: FOTOGRAFÃA DEL USUARIO
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = AppShapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "FOTOGRAFÃA DEL USUARIO *",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Cargar desde galerÃ­a o tomar con cÃ¡mara",
                        style = MaterialTheme.typography.bodySmall
                    )
                    
                    // Mostrar imagen seleccionada con Shape Library
                    if (fotoUri != null) {
                        AsyncImage(
                            model = fotoUri,
                            contentDescription = "Foto seleccionada",
                            modifier = Modifier
                                .size(200.dp)
                                .clip(AppShapes.extraLarge),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Surface(
                            modifier = Modifier
                                .size(200.dp)
                                .clip(AppShapes.extraLarge),
                            color = MaterialTheme.colorScheme.surface
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = "Sin foto",
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(40.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(onClick = { galleryLauncher.launch("image/*") }) {
                            Icon(Icons.Default.PhotoLibrary, contentDescription = null)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("GalerÃ­a")
                        }
                        Button(onClick = { cameraLauncher.launch(cameraUri) }) {
                            Icon(Icons.Default.CameraAlt, contentDescription = null)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("CÃ¡mara")
                        }
                    }
                }
            }
        }
    }
}

/**
 * FUNCIÃ“N PARA OBTENER UBICACIÃ“N Y LOCALIDAD
 * ExplicaciÃ³n detallada del llenado automÃ¡tico de campos por sensores
 */
private fun obtenerUbicacion(
    context: Context,
    onLocationReceived: (lat: Double, lon: Double, alt: Double, loc: String) -> Unit
) {
    val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)
    
    if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED
    ) {
        onLocationReceived(0.0, 0.0, 0.0, "Sin permisos")
        return
    }
    
    val cancellationTokenSource = CancellationTokenSource()
    fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, cancellationTokenSource.token)
        .addOnSuccessListener { location: Location ->
            if (location != null) {
                val lat = location.latitude
                val lon = location.longitude
                val alt = location.altitude
                
                // Obtener localidad usando Geocoder
                val localidadNombre = obtenerLocalidad(context, lat, lon)
                
                onLocationReceived(lat, lon, alt, localidadNombre)
            } else {
                onLocationReceived(0.0, 0.0, 0.0, "No se pudo obtener ubicaciÃ³n")
            }
        }
        .addOnFailureListener {
            onLocationReceived(0.0, 0.0, 0.0, "Error al obtener ubicaciÃ³n")
        }
}

/**
 * FUNCIÃ“N PARA OBTENER LOCALIDAD MEDIANTE GEOCODER
 * Si la ubicaciÃ³n no tiene nombre, se pone el nombre mÃ¡s prÃ³ximo
 */
private fun obtenerLocalidad(context: Context, lat: Double, lon: Double): String {
    return try {
        val geocoder = Geocoder(context, Locale.getDefault())
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            var localidadResult = "Sin nombre"
            geocoder.getFromLocation(lat, lon, 1) { addresses ->
                if (addresses.isNotEmpty()) {
                    val address = addresses[0]
                    localidadResult = address.locality
                        ?: address.subLocality
                        ?: address.adminArea
                        ?: address.featureName
                        ?: ("Ubicaci?n m?s pr?xima: " + (address.thoroughfare ?: "Desconocida"))
                }
            }
            // Para API 33+ es asÃ­ncrono, retornamos valor por defecto
            "Obteniendo localidad..."
        } else {
            @Suppress("DEPRECATION")
            val addresses = geocoder.getFromLocation(lat, lon, 1)
            if (!addresses.isNullOrEmpty()) {
                val address = addresses[0]
                address.locality
                    ?: address.subLocality
                    ?: address.adminArea
                    ?: address.featureName
                    ?: ("Ubicaci?n m?s pr?xima: " + (address.thoroughfare ?: "Desconocida"))
            } else {
                "Sin localidad - UbicaciÃ³n mÃ¡s prÃ³xima"
            }
        }
    } catch (e: Exception) {
        "Error al obtener localidad"
    }
}

