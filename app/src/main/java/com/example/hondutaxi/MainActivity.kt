package com.example.hondutaxi

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.example.hondutaxi.ui.componente.BarraInferior
import com.example.hondutaxi.ui.componente.Pestana
import com.example.hondutaxi.ui.screens.CompletarPerfilScreen
import com.example.hondutaxi.ui.screens.LoginScreen
import com.example.hondutaxi.ui.screens.RegistroScreen
import com.example.hondutaxi.ui.screens.Screen_Dashboard
import com.example.hondutaxi.ui.screens.Screen_NuevaCarrera
import com.example.hondutaxi.ui.theme.HonduTaxiTheme
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Locale
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment

private enum class PantallaActual {
    LOGIN,
    REGISTRO,
    COMPLETAR_PERFIL,
    DASHBOARD,
    NUEVA_CARRERA,
    ACTIVAS,
    HISTORIAL
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            HonduTaxiTheme {
                val context = LocalContext.current
                val db = remember { FirebaseFirestore.getInstance() }

                var pantalla by remember { mutableStateOf(PantallaActual.LOGIN) }

                // Datos temporales de google cuando no se completa el perfil
                var uidGoogle by remember { mutableStateOf("") }
                var nombreGoogle by remember { mutableStateOf("") }
                var correoGoogle by remember { mutableStateOf("") }

                // Taxista Activo
                var taxistaUidActivo by remember { mutableStateOf("") }
                var taxistaPlacaActiva by remember {mutableStateOf("")}
                var carrerasActivasCount by remember {mutableStateOf(0)}

                //Contador en tiempo real para carreras activas
                DisposableEffect(taxistaUidActivo) {
                    if(taxistaUidActivo.isBlank()){
                        carrerasActivasCount = 0
                        onDispose {}
                    }else{
                       val listener = db.collection("viajes")
                           .whereEqualTo("uidTaxista", taxistaUidActivo)
                           .addSnapshotListener { snapshots, _ ->
                               if(snapshots != null){
                                   carrerasActivasCount = snapshots.documents.count {
                                       it.getString("estado").equals("activa", ignoreCase = true)
                                   }
                               }
                           }
                        onDispose { listener.remove() }
                    }
                }

                fun navegarDesdeBarra(pestana: Pestana){
                    pantalla = when(pestana){
                        Pestana.DASHBOARD -> PantallaActual.DASHBOARD
                        Pestana.NUEVA_CARRERA -> PantallaActual.NUEVA_CARRERA
                        Pestana.ACTIVAS -> PantallaActual.ACTIVAS
                        Pestana.HISTORIAL -> PantallaActual.HISTORIAL
                    }
                }

                fun entrarAlDashboardConUid(uid: String){
                    taxistaUidActivo = uid
                    db.collection("taxistas").document(uid).get()
                        .addOnSuccessListener { doc ->
                            taxistaPlacaActiva = doc.getString("placa")?:""
                        }
                    pantalla = PantallaActual.DASHBOARD
                }
                when (pantalla) {
                    PantallaActual.LOGIN -> {
                        Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                            LoginScreen(
                                modifier = Modifier.padding(innerPadding),
                                onRegistrarse = {
                                    pantalla = PantallaActual.REGISTRO
                                },
                                onLoginGoogleExitoso = { uid ->
                                    entrarAlDashboardConUid(uid)
                                },
                                onAbrirCompletarPerfil = { uid, nombre, correo ->
                                    uidGoogle = uid
                                    nombreGoogle = nombre
                                    correoGoogle = correo
                                    pantalla = PantallaActual.COMPLETAR_PERFIL
                                },
                                onIniciarSesion = { placa, clave ->
                                    val placaLimpia = placa.trim().uppercase(Locale.ROOT)
                                    val claveLimpia = clave.trim()

                                    db.collection("taxistas")
                                        .whereEqualTo("placa", placaLimpia)
                                        .limit(1)
                                        .get()
                                        .addOnSuccessListener { resultado ->
                                            if (resultado.isEmpty) {
                                                Toast.makeText(
                                                    context,
                                                    "No existe una cuenta con esa placa",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            } else {
                                                val doc = resultado.documents.first()
                                                val claveGuardada = doc.getString("clave") ?: ""
                                                val estadoActivo = doc.getBoolean("estado") ?: true

                                                if (!estadoActivo) {
                                                    Toast.makeText(
                                                        context,
                                                        "Esta cuenta de conductor está inactiva",
                                                        Toast.LENGTH_SHORT
                                                    ).show()
                                                } else if (claveGuardada == claveLimpia) {
                                                    taxistaUidActivo = doc.id
                                                    taxistaPlacaActiva = doc.getString("placa") ?: placaLimpia
                                                    Toast.makeText(
                                                        context,
                                                        "Bienvenido ${doc.getString("nombre") ?: ""}",
                                                        Toast.LENGTH_SHORT
                                                    ).show()
                                                    pantalla = PantallaActual.DASHBOARD
                                                } else {
                                                    Toast.makeText(
                                                        context,
                                                        "Contraseña incorrecta",
                                                        Toast.LENGTH_SHORT
                                                    ).show()
                                                }
                                            }
                                        }
                                        .addOnFailureListener { e ->
                                            Toast.makeText(
                                                context,
                                                "Error al iniciar sesión: ${e.message}",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                }

                            )
                        }
                    }

                        PantallaActual.REGISTRO -> {
                            Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                                RegistroScreen(
                                    modifier = Modifier.padding(innerPadding),
                                    onCrearCuenta = {
                                        pantalla = PantallaActual.LOGIN
                                    },
                                    onIniciarSesion = {
                                        pantalla = PantallaActual.LOGIN
                                    }
                                )
                            }
                        }

                        PantallaActual.COMPLETAR_PERFIL -> {
                            Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                                CompletarPerfilScreen(
                                    modifier = Modifier.padding(innerPadding),
                                    uid = uidGoogle,
                                    nombreGoogle = nombreGoogle,
                                    correoGoogle = correoGoogle,
                                    onGuardarExitoso = {
                                        entrarAlDashboardConUid(uidGoogle)
                                    },
                                    onUsarOtraCuenta = {
                                        pantalla = PantallaActual.LOGIN
                                    }
                                )
                            }
                        }

                        PantallaActual.DASHBOARD -> {
                            Screen_Dashboard(
                                uidTaxista = taxistaUidActivo,
                                onCerrarSesion = {
                                    taxistaUidActivo = ""
                                    taxistaPlacaActiva =""
                                    pantalla = PantallaActual.LOGIN
                                },
                                onCambiarPestana = {navegarDesdeBarra(it)}
                            )
                        }
                            PantallaActual.NUEVA_CARRERA -> {
                                Screen_NuevaCarrera(
                                    uidTaxista = taxistaUidActivo,
                                    placa = taxistaPlacaActiva,
                                    carrerasActivas = carrerasActivasCount,
                                    alAbrirActivas = {pantalla = PantallaActual.ACTIVAS},
                                    onCambiarPestana = {navegarDesdeBarra(it)}
                                )
                            }
                            PantallaActual.ACTIVAS -> {
                                Scaffold(
                                    bottomBar = {
                                        BarraInferior(
                                            pestanaActual = Pestana.ACTIVAS,
                                            carrerasActivas = carrerasActivasCount,
                                            onSeleccionar = { navegarDesdeBarra(it) }
                                        )
                                    }
                                ) {
                                    innerPadding ->
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(innerPadding),
                                        contentAlignment = Alignment.Center
                                    ){
                                        Text("Careras Activas ($carrerasActivasCount")
                                    }
                                }
                            }
                            PantallaActual.HISTORIAL ->{
                                Scaffold(
                                    bottomBar = {
                                        BarraInferior(
                                            pestanaActual = Pestana.HISTORIAL,
                                            carrerasActivas = carrerasActivasCount,
                                            onSeleccionar = {navegarDesdeBarra(it)}
                                        )
                                    }
                                ) {
                                    innerPadding ->
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(innerPadding),
                                        contentAlignment = Alignment.Center
                                    ){
                                        Text("Historial de Carreras")
                                    }
                                }
                            }
                    }
                }
            }
        }
    }