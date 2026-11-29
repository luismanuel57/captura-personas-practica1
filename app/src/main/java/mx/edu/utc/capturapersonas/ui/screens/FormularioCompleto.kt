package mx.edu.utc.capturapersonas.ui.screens

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.launch
import mx.edu.utc.capturapersonas.data.Persona
import mx.edu.utc.capturapersonas.data.SupabaseRepository
import mx.edu.utc.capturapersonas.ui.components.AppShapes
import mx.edu.utc.capturapersonas.util.RegistroValidator
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormularioCompleto(
    onGuardarExitoso: () -> Unit,
    onGuardarError: () -> Unit
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val repository = remember { SupabaseRepository() }
    
    // Campos
    var nombres by remember { mutableStateOf("") }
    var primerApellido by remember { mutableStateOf("") }
    var segundoApellido by remember { mutableStateOf("") }
    
    val hobbiesList = listOf("Leer", "Deportes", "MÃºsica", "Viajar", "Cocinar")
    val hobbiesSeleccionados = remember { mutableStateListOf<String>() }
    
    val estadosCiviles = listOf("Soltero(a)", "Casado(a)", "Divorciado(a)", "Viudo(a)", "UniÃ³n Libre")
    var estadoCivil by remember { mutableStateOf("") }
    var expandedEstadoCivil by remember { mutableStateOf(false) }
    
    var genero by remember { mutableStateOf("") }
    
    val gradosEstudios = listOf("Primaria", "Secundaria", "Preparatoria/Bachillerato", "Licenciatura", "Posgrado")
    var gradoEstudios by remember { mutableStateOf("") }
    
    var edad by remember { mutableStateOf(18f) }
    
    var fechaNacimientoMillis by remember { mutableStateOf<Long>(null) }
    var fechaNacimientoStr by remember { mutableStateOf("") }
    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = System.currentTimeMillis()
    )
    
    val estaciones = listOf("Primavera", "Verano", "OtoÃ±o", "Invierno")
    var estacionSeleccionada by remember { mutableStateOf("") }
    
    var latitud by remember { mutableStateOf(0.0) }
    var longitud by remember { mutableStateOf(0.0) }
    var altitud by remember { mutableStateOf(0.0) }
    var localidad by remember { mutableStateOf("Obteniendo...") }
    
    var fotoUri by remember { mutableStateOf<Uri>(null) }
    var guardando by remember { mutableStateOf(false) }
    var consentimientoAceptado by remember { mutableStateOf(false) }
    var camaraHabilitada by remember { mutableStateOf(true) }
    var ubicacionHabilitada by remember { mutableStateOf(true) }

    val imageFile = remember { File(context.externalCacheDir, "temp_photo_${System.currentTimeMillis()}.jpg") }
    val cameraUri = remember { FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", imageFile) }

    fun abrirAjustesApp() {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", context.packageName, null)
        }
        context.startActivity(intent)
    }

    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            fotoUri = uri
        }
    }
    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        if (success) fotoUri = cameraUri
    }

    fun obtenerUbicacionActual() {
        obtenerUbicacion(context) { lat, lon, alt, loc ->
            latitud = lat; longitud = lon; altitud = alt
            if (loc.isNotBlank()) localidad = loc
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { perms ->
        val granted = perms[Manifest.permission.ACCESS_FINE_LOCATION] == true || perms[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            ubicacionHabilitada = true
            obtenerUbicacionActual()
        } else {
            ubicacionHabilitada = false
            localidad = "Ubicacin no autorizada"
            scope.launch {
                val result = snackbarHostState.showSnackbar(
                    message = "Permiso de ubicacin denegado. La funcin de ubicacin se deshabilit.",
                    actionLabel = "Ajustes",
                    duration = SnackbarDuration.Long
                )
                if (result == SnackbarResult.ActionPerformed) abrirAjustesApp()
            }
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            camaraHabilitada = true
            try { cameraLauncher.launch(cameraUri) } catch (_: Exception) {
                scope.launch { snackbarHostState.showSnackbar("Error al abrir cmara") }
            }
        } else {
            camaraHabilitada = false
            scope.launch {
                val result = snackbarHostState.showSnackbar(
                    message = "Permiso de cmara denegado. La funcin de cmara se deshabilit.",
                    actionLabel = "Ajustes",
                    duration = SnackbarDuration.Long
                )
                if (result == SnackbarResult.ActionPerformed) abrirAjustesApp()
            }
        }
    }

    fun solicitarPermisoUbicacion() {
        val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (fine || coarse) {
            ubicacionHabilitada = true
            obtenerUbicacionActual()
        } else {
            locationPermissionLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
        }
    }

    fun solicitarPermisoCamara() {
        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            camaraHabilitada = true
            try { cameraLauncher.launch(cameraUri) } catch (_: Exception) {
                scope.launch { snackbarHostState.showSnackbar("Error al abrir cmara") }
            }
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    fun validarTodo(): Boolean {
        val errores = RegistroValidator.validarCamposObligatorios(
            nombres, primerApellido, segundoApellido, estadoCivil, genero, gradoEstudios,
            estacionSeleccionada, hobbiesSeleccionados.toList(), fechaNacimientoMillis, fotoUri != null, consentimientoAceptado
        )
        if (errores.isNotEmpty()) {
            val msg = when {
                "consentimiento" in errores -> "Debes aceptar el aviso de privacidad antes de continuar"
                "foto" in errores -> "Debe seleccionar una fotografa"
                "nombre" in errores -> "Todos los campos de nombre son obligatorios"
                "hobbies" in errores -> "Debe seleccionar al menos un hobby"
                "estadoCivil" in errores -> "Debe seleccionar estado civil"
                "genero" in errores -> "Debe seleccionar gnero"
                "gradoEstudios" in errores -> "Debe seleccionar grado de estudios"
                "fechaNacimiento" in errores -> "Debe seleccionar fecha de nacimiento"
                "estacion" in errores -> "Debe seleccionar estacin preferida"
                else -> "Completa los campos obligatorios"
            }
            scope.launch { snackbarHostState.showSnackbar(msg) }
            return false
        }
        if (!repository.isConfigured()) { scope.launch { snackbarHostState.showSnackbar("Configura SUPABASE_URL y SUPABASE_ANON_KEY en local.properties") }; return false }
        val millis = fechaNacimientoMillis!!
        if (!RegistroValidator.esFechaNacimientoValida(millis)) { scope.launch { snackbarHostState.showSnackbar("La fecha de nacimiento no puede ser futura") }; return false }
        if (!RegistroValidator.coincideEdadConFechaNacimiento(edad.toInt(), millis)) { scope.launch { snackbarHostState.showSnackbar("La fecha no coincide con edad seleccionada") }; return false }
        return true
    }
    
    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Formulario", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primary, titleContentColor = MaterialTheme.colorScheme.onPrimary)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(scrollState).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(shape = AppShapes.large) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("PRIVACIDAD Y CONSENTIMIENTO *", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("Antes de capturar o enviar datos, revisa el aviso de privacidad. Se recopilan foto, datos personales, ubicación y metadatos de registro para fines académicos/operativos.", style = MaterialTheme.typography.bodySmall)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = consentimientoAceptado, onCheckedChange = {
                            consentimientoAceptado = it
                            if (it) solicitarPermisoUbicacion()
                        })
                        Text("Acepto el aviso de privacidad y autorizo el tratamiento de mis datos.")
                    }
                    Text("Puedes solicitar eliminación desde Registros o por correo en la pestaña Privacidad.", style = MaterialTheme.typography.bodySmall)
                }
            }
            // Foto
            Card(shape = AppShapes.large) {
                Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("FOTOGRAFÃA DEL USUARIO *", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    if (fotoUri != null) {
                        AsyncImage(model = fotoUri, contentDescription = null, modifier = Modifier.size(200.dp).clip(AppShapes.extraLarge), contentScale = ContentScale.Crop)
                    } else {
                        Surface(modifier = Modifier.size(200.dp).clip(AppShapes.extraLarge), color = MaterialTheme.colorScheme.surfaceVariant) {
                            Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.fillMaxSize().padding(40.dp))
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = {
                            galleryLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        }) { Icon(Icons.Default.PhotoLibrary, null); Spacer(Modifier.width(4.dp)); Text("Galera") }
                        Button(onClick = { solicitarPermisoCamara() }, enabled = camaraHabilitada) {
                            Icon(Icons.Default.CameraAlt, null); Spacer(Modifier.width(4.dp)); Text("Cmara")
                        }
                    }
                    if (!camaraHabilitada) {
                        TextButton(onClick = { abrirAjustesApp() }) { Text("Cmara deshabilitada: abrir Ajustes") }
                    }
                }
            }

            // Datos personales
            Card(shape = AppShapes.large) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("DATOS PERSONALES *", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    OutlinedTextField(value = nombres, onValueChange = { nombres = it }, label = { Text("Nombres") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = primerApellido, onValueChange = { primerApellido = it }, label = { Text("Primer Apellido") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = segundoApellido, onValueChange = { segundoApellido = it }, label = { Text("Segundo Apellido") }, modifier = Modifier.fillMaxWidth())
                }
            }
            
            // Hobbies
            Card(shape = AppShapes.large) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("HOBBIES *", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    hobbiesList.forEach { hobby ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = hobbiesSeleccionados.contains(hobby),
                                onCheckedChange = { checked ->
                                    if (checked) hobbiesSeleccionados.add(hobby)
                                    else hobbiesSeleccionados.remove(hobby)
                                }
                            )
                            Text(hobby)
                        }
                    }
                    Text("Seleccionados: ${hobbiesSeleccionados.size}", style = MaterialTheme.typography.bodySmall)
                }
            }
            
            // Estado civil
            Card(shape = AppShapes.large) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("ESTADO CIVIL *", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    ExposedDropdownMenuBox(expanded = expandedEstadoCivil, onExpandedChange = { expandedEstadoCivil = !expandedEstadoCivil }) {
                        OutlinedTextField(
                            value = estadoCivil,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Seleccionar") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedEstadoCivil) },
                            modifier = Modifier.fillMaxWidth().menuAnchor()
                        )
                        ExposedDropdownMenu(expanded = expandedEstadoCivil, onDismissRequest = { expandedEstadoCivil = false }) {
                            estadosCiviles.forEach { item ->
                                DropdownMenuItem(text = { Text(item) }, onClick = { estadoCivil = item; expandedEstadoCivil = false })
                            }
                        }
                    }
                }
            }
            
            // GÃ©nero
            Card(shape = AppShapes.large) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("GÃ‰NERO *", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Row(modifier = Modifier.selectable(selected = genero=="Masculino", onClick = { genero="Masculino" }, role = Role.RadioButton), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Male, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            RadioButton(selected = genero=="Masculino", onClick = null)
                            Text("Masculino")
                        }
                        Row(modifier = Modifier.selectable(selected = genero=="Femenino", onClick = { genero="Femenino" }, role = Role.RadioButton), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Female, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                            RadioButton(selected = genero=="Femenino", onClick = null)
                            Text("Femenino")
                        }
                    }
                }
            }
            
            // Grado de estudios
            Card(shape = AppShapes.large) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("MÃXIMO GRADO DE ESTUDIOS *", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    gradosEstudios.forEach { grado ->
                        Row(modifier = Modifier.fillMaxWidth().selectable(selected = gradoEstudios==grado, onClick = { gradoEstudios=grado }, role = Role.RadioButton), verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = gradoEstudios==grado, onClick = null)
                            Text(grado)
                        }
                    }
                }
            }
            
            // Edad
            Card(shape = AppShapes.large) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("EDAD *", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("Edad seleccionada: ${edad.toInt()} aÃ±os", style = MaterialTheme.typography.bodyLarge)
                    Slider(value = edad, onValueChange = { edad = it }, valueRange = 1f..100f, steps = 98)
                }
            }
            
            // Fecha nacimiento
            Card(shape = AppShapes.large) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("FECHA DE NACIMIENTO *", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Button(onClick = { showDatePicker = true }) {
                        Icon(Icons.Default.DateRange, null)
                        Spacer(Modifier.width(4.dp))
                        Text(if (fechaNacimientoStr.isEmpty()) "Seleccionar fecha" else fechaNacimientoStr)
                    }
                    Text("Debe coincidir con edad y no ser futura", style = MaterialTheme.typography.bodySmall)
                }
            }
            
            if (showDatePicker) {
                DatePickerDialog(
                    onDismissRequest = { showDatePicker = false },
                    confirmButton = {
                        TextButton(onClick = {
                            datePickerState.selectedDateMillis.let { millis ->
                                // Ajustar por zona horaria UTC para evitar desfase de dÃ­a
                                val calendar = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC"))
                                calendar.timeInMillis = millis
                                val localCalendar = java.util.Calendar.getInstance()
                                localCalendar.set(java.util.Calendar.YEAR, calendar.get(java.util.Calendar.YEAR))
                                localCalendar.set(java.util.Calendar.MONTH, calendar.get(java.util.Calendar.MONTH))
                                localCalendar.set(java.util.Calendar.DAY_OF_MONTH, calendar.get(java.util.Calendar.DAY_OF_MONTH))
                                localCalendar.set(java.util.Calendar.HOUR_OF_DAY, 0)
                                localCalendar.set(java.util.Calendar.MINUTE, 0)
                                localCalendar.set(java.util.Calendar.SECOND, 0)
                                localCalendar.set(java.util.Calendar.MILLISECOND, 0)
                                fechaNacimientoMillis = localCalendar.timeInMillis
                                val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                                fechaNacimientoStr = sdf.format(localCalendar.time)
                            }
                            showDatePicker = false
                        }) { Text("Aceptar") }
                    },
                    dismissButton = {
                        TextButton(onClick = { showDatePicker = false }) { Text("Cancelar") }
                    }
                ) {
                    DatePicker(state = datePickerState)
                }
            }
            
            // EstaciÃ³n
            Card(shape = AppShapes.large) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("ESTACIÃ“N PREFERIDA DEL AÃ‘O *", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        estaciones.forEach { estacion ->
                            FilterChip(
                                selected = estacionSeleccionada == estacion,
                                onClick = { estacionSeleccionada = estacion },
                                label = { Text(estacion) }
                            )
                        }
                    }
                }
            }
            
            // Campos automÃ¡ticos
            Card(shape = AppShapes.large) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("CAMPOS AUTOMÃTICOS (No modificables)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    OutlinedTextField(value = latitud.toString(), onValueChange = {}, label = { Text("Latitud") }, enabled = false, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = longitud.toString(), onValueChange = {}, label = { Text("Longitud") }, enabled = false, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = altitud.toString(), onValueChange = {}, label = { Text("Altitud del nivel del mar") }, enabled = false, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = localidad, onValueChange = {}, label = { Text("Localidad") }, enabled = false, modifier = Modifier.fillMaxWidth())
                    val fechaHoy = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
                    val horaHoy = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
                    OutlinedTextField(value = fechaHoy, onValueChange = {}, label = { Text("Fecha en que se guardÃ³") }, enabled = false, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = horaHoy, onValueChange = {}, label = { Text("Hora en que se guardÃ³") }, enabled = false, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = "activo", onValueChange = {}, label = { Text("Estado") }, enabled = false, modifier = Modifier.fillMaxWidth())
                }
            }
            
            Button(
                onClick = {
                    if (!validarTodo()) return@Button
                    if (fotoUri == null) return@Button
                    guardando = true
                    scope.launch {
                        // ExplicaciÃ³n: subir foto a Supabase Storage
                        val fotoUrlSubida = repository.subirFoto(context, fotoUri!!, bucketName = "fotos-personas", isPublic = true)
                    if (fotoUrlSubida == null) {
                        guardando = false
                        scope.launch {
                            snackbarHostState.showSnackbar("Error al subir la fotografÃ­a")
                        }
                        onGuardarError()
                        return@launch
                    }
                    val fechaHoy = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
                    val horaHoy = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
                    val persona = Persona(
                        fotoUrl = fotoUrlSubida,
                        nombres = nombres,
                        primerApellido = primerApellido,
                        segundoApellido = segundoApellido,
                        hobbies = hobbiesSeleccionados.toList(),
                        estadoCivil = estadoCivil,
                        genero = genero,
                        maxGradoEstudios = gradoEstudios,
                        edad = edad.toInt(),
                        fechaNacimiento = fechaNacimientoStr,
                        estacionPreferida = estacionSeleccionada,
                        latitud = latitud,
                        longitud = longitud,
                        altitud = altitud,
                        localidad = if (localidad == "Obteniendo...") "Sin localidad" else localidad,
                        fechaGuardado = fechaHoy,
                        horaGuardado = horaHoy,
                        estado = "activo"
                    )
                    val guardado = repository.guardarPersona(persona)
                    guardando = false
                    if (guardado) onGuardarExitoso() else {
                        scope.launch {
                            snackbarHostState.showSnackbar("Error al guardar en base de datos")
                        }
                        onGuardarError()
                    }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !guardando,
                shape = AppShapes.medium
            ) {
                if (guardando) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), color = MaterialTheme.colorScheme.onPrimary)
                    Spacer(Modifier.width(8.dp))
                }
                Text(if (guardando) "Guardando..." else "GUARDAR REGISTRO")
            }
        }
    }
}

private fun obtenerUbicacion(context: Context, onLocationReceived: (Double,Double,Double,String) -> Unit) {
    val fused = LocationServices.getFusedLocationProviderClient(context)
    if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
        onLocationReceived(0.0,0.0,0.0,"Sin permisos"); return
    }
    val token = CancellationTokenSource()
    fused.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, token.token)
        .addOnSuccessListener { loc: Location ->
            if (loc == null) { onLocationReceived(0.0,0.0,0.0,"No se pudo obtener ubicaciÃ³n"); return@addOnSuccessListener }
            val geocoder = Geocoder(context, Locale.getDefault())
            val localidadNombre = try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                geocoder.getFromLocation(loc.latitude, loc.longitude, 1) { addrs ->
                    val result = if (addrs.isNotEmpty()) {
                        val a = addrs[0]
                        a.locality : a.subLocality : a.adminArea : a.featureName : ("Ubicacin ms prxima: " + (a.thoroughfare : "Desconocida"))
                    } else {
                        "Sin localidad - UbicaciÃ³n mÃ¡s prÃ³xima"
                    }
                    onLocationReceived(loc.latitude, loc.longitude, loc.altitude, result)
                }
                "Obteniendo localidad..."
            } else {
                    @Suppress("DEPRECATION")
                    val addrs = geocoder.getFromLocation(loc.latitude, loc.longitude, 1)
                    if (!addrs.isNullOrEmpty()) {
                        val a = addrs[0]
                        a.locality : a.subLocality : a.adminArea : a.featureName : ("Ubicacin ms prxima: " + (a.thoroughfare : "Desconocida"))
                    } else "Sin localidad - UbicaciÃ³n mÃ¡s prÃ³xima"
                }
            } catch (e: Exception) { "Error al obtener localidad" }
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
                onLocationReceived(loc.latitude, loc.longitude, loc.altitude, localidadNombre)
            } else {
                // For API 33+, callback will be called in geocoder
                // but we already called it above in callback
            }
        }
        .addOnFailureListener { onLocationReceived(0.0,0.0,0.0,"Error al obtener ubicaciÃ³n") }
}

