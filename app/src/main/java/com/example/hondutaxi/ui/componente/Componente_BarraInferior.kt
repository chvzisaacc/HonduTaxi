package com.example.hondutaxi.ui.componente

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import com.example.hondutaxi.ui.theme.Amarillo
import com.example.hondutaxi.ui.theme.Blanco
import com.example.hondutaxi.ui.theme.Gris
import com.example.hondutaxi.ui.theme.HonduTaxiTheme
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
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Blanco)
    ){
        HorizontalDivider(color = androidx.compose.ui.graphics.Color(0xFFE0E0E0))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Blanco)
                .navigationBarsPadding()
                .padding(vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {

            Pestana.entries.forEach { pestana ->

                val seleccionada = pestana == pestanaActual

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onSeleccionar(pestana) },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(contentAlignment = Alignment.Center){
                        // Icono con hover si esta seleccionado
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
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
                                    .offset(x = (-6).dp, y = (-2).dp)
                                    .size(20.dp)
                                    .background(Amarillo, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {

                                Text(
                                    text = if (carrerasActivas > 99) "99+" else carrerasActivas.toString(),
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

@Preview(showBackground = true)
@Composable
fun BarraInferiorPreview(){
    var seleccionada by remember { mutableStateOf(Pestana.DASHBOARD) }
    HonduTaxiTheme{
        BarraInferior(
            pestanaActual = seleccionada,
            carrerasActivas = 3,
            onSeleccionar = {seleccionada = it}
        )
    }
}