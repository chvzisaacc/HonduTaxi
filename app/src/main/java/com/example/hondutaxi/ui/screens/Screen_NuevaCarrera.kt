package com.example.hondutaxi.ui.screens

import android.Manifest
import android.annotation.SuppressLint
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
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Snackbar
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import com.example.hondutaxi.ui.theme.Amarillo
import com.example.hondutaxi.ui.theme.AzulElectrico
import com.example.hondutaxi.ui.theme.Blanco
import com.example.hondutaxi.ui.theme.Gris
import com.example.hondutaxi.ui.theme.GrisClaro
import com.example.hondutaxi.ui.theme.Negro
import com.example.hondutaxi.utils.obtenerDireccion
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import java.text.DateFormat
import java.util.Date
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Alignment
import com.example.hondutaxi.ui.componente.BarraInferior
import com.example.hondutaxi.ui.componente.Pestana

@Composable
fun Screen_NuevaCarrera(
    modifier: Modifier = Modifier,
    uidTaxista: String? = null,
    placa: String? = null,
    carrerasActivas: Int = 0,
    alAbrirActivas: (() -> Unit)? = null,
    onCambiarPestana: (Pestana) -> Unit ={}
) {
    val context = LocalContext.current
    val administrador = remember(context) {
        context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    }
    val cliente = remember(context) {
        LocationServices.getFusedLocationProviderClient(context)
    }

    var ubicacion by remember { mutableStateOf<Location?>(null) }
    var direccion by remember { mutableStateOf<Address?>(null) }
    var buscandoGps by remember { mutableStateOf(false) }
    var buscandoDireccion by remember { mutableStateOf(false) }
    var requiereActivacion by remember { mutableStateOf(false) }
    var mensajeGps by remember { mutableStateOf("Ubicación pendiente") }
    var horaInicio by remember { mutableStateOf<Date?>(null) }
    var guardando by remember { mutableStateOf(false) }
    var errorGuardado by remember { mutableStateOf<String?>(null) }
    var avisoCarrera by remember { mutableStateOf<String?>(null) }

    val sesionValida = !uidTaxista.isNullOrBlank() && !placa.isNullOrBlank()
    val hora = horaInicio?.let {
        DateFormat.getTimeInstance(DateFormat.SHORT).format(it)
    } ?: "Pendiente"

    fun tienePermiso(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
    }

    @SuppressLint("MissingPermission")
    fun actualizarUbicacion() {
        if (buscandoGps) return

        ubicacion = null
        direccion = null
        buscandoDireccion = false

        if (!tienePermiso()) {
            requiereActivacion = true
            mensajeGps = "Permiso de ubicación pendiente"
            return
        }

        if (!LocationManagerCompat.isLocationEnabled(administrador)) {
            requiereActivacion = true
            mensajeGps = "Ubicación del dispositivo desactivada"
            return
        }

        requiereActivacion = false
        buscandoGps = true
        mensajeGps = "Obteniendo ubicación…"

        cliente.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
            .addOnCompleteListener { tarea ->
                buscandoGps = false
                val punto = if (tarea.isSuccessful) tarea.result else null

                if (punto == null) {
                    mensajeGps = "No se pudo obtener la ubicación. Volvé a intentar."
                } else {
                    buscandoDireccion = true
                    ubicacion = punto
                    mensajeGps = "Ubicación capturada"
                }
            }
    }

    val solicitarPermiso = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        actualizarUbicacion()
    }

    val ajustesUbicacion = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        actualizarUbicacion()
    }

    LaunchedEffect(Unit) {
        actualizarUbicacion()
    }

    LaunchedEffect(ubicacion) {
        val punto = ubicacion ?: return@LaunchedEffect
        direccion = obtenerDireccion(context, punto.latitude, punto.longitude)
        buscandoDireccion = false
    }

    val barrio = direccion?.subLocality?.takeIf { it.isNotBlank() }

    val departamento = when {
        buscandoGps -> "Esperando ubicación…"
        buscandoDireccion -> "Obteniendo dirección…"
        else -> direccion?.adminArea?.takeIf { it.isNotBlank() } ?: "No disponible"
    }

    val zona = when {
        buscandoGps -> "Esperando ubicación…"
        buscandoDireccion -> "Identificando zona…"
        ubicacion == null -> "Ubicación no disponible"
        else -> barrio ?: "Dirección no disponible"
    }

    val ayudaZona = when {
        buscandoGps -> "La zona se buscará al captar la ubicación."
        buscandoDireccion -> "Buscando una dirección para estas coordenadas."
        ubicacion == null -> "Activá la ubicación y concedé el permiso para continuar."
        barrio == null -> "Las coordenadas del abordaje están disponibles."
        else -> "Zona detectada automáticamente."
    }

    val errorGps = MaterialTheme.colorScheme.error
    val fondoGps = if (requiereActivacion) {
        MaterialTheme.colorScheme.errorContainer
    } else {
        Blanco
    }

    val textoGps = if (requiereActivacion) {
        MaterialTheme.colorScheme.onErrorContainer
    } else {
        Gris
    }

    val puedeActualizar = !buscandoGps && !buscandoDireccion &&
            !guardando && avisoCarrera == null

    val alTocarUbicacion: () -> Unit = {
        when {
            !tienePermiso() -> solicitarPermiso.launch(
                arrayOf(
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                    Manifest.permission.ACCESS_FINE_LOCATION
                )
            )

            !LocationManagerCompat.isLocationEnabled(administrador) ->
                ajustesUbicacion.launch(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS))

            else -> actualizarUbicacion()
        }
    }
    Scaffold(
        modifier = Modifier,
        containerColor = GrisClaro,
        bottomBar = {
            BarraInferior(
                pestanaActual = Pestana.NUEVA_CARRERA,
                carrerasActivas = carrerasActivas,
                onSeleccionar = { seleccionada ->
                    if (seleccionada != Pestana.NUEVA_CARRERA) {
                        onCambiarPestana(seleccionada)
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(GrisClaro)
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Nueva carrera",
                    style = MaterialTheme.typography.headlineSmall,
                    color = Negro,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Registrá el abordaje de tu pasajero",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Gris
                )
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = fondoGps),
                border = if (requiereActivacion) BorderStroke(1.dp, errorGps) else null
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .background(
                                    color = if (requiereActivacion) errorGps else Negro,
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .padding(horizontal = 9.dp, vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (requiereActivacion) "!" else "GPS",
                                color = if (requiereActivacion) {
                                    MaterialTheme.colorScheme.onError
                                } else {
                                    Amarillo
                                },
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Ubicación actual (GPS)",
                                color = if (requiereActivacion) textoGps else Negro,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (buscandoGps) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(14.dp),
                                        strokeWidth = 2.dp,
                                        color = AzulElectrico
                                    )
                                }

                                Text(
                                    text = mensajeGps,
                                    color = textoGps,
                                    fontSize = 12.sp
                                )
                            }

                            ubicacion?.let { punto ->
                                Text(
                                    text = "${punto.latitude}, ${punto.longitude}",
                                    color = Gris,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }

                    if (requiereActivacion) {
                        Button(
                            onClick = alTocarUbicacion,
                            enabled = puedeActualizar,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Blanco,
                                contentColor = Negro
                            )
                        ) {
                            Text("Activar ubicación")
                        }
                    } else {
                        TextButton(
                            onClick = alTocarUbicacion,
                            enabled = puedeActualizar,
                            colors = ButtonDefaults.textButtonColors(
                                contentColor = AzulElectrico
                            )
                        ) {
                            Text("Actualizar ubicación")
                        }
                    }
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Blanco)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CampoNuevaCarrera("Departamento detectado", departamento)

                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        CampoNuevaCarrera("Zona de abordaje · Automática", zona)
                        Text(ayudaZona, color = Gris, fontSize = 11.sp)
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        CampoNuevaCarrera("Hora de inicio", hora)
                        Text("Se registra al iniciar.", color = Gris, fontSize = 11.sp)
                    }
                }
            }

            Button(
                enabled = sesionValida && ubicacion != null && !buscandoGps &&
                        !buscandoDireccion && !guardando && avisoCarrera == null,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Amarillo,
                    contentColor = Negro,
                    disabledContainerColor = Gris.copy(alpha = 0.12f),
                    disabledContentColor = Gris
                ),
                onClick = {
                    if (guardando || avisoCarrera != null) return@Button

                    val punto = ubicacion ?: return@Button
                    val conductor = uidTaxista?.takeIf { it.isNotBlank() } ?: return@Button
                    val placaActual = placa?.takeIf { it.isNotBlank() } ?: return@Button

                    if (!tienePermiso() ||
                        !LocationManagerCompat.isLocationEnabled(administrador)
                    ) {
                        actualizarUbicacion()
                        return@Button
                    }

                    val inicio = Timestamp.now()
                    val direccionActual = direccion
                    val barrioActual = direccionActual?.subLocality?.takeIf { it.isNotBlank() }

                    horaInicio = inicio.toDate()
                    errorGuardado = null
                    guardando = true

                    guardarNuevaCarrera(
                        uidTaxista = conductor,
                        placa = placaActual,
                        ubicacion = punto,
                        inicio = inicio,
                        direccion = direccionActual,
                        alGuardar = {
                            guardando = false
                            avisoCarrera = if (barrioActual == null) {
                                "Carrera iniciada"
                            } else {
                                "Carrera iniciada en $barrioActual"
                            }
                        },
                        alFallar = {
                            guardando = false
                            horaInicio = null
                            errorGuardado = "No se pudo guardar la carrera. Volvé a intentar."
                        }
                    )
                }
            ) {
                Text(
                    text = if (guardando) "Guardando…" else "Iniciar carrera",
                    fontWeight = FontWeight.SemiBold
                )
            }

            Text(
                text = if (sesionValida) {
                    "Podés tener varias carreras activas al mismo tiempo."
                } else {
                    "Iniciá sesión para registrar una carrera."
                },
                modifier = Modifier.align(Alignment.CenterHorizontally),
                color = Gris,
                fontSize = 11.sp
            )

            errorGuardado?.let { mensaje ->
                Text(mensaje, color = errorGps, fontSize = 12.sp)
            }

            avisoCarrera?.let { mensaje ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = Negro,
                    contentColor = Blanco
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = mensaje,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (alAbrirActivas != null) {
                                OutlinedButton(
                                    onClick = {
                                        avisoCarrera = null
                                        horaInicio = null
                                        actualizarUbicacion()
                                    },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, Gris),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Blanco)
                                ) {
                                    Text(text = "Cerrar", fontSize = 12.sp)
                                }
                                Button(
                                    onClick = {
                                        avisoCarrera = null
                                        horaInicio = null
                                        alAbrirActivas()
                                    },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Amarillo,
                                        contentColor = Negro
                                    )
                                ) {
                                    Text(
                                        "Ver activas",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            } else {
                                Button(
                                    onClick = {
                                        avisoCarrera = null
                                        horaInicio = null
                                        actualizarUbicacion()
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Amarillo,
                                        contentColor = Negro
                                    )
                                ) {
                                    Text(
                                        "Otra carrera",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CampoNuevaCarrera(etiqueta: String, valor: String) {
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(
            text = etiqueta,
            color = Negro,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 40.dp),
            shape = RoundedCornerShape(10.dp),
            color = GrisClaro,
            border = BorderStroke(1.dp, Gris.copy(alpha = 0.10f))
        ) {
            Box(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Text(text = valor, color = Negro, fontSize = 13.sp)
            }
        }
    }
}

private fun guardarNuevaCarrera(
    uidTaxista: String,
    placa: String,
    ubicacion: Location,
    inicio: Timestamp,
    direccion: Address?,
    alGuardar: () -> Unit,
    alFallar: () -> Unit
) {
    val documento = FirebaseFirestore.getInstance()
        .collection("viajes")
        .document()

    val viaje = mapOf<String, Any?>(
        "id" to documento.id,
        "uidTaxista" to uidTaxista,
        "placa" to placa,
        "estado" to "activa",
        "inicioViaje" to inicio,
        "finViaje" to null,
        "latitudAbordaje" to ubicacion.latitude,
        "longitudAbordaje" to ubicacion.longitude,
        "precisionInicio" to ubicacion.accuracy.toDouble(),
        "barrioOrigen" to direccion?.subLocality.orEmpty().ifBlank { "No identificado" },
        "ciudadOrigen" to direccion?.locality.orEmpty(),
        "departamentoOrigen" to direccion?.adminArea.orEmpty(),
        "paisOrigen" to direccion?.countryName.orEmpty(),
        "lugarAbordaje" to direccion?.getAddressLine(0).orEmpty(),
        "latitudBajada" to 0.0,
        "longitudBajada" to 0.0,
        "precisionFin" to 0.0,
        "barrioDestino" to "",
        "ciudadDestino" to "",
        "departamentoDestino" to "",
        "paisDestino" to "",
        "lugarBajada" to "",
        "distanciaRecorrida" to 0.0
    )

    documento.set(viaje)
        .addOnSuccessListener { alGuardar() }
        .addOnFailureListener { alFallar() }
}