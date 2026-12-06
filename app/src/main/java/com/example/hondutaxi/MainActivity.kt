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
import com.example.hondutaxi.ui.screens.CompletarPerfilScreen
import com.example.hondutaxi.ui.screens.LoginScreen
import com.example.hondutaxi.ui.screens.RegistroScreen
import com.example.hondutaxi.ui.screens.Screen_Dashboard
import com.example.hondutaxi.ui.theme.HonduTaxiTheme
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Locale

private enum class PantallaActual {
    LOGIN,
    REGISTRO,
    COMPLETAR_PERFIL,
    DASHBOARD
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

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    when (pantalla) {
                        PantallaActual.LOGIN -> {
                            LoginScreen(
                                modifier = Modifier.padding(innerPadding),
                                onRegistrarse = {
                                    pantalla = PantallaActual.REGISTRO
                                },
                                onLoginGoogleExitoso = { uid ->
                                    taxistaUidActivo = uid
                                    pantalla = PantallaActual.DASHBOARD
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

                        PantallaActual.REGISTRO -> {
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

                        PantallaActual.COMPLETAR_PERFIL -> {
                            CompletarPerfilScreen(
                                modifier = Modifier.padding(innerPadding),
                                uid = uidGoogle,
                                nombreGoogle = nombreGoogle,
                                correoGoogle = correoGoogle,
                                onGuardarExitoso = {
                                    taxistaUidActivo = uidGoogle
                                    pantalla = PantallaActual.DASHBOARD
                                },
                                onUsarOtraCuenta = {
                                    pantalla = PantallaActual.LOGIN
                                }
                            )
                        }

                        PantallaActual.DASHBOARD -> {
                            Screen_Dashboard(
                                uidTaxista = taxistaUidActivo,
                                onCerrarSesion = {
                                    taxistaUidActivo = ""
                                    pantalla = PantallaActual.LOGIN
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}