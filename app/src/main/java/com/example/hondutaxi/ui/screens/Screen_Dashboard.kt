package com.example.hondutaxi.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.hondutaxi.ui.modales.Modal_MiPerfil
import com.example.hondutaxi.ui.theme.*
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Calendar
import java.util.Date
import com.example.hondutaxi.ui.componente.BarraInferior
import com.example.hondutaxi.ui.componente.Pestana

private data class CarreraDashboard(
    val inicio: Date,
    val distancia: Double,
    val origen: String,
    val destino: String
)

@Composable
fun Screen_Dashboard(
    uidTaxista: String = "",
    onCerrarSesion: () -> Unit = {},
    onCambiarPestana: (Pestana) -> Unit = {}
) {
    val usuario = FirebaseAuth.getInstance().currentUser
    val uidActivo = uidTaxista.ifBlank { usuario?.uid?:"" }
    val db = FirebaseFirestore.getInstance()

    var nombre by remember { mutableStateOf("Taxista") }
    var fecha by remember { mutableStateOf(Calendar.getInstance()) }
    var finalizadas by remember { mutableStateOf(listOf<CarreraDashboard>()) }
    var activas by remember { mutableIntStateOf(0) }
    var cargando by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf("") }
    var mostrarPerfil by remember { mutableStateOf(false) }

    fun irAHoy() {
        fecha = Calendar.getInstance()
    }

    LaunchedEffect(uidActivo) {
        if (uidActivo.isNotBlank()) {
            db.collection("taxistas")
                .document(uidActivo)
                .get()
                .addOnSuccessListener { documento ->
                    nombre = documento.getString("nombre") ?: "Taxista"
                }
        } else {
            nombre = "Taxista"
        }
    }

    fun cargarCarreras() {
        if (uidActivo.isBlank()) {
            error = "No hay una sesión activa."
            finalizadas = emptyList()
            activas = 0
            cargando = false
            return
        }

        val inicioDia = (fecha.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val finDia = (inicioDia.clone() as Calendar).apply {
            add(Calendar.DAY_OF_MONTH, 1)
        }

        cargando = true
        error = ""


        db.collection("viajes")
            .whereEqualTo("uidTaxista", uidActivo)
            .get()
            .addOnSuccessListener { documentos ->
                val viajes = documentos.documents

                activas = viajes.count {
                    it.getString("estado") == "activa"
                }


                finalizadas = viajes.mapNotNull { viaje ->
                    val fin = viaje.getTimestamp("finViaje")?.toDate()
                    val inicio = viaje.getTimestamp("inicioViaje")?.toDate()

                    if (
                        viaje.getString("estado") == "finalizada" &&
                        fin != null &&
                        !fin.before(inicioDia.time) &&
                        fin.before(finDia.time)
                    ) {
                        CarreraDashboard(
                            inicio = inicio ?: fin,
                            distancia = viaje.getDouble("distanciaRecorrida") ?: 0.0,
                            origen = viaje.getString("barrioOrigen") ?: "",
                            destino = viaje.getString("barrioDestino") ?: ""
                        )
                    } else {
                        null
                    }
                }

                cargando = false
            }
            .addOnFailureListener {
                error = "No se pudieron cargar las carreras."
                finalizadas = emptyList()
                activas = 0
                cargando = false
            }
    }

    LaunchedEffect(fecha.timeInMillis, uidActivo) {
        cargarCarreras()
    }

    val distanciaTotal = finalizadas.sumOf { it.distancia }

    val carrerasPorHora = (0..23).map { hora ->
        hora to finalizadas.count {
            Calendar.getInstance().apply {
                time = it.inicio
            }.get(Calendar.HOUR_OF_DAY) == hora
        }
    }

    val horaPico = carrerasPorHora.maxByOrNull { it.second }

    val barrios = finalizadas
        .flatMap { listOf(it.origen, it.destino) }
        .filter { it.isNotBlank() }
        .groupingBy { it }
        .eachCount()
        .toList()
        .sortedByDescending { it.second }
        .take(5)
    Scaffold(
        containerColor = GrisClaro,
        bottomBar = {
            BarraInferior(
                pestanaActual = Pestana.DASHBOARD,
                carrerasActivas = activas,
                onSeleccionar = {
                    seleccionada ->
                    if(seleccionada != Pestana.DASHBOARD){
                        onCambiarPestana(seleccionada)
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(GrisClaro)
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(top = 30.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "Hola, $nombre 👋",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = Negro
                    )
                    Text("Tu resumen del día", color = Gris)
                }

                IconButton(onClick = { mostrarPerfil = true }) {
                    Icon(
                        Icons.Default.Person,
                        contentDescription = "Mi perfil",
                        tint = Negro
                    )
                }
            }

            Card(colors = CardDefaults.cardColors(containerColor = Blanco)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        TextButton(
                            onClick = {
                                fecha = (fecha.clone() as Calendar).apply {
                                    add(Calendar.DAY_OF_MONTH, -1)
                                }
                            }
                        ) {
                            Icon(
                                Icons.Default.ChevronLeft,
                                contentDescription = "Día anterior"
                            )
                        }

                        Button(
                            onClick = { irAHoy() },
                            modifier = Modifier.height(30.dp),
                            contentPadding = PaddingValues(
                                horizontal = 10.dp,
                                vertical = 0.dp
                            ),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Amarillo
                            )
                        ) {
                            Text(
                                "Hoy",
                                color = Negro,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Text(
                        "${fecha.get(Calendar.DAY_OF_MONTH)}/" +
                                "${fecha.get(Calendar.MONTH) + 1}/" +
                                "${fecha.get(Calendar.YEAR)}",
                        color = Negro
                    )

                    TextButton(
                        onClick = {
                            fecha = (fecha.clone() as Calendar).apply {
                                add(Calendar.DAY_OF_MONTH, 1)
                            }
                        }
                    ) {
                        Icon(
                            Icons.Default.ChevronRight,
                            contentDescription = "Día siguiente"
                        )
                    }
                }
            }

            if (cargando) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Amarillo)
                }
            } else if (error.isNotBlank()) {
                Text(error, color = MaterialTheme.colorScheme.error)

                Button(
                    onClick = { cargarCarreras() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Amarillo
                    )
                ) {
                    Text("Reintentar", color = Negro)
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TarjetaResumen(
                        "Finalizadas",
                        finalizadas.size.toString(),
                        "Carreras del día",
                        Icons.Default.Check,
                        Modifier.weight(1f)
                    )

                    TarjetaResumen(
                        "Activas ahora",
                        activas.toString(),
                        "En curso",
                        Icons.Default.LocalTaxi,
                        Modifier.weight(1f)
                    )
                }

                if (finalizadas.isNotEmpty()) {
                    Card(colors = CardDefaults.cardColors(containerColor = Blanco)) {
                        Column(Modifier.padding(16.dp)) {
                            Text("Distancia total", color = Gris)

                            Text(
                                "${"%.1f".format(distanciaTotal)} km",
                                fontSize = 30.sp,
                                fontWeight = FontWeight.Bold,
                                color = Negro
                            )

                            Text(
                                "De carreras finalizadas",
                                color = Gris,
                                fontSize = 12.sp
                            )
                        }
                    }

                    Card(colors = CardDefaults.cardColors(containerColor = Blanco)) {
                        Column(
                            Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                "Carreras por hora",
                                fontWeight = FontWeight.Bold
                            )

                            val maximo = (carrerasPorHora.maxOfOrNull { it.second } ?: 0)
                                .coerceAtLeast(1)
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .height(80.dp),
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                                verticalAlignment = Alignment.Bottom
                            ) {
                                carrerasPorHora.forEach { (_, cantidad) ->
                                    Box(
                                        Modifier
                                            .weight(1f)
                                            .height(
                                                (80f * cantidad / maximo).coerceAtLeast(
                                                    if (cantidad>0) 4f else 2f
                                                ).dp
                                            )
                                            .background(
                                                if(cantidad>0) Amarillo else GrisClaro,
                                                RoundedCornerShape(3.dp)
                                            )
                                    )
                                }
                            }
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ){
                                carrerasPorHora.forEach{(hora,_) ->
                                    Box(Modifier.weight(1f), contentAlignment = Alignment.Center){
                                        if(hora%3==0){
                                            Text(
                                                "$hora",
                                                fontSize = 9.sp,
                                                color = Gris,
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                        }
                                    }
                                }
                            }


                            if (horaPico != null && horaPico.second > 0) {
                                Text(
                                    "Hora pico: ${horaPico.first}:00 (${horaPico.second} carreras)",
                                    color = Gris,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }

                    Card(colors = CardDefaults.cardColors(containerColor = Blanco)) {
                        Column(
                            Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                "Barrios visitados",
                                fontWeight = FontWeight.Bold
                            )

                            barrios.forEach { (barrio, cantidad) ->
                                Row(
                                    Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Default.LocationOn,
                                        contentDescription = null,
                                        tint = Gris
                                    )

                                    Spacer(Modifier.width(8.dp))

                                    Text(
                                        barrio,
                                        Modifier.weight(1f),
                                        color = Negro
                                    )

                                    Text(
                                        "$cantidad",
                                        fontWeight = FontWeight.Bold,
                                        color = Negro
                                    )
                                }
                            }
                        }
                    }
                } else {
                    Card(colors = CardDefaults.cardColors(containerColor = Blanco)) {
                        Column(
                            Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                Icons.Default.LocalTaxi,
                                contentDescription = null,
                                tint = Amarillo,
                                modifier = Modifier.size(60.dp)
                            )

                            Text(
                                "Aún no hay carreras este día",
                                fontWeight = FontWeight.Bold,
                                color = Negro
                            )

                            Text(
                                "Elige otro día o consulta el resumen de hoy.",
                                color = Gris
                            )

                            Button(
                                onClick = { irAHoy() },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Amarillo
                                )
                            ) {
                                Text("Ver resumen de hoy", color = Negro)
                            }
                        }
                    }
                }
            }
        }
    }

    if (mostrarPerfil) {
        Modal_MiPerfil(
            nombre = nombre,
            onCerrar = { mostrarPerfil = false },
            onCerrarSesion = {
                mostrarPerfil = false
                FirebaseAuth.getInstance().signOut()
                onCerrarSesion()
            }
        )
    }
}

@Composable
private fun TarjetaResumen(
    titulo: String,
    valor: String,
    detalle: String,
    icono: ImageVector,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Blanco),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icono, contentDescription = null, tint = Gris)
                Spacer(Modifier.width(5.dp))
                Text(titulo, fontSize = 12.sp, color = Gris)
            }

            Text(
                valor,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Negro
            )

            Text(detalle, fontSize = 11.sp, color = Gris)
        }
    }
}
