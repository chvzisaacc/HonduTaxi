package com.example.hondutaxi.ui.screens

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Address
import android.location.Location
import android.location.LocationManager
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import com.example.hondutaxi.ui.theme.Paleta
import com.example.hondutaxi.utils.ZonaRegistrada
import com.example.hondutaxi.utils.buscarZonaDestino
import com.example.hondutaxi.utils.departamentoDeDireccion
import com.example.hondutaxi.utils.obtenerDireccion
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume

private enum class FaseFinalizacion {
    DETECTANDO,
    LISTO,
    SIN_UBICACION,
    GUARDANDO,
    ERROR
}

@Suppress("MissingPermission")
private suspend fun obtenerPuntoActual(cliente: FusedLocationProviderClient): Location? =
    withTimeoutOrNull(12_000) {
        suspendCancellableCoroutine<Location?> { continuacion ->
            try {
                cliente.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
                    .addOnCompleteListener { tarea ->
                        if (continuacion.isActive) {
                            continuacion.resume(if (tarea.isSuccessful) tarea.result else null)
                        }
                    }
            } catch (e: SecurityException) {
                if (continuacion.isActive) continuacion.resume(null)
            }
        }
    }

private suspend fun cargarZonasDelDepartamento(
    db: FirebaseFirestore,
    departamento: String
): List<ZonaRegistrada> = suspendCancellableCoroutine<List<ZonaRegistrada>> { continuacion ->
    db.collection("zonas")
        .whereEqualTo("departamento", departamento)
        .get()
        .addOnSuccessListener { resultado ->
            val zonas = resultado.documents
                .filter { it.getBoolean("activa") ?: true }
                .map {
                    ZonaRegistrada(
                        nombre = it.getString("nombre").orEmpty(),
                        latitud = it.getDouble("latitud"),
                        longitud = it.getDouble("longitud"),
                        radio = it.getDouble("radio")
                    )
                }
            if (continuacion.isActive) continuacion.resume(zonas)
        }
        .addOnFailureListener {
            if (continuacion.isActive) continuacion.resume(emptyList())
        }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Screen_FinalizarCarrera(
    carrera: CarreraActiva,
    onCerrar: () -> Unit,
    onFinalizada: (Double) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val db = remember { FirebaseFirestore.getInstance() }
    val cliente = remember(context) { LocationServices.getFusedLocationProviderClient(context) }
    val administrador = remember(context) {
        context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    }

    var fase by remember { mutableStateOf(FaseFinalizacion.DETECTANDO) }
    var ubicacion by remember { mutableStateOf<Location?>(null) }
    var direccion by remember { mutableStateOf<Address?>(null) }
    var departamento by remember { mutableStateOf("") }
    var zona by remember { mutableStateOf("") }
    var mensajeError by remember { mutableStateOf("") }
    var intento by remember { mutableIntStateOf(0) }
    var temporizador by remember { mutableStateOf<Job?>(null) }

    fun tienePermiso(): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
                PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
                PackageManager.PERMISSION_GRANTED

    val solicitarPermiso = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        intento++
    }

    val ajustesUbicacion = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        intento++
    }

    LaunchedEffect(Unit) {
        if (!tienePermiso()) {
            solicitarPermiso.launch(
                arrayOf(
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                    Manifest.permission.ACCESS_FINE_LOCATION
                )
            )
        }
    }

    LaunchedEffect(intento) {
        fase = FaseFinalizacion.DETECTANDO
        ubicacion = null
        direccion = null
        mensajeError = ""

        if (!tienePermiso() || !LocationManagerCompat.isLocationEnabled(administrador)) {
            fase = FaseFinalizacion.SIN_UBICACION
            return@LaunchedEffect
        }

        val punto = obtenerPuntoActual(cliente)
        if (punto == null) {
            fase = FaseFinalizacion.SIN_UBICACION
            return@LaunchedEffect
        }

        val encontrada = obtenerDireccion(context, punto.latitude, punto.longitude)
        val respaldo = carrera.departamentoOrigen
        val departamentoDetectado = departamentoDeDireccion(encontrada, respaldo)
        val zonas = if (departamentoDetectado.isBlank()) {
            emptyList()
        } else {
            cargarZonasDelDepartamento(db, departamentoDetectado)
        }
        val zonaDetectada = buscarZonaDestino(zonas, punto.latitude, punto.longitude, encontrada)

        ubicacion = punto
        direccion = encontrada
        departamento = departamentoDetectado
        zona = zonaDetectada?.nombre
            ?: encontrada?.subLocality?.takeIf { it.isNotBlank() }
                    ?: "No identificado"
        fase = FaseFinalizacion.LISTO
    }

    fun reintentarUbicacion() {
        when {
            !tienePermiso() -> solicitarPermiso.launch(
                arrayOf(
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                    Manifest.permission.ACCESS_FINE_LOCATION
                )
            )

            !LocationManagerCompat.isLocationEnabled(administrador) ->
                ajustesUbicacion.launch(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS))

            else -> intento++
        }
    }

    fun confirmarFinalizacion() {
        val punto = ubicacion ?: return
        fase = FaseFinalizacion.GUARDANDO

        val resultado = FloatArray(1)
        Location.distanceBetween(
            carrera.latitudAbordaje,
            carrera.longitudAbordaje,
            punto.latitude,
            punto.longitude,
            resultado
        )
        val kilometros = Math.round(resultado[0] / 1000.0 * 100.0) / 100.0
        val encontrada = direccion

        val datos = mapOf<String, Any>(
            "estado" to "finalizada",
            "finViaje" to Timestamp.now(),
            "latitudBajada" to punto.latitude,
            "longitudBajada" to punto.longitude,
            "precisionFin" to punto.accuracy.toDouble(),
            "barrioDestino" to zona,
            "ciudadDestino" to (encontrada?.locality?.takeIf { it.isNotBlank() } ?: "No identificado"),
            "departamentoDestino" to departamento.ifBlank { "No identificado" },
            "paisDestino" to (encontrada?.countryName?.takeIf { it.isNotBlank() } ?: "Honduras"),
            "lugarBajada" to (encontrada?.getAddressLine(0)?.takeIf { it.isNotBlank() }
                ?: "$zona, $departamento, Honduras"),
            "distanciaRecorrida" to kilometros
        )

        temporizador?.cancel()
        temporizador = scope.launch {
            delay(15_000)
            if (fase == FaseFinalizacion.GUARDANDO) {
                mensajeError = "No se pudo finalizar. Revisa tu conexión e intenta de nuevo."
                fase = FaseFinalizacion.ERROR
            }
        }

        db.collection("viajes").document(carrera.id).update(datos)
            .addOnSuccessListener {
                temporizador?.cancel()
                onFinalizada(kilometros)
            }
            .addOnFailureListener {
                temporizador?.cancel()
                mensajeError = "No se pudo finalizar. Revisa tu conexión e intenta de nuevo."
                fase = FaseFinalizacion.ERROR
            }
    }

    val detectando = fase == FaseFinalizacion.DETECTANDO
    val guardando = fase == FaseFinalizacion.GUARDANDO
    val sinUbicacion = fase == FaseFinalizacion.SIN_UBICACION

    val textoDepartamento = when {
        detectando -> "Detectando..."
        sinUbicacion -> "No disponible"
        else -> departamento.ifBlank { "No identificado" }
    }
    val textoZona = when {
        detectando -> "Detectando..."
        sinUbicacion -> "Ubicación no disponible"
        else -> zona
    }
    val ayuda = if (sinUbicacion) {
        "Activa tu ubicación para detectar la zona de bajada"
    } else {
        "Zona detectada automáticamente con tu GPS"
    }

    ModalBottomSheet(
        onDismissRequest = { if (!guardando) onCerrar() },
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Paleta.Tarjeta
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Finalizar carrera",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = Paleta.Texto,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onCerrar, enabled = !guardando) {
                    Icon(Icons.Filled.Close, contentDescription = "Cerrar")
                }
            }

            Text(
                text = "Abordaje: ${carrera.barrioOrigen.ifBlank { "Sin identificar" }} · Inicio ${formatearHoraActiva(carrera.inicioViaje)}",
                color = Paleta.TextoSuave,
                fontSize = 12.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            EtiquetaCampo("Departamento detectado")
            CampoBloqueado(textoDepartamento, detectando)

            Spacer(modifier = Modifier.height(14.dp))

            EtiquetaCampo("Zona de bajada · Automática")
            CampoBloqueado(textoZona, detectando)

            if (sinUbicacion) {
                Spacer(modifier = Modifier.height(12.dp))
                CajaAviso(
                    mensaje = "No pudimos obtener tu ubicación.\nActiva el GPS para finalizar",
                    textoBoton = "Reintentar",
                    alPulsar = { reintentarUbicacion() }
                )
            }

            if (fase == FaseFinalizacion.ERROR) {
                Spacer(modifier = Modifier.height(12.dp))
                CajaAviso(
                    mensaje = mensajeError,
                    textoBoton = "Reintentar",
                    alPulsar = { confirmarFinalizacion() }
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(text = ayuda, color = Paleta.TextoSuave, fontSize = 11.sp)

            Spacer(modifier = Modifier.height(14.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(
                    onClick = onCerrar,
                    enabled = !guardando,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Paleta.Borde),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Text("Cancelar", color = Paleta.Texto)
                }

                Button(
                    onClick = { confirmarFinalizacion() },
                    enabled = fase == FaseFinalizacion.LISTO || fase == FaseFinalizacion.ERROR || guardando,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Paleta.Amarillo,
                        contentColor = Paleta.Texto,
                        disabledContainerColor = if (guardando) Paleta.Amarillo else Paleta.Deshabilitado,
                        disabledContentColor = if (guardando) Paleta.Texto else Paleta.TextoDeshabilitado
                    ),
                    modifier = Modifier
                        .weight(1.6f)
                        .height(48.dp)
                ) {
                    if (guardando) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = Paleta.Texto,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Finalizando...", fontWeight = FontWeight.Bold)
                    } else {
                        Text("Confirmar finalización", fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Se guardará tu ubicación actual y la distancia recorrida",
                color = Paleta.TextoSuave,
                fontSize = 11.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun EtiquetaCampo(texto: String) {
    Text(
        text = texto,
        fontSize = 12.sp,
        fontWeight = FontWeight.Medium,
        color = Paleta.Texto
    )
    Spacer(modifier = Modifier.height(6.dp))
}

@Composable
private fun CampoBloqueado(texto: String, cargando: Boolean) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = Paleta.Fondo,
        border = BorderStroke(1.dp, Paleta.Borde),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (cargando) {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    color = Paleta.Amarillo,
                    strokeWidth = 2.dp
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(text = texto, color = Paleta.Texto, modifier = Modifier.weight(1f))
            Icon(
                imageVector = Icons.Filled.Lock,
                contentDescription = null,
                tint = Paleta.TextoSuave,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun CajaAviso(mensaje: String, textoBoton: String, alPulsar: () -> Unit) {
    Surface(
        color = Paleta.RojoFondo,
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Icon(
                    imageVector = Icons.Filled.Warning,
                    contentDescription = null,
                    tint = Paleta.Rojo,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = mensaje,
                    color = Paleta.Rojo,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = alPulsar,
                border = BorderStroke(1.dp, Paleta.Rojo),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.height(34.dp)
            ) {
                Text(textoBoton, color = Paleta.Rojo, fontSize = 12.sp)
            }
        }
    }
}
