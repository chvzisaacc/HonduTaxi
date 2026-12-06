package com.example.hondutaxi

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.hondutaxi.activas.ActivasConfig
import com.example.hondutaxi.activas.ActivasRoute
import com.example.hondutaxi.activas.ActivasViewModel
import com.example.hondutaxi.activas.BarraInferiorActivas
import com.example.hondutaxi.ui.theme.HonduTaxiTheme
import com.google.firebase.auth.FirebaseAuth

/**
 * TEMPORAL (rama Branch/DC): lanza solo el módulo Activas para probarlo.
 * Al integrar con el equipo, NO se sube este archivo.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HonduTaxiTheme(dynamicColor = false) {
                val uid = FirebaseAuth.getInstance().currentUser?.uid
                    ?: if (ActivasConfig.MODO_PRUEBA) ActivasConfig.UID_PRUEBA else null
                var contador by remember { mutableIntStateOf(0) }
                val vm: ActivasViewModel = viewModel()

                Column(Modifier.fillMaxSize()) {
                    if (uid == null) {
                        Text("Inicia sesión para ver tus carreras activas", Modifier.statusBarsPadding())
                    } else {
                        ActivasRoute(
                            uid = uid,
                            onNuevaCarrera = { vm.crearCarreraDePrueba() }, // TEMPORAL: lo reemplaza Luis
                            onVerHistorial = { },
                            onContador = { contador = it },
                            modifier = Modifier.weight(1f).statusBarsPadding(),
                            vm = vm
                        )
                        BarraInferiorActivas(contador)
                    }
                }
            }
        }
    }
}