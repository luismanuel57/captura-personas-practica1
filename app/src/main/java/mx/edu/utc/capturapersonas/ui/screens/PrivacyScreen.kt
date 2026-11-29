package mx.edu.utc.capturapersonas.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun PrivacyScreen() {
    val context = LocalContext.current
    val scroll = rememberScrollState()
    val contactEmail = "privacidad@utc.mx"

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(scroll).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Aviso de Privacidad", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(
            "Esta app captura datos personales solo para registrar información de personas con fines académicos/operativos autorizados.",
            style = MaterialTheme.typography.bodyMedium
        )

        PrivacyCard(
            title = "Datos que se recopilan",
            body = "Fotografía, nombre, apellidos, edad, fecha de nacimiento, género, estado civil, grado de estudios, hobbies, estación preferida, ubicación (latitud, longitud, altitud, localidad), fecha y hora de registro."
        )
        PrivacyCard(
            title = "Uso y base de consentimiento",
            body = "Los datos se usan para crear y consultar registros dentro de la aplicación. Antes de capturar o enviar datos, la app solicita consentimiento explícito. Puedes negar el consentimiento y no se enviará información."
        )
        PrivacyCard(
            title = "Compartición y terceros",
            body = "Los datos se almacenan en Supabase (base de datos y almacenamiento de imágenes) como proveedor de infraestructura. No se venden datos personales ni se comparten con fines publicitarios."
        )
        PrivacyCard(
            title = "Seguridad",
            body = "La transmisión se realiza por HTTPS/TLS mediante los endpoints de Supabase. Se recomienda usar credenciales de proyecto seguras y no publicar llaves privadas."
        )
        PrivacyCard(
            title = "Retención y eliminación",
            body = "Los datos se conservan mientras sean necesarios para la finalidad indicada. Puedes solicitar la eliminación de un registro desde la pantalla de Registros o solicitar la eliminación completa por correo."
        )

        Button(
            onClick = {
                val intent = Intent(Intent.ACTION_SENDTO).apply {
                    data = Uri.parse("mailto:$contactEmail")
                    putExtra(Intent.EXTRA_SUBJECT, "Solicitud de eliminación de datos - Captura de Personas")
                    putExtra(
                        Intent.EXTRA_TEXT,
                        "Solicito la eliminación de mis datos registrados en la app Captura de Personas.\n\nDetalle del registro:\n"
                    )
                }
                context.startActivity(intent)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Solicitar eliminación por correo")
        }

        OutlinedButton(
            onClick = {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://supabase.com/privacy"))
                context.startActivity(intent)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Ver política de privacidad de Supabase")
        }

        Spacer(Modifier.height(8.dp))
        Text("Contacto: $contactEmail", style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun PrivacyCard(title: String, body: String) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(body, style = MaterialTheme.typography.bodyMedium)
        }
    }
}