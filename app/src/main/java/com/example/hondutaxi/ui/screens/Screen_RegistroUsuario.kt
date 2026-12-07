package com.example.hondutaxi.ui.screens

import android.util.Patterns
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocationOn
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import com.example.hondutaxi.ui.theme.Amarillo
import com.example.hondutaxi.ui.theme.AzulElectrico
import com.example.hondutaxi.ui.theme.Blanco
import com.example.hondutaxi.ui.theme.Gris
import com.example.hondutaxi.ui.theme.GrisClaro
import com.example.hondutaxi.ui.theme.HonduTaxiTheme
import com.example.hondutaxi.ui.theme.Negro

import androidx.compose.ui.platform.LocalInspectionMode
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.Timestamp
import android.util.Log

import java.util.Locale

val departamentosHonduras = listOf(
    "Atlántida",
    "Choluteca",
    "Colón",
    "Comayagua",
    "Copán",
    "Cortés",
    "El Paraíso",
    "Francisco Morazán",
    "Gracias a Dios",
    "Intibucá",
    "Islas de la Bahía",
    "La Paz",
    "Lempira",
    "Ocotepeque",
    "Olancho",
    "Santa Bárbara",
    "Valle",
    "Yoro"
)

@Composable
fun RegistroScreen(
    modifier: Modifier = Modifier,
    onCrearCuenta: () -> Unit = {},
    onIniciarSesion: () -> Unit = {}
) {
    val esPreview = LocalInspectionMode.current

    val db = remember(esPreview){
        if (esPreview) null
        else FirebaseFirestore.getInstance()
    }

    var nombre by remember { mutableStateOf("") }
    var usuario by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }
    var departamento by remember { mutableStateOf("") }
    var menuAbierto by remember { mutableStateOf(false) }
    var placa by remember { mutableStateOf("") }
    var numeroRegistro by remember { mutableStateOf("") }
    var clave by remember { mutableStateOf("") }
    var mostrarClave by remember { mutableStateOf(false) }
    var estado by remember {mutableStateOf(true)}
    var guardando by remember {mutableStateOf(false)}
    var mensaje by remember { mutableStateOf("") }

    val colorCampo = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = Blanco,
        unfocusedContainerColor = Blanco,
        focusedBorderColor = Amarillo,
        focusedTextColor = Negro,
        unfocusedTextColor = Negro,
        cursorColor = Negro,
        unfocusedBorderColor = Color(0xFFE0E0E0)
    )

    fun limpiarFormulario(){
        nombre = ""
        usuario = ""
        correo = ""
        telefono = ""
        departamento = ""
        placa = ""
        numeroRegistro = ""
        clave = ""
        mostrarClave = false
        estado = true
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

        // Logo
        Icon(
            imageVector = Icons.Filled.LocationOn,
            contentDescription = "Logo HonduTaxi",
            tint = Amarillo,
            modifier = Modifier.size(56.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Regístrate",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Negro
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Crea tu cuenta y empieza a conducir.",
            fontSize = 13.sp,
            color = Gris
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Nombre Completo
        Text(
            text = "Nombre completo",
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = Negro,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(6.dp))

        OutlinedTextField(
            value = nombre,
            onValueChange = {
                nombre = it
            },
            placeholder = {
                Text("Escribe tu nombre completo")
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(
                capitalization =
                    KeyboardCapitalization.Words
            ),
            colors = colorCampo
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Nombre de usuario
        Text(
            text = "Usuario",
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = Negro,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(6.dp))

        OutlinedTextField(
            value = usuario,
            onValueChange = {
                usuario = it
            },
            placeholder = {
                Text("Elige tu nombre de usuario")
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
            colors = colorCampo
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Correo
        Text(
            text = "Correo electrónico",
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = Negro,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(6.dp))

        OutlinedTextField(
            value = correo,
            onValueChange = {
                correo = it
            },
            placeholder = {
                Text("nombre@correo.com")
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email
            ),
            colors = colorCampo
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Teléfono
        Text(
            text = "Teléfono",
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = Negro,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(6.dp))

        OutlinedTextField(
            value = telefono,
            onValueChange = {
                telefono = it.filter { c -> c.isDigit() }
            },
            placeholder = {
                Text("Tu número de contacto")
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Phone
            ),
            colors = colorCampo
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Departamento
        Text(
            text = "Departamento",
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = Negro,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(6.dp))

        Box(modifier = Modifier.fillMaxWidth()) {

            OutlinedTextField(
                value = departamento,
                onValueChange = { },
                readOnly = true,
                placeholder = {
                    Text("Selecciona tu departamento")
                },
                trailingIcon = {
                    Icon(
                        imageVector = Icons.Filled.KeyboardArrowDown,
                        contentDescription = null
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
                colors = colorCampo
            )

            // Componente clickeable para abrir el combobox de dpto.
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clickable {
                        menuAbierto = true
                    }
            )

            DropdownMenu(
                expanded = menuAbierto,
                onDismissRequest = {
                    menuAbierto = false
                }
            ) {

                departamentosHonduras.forEach { opcion ->

                    DropdownMenuItem(
                        text = {
                            Text(opcion)
                        },
                        onClick = {
                            departamento = opcion
                            menuAbierto = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Placa y número
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            Column(modifier = Modifier.weight(1f)) {

                Text(
                    text = "Placa",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = Negro
                )

                Spacer(modifier = Modifier.height(6.dp))

                OutlinedTextField(
                    value = placa,
                    onValueChange = {
                        placa = it.uppercase(Locale.ROOT)
                    },
                    placeholder = {
                        Text("Ej. ABC-123")
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(
                        capitalization =
                            KeyboardCapitalization.Characters
                    ),
                    colors = colorCampo
                )
            }

            Column(modifier = Modifier.weight(1f)) {

                Text(
                    text = "N.º de registro",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = Negro
                )

                Spacer(modifier = Modifier.height(6.dp))

                OutlinedTextField(
                    value = numeroRegistro,
                    onValueChange = {
                        numeroRegistro = it
                    },
                    placeholder = {
                        Text("Registro del taxi")
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                    colors = colorCampo
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Contraseña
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
            placeholder = {
                Text("Crea una contraseña")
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

                // Ojito para ocultar pass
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
            colors = colorCampo
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Usa al menos 8 caracteres.",
            fontSize = 11.sp,
            color = Gris,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ){
            Text(
                text = "Usuario activo",
                fontSize = 13.sp,
                color = Negro
            )
            Switch(
                checked = estado,
                onCheckedChange = {estado = it}
            )
        }
        Spacer(modifier = Modifier.height(20.dp))
        // Crear cuenta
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

                val correoLimpio = correo.trim().lowercase()
                val placaLimpia = placa.trim().uppercase()
                val registroLimpio = numeroRegistro.trim()
                if (
                    nombre.isBlank() ||
                    usuario.isBlank() ||
                    correo.isBlank() ||
                    telefono.isBlank() ||
                    departamento.isBlank() ||
                    placa.isBlank() ||
                    numeroRegistro.isBlank() ||
                    clave.isBlank()
                ) {

                    mensaje = "Error: Completa todos los campos"

                } else if (clave.length < 8) {

                    mensaje = "Error: La contraseña debe tener al menos 8 caracteres"

                }else if(!Patterns.EMAIL_ADDRESS.matcher(correoLimpio).matches()){
                    mensaje = "Error: El correo electrónico no es válido"
                } else if(db == null) {
                    mensaje = "Error: Firebase no disponible"
                }else{
                    guardando = true
                    mensaje = "Verificando usuario..."

                    db.collection("taxistas")
                        .whereEqualTo("correo",correoLimpio)
                        .limit(1)
                        .get()
                        .addOnSuccessListener { resultadoCorreo ->
                            if (!resultadoCorreo.isEmpty) {
                                mensaje = "Error: El correo $correoLimpio ya está registrado"
                                guardando = false
                            } else {
                                db.collection("taxistas")
                                    .whereEqualTo("placa", placaLimpia)
                                    .limit(1)
                                    .get()
                                    .addOnSuccessListener { resultadoPlaca ->
                                        if (!resultadoPlaca.isEmpty) {
                                            mensaje = "Error: El registro $placaLimpia ya existe"
                                            guardando = false
                                        } else {
                                            db.collection("taxistas")
                                                .whereEqualTo("numeroRegistro", registroLimpio)
                                                .limit(1)
                                                .get()
                                                .addOnSuccessListener { resultadoRegistro ->
                                                    if (!resultadoRegistro.isEmpty) {
                                                        mensaje =
                                                            "Error: El registro $registroLimpio ya existe"
                                                        guardando = false
                                                    } else {
                                                        mensaje = "Guardando usuario..."

                                                        val nuevoUsuario = hashMapOf(
                                                            "clave" to clave.trim(),
                                                            "correo" to correoLimpio,
                                                            "departamento" to departamento,
                                                            "estado" to estado,
                                                            "fechaRegistro" to Timestamp.now(),
                                                            "nombre" to nombre.trim().uppercase(Locale.ROOT),
                                                            "numeroRegistro" to registroLimpio,
                                                            "perfilCompleto" to true,
                                                            "placa" to placaLimpia,
                                                            "telefono" to telefono.trim(),
                                                            "uid" to "",
                                                            "usuario" to usuario.trim()
                                                        )

                                                        db.collection("taxistas")
                                                            .add(nuevoUsuario)
                                                            .addOnSuccessListener { documento ->
                                                                documento.update(
                                                                    "uid",
                                                                    documento.id
                                                                )

                                                                Log.d(
                                                                    "FIREBASE_REGISTRO",
                                                                    "Usuario guardado: ${documento.id}"
                                                                )

                                                                mensaje =
                                                                    "Cuenta creada correctamente"
                                                                limpiarFormulario()
                                                                guardando = false
                                                                onCrearCuenta()
                                                            }
                                                            .addOnFailureListener { error ->
                                                                Log.e(
                                                                    "FIREBASE_REGISTRO",
                                                                    "Error al guardar",
                                                                    error
                                                                )
                                                                mensaje = "Error: ${error.message}"
                                                                guardando = false
                                                            }
                                                    }
                                                }
                                                .addOnFailureListener { error ->
                                                    Log.e(
                                                        "FIREBASE_REGISTRO",
                                                        "Error al verificar registro",
                                                        error
                                                    )
                                                    mensaje = "Error: ${error.message}"
                                                    guardando = false
                                                }
                                        }
                                    }
                                    .addOnFailureListener { error ->
                                        Log.e("FIREBASE_REGISTRO",
                                            "Error al verificar la placa",
                                            error
                                        )
                                        mensaje = "Error: ${error.message}"
                                        guardando = false
                                    }
                            }
                        }
                        .addOnFailureListener { error ->
                            Log.e(
                                "FIREBASE_REGISTRO",
                                "Error al verificar correo",
                                error
                            )
                            mensaje = "Error: ${error.message}"
                            guardando = false
                        }
                }
            }
        ) {
            Text(
                text = if(guardando) "Guardando..." else "Crear cuenta",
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

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Tu identificador y fecha de registro se generarán automáticamente.",
            fontSize = 11.sp,
            color = Gris,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        // ¿Ya tienes cuenta?
        TextButton(onClick = onIniciarSesion) {

            Text(
                text = "¿Ya tienes cuenta? Inicia sesión",
                fontSize = 13.sp,
                color = AzulElectrico
            )
        }
    }
}

// Preview
@Preview(
    showBackground = true,
    showSystemUi = true,
    device = "id:pixel_6",
    name = "Registro HonduTaxi"
)
@Composable
fun RegistroPreview() {

    HonduTaxiTheme {

        RegistroScreen()

    }
}