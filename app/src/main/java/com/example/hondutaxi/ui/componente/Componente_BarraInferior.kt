package com.example.hondutaxi.ui.componente

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import com.example.hondutaxi.ui.theme.Amarillo
import com.example.hondutaxi.ui.theme.Blanco
import com.example.hondutaxi.ui.theme.Gris
import com.example.hondutaxi.ui.theme.Negro

// Menu inferior
enum class Pestana(
    val ruta: String,
    val titulo: String,
    val icono: ImageVector
) {
    DASHBOARD("DASHBOARD", "Dashboard", Icons.Filled.GridView),
    NUEVA_CARRERA("NUEVA_CARRERA", "Nueva carrera", Icons.Filled.Add),
    ACTIVAS("ACTIVAS", "Activas", Icons.Filled.DirectionsCar),
    HISTORIAL("HISTORIAL", "Historial", Icons.Filled.History)
}

@Composable
fun BarraInferior(
    pestanaActual: Pestana,
    carrerasActivas: Int = 0,
    onSeleccionar: (Pestana) -> Unit
) {

    Column {

        HorizontalDivider(color = androidx.compose.ui.graphics.Color(0xFFE0E0E0))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Blanco)
                .navigationBarsPadding()
                .padding(vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceAround
        ) {

            Pestana.values().forEach { pestana ->

                val seleccionada = pestana == pestanaActual

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onSeleccionar(pestana) },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Box {

                        // Icono con hover si esta seleccionado
                        Box(
                            modifier = Modifier
                                .background(
                                    if (seleccionada) Amarillo else Blanco,
                                    RoundedCornerShape(20.dp)
                                )
                                .padding(
                                    horizontal = 22.dp,
                                    vertical = 8.dp
                                ),
                            contentAlignment = Alignment.Center
                        ) {

                            Icon(
                                imageVector = pestana.icono,
                                contentDescription = pestana.titulo,
                                tint = Negro,
                                modifier = Modifier.size(26.dp)
                            )
                        }

                        // Carreras Activas
                        if (pestana == Pestana.ACTIVAS && carrerasActivas > 0) {

                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .size(20.dp)
                                    .background(Amarillo, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {

                                Text(
                                    text = carrerasActivas.toString(),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Negro
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = pestana.titulo,
                        fontSize = 12.sp,
                        fontWeight =
                            if (seleccionada)
                                FontWeight.Bold
                            else
                                FontWeight.Normal,
                        color = if (seleccionada) Negro else Gris
                    )
                }
            }
        }
    }
}