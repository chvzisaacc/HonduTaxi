package com.example.hondutaxi.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import com.example.hondutaxi.R
import com.example.hondutaxi.ui.modales.FlujoRecuperarContrasenaModal
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions


import com.example.hondutaxi.ui.theme.Amarillo
import com.example.hondutaxi.ui.theme.AzulElectrico
import com.example.hondutaxi.ui.theme.Blanco
import com.example.hondutaxi.ui.theme.Gris
import com.example.hondutaxi.ui.theme.GrisClaro
import com.example.hondutaxi.ui.theme.HonduTaxiTheme
import com.example.hondutaxi.ui.theme.Negro
import java.util.Locale

@Composable
fun LoginScreen(
    modifier: Modifier = Modifier,
    onIniciarSesion: (String, String) -> Unit = { _, _ -> },
    onRegistrarse: () -> Unit = {},
    onLoginGoogleExitoso: (String) -> Unit ={},
    onAbrirCompletarPerfil: (uid: String, nombre: String, correo:String)->Unit = {_,_,_->}
) {

    var placa by remember { mutableStateOf("") }

    var clave by remember { mutableStateOf("") }

    var mostrarClave by remember { mutableStateOf(false) }

    var mensaje by remember { mutableStateOf("") }

    var mostrarModalRecuperar by remember {mutableStateOf(false)}

    val context = LocalContext.current
    val esPreview = LocalInspectionMode.current

    val auth = remember(esPreview){
        if(esPreview) null else FirebaseAuth.getInstance()
    }
    val db = remember(esPreview){
        if(esPreview) null else FirebaseFirestore.getInstance()
    }

    var cargandoGoogle by remember {mutableStateOf(false)}
    val googleSignInClient = remember(esPreview){
        if(esPreview){
            null
        }else{
            val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken("477912328593-s3d9ohlk0i6k2la11sp2be8ernph46fb.apps.googleusercontent.com")
                .requestEmail()
                .build()
            GoogleSignIn.getClient(context, gso)
        }
    }
    val googleLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        result ->
        val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
        try{
            val account = task.getResult(ApiException::class.java)
            val idToken = account.idToken

            if (idToken == null || auth == null || db == null) {
                cargandoGoogle = false
                mensaje = "No se pudo obtener el token de Google"
                return@rememberLauncherForActivityResult
            }
            val credential = GoogleAuthProvider.getCredential(idToken, null)
            auth.signInWithCredential(credential)
                .addOnCompleteListener { authTask ->
                    if(authTask.isSuccessful){
                        val user = auth.currentUser
                        if(user == null){
                            cargandoGoogle = false
                            mensaje = "No se pudo recuperar el usuario"
                            return@addOnCompleteListener
                        }
                        val uid = user.uid
                        val nombreGoogle = (user.displayName ?: "").trim().uppercase(Locale.ROOT)
                        val correoGoogle = (user.email ?: "").trim().lowercase(Locale.ROOT)
                        val telefonoGoogle = user.phoneNumber?.filter {it.isDigit()}?: ""

                        db.collection("taxistas").document(uid).get()
                            .addOnSuccessListener { doc ->
                                if(doc.exists()) {
                                    val perfilCompleto = doc.getBoolean("perfilCompleto") ?: false
                                    cargandoGoogle = false
                                    if (perfilCompleto) {
                                        onLoginGoogleExitoso(uid)
                                    } else {
                                        onAbrirCompletarPerfil(uid, nombreGoogle, correoGoogle)
                                    }
                                }else{
                                    val nuevoTaxista = hashMapOf(
                                        "correo" to correoGoogle,
                                        "departamento" to "",
                                        "estado" to true,
                                        "fechadeRegistro" to Timestamp.now(),
                                        "nombre" to nombreGoogle,
                                        "numeroRegistro" to "",
                                        "perfilCompleto" to false,
                                        "placa" to "",
                                        "telefono" to telefonoGoogle,
                                        "uid" to uid,
                                        "usuario" to ""
                                    )

                                    db.collection("taxistas").document(uid)
                                        .set(nuevoTaxista, SetOptions.merge())
                                        .addOnSuccessListener {
                                            cargandoGoogle = false
                                            onAbrirCompletarPerfil(uid,nombreGoogle,correoGoogle)
                                        }
                                        .addOnFailureListener {
                                            e ->
                                            cargandoGoogle = false
                                            mensaje = "Error al guardar la cuenta: ${e.message}"
                                        }
                                }
                            }
                            .addOnFailureListener { e ->
                                cargandoGoogle = false
                                mensaje = "Error al consultar Firestore: ${e.message}"
                            }
                    }else{
                        cargandoGoogle = false
                        mensaje = "Error de autenticación con Firebase"
                    }

                }
        }catch(e: ApiException){
            cargandoGoogle = false
            Log.e("GOOGLE_AUTH", "Error Google SignIn: ${e.statusCode}",e)
            mensaje = "Inicio de sesión con Google cancelado o error (${e.statusCode})"
        }

    }
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(GrisClaro)
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Spacer(modifier = Modifier.height(48.dp))

        // Logo
        Icon(
            imageVector = Icons.Filled.LocationOn,
            contentDescription = "Logo HonduTaxi",
            tint = Amarillo,
            modifier = Modifier.size(64.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "¡Bienvenido de nuevo!",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Negro
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Tu próximo viaje empieza aquí.",
            fontSize = 14.sp,
            color = Gris
        )

        Spacer(modifier = Modifier.height(40.dp))

        // TextField de placa
        Text(
            text = "Placa del vehículo",
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = Negro,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(6.dp))

        OutlinedTextField(
            value = placa,
            onValueChange = {
                placa = it.uppercase(Locale.ROOT)
            },
            placeholder = {
                Text("HAA1234")
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Filled.DirectionsCar,
                    contentDescription = null
                )
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(
                capitalization =
                    KeyboardCapitalization.Characters
            ),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Blanco,
                unfocusedContainerColor = Blanco,
                focusedBorderColor = Amarillo,
                focusedTextColor = Negro,
                unfocusedTextColor = Negro,
                cursorColor = Negro,
                unfocusedBorderColor = Color.Transparent
            )
        )

        Spacer(modifier = Modifier.height(20.dp))

        // TextField de contraseña
        Text(
            text = "Contraseña",
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = Negro,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(6.dp))

        OutlinedTextField(
            value = clave,
            onValueChange = {
                clave = it
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = null
                )
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password
            ),
            visualTransformation =
                if (mostrarClave)
                    VisualTransformation.None
                else
                    PasswordVisualTransformation(),
            trailingIcon = {

                // Ojito de ocultar contraseña
                IconButton(
                    onClick = {
                        mostrarClave = !mostrarClave
                    }
                ) {

                    Icon(
                        imageVector =
                            if (mostrarClave)
                                Icons.Filled.VisibilityOff
                            else
                                Icons.Filled.Visibility,
                        contentDescription =
                            if (mostrarClave)
                                "Ocultar contraseña"
                            else
                                "Mostrar contraseña"
                    )
                }
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Blanco,
                unfocusedContainerColor = Blanco,
                focusedBorderColor = Amarillo,
                unfocusedBorderColor = Color.Transparent
            )
        )

        // Olvidaste tu contraseña
        TextButton(
            onClick = { mostrarModalRecuperar = true},
            modifier = Modifier.align(Alignment.End)
        ) {

            Text(
                text = "¿Olvidaste tu contraseña?",
                fontSize = 12.sp,
                color = AzulElectrico
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Iniciar Sesión
        Button(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Amarillo,
                contentColor = Negro
            ),
            onClick = {

                mensaje = ""

                if (
                    placa.isBlank() ||
                    clave.isBlank()
                ) {

                    mensaje = "Completa todos los campos"

                } else {

                    onIniciarSesion(placa.trim(), clave)
                }
            }
        ) {

            Text(
                text = "Iniciar sesión",
                fontWeight = FontWeight.Bold
            )
        }

        if (mensaje.isNotEmpty()) {

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = mensaje,
                color = MaterialTheme.colorScheme.error,
                fontSize = 13.sp
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            HorizontalDivider(modifier = Modifier.weight(1f))

            Text(
                text = "o",
                fontSize = 12.sp,
                color = Gris,
                modifier = Modifier.padding(horizontal = 12.dp)
            )

            HorizontalDivider(modifier = Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Auth Google
        OutlinedButton(
            enabled = !cargandoGoogle,
            onClick = {
                mensaje = ""
                if(googleSignInClient == null){
                    mensaje = "Google Sign-In no disponible en vista previa"
                    return@OutlinedButton
                }
                cargandoGoogle = true
                googleSignInClient.signOut().addOnCompleteListener {
                    googleLauncher.launch(googleSignInClient.signInIntent)
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = Blanco,
                contentColor = Negro
            )
        ) {

            Text(
                text = "G",
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.width(12.dp))

            Text(
                text = if (cargandoGoogle) "Conectando..." else "Continuar con Google",
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(48.dp))

        // REGISTRO
        TextButton(onClick = onRegistrarse) {

            Text(
                text = "¿No tienes cuenta? Regístrate",
                fontSize = 13.sp,
                color = AzulElectrico
            )
        }
    }
    if (mostrarModalRecuperar){
        FlujoRecuperarContrasenaModal(
            onDismiss = {mostrarModalRecuperar = false},
            onContrasenaActualizada = {
                mostrarModalRecuperar = false
                mensaje = "Contraseña actualizada. Ya puedes iniciar sesión"
            }
        )
    }
}
// Preview
@Preview(
    showBackground = true,
    showSystemUi = true,
    device = "id:pixel_6",
    name = "Login HonduTaxi"
)
@Composable
fun LoginPreview() {

    HonduTaxiTheme {

        LoginScreen()

    }
}