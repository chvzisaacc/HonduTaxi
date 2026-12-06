package com.example.hondutaxi.activas

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Pantallas 2, 3, 4 y 6: modal "Finalizar carrera" con sus estados
 * (inicial, zona seleccionada, finalizando y GPS no disponible).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FinalizarCarreraSheet(
    ui: FinalizarUi,
    onDepartamento: (String) -> Unit,
    onBuscar: (String) -> Unit,
    onZona: (Zona) -> Unit,
    onAgregarZona: () -> Unit,
    onConfirmar: () -> Unit,
    onCancelar: () -> Unit
) {
    val finalizando = ui.fase == FaseFinalizar.Finalizando
    ModalBottomSheet(
        onDismissRequest = onCancelar,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Paleta.Tarjeta
    ) {
        Column(Modifier.padding(horizontal = 20.dp).navigationBarsPadding()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Finalizar carrera", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Paleta.Texto,
                    modifier = Modifier.weight(1f))
                IconButton(onClick = onCancelar, enabled = !finalizando) {
                    Icon(Icons.Default.Close, "Cerrar")
                }
            }
            Text(
                "Abordaje: ${ui.carrera.barrioOrigen.ifBlank { "Sin identificar" }} · Inicio ${horaInicio(ui.carrera)}",
                color = Paleta.TextoSuave, fontSize = 12.sp
            )
            Spacer(Modifier.height(16.dp))

            Etiqueta("Departamento")
            SelectorDepartamento(ui.departamento, enabled = !finalizando, onSeleccion = onDepartamento)
            Spacer(Modifier.height(14.dp))

            Etiqueta("Zona de bajada")
            SelectorZona(ui, enabled = !finalizando, onBuscar = onBuscar, onZona = onZona)

            if (ui.fase == FaseFinalizar.GpsNoDisponible) {
                Spacer(Modifier.height(12.dp))
                CajaError(
                    "No pudimos obtener tu ubicación.\nActiva el GPS para finalizar",
                    textoBoton = "Reintentar",
                    onBoton = onConfirmar
                )
            }
            (ui.fase as? FaseFinalizar.Error)?.let {
                Spacer(Modifier.height(12.dp))
                CajaError(it.mensaje, textoBoton = "Reintentar", onBoton = onConfirmar)
            }

            Spacer(Modifier.height(10.dp))
            Text(
                "¿No encuentras tu zona? Agregar zona",
                color = Paleta.Azul, fontSize = 12.sp,
                modifier = Modifier.clickable(enabled = !finalizando, onClick = onAgregarZona)
            )
            Spacer(Modifier.height(14.dp))

            val puedeConfirmar = ui.zona != null && ui.fase == FaseFinalizar.Editando
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(
                    onClick = onCancelar, enabled = !finalizando,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Paleta.Borde),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) { Text("Cancelar", color = Paleta.Texto) }

                Button(
                    onClick = onConfirmar,
                    enabled = puedeConfirmar || finalizando,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Paleta.Amarillo, contentColor = Paleta.Texto,
                        disabledContainerColor = if (finalizando) Paleta.Amarillo else Paleta.Deshabilitado,
                        disabledContentColor = if (finalizando) Paleta.Texto else Paleta.TextoDeshabilitado
                    ),
                    modifier = Modifier.weight(1.6f).height(48.dp)
                ) {
                    if (finalizando) {
                        CircularProgressIndicator(Modifier.size(18.dp), color = Paleta.Texto, strokeWidth = 2.dp)
                        Spacer(Modifier.width(8.dp))
                        Text("Finalizando...", fontWeight = FontWeight.Bold)
                    } else {
                        Text("Confirmar finalización", fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                "Se guardará tu ubicación actual y la distancia recorrida",
                color = Paleta.TextoSuave, fontSize = 11.sp, textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun Etiqueta(texto: String) {
    Text(texto, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = Paleta.Texto)
    Spacer(Modifier.height(6.dp))
}

@Composable
private fun SelectorDepartamento(actual: String, enabled: Boolean, onSeleccion: (String) -> Unit) {
    var abierto by remember { mutableStateOf(false) }
    Box {
        Surface(
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, Paleta.Borde),
            color = Paleta.Tarjeta,
            modifier = Modifier.fillMaxWidth().clickable(enabled = enabled) { abierto = true }
        ) {
            Row(Modifier.padding(horizontal = 14.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(actual, color = Paleta.Texto, modifier = Modifier.weight(1f))
                Icon(Icons.Default.ArrowDropDown, null, tint = Paleta.TextoSuave)
            }
        }
        DropdownMenu(expanded = abierto, onDismissRequest = { abierto = false }) {
            ActivasConfig.DEPARTAMENTOS.forEach { dep ->
                DropdownMenuItem(text = { Text(dep) }, onClick = {
                    abierto = false
                    onSeleccion(dep)
                })
            }
        }
    }
}

@Composable
private fun SelectorZona(ui: FinalizarUi, enabled: Boolean, onBuscar: (String) -> Unit, onZona: (Zona) -> Unit) {
    var abierto by remember { mutableStateOf(false) }
    Column {
        OutlinedTextField(
            value = ui.busqueda,
            onValueChange = {
                onBuscar(it)
                abierto = true
            },
            enabled = enabled,
            singleLine = true,
            placeholder = { Text("Busca el barrio o colonia de destino", fontSize = 13.sp) },
            leadingIcon = { Icon(Icons.Default.Search, null) },
            trailingIcon = {
                IconButton(onClick = { abierto = !abierto }, enabled = enabled) {
                    Icon(Icons.Default.ArrowDropDown, "Ver zonas")
                }
            },
            shape = RoundedCornerShape(10.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Paleta.Amarillo, unfocusedBorderColor = Paleta.Borde
            ),
            modifier = Modifier.fillMaxWidth()
        )
        if (abierto && enabled) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, Paleta.Borde),
                color = Paleta.Tarjeta,
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
            ) {
                when {
                    ui.cargandoZonas -> Box(Modifier.fillMaxWidth().padding(16.dp), Alignment.Center) {
                        CircularProgressIndicator(Modifier.size(20.dp), color = Paleta.Amarillo, strokeWidth = 2.dp)
                    }

                    ui.zonasFiltradas.isEmpty() -> Text(
                        "No hay zonas que coincidan", color = Paleta.TextoSuave, fontSize = 13.sp,
                        modifier = Modifier.padding(14.dp)
                    )

                    else -> LazyColumn(Modifier.heightIn(max = 180.dp)) {
                        items(ui.zonasFiltradas, key = { it.id }) { z ->
                            Column(
                                Modifier.fillMaxWidth()
                                    .clickable {
                                        abierto = false
                                        onZona(z)
                                    }
                                    .padding(horizontal = 14.dp, vertical = 10.dp)
                            ) {
                                Text(z.nombre, color = Paleta.Texto, fontWeight = FontWeight.Medium)
                                if (z.sector.isNotBlank()) {
                                    Text(z.sector, color = Paleta.TextoSuave, fontSize = 11.sp)
                                }
                            }
                            HorizontalDivider(color = Paleta.Borde)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CajaError(mensaje: String, textoBoton: String, onBoton: () -> Unit) {
    Surface(color = Paleta.RojoFondo, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Icon(Icons.Default.Warning, null, tint = Paleta.Rojo, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(mensaje, color = Paleta.Rojo, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            }
            Spacer(Modifier.height(8.dp))
            OutlinedButton(
                onClick = onBoton,
                border = BorderStroke(1.dp, Paleta.Rojo),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.height(34.dp)
            ) { Text(textoBoton, color = Paleta.Rojo, fontSize = 12.sp) }
        }
    }
}
