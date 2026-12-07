package com.example.hondutaxi.ui.screens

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
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.hondutaxi.ui.componente.BarraInferior
import com.example.hondutaxi.ui.componente.Pestana
import com.example.hondutaxi.ui.theme.Paleta
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Locale

data class CarreraActiva(
    val id: String,
    val barrioOrigen: String,
    val inicioViaje: Timestamp?,
    val latitudAbordaje: Double,
    val longitudAbordaje: Double,
    val departamentoOrigen: String
)

private fun DocumentSnapshot.aCarreraActiva(): CarreraActiva = CarreraActiva(
    id = getString("id")?.takeIf { it.isNotBlank() } ?: id,
    barrioOrigen = getString("barrioOrigen").orEmpty(),
    inicioViaje = getTimestamp("inicioViaje"),
    latitudAbordaje = getDouble("latitudAbordaje") ?: 0.0,
    longitudAbordaje = getDouble("longitudAbordaje") ?: 0.0,
    departamentoOrigen = getString("departamentoOrigen").orEmpty()
)

internal fun formatearHoraActiva(momento: Timestamp?): String =
    momento?.toDate()?.let {
        SimpleDateFormat("hh:mm a", Locale("es", "HN")).format(it)
            .lowercase()
            .replace("am", "a.m.")
            .replace("pm", "p.m.")
    } ?: "--:--"

private fun formatearTiempoEnCurso(carrera: CarreraActiva, ahora: Long): String {
    val inicio = carrera.inicioViaje?.toDate()?.time ?: return "0 min en curso"
    val minutos = ((ahora - inicio) / 60_000).coerceAtLeast(0)
    return if (minutos < 60) {
        "$minutos min en curso"
    } else {
        "${minutos / 60} h ${"%02d".format(minutos % 60)} min en curso"
    }
}

@Composable
fun Screen_Activas(
    modifier: Modifier = Modifier,
    uidTaxista: String = "",
    carrerasActivas: Int = 0,
    onCambiarPestana: (Pestana) -> Unit = {}
) {
    val db = remember { FirebaseFirestore.getInstance() }

    var carreras by remember { mutableStateOf<List<CarreraActiva>>(emptyList()) }
    var cargando by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf("") }
    var seleccionada by remember { mutableStateOf<CarreraActiva?>(null) }
    var kilometrosFinalizada by remember { mutableStateOf<Double?>(null) }

    val ahora by produceState(initialValue = System.currentTimeMillis()) {
        while (true) {
            delay(15_000)
            value = System.currentTimeMillis()
        }
    }

    DisposableEffect(uidTaxista) {
        if (uidTaxista.isBlank()) {
            carreras = emptyList()
            cargando = false
            onDispose { }
        } else {
            cargando = true
            val escucha = db.collection("viajes")
                .whereEqualTo("uidTaxista", uidTaxista)
                .addSnapshotListener { instantanea, excepcion ->
                    if (excepcion != null) {
                        error = "No se pudieron cargar las carreras."
                        cargando = false
                    } else if (instantanea != null) {
                        error = ""
                        carreras = instantanea.documents
                            .filter { it.getString("estado").equals("activa", ignoreCase = true) }
                            .map { it.aCarreraActiva() }
                            .sortedBy { it.inicioViaje?.seconds ?: 0L }
                        cargando = false
                    }
                }
            onDispose { escucha.remove() }
        }
    }

    LaunchedEffect(kilometrosFinalizada) {
        if (kilometrosFinalizada != null) {
            delay(5_000)
            kilometrosFinalizada = null
        }
    }

    Scaffold(
        modifier = modifier,
        containerColor = Paleta.Fondo,
        bottomBar = {
            BarraInferior(
                pestanaActual = Pestana.ACTIVAS,
                carrerasActivas = carrerasActivas,
                onSeleccionar = { destino ->
                    if (destino != Pestana.ACTIVAS) {
                        onCambiarPestana(destino)
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Paleta.Fondo)
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
            ) {
                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "Carreras activas",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Paleta.Texto
                )
                Text(
                    text = "${carreras.size} ${if (carreras.size == 1) "pasajero" else "pasajeros"} en curso",
                    fontSize = 13.sp,
                    color = Paleta.TextoSuave
                )

                Spacer(modifier = Modifier.height(16.dp))

                when {
                    cargando -> Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = Paleta.Amarillo)
                    }

                    error.isNotEmpty() -> Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = error, color = Paleta.Rojo, textAlign = TextAlign.Center)
                    }

                    carreras.isEmpty() -> EstadoSinCarreras(
                        alNuevaCarrera = { onCambiarPestana(Pestana.NUEVA_CARRERA) }
                    )

                    else -> LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 120.dp)
                    ) {
                        items(carreras, key = { it.id }) { carrera ->
                            TarjetaCarreraActiva(
                                carrera = carrera,
                                ahora = ahora,
                                alFinalizar = { seleccionada = carrera }
                            )
                        }
                    }
                }
            }

            if (carreras.isNotEmpty()) {
                Button(
                    onClick = { onCambiarPestana(Pestana.NUEVA_CARRERA) },
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Paleta.Amarillo,
                        contentColor = Paleta.Texto
                    ),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 16.dp, bottom = 16.dp)
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Nueva carrera", fontWeight = FontWeight.Bold)
                }
            }

            kilometrosFinalizada?.let { kilometros ->
                Surface(
                    color = Paleta.Oscuro,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Carrera finalizada · ${String.format(Locale.US, "%.1f", kilometros)} km",
                            color = Paleta.Tarjeta,
                            fontSize = 13.sp,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(
                            onClick = {
                                kilometrosFinalizada = null
                                onCambiarPestana(Pestana.HISTORIAL)
                            }
                        ) {
                            Text(
                                text = "Ver historial",
                                color = Paleta.Amarillo,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }

    seleccionada?.let { carrera ->
        Screen_FinalizarCarrera(
            carrera = carrera,
            onCerrar = { seleccionada = null },
            onFinalizada = { kilometros ->
                seleccionada = null
                kilometrosFinalizada = kilometros
            }
        )
    }
}

@Composable
private fun TarjetaCarreraActiva(
    carrera: CarreraActiva,
    ahora: Long,
    alFinalizar: () -> Unit
) {
    Surface(
        color = Paleta.Tarjeta,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, Paleta.Borde),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(color = Paleta.VerdeFondo, shape = RoundedCornerShape(50)) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(Paleta.Verde)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "ACTIVA",
                            color = Paleta.Verde,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = formatearHoraActiva(carrera.inicioViaje),
                    color = Paleta.TextoSuave,
                    fontSize = 12.sp
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(verticalAlignment = Alignment.Top) {
                Icon(
                    imageVector = Icons.Filled.LocationOn,
                    contentDescription = null,
                    tint = Paleta.Amarillo,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Column {
                    Text(
                        text = carrera.barrioOrigen.ifBlank { "Sin identificar" },
                        fontWeight = FontWeight.Bold,
                        color = Paleta.Texto,
                        fontSize = 16.sp
                    )
                    Text(text = "Abordaje", color = Paleta.TextoSuave, fontSize = 11.sp)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Schedule,
                    contentDescription = null,
                    tint = Paleta.TextoSuave,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = formatearTiempoEnCurso(carrera, ahora),
                    color = Paleta.Texto,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = alFinalizar,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Paleta.Amarillo,
                    contentColor = Paleta.Texto
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
            ) {
                Icon(Icons.Filled.Flag, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Finalizar", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun EstadoSinCarreras(alNuevaCarrera: () -> Unit) {
    Surface(
        color = Paleta.Tarjeta,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 36.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(84.dp)
                    .clip(CircleShape)
                    .background(Paleta.AmarilloSuave),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.DirectionsCar,
                    contentDescription = null,
                    tint = Paleta.Amarillo,
                    modifier = Modifier.size(44.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "No tienes carreras activas",
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                color = Paleta.Texto
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Inicia una nueva cuando abordes a un pasajero",
                color = Paleta.TextoSuave,
                fontSize = 13.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = alNuevaCarrera,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Paleta.Amarillo,
                    contentColor = Paleta.Texto
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
            ) {
                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Nueva carrera", fontWeight = FontWeight.Bold)
            }
        }
    }
}
