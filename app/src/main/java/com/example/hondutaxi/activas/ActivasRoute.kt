package com.example.hondutaxi.activas

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

/**
 * Punto de entrada del módulo. Se llama desde la navegación del equipo:
 *
 *   ActivasRoute(uid = uidDelTaxista, onNuevaCarrera = {...}, onVerHistorial = {...})
 *
 * [onContador] avisa cuántas carreras activas hay (para el contador de la barra inferior).
 */
@Composable
fun ActivasRoute(
    uid: String,
    onNuevaCarrera: () -> Unit,
    onVerHistorial: () -> Unit,
    modifier: Modifier = Modifier,
    onContador: (Int) -> Unit = {},
    vm: ActivasViewModel = viewModel()
) {
    val ui by vm.ui.collectAsStateWithLifecycle()
    val contexto = LocalContext.current

    LaunchedEffect(uid) { vm.iniciar(uid) }
    LaunchedEffect(ui.carreras.size) { onContador(ui.carreras.size) }

    // Carrera que el taxista quiere finalizar mientras se pide el permiso de ubicación.
    var pendiente by remember { mutableStateOf<Carrera?>(null) }
    val pedirPermiso = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        val carrera = pendiente
        pendiente = null
        // Con o sin permiso se abre el modal; sin permiso mostrará "GPS no disponible".
        if (carrera != null) vm.abrirFinalizar(carrera) else vm.detectar()
    }

    Box(modifier) {
        ActivasScreen(
            ui = ui,
            onFinalizar = { carrera ->
                if (Ubicacion.tienePermiso(contexto)) vm.abrirFinalizar(carrera)
                else {
                    pendiente = carrera
                    pedirPermiso.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                }
            },
            onNuevaCarrera = onNuevaCarrera,
            onVerHistorial = onVerHistorial,
            onCerrarAviso = vm::cerrarAviso
        )
        ui.finalizando?.let { f ->
            FinalizarCarreraSheet(
                ui = f,
                onReintentarGps = {
                    if (Ubicacion.tienePermiso(contexto)) vm.detectar()
                    else pedirPermiso.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                },
                onConfirmar = vm::confirmar,
                onCancelar = vm::cancelar
            )
        }
    }
}

/** Barra inferior con el contador de activas (solo para probar el módulo solo; el equipo tiene la suya). */
@Composable
fun BarraInferiorActivas(contador: Int, modifier: Modifier = Modifier) {
    val items = listOf("Dashboard", "Nueva carrera", "Activas", "Historial", "Zonas")
    Surface(color = Paleta.Tarjeta, shadowElevation = 8.dp, modifier = modifier.fillMaxWidth()) {
        Row(Modifier.navigationBarsPadding().padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            items.forEach { nombre ->
                val activo = nombre == "Activas"
                Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    Surface(
                        color = if (activo) Paleta.Amarillo else Paleta.Tarjeta,
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Text(
                            if (activo && contador > 0) "$nombre ($contador)" else nombre,
                            fontSize = 11.sp,
                            fontWeight = if (activo) FontWeight.Bold else FontWeight.Normal,
                            color = if (activo) Paleta.Texto else Paleta.TextoSuave,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }
    }
}
