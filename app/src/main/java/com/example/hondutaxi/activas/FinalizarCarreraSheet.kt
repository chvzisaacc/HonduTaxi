package com.example.hondutaxi.activas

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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Modal "Finalizar carrera" con departamento y zona de bajada AUTOMÁTICOS (según Figma).
 * Estados: detectando, listo, finalizando, GPS no disponible y error al guardar.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FinalizarCarreraSheet(
    ui: FinalizarUi,
    onReintentarGps: () -> Unit,
    onConfirmar: () -> Unit,
    onCancelar: () -> Unit
) {
    val fase = ui.fase
    val detectando = fase == FaseFinalizar.Detectando
    val finalizando = fase == FaseFinalizar.Finalizando
    val sinGps = fase == FaseFinalizar.GpsNoDisponible
    val d = ui.deteccion

    val textoDepartamento = when {
        detectando -> "Detectando..."
        sinGps -> "No disponible"
        else -> d?.departamento?.ifBlank { Ubicacion.NO_IDENTIFICADO } ?: "No disponible"
    }
    val textoZona = when {
        detectando -> "Detectando..."
        sinGps -> "Ubicación no disponible"
        else -> d?.barrio ?: "Ubicación no disponible"
    }
    val ayuda = if (sinGps) "Activa tu ubicación para detectar la zona de bajada"
    else "Zona detectada automáticamente con tu GPS"

    ModalBottomSheet(
        onDismissRequest = onCancelar,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Paleta.Tarjeta
    ) {
        Column(Modifier.padding(horizontal = 20.dp).navigationBarsPadding()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Finalizar carrera", fontWeight = FontWeight.Bold, fontSize = 18.sp,
                    color = Paleta.Texto, modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onCancelar, enabled = !finalizando) {
                    Icon(Icons.Default.Close, "Cerrar")
                }
            }
            Text(
                "Abordaje: ${ui.carrera.barrioOrigen.ifBlank { "Sin identificar" }} · Inicio ${horaInicio(ui.carrera)}",
                color = Paleta.TextoSuave, fontSize = 12.sp
            )
            Spacer(Modifier.height(16.dp))

            Etiqueta("Departamento detectado")
            CampoBloqueado(textoDepartamento, cargando = detectando)
            Spacer(Modifier.height(14.dp))

            Etiqueta("Zona de bajada · Automática")
            CampoBloqueado(textoZona, cargando = detectando)

            if (sinGps) {
                Spacer(Modifier.height(12.dp))
                CajaError(
                    "No pudimos obtener tu ubicación.\nActiva el GPS para finalizar",
                    textoBoton = "Reintentar",
                    onBoton = onReintentarGps
                )
            }
            (fase as? FaseFinalizar.Error)?.let {
                Spacer(Modifier.height(12.dp))
                CajaError(it.mensaje, textoBoton = "Reintentar", onBoton = onConfirmar)
            }

            Spacer(Modifier.height(10.dp))
            Text(ayuda, color = Paleta.TextoSuave, fontSize = 11.sp)
            Spacer(Modifier.height(14.dp))

            val puedeConfirmar = fase == FaseFinalizar.Listo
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

/** Campo de solo lectura con candado (no se puede editar). */
@Composable
private fun CampoBloqueado(texto: String, cargando: Boolean) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = Paleta.Fondo,
        border = BorderStroke(1.dp, Paleta.Borde),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (cargando) {
                CircularProgressIndicator(Modifier.size(16.dp), color = Paleta.Amarillo, strokeWidth = 2.dp)
                Spacer(Modifier.width(8.dp))
            }
            Text(texto, color = Paleta.Texto, modifier = Modifier.weight(1f))
            Icon(Icons.Default.Lock, null, tint = Paleta.TextoSuave, modifier = Modifier.size(18.dp))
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
