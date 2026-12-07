package com.example.hondutaxi.ui.modales

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.LocationOff
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.hondutaxi.ui.theme.Amarillo
import com.example.hondutaxi.ui.theme.AzulElectrico
import com.example.hondutaxi.ui.theme.Blanco
import com.example.hondutaxi.ui.theme.Gris
import com.example.hondutaxi.ui.theme.GrisClaro
import com.example.hondutaxi.ui.theme.HonduTaxiTheme
import com.example.hondutaxi.ui.theme.Negro
import com.google.firebase.Timestamp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToLong

/**
 * Modelo completo de un viaje finalizado almacenado en la colección `viajes` de Firestore.
 */
data class ViajeHistorial(
    val id: String = "",
    val uidTaxista: String = "",
    val placa: String = "",
    val estado: String = "",
    val inicioViaje: Timestamp? = null,
    val finViaje: Timestamp? = null,
    val latitudAbordaje: Double = 0.0,
    val longitudAbordaje: Double = 0.0,
    val precisionInicio: Double = 0.0,
    val barrioOrigen: String = "",
    val ciudadOrigen: String = "",
    val departamentoOrigen: String = "",
    val paisOrigen: String = "",
    val lugarAbordaje: String = "",
    val latitudBajada: Double = 0.0,
    val longitudBajada: Double = 0.0,
    val precisionFin: Double = 0.0,
    val barrioDestino: String = "",
    val ciudadDestino: String = "",
    val departamentoDestino: String = "",
    val paisDestino: String = "",
    val lugarBajada: String = "",
    val distanciaRecorrida: Double = 0.0
) {
    fun tieneOrigen(): Boolean = !(latitudAbordaje == 0.0 && longitudAbordaje == 0.0)

    fun tieneDestino(): Boolean = !(latitudBajada == 0.0 && longitudBajada == 0.0)

    fun duracionMillis(): Long {
        val inicio = inicioViaje?.toDate()?.time ?: return 0L
        val fin = finViaje?.toDate()?.time ?: return 0L
        return (fin - inicio).coerceAtLeast(0L)
    }

    fun duracionMinutos(): Long {
        val ms = duracionMillis()
        return (ms / 60_000.0).roundToLong()
    }

    fun velocidadPromedioKmh(): Double {
        val horas = duracionMillis() / 3_600_000.0
        return if (horas > 0.0 && distanciaRecorrida > 0.0) {
            distanciaRecorrida / horas
        } else {
            0.0
        }
    }

    fun zonaAbordajeLegible(): String =
        barrioOrigen.ifBlank { lugarAbordaje.ifBlank { "No identificado" } }

    fun zonaBajadaLegible(): String =
        if (!tieneDestino()) {
            "No registrado"
        } else {
            barrioDestino.ifBlank { lugarBajada.ifBlank { "No registrado" } }
        }
}

private val LOCALE_HN: Locale = Locale.Builder().setLanguage("es").setRegion("HN").build()

internal fun formatearFechaViaje(timestamp: Timestamp?): String {
    val date = timestamp?.toDate() ?: return "Fecha no registrada"
    return SimpleDateFormat("dd MMM yyyy", LOCALE_HN).format(date)
}

internal fun formatearHoraViaje(timestamp: Timestamp?): String {
    val date = timestamp?.toDate() ?: return "No registrado"
    return SimpleDateFormat("hh:mm a", LOCALE_HN).format(date)
}

internal fun formatearFechaHoraViaje(timestamp: Timestamp?): String {
    val date = timestamp?.toDate() ?: return "No registrado"
    return SimpleDateFormat("dd/MM/yyyy hh:mm a", LOCALE_HN).format(date)
}

internal fun formatearCoordenada(valor: Double): String =
    String.format(Locale.US, "%.6f", valor)

internal fun formatearPrecision(precision: Double): String =
    if (precision > 0.0) String.format(Locale.US, "±%.1f m", precision) else "No disponible"

/**
 * ModalBottomSheet con el detalle completo de una carrera finalizada:
 * tarjetas limpias estilo TaxiControl con datos GPS, desglose Geocoder, métricas e información del servicio.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Modal_DetalleCarrera(
    viaje: ViajeHistorial,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = GrisClaro,
        contentColor = Negro,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        modifier = modifier
    ) {
        DetalleCarreraContent(
            viaje = viaje,
            onDismiss = onDismiss
        )
    }
}

@Composable
internal fun DetalleCarreraContent(
    viaje: ViajeHistorial,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp)
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Encabezado del modal
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Detalle de carrera",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Negro
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BadgeEstadoFinalizada()
                    Text(
                        text = formatearFechaViaje(viaje.inicioViaje),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Gris
                    )
                }
            }

            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Blanco)
                    .border(1.dp, Gris.copy(alpha = 0.15f), CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Cerrar detalle",
                    tint = Negro,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // Tarjeta de métricas (Duración, Distancia, Velocidad promedio)
        MetricasCarreraCard(viaje = viaje)

        // Tarjeta de Origen (Datos GPS + Desglose Geocoder estilo TaxiControl)
        PuntoRecorridoTaxiControlCard(
            titulo = "Origen",
            icono = Icons.Rounded.MyLocation,
            accentColor = Amarillo,
            registrado = viaje.tieneOrigen(),
            mensajeNoRegistrado = "Coordenadas de origen no registradas",
            latitud = viaje.latitudAbordaje,
            longitud = viaje.longitudAbordaje,
            precision = viaje.precisionInicio,
            fechaHora = formatearFechaHoraViaje(viaje.inicioViaje),
            barrio = viaje.barrioOrigen,
            ciudad = viaje.ciudadOrigen,
            departamento = viaje.departamentoOrigen,
            pais = viaje.paisOrigen,
            direccionCompleta = viaje.lugarAbordaje
        )

        // Tarjeta de Destino (Datos GPS + Desglose Geocoder estilo TaxiControl)
        PuntoRecorridoTaxiControlCard(
            titulo = "Destino",
            icono = Icons.Rounded.Flag,
            accentColor = AzulElectrico,
            registrado = viaje.tieneDestino(),
            mensajeNoRegistrado = "Sin destino registrado",
            latitud = viaje.latitudBajada,
            longitud = viaje.longitudBajada,
            precision = viaje.precisionFin,
            fechaHora = formatearFechaHoraViaje(viaje.finViaje),
            barrio = viaje.barrioDestino,
            ciudad = viaje.ciudadDestino,
            departamento = viaje.departamentoDestino,
            pais = viaje.paisDestino,
            direccionCompleta = viaje.lugarBajada
        )

        // Bloque Información del servicio
        InformacionServicioCard(viaje = viaje)

        // Botón inferior Cerrar
        Button(
            onClick = onDismiss,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Negro,
                contentColor = Blanco
            )
        ) {
            Text(
                text = "Cerrar",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
internal fun BadgeEstadoFinalizada(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = Amarillo.copy(alpha = 0.22f),
        contentColor = Negro,
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, Amarillo)
    ) {
        Text(
            text = "FINALIZADA",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = Negro,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun MetricasCarreraCard(viaje: ViajeHistorial) {
    val duracionMin = viaje.duracionMinutos()
    val distanciaTexto = String.format(Locale.US, "%.2f km", viaje.distanciaRecorrida)
    val velocidadTexto = String.format(Locale.US, "%.1f km/h", viaje.velocidadPromedioKmh())

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Blanco),
        border = BorderStroke(1.dp, Gris.copy(alpha = 0.12f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp, horizontal = 10.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            MetricaItem(
                icono = Icons.Rounded.Schedule,
                valor = "$duracionMin min",
                etiqueta = "Duración",
                accentColor = Amarillo,
                modifier = Modifier.weight(1f)
            )
            VerticalMetricDivider()
            MetricaItem(
                icono = Icons.Rounded.Route,
                valor = distanciaTexto,
                etiqueta = "Distancia",
                accentColor = AzulElectrico,
                modifier = Modifier.weight(1f)
            )
            VerticalMetricDivider()
            MetricaItem(
                icono = Icons.Rounded.Speed,
                valor = velocidadTexto,
                etiqueta = "Vel. promedio",
                accentColor = Negro,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun VerticalMetricDivider() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(42.dp)
            .background(Gris.copy(alpha = 0.14f))
    )
}

@Composable
private fun MetricaItem(
    icono: ImageVector,
    valor: String,
    etiqueta: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icono,
            contentDescription = etiqueta,
            tint = accentColor,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = valor,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Negro,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = etiqueta,
            style = MaterialTheme.typography.labelSmall,
            color = Gris,
            maxLines = 1
        )
    }
}

@Composable
private fun PuntoRecorridoTaxiControlCard(
    titulo: String,
    icono: ImageVector,
    accentColor: Color,
    registrado: Boolean,
    mensajeNoRegistrado: String,
    latitud: Double,
    longitud: Double,
    precision: Double,
    fechaHora: String,
    barrio: String,
    ciudad: String,
    departamento: String,
    pais: String,
    direccionCompleta: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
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
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(accentColor.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icono,
                        contentDescription = titulo,
                        tint = if (accentColor == Amarillo) Negro else accentColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Column {
                    Text(
                        text = titulo,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Negro
                    )
                    Text(
                        text = "Datos GPS y ubicación Geocoder",
                        style = MaterialTheme.typography.labelSmall,
                        color = Gris
                    )
                }
            }

            if (!registrado) {
                Surface(
                    color = GrisClaro,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocationOff,
                            contentDescription = null,
                            tint = Gris,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = mensajeNoRegistrado,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Gris,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            } else {
                // Sub-bloque Datos GPS
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(GrisClaro)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "DATOS GPS",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = AzulElectrico
                    )
                    DetalleCampoRow(etiqueta = "Latitud", valor = formatearCoordenada(latitud))
                    DetalleCampoRow(etiqueta = "Longitud", valor = formatearCoordenada(longitud))
                    DetalleCampoRow(etiqueta = "Precisión", valor = formatearPrecision(precision))
                    DetalleCampoRow(etiqueta = "Fecha / Hora", valor = fechaHora)
                }

                // Sub-bloque Desglose de dirección (Geocoder)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(GrisClaro)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "DESGLOSE DE DIRECCIÓN",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Negro
                    )
                    DetalleCampoRow(
                        etiqueta = "Barrio / Colonia",
                        valor = barrio.ifBlank { "No identificado" }
                    )
                    DetalleCampoRow(
                        etiqueta = "Ciudad",
                        valor = ciudad.ifBlank { "No identificado" }
                    )
                    DetalleCampoRow(
                        etiqueta = "Departamento",
                        valor = departamento.ifBlank { "No identificado" }
                    )
                    DetalleCampoRow(
                        etiqueta = "País",
                        valor = pais.ifBlank { "No identificado" }
                    )
                    DetalleCampoRow(
                        etiqueta = "Dirección completa",
                        valor = direccionCompleta.ifBlank { "No identificado" }
                    )
                }
            }
        }
    }
}

@Composable
private fun InformacionServicioCard(viaje: ViajeHistorial) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Blanco),
        border = BorderStroke(1.dp, Gris.copy(alpha = 0.12f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.DirectionsCar,
                    contentDescription = null,
                    tint = Negro,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "Información del servicio",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Negro
                )
            }

            HorizontalDivider(color = Gris.copy(alpha = 0.12f))

            DetalleCampoRow(
                etiqueta = "Inicio",
                valor = formatearFechaHoraViaje(viaje.inicioViaje)
            )
            DetalleCampoRow(
                etiqueta = "Fin",
                valor = formatearFechaHoraViaje(viaje.finViaje)
            )
            DetalleCampoRow(
                etiqueta = "Zona de abordaje",
                valor = viaje.zonaAbordajeLegible()
            )
            DetalleCampoRow(
                etiqueta = "Zona de bajada",
                valor = viaje.zonaBajadaLegible()
            )
            DetalleCampoRow(
                etiqueta = "Placa",
                valor = viaje.placa.ifBlank { "No registrada" }
            )
            DetalleCampoRow(
                etiqueta = "ID de carrera",
                valor = viaje.id.ifBlank { "No disponible" }
            )
        }
    }
}

@Composable
private fun DetalleCampoRow(
    etiqueta: String,
    valor: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = etiqueta,
            style = MaterialTheme.typography.bodySmall,
            color = Gris,
            modifier = Modifier.weight(0.42f)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = valor,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            color = Negro,
            modifier = Modifier.weight(0.58f)
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ModalDetalleCarreraPreview() {
    HonduTaxiTheme(dynamicColor = false) {
        Surface(color = GrisClaro) {
            DetalleCarreraContent(
                viaje = ViajeHistorial(
                    id = "VIAJE-0001",
                    placa = "HAA-0000",
                    estado = "FINALIZADA",
                    inicioViaje = Timestamp(Date()),
                    finViaje = Timestamp(Date(System.currentTimeMillis() + 18 * 60_000L)),
                    latitudAbordaje = 14.0818,
                    longitudAbordaje = -87.2068,
                    precisionInicio = 7.5,
                    barrioOrigen = "Col. Palmira",
                    ciudadOrigen = "Tegucigalpa",
                    departamentoOrigen = "Francisco Morazán",
                    paisOrigen = "Honduras",
                    lugarAbordaje = "Av. República de Chile, Col. Palmira",
                    latitudBajada = 14.0942,
                    longitudBajada = -87.1856,
                    precisionFin = 9.0,
                    barrioDestino = "Col. Kennedy",
                    ciudadDestino = "Tegucigalpa",
                    departamentoDestino = "Francisco Morazán",
                    paisDestino = "Honduras",
                    lugarBajada = "Blvd. Kennedy, 1ra Entrada",
                    distanciaRecorrida = 6.4
                ),
                onDismiss = {}
            )
        }
    }
}
