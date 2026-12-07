package com.example.hondutaxi.ui.screens

import android.location.Address
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.hondutaxi.ui.modales.BadgeEstadoFinalizada
import com.example.hondutaxi.ui.modales.Modal_DetalleCarrera
import com.example.hondutaxi.ui.modales.ViajeHistorial
import com.example.hondutaxi.ui.modales.formatearHoraViaje
import com.example.hondutaxi.ui.theme.Amarillo
import com.example.hondutaxi.ui.theme.AzulElectrico
import com.example.hondutaxi.ui.theme.Blanco
import com.example.hondutaxi.ui.theme.Gris
import com.example.hondutaxi.ui.theme.GrisClaro
import com.example.hondutaxi.ui.theme.HonduTaxiTheme
import com.example.hondutaxi.ui.theme.Negro
import com.example.hondutaxi.utils.obtenerDireccion
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import androidx.compose.material3.Scaffold
import com.example.hondutaxi.ui.componente.BarraInferior
import com.example.hondutaxi.ui.componente.Pestana

private val ESTADOS_FINALIZADOS = listOf("finalizada", "finalizado", "FINALIZADA", "FINALIZADO")

//Pantalla principal del módulo Historial para consultar las carreras finalizadas del taxista.
@Composable
fun Screen_Historial(
    uidTaxista: String,
    modifier: Modifier = Modifier,
    carrerasActivas: Int = 0,
    onCambiarPestana: (Pestana) -> Unit = {}
) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current

    var fechaSeleccionadaMillis by remember { mutableStateOf(inicioDelDiaActualMillis()) }
    var mostrarDatePicker by remember { mutableStateOf(false) }

    var viajesCrudos by remember { mutableStateOf<List<ViajeHistorial>>(emptyList()) }
    var isLoading by remember { mutableStateOf(!isPreview) }
    var errorMensaje by remember { mutableStateOf<String?>(null) }
    var refreshTrigger by remember { mutableIntStateOf(0) }

    // Cache en memoria para viajes enriquecidos con Geocoder y coordenadas consultadas
    val viajesEnriquecidos = remember { mutableStateMapOf<String, ViajeHistorial>() }
    val geocoderIntentados = remember { mutableMapOf<String, String>() }
    val cacheGeocoder = remember { mutableMapOf<String, Address?>() }

    var viajeSeleccionadoId by remember { mutableStateOf<String?>(null) }

    // Consulta en tiempo real a la colección "viajes" en Cloud Firestore
    DisposableEffect(uidTaxista, refreshTrigger, isPreview) {
        if (isPreview) {
            isLoading = false
            onDispose { }
        } else if (uidTaxista.isBlank()) {
            viajesCrudos = emptyList()
            isLoading = false
            errorMensaje = "No se encontró el identificador del taxista."
            onDispose { }
        } else {
            isLoading = true
            errorMensaje = null

            val registration = FirebaseFirestore.getInstance()
                .collection("viajes")
                .whereEqualTo("uidTaxista", uidTaxista)
                .whereIn("estado", ESTADOS_FINALIZADOS)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        errorMensaje = error.localizedMessage ?: "Error al cargar el historial."
                        isLoading = false
                        return@addSnapshotListener
                    }

                    val lista = snapshot?.documents
                        ?.map { it.toViajeHistorial() }
                        ?.sortedByDescending { it.inicioViaje?.toDate()?.time ?: 0L }
                        ?: emptyList()

                    viajesCrudos = lista
                    isLoading = false
                    errorMensaje = null
                }

            onDispose {
                registration.remove()
            }
        }
    }

    // Filtra los viajes por la fecha seleccionada usando inicioViaje
    val viajesDelDia = remember(viajesCrudos, fechaSeleccionadaMillis) {
        viajesCrudos.filter { viaje ->
            esMismaFechaLocal(viaje.inicioViaje?.toDate(), fechaSeleccionadaMillis)
        }
    }

    // Geocodificación inversa automática con GeocoderUtils.kt para campos vacíos
    LaunchedEffect(viajesDelDia, isPreview) {
        if (isPreview || viajesDelDia.isEmpty()) return@LaunchedEffect

        val pendientes = viajesDelDia.filter { viaje ->
            val firma = "${viaje.latitudAbordaje},${viaje.longitudAbordaje}|${viaje.latitudBajada},${viaje.longitudBajada}|${viaje.barrioOrigen}|${viaje.barrioDestino}"
            viaje.necesitaGeocoding() && geocoderIntentados[viaje.id] != firma
        }

        if (pendientes.isEmpty()) return@LaunchedEffect

        coroutineScope {
            pendientes.map { viaje ->
                async {
                    val firma = "${viaje.latitudAbordaje},${viaje.longitudAbordaje}|${viaje.latitudBajada},${viaje.longitudBajada}|${viaje.barrioOrigen}|${viaje.barrioDestino}"
                    geocoderIntentados[viaje.id] = firma
                    val enriquecido = completarDireccionConGeocoder(
                        context = context,
                        viaje = viaje,
                        cache = cacheGeocoder
                    )
                    viajesEnriquecidos[viaje.id] = enriquecido
                }
            }.awaitAll()
        }
    }

    val viajesMostrados = remember(viajesDelDia, viajesEnriquecidos.toMap()) {
        viajesDelDia.map { viaje -> viajesEnriquecidos[viaje.id] ?: viaje }
    }

    val totalCarreras = viajesMostrados.size
    val distanciaTotalKm = remember(viajesMostrados) {
        viajesMostrados.sumOf { it.distanciaRecorrida }
    }
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = GrisClaro,
        bottomBar = {
            BarraInferior(
                pestanaActual = Pestana.HISTORIAL,
                carrerasActivas = carrerasActivas,
                onSeleccionar = {
                    seleccionada ->
                    if(seleccionada != Pestana.HISTORIAL){
                        onCambiarPestana(seleccionada)
                    }
                }
            )
        }
    ) { innerPadding ->
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            color = GrisClaro
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Encabezado principal
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Blanco)
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Historial",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = Negro
                    )
                    Text(
                        text = "Consulta tus carreras finalizadas",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Gris
                    )
                }

                HorizontalDivider(color = Gris.copy(alpha = 0.1f))

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Selector de fecha
                    item {
                        SelectorFechaCard(
                            fechaMillis = fechaSeleccionadaMillis,
                            onDiaAnterior = {
                                fechaSeleccionadaMillis = desplazarDias(fechaSeleccionadaMillis, -1)
                            },
                            onDiaSiguiente = {
                                fechaSeleccionadaMillis = desplazarDias(fechaSeleccionadaMillis, 1)
                            },
                            onAbrirCalendario = { mostrarDatePicker = true },
                            onIrAHoy = { fechaSeleccionadaMillis = inicioDelDiaActualMillis() }
                        )
                    }

                    // Tarjeta de resumen del día
                    item {
                        ResumenDiaCard(
                            totalCarreras = totalCarreras,
                            distanciaTotalKm = distanciaTotalKm,
                            isLoading = isLoading
                        )
                    }

                    // Título de sección
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Carreras del día",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Negro
                            )
                            if (!isLoading && errorMensaje == null) {
                                Text(
                                    text = "$totalCarreras ${if (totalCarreras == 1) "registro" else "registros"}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Gris
                                )
                            }
                        }
                    }

                    when {
                        isLoading -> {
                            items(4) {
                                CarreraSkeletonCard()
                            }
                        }

                        errorMensaje != null -> {
                            item {
                                EstadoErrorCard(
                                    mensaje = errorMensaje ?: "No fue posible cargar las carreras.",
                                    onReintentar = { refreshTrigger++ }
                                )
                            }
                        }

                        viajesMostrados.isEmpty() -> {
                            item {
                                EstadoVacioCard(fechaMillis = fechaSeleccionadaMillis)
                            }
                        }

                        else -> {
                            items(
                                items = viajesMostrados,
                                key = { it.id }
                            ) { viaje ->
                                CarreraHistorialCard(
                                    viaje = viaje,
                                    onClick = { viajeSeleccionadoId = viaje.id }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (mostrarDatePicker) {
        SelectorFechaModal(
            fechaActualLocalMillis = fechaSeleccionadaMillis,
            onDismiss = { mostrarDatePicker = false },
            onFechaConfirmada = { nuevaFechaMillis ->
                fechaSeleccionadaMillis = nuevaFechaMillis
                mostrarDatePicker = false
            }
        )
    }

    val viajeDetalle = viajeSeleccionadoId?.let { id ->
        viajesMostrados.firstOrNull { it.id == id }
            ?: viajesEnriquecidos[id]
            ?: viajesCrudos.firstOrNull { it.id == id }
    }

    if (viajeDetalle != null) {
        Modal_DetalleCarrera(
            viaje = viajeDetalle,
            onDismiss = { viajeSeleccionadoId = null }
        )
    }
}

@Composable
private fun SelectorFechaCard(
    fechaMillis: Long,
    onDiaAnterior: () -> Unit,
    onDiaSiguiente: () -> Unit,
    onAbrirCalendario: () -> Unit,
    onIrAHoy: () -> Unit
) {
    val esHoy = remember(fechaMillis) {
        esMismaFechaLocal(Date(fechaMillis), inicioDelDiaActualMillis())
    }
    val textoFecha = remember(fechaMillis) {
        formatearFechaSelector(fechaMillis)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Blanco),
        border = BorderStroke(1.dp, Gris.copy(alpha = 0.12f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onDiaAnterior,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(GrisClaro)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ChevronLeft,
                        contentDescription = "Día anterior",
                        tint = Negro
                    )
                }

                Surface(
                    onClick = onAbrirCalendario,
                    shape = RoundedCornerShape(12.dp),
                    color = GrisClaro,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 10.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarToday,
                            contentDescription = "Abrir calendario",
                            tint = AzulElectrico,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = textoFecha,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = Negro,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                IconButton(
                    onClick = onDiaSiguiente,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(GrisClaro)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = "Día siguiente",
                        tint = Negro
                    )
                }
            }

            if (!esHoy) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Surface(
                        onClick = onIrAHoy,
                        shape = RoundedCornerShape(50),
                        color = Amarillo.copy(alpha = 0.2f),
                        border = BorderStroke(1.dp, Amarillo)
                    ) {
                        Text(
                            text = "Volver a hoy",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = Negro,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SelectorFechaModal(
    fechaActualLocalMillis: Long,
    onDismiss: () -> Unit,
    onFechaConfirmada: (Long) -> Unit
) {
    val initialUtcMillis = remember(fechaActualLocalMillis) {
        localMillisAUtcMidnightMillis(fechaActualLocalMillis)
    }
    val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialUtcMillis)

    DatePickerDialog(
        onDismissRequest = onDismiss,
        colors = DatePickerDefaults.colors(containerColor = Blanco),
        confirmButton = {
            TextButton(
                onClick = {
                    val selected = datePickerState.selectedDateMillis
                    if (selected != null) {
                        onFechaConfirmada(utcMidnightMillisALocalMillis(selected))
                    } else {
                        onDismiss()
                    }
                }
            ) {
                Text(
                    text = "Aceptar",
                    color = AzulElectrico,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = "Cancelar",
                    color = Gris
                )
            }
        }
    ) {
        DatePicker(
            state = datePickerState,
            colors = DatePickerDefaults.colors(
                containerColor = Blanco,
                selectedDayContainerColor = Amarillo,
                selectedDayContentColor = Negro,
                todayDateBorderColor = AzulElectrico,
                todayContentColor = AzulElectrico
            )
        )
    }
}

@Composable
private fun ResumenDiaCard(
    totalCarreras: Int,
    distanciaTotalKm: Double,
    isLoading: Boolean
) {
    val etiquetaCarreras = if (totalCarreras == 1) "1 carrera" else "$totalCarreras carreras"
    val textoDistancia = String.format(Locale.US, "%.1f km", distanciaTotalKm)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Negro),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Resumen del día",
                    style = MaterialTheme.typography.labelMedium,
                    color = Amarillo,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = if (isLoading) "Cargando..." else etiquetaCarreras,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = Blanco
                )
                Text(
                    text = "Carreras finalizadas",
                    style = MaterialTheme.typography.bodySmall,
                    color = Blanco.copy(alpha = 0.72f)
                )
            }

            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(52.dp)
                    .background(Blanco.copy(alpha = 0.16f))
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 16.dp),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Route,
                        contentDescription = null,
                        tint = Amarillo,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Distancia total",
                        style = MaterialTheme.typography.labelMedium,
                        color = Blanco.copy(alpha = 0.78f)
                    )
                }
                Text(
                    text = if (isLoading) "-- km" else textoDistancia,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = Amarillo
                )
                Text(
                    text = "Recorrido acumulado",
                    style = MaterialTheme.typography.bodySmall,
                    color = Blanco.copy(alpha = 0.72f)
                )
            }
        }
    }
}

@Composable
private fun CarreraHistorialCard(
    viaje: ViajeHistorial,
    onClick: () -> Unit
) {
    val origenTexto = viaje.barrioOrigen.ifBlank {
        viaje.lugarAbordaje.ifBlank { "No identificado" }
    }
    val destinoTexto = if (!viaje.tieneDestino()) {
        "No registrado"
    } else {
        viaje.barrioDestino.ifBlank {
            viaje.lugarBajada.ifBlank { "No registrado" }
        }
    }
    val horaInicio = formatearHoraViaje(viaje.inicioViaje)
    val horaFin = formatearHoraViaje(viaje.finViaje)
    val duracionMin = viaje.duracionMinutos()
    val distanciaTexto = String.format(Locale.US, "%.1f km", viaje.distanciaRecorrida)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Blanco),
        border = BorderStroke(1.dp, Gris.copy(alpha = 0.12f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Fila superior: Badge FINALIZADA + horario
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                BadgeEstadoFinalizada()

                Text(
                    text = "$horaInicio - $horaFin",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Medium,
                    color = Gris
                )
            }

            // Trayecto Origen -> Destino
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Origen",
                        style = MaterialTheme.typography.labelSmall,
                        color = Gris
                    )
                    Text(
                        text = origenTexto,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Negro,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(GrisClaro),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = "hacia",
                        tint = AzulElectrico,
                        modifier = Modifier.size(16.dp)
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = "Destino",
                        style = MaterialTheme.typography.labelSmall,
                        color = Gris
                    )
                    Text(
                        text = destinoTexto,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (viaje.tieneDestino()) Negro else Gris,
                        textAlign = TextAlign.End,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            HorizontalDivider(color = Gris.copy(alpha = 0.1f))

            // Pie de tarjeta: duración, distancia y placa
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DatoChipIcono(
                        icono = Icons.Rounded.Schedule,
                        texto = "$duracionMin min",
                        tint = Negro
                    )
                    DatoChipIcono(
                        icono = Icons.Rounded.Route,
                        texto = distanciaTexto,
                        tint = AzulElectrico
                    )
                }

                if (viaje.placa.isNotBlank()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DirectionsCar,
                            contentDescription = null,
                            tint = Gris,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = viaje.placa,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = Gris
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DatoChipIcono(
    icono: androidx.compose.ui.graphics.vector.ImageVector,
    texto: String,
    tint: androidx.compose.ui.graphics.Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Icon(
            imageVector = icono,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = texto,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            color = Negro
        )
    }
}

@Composable
private fun CarreraSkeletonCard() {
    val transition = rememberInfiniteTransition(label = "skeleton_historial")
    val alpha by transition.animateFloat(
        initialValue = 0.10f,
        targetValue = 0.24f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850),
            repeatMode = RepeatMode.Reverse
        ),
        label = "skeleton_alpha"
    )
    val shimmerColor = Gris.copy(alpha = alpha)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Blanco),
        border = BorderStroke(1.dp, Gris.copy(alpha = 0.1f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .width(86.dp)
                        .height(22.dp)
                        .clip(RoundedCornerShape(50))
                        .background(shimmerColor)
                )
                Box(
                    modifier = Modifier
                        .width(120.dp)
                        .height(18.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(shimmerColor)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(shimmerColor)
                )
                Spacer(modifier = Modifier.width(24.dp))
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(shimmerColor)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .width(72.dp)
                        .height(16.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(shimmerColor)
                )
                Box(
                    modifier = Modifier
                        .width(72.dp)
                        .height(16.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(shimmerColor)
                )
            }
        }
    }
}

@Composable
private fun EstadoVacioCard(fechaMillis: Long) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Blanco),
        border = BorderStroke(1.dp, Gris.copy(alpha = 0.12f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 34.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(Amarillo.copy(alpha = 0.2f))
                    .border(1.dp, Amarillo, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.History,
                    contentDescription = null,
                    tint = Negro,
                    modifier = Modifier.size(28.dp)
                )
            }
            Text(
                text = "Sin carreras en esta fecha",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Negro,
                textAlign = TextAlign.Center
            )
            Text(
                text = "No se encontraron carreras finalizadas para el ${formatearFechaCorta(fechaMillis)}.",
                style = MaterialTheme.typography.bodyMedium,
                color = Gris,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun EstadoErrorCard(
    mensaje: String,
    onReintentar: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Blanco),
        border = BorderStroke(1.dp, Gris.copy(alpha = 0.15f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.ErrorOutline,
                contentDescription = null,
                tint = Negro,
                modifier = Modifier.size(34.dp)
            )
            Text(
                text = "No se pudo cargar el historial",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Negro
            )
            Text(
                text = mensaje,
                style = MaterialTheme.typography.bodySmall,
                color = Gris,
                textAlign = TextAlign.Center
            )
            Button(
                onClick = onReintentar,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Amarillo,
                    contentColor = Negro
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = "Reintentar",
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

// ============================================================================
// Mapeo Firestore, GeocoderUtils y utilidades de fechas (API 24+)
// ============================================================================

private fun DocumentSnapshot.readDouble(field: String): Double =
    getDouble(field) ?: (get(field) as? Number)?.toDouble() ?: 0.0

private fun DocumentSnapshot.toViajeHistorial(): ViajeHistorial =
    ViajeHistorial(
        id = getString("id")?.takeIf { it.isNotBlank() } ?: id,
        uidTaxista = getString("uidTaxista").orEmpty(),
        placa = getString("placa").orEmpty(),
        estado = getString("estado").orEmpty(),
        inicioViaje = getTimestamp("inicioViaje"),
        finViaje = getTimestamp("finViaje"),
        latitudAbordaje = readDouble("latitudAbordaje"),
        longitudAbordaje = readDouble("longitudAbordaje"),
        precisionInicio = readDouble("precisionInicio"),
        barrioOrigen = getString("barrioOrigen").orEmpty(),
        ciudadOrigen = getString("ciudadOrigen").orEmpty(),
        departamentoOrigen = getString("departamentoOrigen").orEmpty(),
        paisOrigen = getString("paisOrigen").orEmpty(),
        lugarAbordaje = getString("lugarAbordaje").orEmpty(),
        latitudBajada = readDouble("latitudBajada"),
        longitudBajada = readDouble("longitudBajada"),
        precisionFin = readDouble("precisionFin"),
        barrioDestino = getString("barrioDestino").orEmpty(),
        ciudadDestino = getString("ciudadDestino").orEmpty(),
        departamentoDestino = getString("departamentoDestino").orEmpty(),
        paisDestino = getString("paisDestino").orEmpty(),
        lugarBajada = getString("lugarBajada").orEmpty(),
        distanciaRecorrida = readDouble("distanciaRecorrida")
    )

private fun ViajeHistorial.necesitaGeocodingOrigen(): Boolean =
    tieneOrigen() && (
        barrioOrigen.isBlank() ||
            ciudadOrigen.isBlank() ||
            departamentoOrigen.isBlank() ||
            paisOrigen.isBlank() ||
            lugarAbordaje.isBlank()
        )

private fun ViajeHistorial.necesitaGeocodingDestino(): Boolean =
    tieneDestino() && (
        barrioDestino.isBlank() ||
            ciudadDestino.isBlank() ||
            departamentoDestino.isBlank() ||
            paisDestino.isBlank() ||
            lugarBajada.isBlank()
        )

private fun ViajeHistorial.necesitaGeocoding(): Boolean =
    necesitaGeocodingOrigen() || necesitaGeocodingDestino()

private suspend fun obtenerDireccionConCache(
    context: android.content.Context,
    lat: Double,
    lon: Double,
    cache: MutableMap<String, Address?>
): Address? {
    val key = String.format(Locale.US, "%.5f,%.5f", lat, lon)
    if (cache.containsKey(key)) {
        return cache[key]
    }
    val direccion = obtenerDireccion(context, lat, lon)
    cache[key] = direccion
    return direccion
}

private data class DireccionResuelta(
    val barrio: String,
    val ciudad: String,
    val departamento: String,
    val pais: String,
    val lugar: String
)

private suspend fun resolverDireccionFaltante(
    context: android.content.Context,
    lat: Double,
    lon: Double,
    actual: DireccionResuelta,
    cache: MutableMap<String, Address?>
): DireccionResuelta {
    val address = obtenerDireccionConCache(context, lat, lon, cache)
    return DireccionResuelta(
        barrio = actual.barrio.ifBlank {
            address?.subLocality?.takeIf { it.isNotBlank() } ?: "No identificado"
        },
        ciudad = actual.ciudad.ifBlank {
            address?.locality?.takeIf { it.isNotBlank() }
                ?: address?.subAdminArea?.takeIf { it.isNotBlank() }.orEmpty()
        },
        departamento = actual.departamento.ifBlank {
            address?.adminArea?.takeIf { it.isNotBlank() }.orEmpty()
        },
        pais = actual.pais.ifBlank {
            address?.countryName?.takeIf { it.isNotBlank() }.orEmpty()
        },
        lugar = actual.lugar.ifBlank {
            extraerDireccionCompleta(address)
        }
    )
}

private suspend fun completarDireccionConGeocoder(
    context: android.content.Context,
    viaje: ViajeHistorial,
    cache: MutableMap<String, Address?>
): ViajeHistorial {
    var actualizado = viaje

    if (actualizado.necesitaGeocodingOrigen()) {
        val origen = resolverDireccionFaltante(
            context = context,
            lat = actualizado.latitudAbordaje,
            lon = actualizado.longitudAbordaje,
            actual = DireccionResuelta(
                barrio = actualizado.barrioOrigen,
                ciudad = actualizado.ciudadOrigen,
                departamento = actualizado.departamentoOrigen,
                pais = actualizado.paisOrigen,
                lugar = actualizado.lugarAbordaje
            ),
            cache = cache
        )
        actualizado = actualizado.copy(
            barrioOrigen = origen.barrio,
            ciudadOrigen = origen.ciudad,
            departamentoOrigen = origen.departamento,
            paisOrigen = origen.pais,
            lugarAbordaje = origen.lugar
        )
    }

    if (actualizado.necesitaGeocodingDestino()) {
        val destino = resolverDireccionFaltante(
            context = context,
            lat = actualizado.latitudBajada,
            lon = actualizado.longitudBajada,
            actual = DireccionResuelta(
                barrio = actualizado.barrioDestino,
                ciudad = actualizado.ciudadDestino,
                departamento = actualizado.departamentoDestino,
                pais = actualizado.paisDestino,
                lugar = actualizado.lugarBajada
            ),
            cache = cache
        )
        actualizado = actualizado.copy(
            barrioDestino = destino.barrio,
            ciudadDestino = destino.ciudad,
            departamentoDestino = destino.departamento,
            paisDestino = destino.pais,
            lugarBajada = destino.lugar
        )
    }

    return actualizado
}

private fun extraerDireccionCompleta(address: Address?): String {
    if (address == null) return ""
    val linea = address.getAddressLine(0)?.takeIf { it.isNotBlank() }
    if (linea != null) return linea
    return listOfNotNull(
        address.thoroughfare,
        address.subLocality,
        address.locality,
        address.adminArea
    ).filter { it.isNotBlank() }.joinToString(", ")
}

private fun inicioDelDiaActualMillis(): Long =
    Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis

private fun desplazarDias(fechaMillis: Long, deltaDias: Int): Long =
    Calendar.getInstance().apply {
        timeInMillis = fechaMillis
        add(Calendar.DAY_OF_YEAR, deltaDias)
    }.timeInMillis

private fun esMismaFechaLocal(fecha: Date?, referenciaMillis: Long): Boolean {
    if (fecha == null) return false
    val calViaje = Calendar.getInstance().apply { time = fecha }
    val calRef = Calendar.getInstance().apply { timeInMillis = referenciaMillis }
    return calViaje.get(Calendar.YEAR) == calRef.get(Calendar.YEAR) &&
        calViaje.get(Calendar.DAY_OF_YEAR) == calRef.get(Calendar.DAY_OF_YEAR)
}

private fun localMillisAUtcMidnightMillis(localMillis: Long): Long {
    val local = Calendar.getInstance().apply { timeInMillis = localMillis }
    return Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        clear()
        set(
            local.get(Calendar.YEAR),
            local.get(Calendar.MONTH),
            local.get(Calendar.DAY_OF_MONTH)
        )
    }.timeInMillis
}

private fun utcMidnightMillisALocalMillis(utcMillis: Long): Long {
    val utc = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = utcMillis }
    return Calendar.getInstance().apply {
        clear()
        set(
            utc.get(Calendar.YEAR),
            utc.get(Calendar.MONTH),
            utc.get(Calendar.DAY_OF_MONTH),
            0,
            0,
            0
        )
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis
}

private val LOCALE_HN: Locale = Locale.Builder().setLanguage("es").setRegion("HN").build()

private fun formatearFechaSelector(fechaMillis: Long): String {
    val hoyMillis = inicioDelDiaActualMillis()
    val ayerMillis = desplazarDias(hoyMillis, -1)
    val base = SimpleDateFormat("dd MMM yyyy", LOCALE_HN).format(Date(fechaMillis))
    return when {
        esMismaFechaLocal(Date(fechaMillis), hoyMillis) -> "Hoy, $base"
        esMismaFechaLocal(Date(fechaMillis), ayerMillis) -> "Ayer, $base"
        else -> SimpleDateFormat("EEE, dd MMM yyyy", LOCALE_HN).format(Date(fechaMillis))
            .replaceFirstChar { if (it.isLowerCase()) it.titlecase(LOCALE_HN) else it.toString() }
    }
}

private fun formatearFechaCorta(fechaMillis: Long): String =
    SimpleDateFormat("dd MMM yyyy", LOCALE_HN).format(Date(fechaMillis))

@Preview(showBackground = true)
@Composable
private fun ScreenHistorialPreview() {
    HonduTaxiTheme(dynamicColor = false) {
        Screen_Historial(uidTaxista = "")
    }
}
