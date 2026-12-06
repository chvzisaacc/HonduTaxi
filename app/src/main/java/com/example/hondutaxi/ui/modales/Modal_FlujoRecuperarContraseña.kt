package com.example.hondutaxi.ui.modales

import android.os.Handler
import android.os.Looper
import android.util.Log
import android.util.Patterns
import android.widget.Toast
import androidx.collection.orderedScatterSetOf
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import com.google.firebase.firestore.FirebaseFirestore
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale

private enum class PasoRecuperacion{
    CORREO,
    CODIGO,
    ACTUALIZAR_CLAVE
}

@Composable
fun FlujoRecuperarContrasenaModal(
    onDismiss: () -> Unit,
    onContrasenaActualizada: () -> Unit = {}
){
    val context = LocalContext.current
    val esPreview = LocalInspectionMode.current

    val db = remember(esPreview) {
        if(esPreview) null else FirebaseFirestore.getInstance()
    }

    var pasoActual by remember {mutableStateOf(PasoRecuperacion.CORREO)}
    var correoGuardado by remember {mutableStateOf("")}
    var nombreGuardao by remember { mutableStateOf("")}
    var documentoId by remember {mutableStateOf("")}
    var codigoGenerado by remember {mutableStateOf("")}
    var cargando by remember {mutableStateOf(false)}

    fun enviarCorreoEmailJS(
        correoDestino: String,
        nombreConductor: String,
        codigo: String,
        onResultado: (Boolean) -> Unit
    ){
        Thread{
            try{
                val url = URL("https://api.emailjs.com/api/v1.0/email/send")
                val conn = url.openConnection() as HttpURLConnection
                conn.requestMethod = "POST"
                conn.setRequestProperty("Content-Type", "application/json")
                conn.doOutput = true

                val jsonBody = """
                    {
                      "service_id":"service_oh6tr9v",
                      "template_id": "template_c0ostbo",
                      "user_id": "O6x2Xz8OTJdNpUj6F",
                      "template_params":{
                        "to_email": "$correoDestino",
                        "to_name": "$nombreConductor",
                        "codigo": "$codigo"
                      }
                    }
                """.trimIndent()
                conn.outputStream.use { os ->
                os.write(jsonBody.toByteArray(Charsets.UTF_8))
                }
                val exitoso = conn.responseCode in 200..299
                Handler(Looper.getMainLooper()).post {
                    onResultado(exitoso)
                }
            }catch (e: Exception){
                Log.e("EMAILJS", "Error enviando correo", e)
                Handler(Looper.getMainLooper()).post {
                    onResultado(false)
                }
            }
        }.start()
    }

    fun generarYEnviarCodigo(correo: String, nombre: String, docId: String){
        val nuevoCodigo = (100000..999999).random().toString()
        codigoGenerado = nuevoCodigo
        cargando = true

        db?.collection("taxistas")?.document(docId)
            ?.update("codigoRecuperacion", nuevoCodigo)
            ?.addOnSuccessListener {
                enviarCorreoEmailJS(
                    correoDestino = correo,
                    nombreConductor = nombre.ifBlank { "Conductor" },
                    codigo = nuevoCodigo
                ){
                    enviado ->
                    cargando = false
                    if(enviado) {
                        pasoActual = PasoRecuperacion.CODIGO
                    }else{
                        Toast.makeText(
                            context,
                            "Error al enviar el correo",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
            ?.addOnFailureListener{
                e ->
                cargando = false
                Toast.makeText(
                    context,
                    "Error al guardar el código",
                    Toast.LENGTH_SHORT
                ).show()
            }

    }
    when (pasoActual) {
        PasoRecuperacion.CORREO -> {
            OlvidasteContrasenaModal(
                enviando = cargando,
                onDismiss = onDismiss,
                onVolverLogin = onDismiss,
                onEnviar = { correoIngresado ->
                    val correoLimpio = correoIngresado.trim().lowercase(Locale.ROOT)

                    if (!Patterns.EMAIL_ADDRESS.matcher(correoLimpio).matches()) {
                        Toast.makeText(context, "Ingrese un correo válido", Toast.LENGTH_SHORT)
                            .show()
                        return@OlvidasteContrasenaModal
                    }

                    if (db == null) return@OlvidasteContrasenaModal

                    cargando = true
                    db.collection("taxistas")
                        .whereEqualTo("correo", correoLimpio)
                        .limit(1)
                        .get()
                        .addOnSuccessListener { resultado ->
                            if (resultado.isEmpty) {
                                cargando = false
                                Toast.makeText(
                                    context, "No existe ninguna cuenta con ese correo",
                                    Toast.LENGTH_SHORT
                                ).show()
                            } else {
                                val doc = resultado.documents.first()
                                documentoId = doc.id
                                correoGuardado = correoLimpio
                                nombreGuardao = doc.getString("nombre") ?: "Conductor"
                                generarYEnviarCodigo(correoLimpio, nombreGuardao, doc.id)
                            }
                        }
                        .addOnFailureListener { e ->
                            cargando = false
                            Toast.makeText(
                                context,
                                "Error de conexión: ${e.message}",
                                Toast.LENGTH_SHORT
                            ).show()
                        }

                }
            )
        }
    PasoRecuperacion.CODIGO -> {
        IngresaCodigoModal(
            onDismiss = onDismiss,
            onCambiarCorreo = {
                pasoActual = PasoRecuperacion.CORREO
            },
            onReenviar = {
                if(!cargando && correoGuardado.isNotBlank() && documentoId.isNotBlank()){
                    generarYEnviarCodigo(correoGuardado,nombreGuardao,documentoId)
                }
            },
            onVerificar = {
                codigoIngresado ->
                if(codigoIngresado == codigoGenerado && codigoGenerado.isNotBlank()){
                    pasoActual = PasoRecuperacion.ACTUALIZAR_CLAVE
                }else{
                    Toast.makeText(
                        context,
                        "Código incorrecto. Verifica e intenta de nuevo",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        )
    }
        PasoRecuperacion.ACTUALIZAR_CLAVE -> {
            ActualizaContrasenaModal(
                guardando = cargando,
                onDismiss = onDismiss,
                onActualizar = {
                    nuevaClave ->
                    if(db == null || documentoId.isBlank()) return@ActualizaContrasenaModal
                    cargando = true

                    val actualizaciones = mapOf(
                        "clave" to nuevaClave.trim(),
                        "codigoRecuperacion" to ""
                    )

                    db.collection("taxistas").document(documentoId)
                        .update(actualizaciones)
                        .addOnSuccessListener {
                            cargando = false
                            Toast.makeText(
                                context,
                                "Contraseña actualizada correctamente",
                                Toast.LENGTH_SHORT
                            ).show()
                            onContrasenaActualizada()
                            onDismiss()
                        }
                        .addOnFailureListener { e ->
                            cargando = false
                            Toast.makeText(
                                context,
                                "Error al actualizar: ${e.message}",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                }
            )
        }
    }
}