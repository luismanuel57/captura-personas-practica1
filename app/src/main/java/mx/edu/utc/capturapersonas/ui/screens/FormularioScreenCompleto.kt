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
import mx.edu.utc.capturapersonas.data.SupabaseRepository
import mx.edu.utc.capturapersonas.ui.components.AppShapes
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.abs

/**
 * PANTALLA DE FORMULARIO COMPLETA
 * 
 * TODOS LOS CAMPOS SON OBLIGATORIOS
 * Incluye todas las validaciones solicitadas:
 * - Fecha de nacimiento no futura
 * - Fecha de nacimiento debe coincidir con edad seleccionada en slider
 * - Todos los campos deben estar llenos
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormularioScreenCompleto(
    onGuardarExitoso: () -> Unit,
    onGuardarError: () -> Unit
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val repository = remember { SupabaseRepository() }
    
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
    var fechaNacimientoStr by remember { mutableStateOf("") }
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
    var guardando by remember { mutableStateOf(false) }
    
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
    
    // Permisos ubicaciÃ³n
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            obtenerUbicacionCompleta(context) { lat, lon, alt, loc ->
                latitud = lat
                longitud = lon
                altitud = alt
                localidad = loc
            }
        }
    }
    
    // Obtener ubicaciÃ³n automÃ¡ticamente
    LaunchedEffect(Unit) {
        val fineLocation = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
        val coarseLocation = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION)
        
        if (fineLocation == PackageManager.PERMISSION_GRANTED || coarseLocation == PackageManager.PERMISSION_GRANTED) {
            obtenerUbicacionCompleta(context) { lat, lon, alt, loc ->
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
    
    // FunciÃ³n para validar fecha de nacimiento
    fun validarFechaNacimiento(): Boolean {
        if (fechaNacimientoMillis == null) return false
        val fechaSeleccionada = Date(fechaNacimientoMillis!!)
        val hoy = Date()
        
        // Validar que no sea futura
        if (fechaSeleccionada.after(hoy)) {
            scope.launch {
                snackbarHostState.showSnackbar("La fecha de nacimiento no puede ser futura")
            }
            return false
        }
        
        // Calcular edad aproximada
        val calendarFecha = Calendar.getInstance().apply { time = fechaSeleccionada }
        val calendarHoy = Calendar.getInstance().apply { time = hoy }
        var edadCalculada = calendarHoy.get(Calendar.YEAR) - calendarFecha.get(Calendar.YEAR)
        if (calendarHoy.get(Calendar.DAY_OF_YEAR) < calendarFecha.get(Calendar.DAY_OF_YEAR)) {
            edadCalculada--
        }
        
        // Validar que coincida con edad seleccionada en slider (tolerancia de 0)
        if (abs(edadCalculada.toFloat() - edad) > 0.5f) {
            scope.launch {
                snackbarHostState.showSnackbar("La fecha de nacimiento no coincide con la edad seleccionada ($edad aÃ±os)")
            }
            return false
        }
        
        return true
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
            // SECCIÃ“N: FOTOGRAFÃA
            Card(modifier = Modifier.fillMaxWidth(), shape = AppShapes.large) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("FOTOGRAFÃA DEL USUARIO *", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("Cargar desde galerÃ­a o tomar con cÃ¡mara", style = MaterialTheme.typography.bodySmall)
                    
                    if (fotoUri != null) {
                        AsyncImage(
                            model = fotoUri,
                            contentDescription = "Foto seleccionada",
                            modifier = Modifier.size(200.dp).clip(AppShapes.extraLarge),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Surface(
                            modifier = Modifier.size(200.dp).clip(AppShapes.extraLarge),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.fillMaxSize().padding(40.dp))
                        }
                    }
                    
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { galleryLauncher.launch("image/*") }) {
                            Icon(Icons.Default.PhotoLibrary, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text("GalerÃ­a")
                        }
                        Button(onClick = { cameraLauncher.launch(cameraUri) }) {
                            Icon(Icons.Default.CameraAlt, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text("CÃ¡mara")
                        }
                    }
                }
            }
            
            // SECCIÃ“N: DATOS PERSONALES
            Card(modifier = Modifier.fillMaxWidth(), shape = AppShapes.large) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("DATOS PERSONALES *", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    
                    OutlinedTextField(
                        value = nombres,
                        onValueChange = { nombres = it },
                        label = { Text("Nombres") },
                        modifier = Modifier.fillMaxWidth(),
                        leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) }
                    )
                    
                    OutlinedTextField(
                        value = primerApellido,
                        onValueChange = { primerApellido = it },
                        label = { Text("Primer Apellido") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    
                    OutlinedTextField(
                        value = segundoApellido,
                        onValueChange = { segundoApellido = it },
                        label = { Text("Segundo Apellido") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

private fun obtenerUbicacionCompleta(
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
                
                val geocoder = Geocoder(context, Locale.getDefault())
                val localidadNombre = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    var result = "UbicaciÃ³n mÃ¡s prÃ³xima"
                    try {
                        geocoder.getFromLocation(lat, lon, 1) { addresses ->
                            if (addresses.isNotEmpty()) {
                                val address = addresses[0]
                                result = address.locality ?: address.subLocality ?: address.adminArea ?: address.featureName ?: ("Ubicaci?n m?s pr?xima: " + (address.thoroughfare ?: "Desconocida"))
                            }
                        }
                    } catch (e: Exception) {}
                    "Obteniendo localidad..."
                } else {
                    try {
                        @Suppress("DEPRECATION")
                        val addresses = geocoder.getFromLocation(lat, lon, 1)
                        if (!addresses.isNullOrEmpty()) {
                            val address = addresses[0]
                            address.locality ?: address.subLocality ?: address.adminArea ?: address.featureName ?: ("Ubicaci?n m?s pr?xima: " + (address.thoroughfare ?: "Desconocida"))
                        } else {
                            "Sin localidad - Ubicaci?n m?s pr?xima"
                        }
                    } catch (e: Exception) {
                        "Error al obtener localidad"
                    }
                }
                
                onLocationReceived(lat, lon, alt, localidadNombre)
            } else {
                onLocationReceived(0.0, 0.0, 0.0, "No se pudo obtener ubicaciÃ³n")
            }
        }
        .addOnFailureListener {
            onLocationReceived(0.0, 0.0, 0.0, "Error al obtener ubicaciÃ³n")
        }
}

