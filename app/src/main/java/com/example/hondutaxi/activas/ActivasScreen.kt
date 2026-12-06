package com.example.hondutaxi.activas

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Locale

/**
 * Pantallas 1, 5 y 7 del módulo: listado, "carrera finalizada" (aviso) y estado vacío.
 */
@Composable
fun ActivasScreen(
    ui: ActivasUiState,
    onFinalizar: (Carrera) -> Unit,
    onNuevaCarrera: () -> Unit,
    onVerHistorial: () -> Unit,
    onCerrarAviso: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Reloj para el "tiempo en curso": se refresca cada 15 s.
    val ahora by produceState(System.currentTimeMillis()) {
        while (true) {
            delay(15_000)
            value = System.currentTimeMillis()
        }
    }

    // El aviso desaparece solo a los 5 s.
    LaunchedEffect(ui.aviso) {
        if (ui.aviso != null) {
            delay(5_000)
            onCerrarAviso()
        }
    }

    Box(modifier.fillMaxSize().background(Paleta.Fondo)) {
        Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
            Spacer(Modifier.height(20.dp))
            Text("Carreras activas", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Paleta.Texto)
            val n = ui.carreras.size
            Text(
                "$n ${if (n == 1) "pasajero" else "pasajeros"} en curso",
                fontSize = 13.sp, color = Paleta.TextoSuave
            )
            Spacer(Modifier.height(16.dp))

            when {
                ui.cargando -> Box(Modifier.fillMaxSize(), Alignment.Center) {
                    CircularProgressIndicator(color = Paleta.Amarillo)
                }

                ui.error != null -> Box(Modifier.fillMaxSize(), Alignment.Center) {
                    Text(ui.error, color = Paleta.Rojo, textAlign = TextAlign.Center)
                }

                ui.carreras.isEmpty() -> EstadoVacio(onNuevaCarrera)

                else -> LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 120.dp)
                ) {
                    items(ui.carreras, key = { it.id }) { c ->
                        TarjetaCarrera(c, ahora) { onFinalizar(c) }
                    }
                }
            }
        }

        if (ui.carreras.isNotEmpty()) {
            Button(
                onClick = onNuevaCarrera,
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(Paleta.Amarillo, Paleta.Texto),
                modifier = Modifier.align(Alignment.BottomEnd).padding(end = 16.dp, bottom = 76.dp)
            ) {
                Icon(Icons.Default.Add, null, Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Nueva carrera", fontWeight = FontWeight.Bold)
            }
        }

        ui.aviso?.let { aviso ->
            Surface(
                color = Paleta.Oscuro,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.align(Alignment.BottomCenter).padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(start = 16.dp, end = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Carrera finalizada · ${"%.1f".format(Locale.US, aviso.km)} km",
                        color = Paleta.Tarjeta, fontSize = 13.sp, modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = {
                        onCerrarAviso()
                        onVerHistorial()
                    }) {
                        Text("Ver historial", color = Paleta.Amarillo, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun TarjetaCarrera(carrera: Carrera, ahora: Long, onFinalizar: () -> Unit) {
    Surface(
        color = Paleta.Tarjeta,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, Paleta.Borde),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(color = Paleta.VerdeFondo, shape = RoundedCornerShape(50)) {
                    Row(Modifier.padding(horizontal = 8.dp, vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(6.dp).clip(CircleShape).background(Paleta.Verde))
                        Spacer(Modifier.width(5.dp))
                        Text("ACTIVA", color = Paleta.Verde, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(Modifier.weight(1f))
                Text(horaInicio(carrera), color = Paleta.TextoSuave, fontSize = 12.sp)
            }
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.Top) {
                Icon(Icons.Default.LocationOn, null, tint = Paleta.Amarillo, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(6.dp))
                Column {
                    Text(
                        carrera.barrioOrigen.ifBlank { "Sin identificar" },
                        fontWeight = FontWeight.Bold, color = Paleta.Texto, fontSize = 16.sp
                    )
                    Text("Abordaje", color = Paleta.TextoSuave, fontSize = 11.sp)
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.DateRange, null, tint = Paleta.TextoSuave, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(tiempoEnCurso(carrera, ahora), color = Paleta.Texto, fontWeight = FontWeight.Medium)
            }
            Spacer(Modifier.height(12.dp))
            Button(
                onClick = onFinalizar,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(Paleta.Amarillo, Paleta.Texto),
                modifier = Modifier.fillMaxWidth().height(44.dp)
            ) {
                Icon(Icons.Default.Check, null, Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Finalizar", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun EstadoVacio(onNuevaCarrera: () -> Unit) {
    Surface(
        color = Paleta.Tarjeta,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
    ) {
        Column(
            Modifier.padding(horizontal = 20.dp, vertical = 36.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Ilustración sencilla (círculo amarillo con el ícono de ubicación).
            Box(
                Modifier.size(84.dp).clip(CircleShape).background(Paleta.AmarilloSuave),
                Alignment.Center
            ) {
                Icon(Icons.Default.LocationOn, null, tint = Paleta.Amarillo, modifier = Modifier.size(44.dp))
            }
            Spacer(Modifier.height(16.dp))
            Text("No tienes carreras activas", fontWeight = FontWeight.Bold, fontSize = 17.sp, color = Paleta.Texto)
            Spacer(Modifier.height(6.dp))
            Text(
                "Inicia una nueva cuando abordes a un pasajero",
                color = Paleta.TextoSuave, fontSize = 13.sp, textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(20.dp))
            Button(
                onClick = onNuevaCarrera,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(Paleta.Amarillo, Paleta.Texto),
                modifier = Modifier.fillMaxWidth().height(46.dp)
            ) {
                Icon(Icons.Default.Add, null, Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Nueva carrera", fontWeight = FontWeight.Bold)
            }
        }
    }
}

internal fun horaInicio(c: Carrera): String =
    c.inicioViaje?.toDate()?.let {
        SimpleDateFormat("hh:mm a", Locale("es", "HN")).format(it).lowercase()
            .replace("am", "a.m.").replace("pm", "p.m.")
    } ?: "--:--"

internal fun tiempoEnCurso(c: Carrera, ahora: Long): String {
    val inicio = c.inicioViaje?.toDate()?.time ?: return "0 min en curso"
    val min = ((ahora - inicio) / 60_000).coerceAtLeast(0)
    return if (min < 60) "$min min en curso" else "${min / 60} h ${"%02d".format(min % 60)} min en curso"
}
