package com.example.hondutaxi.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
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
import java.util.Locale
import com.example.hondutaxi.ui.screens.LoginScreen
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions

@Composable
fun CompletarPerfilScreen(
    modifier: Modifier = Modifier,
    uid: String = "",
    nombreGoogle: String = "",
    correoGoogle: String = "",
    onGuardarExitoso: () -> Unit = {},
    onUsarOtraCuenta: () -> Unit = {}
) {
    val esPreview = LocalInspectionMode.current

    val db = remember(esPreview){
        if(esPreview) null else FirebaseFirestore.getInstance()
    }
    val auth = remember(esPreview){
        if(esPreview) null else FirebaseAuth.getInstance()
    }
    var usuario by remember { mutableStateOf(nombreGoogle.trim().uppercase(Locale.ROOT)) }
    var telefono by remember { mutableStateOf("") }
    var departamento by remember { mutableStateOf("") }
    var menuAbierto by remember { mutableStateOf(false) }
    var placa by remember { mutableStateOf("") }
    var numeroRegistro by remember { mutableStateOf("") }
    var clave by remember {mutableStateOf("")}
    var mostrarClave by remember {mutableStateOf(false)}
    var estado by remember {mutableStateOf(true)}
    var guardando by remember {mutableStateOf(false)}
    var mensaje by remember { mutableStateOf("") }

    val colorCampo = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = Blanco,
        unfocusedContainerColor = Blanco,
        focusedTextColor = Negro,
        unfocusedTextColor = Negro,
        cursorColor = Negro,
        focusedBorderColor = Amarillo,
        unfocusedBorderColor = Color(0xFFE0E0E0)
    )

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

        Spacer(modifier = Modifier.height(32.dp))

        // Logo
        Icon(
            imageVector = Icons.Filled.LocationOn,
            contentDescription = "Logo HonduTaxi",
            tint = Amarillo,
            modifier = Modifier.size(64.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Completa tu perfil",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Negro
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Solo falta un paso: agrega tus datos\ny los de tu taxi para empezar.",
            fontSize = 13.sp,
            color = Gris,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Google
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(
                containerColor = Blanco
            ),
            border = BorderStroke(1.dp, Color(0xFFE0E0E0))
        ) {

            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    text = "G",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Negro
                )

                Spacer(modifier = Modifier.width(16.dp))

                Column {

                    Text(
                        text = if(nombreGoogle.isNotBlank()) nombreGoogle else "Ya accediste con Google",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Negro
                    )

                    Text(
                        text = correoGoogle.ifBlank { "Crea una contraseña para poder entrar también con tu placa" },
                        fontSize = 12.sp,
                        color = Gris
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Todos los campos son obligatorios.",
            fontSize = 11.sp,
            color = Gris,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        //Usuario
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
            onValueChange = {usuario = it},
            placeholder = {Text("Elige tu nombre de usuario")},
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
            colors = colorCampo
        )
        Spacer(modifier = Modifier.height(6.dp))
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
                Text("Ingresa tu número de contacto")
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

            // Clickeable para seleccionar depto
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

        // PLACA
        Text(
            text = "Placa",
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

        Spacer(modifier = Modifier.height(16.dp))

        // Número de registro
        Text(
            text = "Número de registro",
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = Negro,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(6.dp))

        OutlinedTextField(
            value = numeroRegistro,
            onValueChange = {
                numeroRegistro = it
            },
            placeholder = {
                Text("Ingresa el registro de tu taxi")
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
            colors = colorCampo
        )

        Spacer(modifier = Modifier.height(16.dp))

        //Contraseña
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
            onValueChange = {clave = it},
            placeholder = {Text("Crear una contraseña")},
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password
            ),
            visualTransformation =
                if(mostrarClave) VisualTransformation.None
                else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = {mostrarClave = !mostrarClave}){
                    Icon(
                        imageVector =
                            if(mostrarClave) Icons.Filled.VisibilityOff
                            else Icons.Filled.Visibility,
                        contentDescription =
                            if(mostrarClave) "Ocultar contraseña"
                            else "Mostrar contraseña"
                    )
                }
            },
            colors = colorCampo
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Usa el menos 8 caracteres",
            fontSize = 11.sp,
            color = Gris,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))

        //Estado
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

        // Guardar y continuar
        Button(
            enabled = !guardando,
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

                val usuarioLimpio = usuario.trim()
                val telefonoLimpio = telefono.trim()
                val placaLimpia = placa.trim().uppercase(Locale.ROOT)
                val registroLimpio = numeroRegistro.trim()
                val claveLimpia = clave.trim()
                val uidActual = uid.ifBlank { auth?.currentUser?.uid ?: "" }

                if(
                    usuarioLimpio.isBlank() ||
                    telefonoLimpio.isBlank() ||
                    departamento.isBlank() ||
                    placaLimpia.isBlank() ||
                    registroLimpio.isBlank() ||
                    claveLimpia.isBlank()
                ){
                    mensaje = "Complete todos los campos"
                    return@Button
                }
                if(claveLimpia.length <8){
                    mensaje = " La contraseña debe tener al menos 8 caracteres"
                    return@Button
                }
                if(db == null || uidActual.isBlank()){
                    mensaje = "Errot: Sesión de Google no disponible"
                    return@Button
                }
                guardando = true
                mensaje = "Verificando datos..."

                db.collection("taxistas")
                    .whereEqualTo("placa", placaLimpia)
                    .limit(1)
                    .get()
                    .addOnSuccessListener { resPlaca ->
                        if(!resPlaca.isEmpty && resPlaca.documents.first().id != uidActual){
                           guardando = false
                           mensaje = "Error: La placa $placaLimpia ya esta registrada"
                        }else{
                            db.collection("taxistas")
                                .whereEqualTo("numeroRegistro", registroLimpio)
                                .limit(1)
                                .get()
                                .addOnSuccessListener { resReg ->
                                    if(!resReg.isEmpty && resReg.documents.first().id != uidActual){
                                        guardando = false
                                        mensaje = "Error: El registro $registroLimpio ya existe"
                                    }else{
                                        mensaje = "Guardando perfil..."

                                        val datosActualizados = hashMapOf(
                                            "uid" to uidActual,
                                            "nombre" to nombreGoogle.ifBlank {
                                                (auth?.currentUser?.displayName?: "").uppercase(Locale.ROOT)
                                            },
                                            "correo" to correoGoogle.ifBlank {
                                                (auth?.currentUser?.email?:"").lowercase(Locale.ROOT)
                                            },
                                            "usuario" to usuarioLimpio,
                                            "telefono" to telefonoLimpio,
                                            "departamento" to departamento,
                                            "placa" to placaLimpia,
                                            "numeroRegistro" to registroLimpio,
                                            "clave" to claveLimpia,
                                            "estado" to estado,
                                            "perfilCompleto" to true
                                        )

                                        db.collection("taxistas").document(uidActual)
                                            .set(datosActualizados, SetOptions.merge())
                                            .addOnSuccessListener {
                                                guardando = false
                                                onGuardarExitoso()
                                            }
                                            .addOnFailureListener { e ->
                                                guardando = false
                                                mensaje = "Error al guardar: ${e.message}"
                                            }
                                    }
                                }
                                .addOnFailureListener { e ->
                                    guardando = false
                                    mensaje = "Error al verificar el registro: ${e.message}"
                                }
                        }
                    }
                    .addOnFailureListener {
                        e ->
                        guardando = false
                        mensaje = "Error al verifica la placa: ${e.message}"
                    }
            }
        ) {

            Text(
                text = if (guardando) "Guardando..." else "Guardar y continuar",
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
            text = "Al completar tu perfil podrás acceder\na tu panel de conductor.",
            fontSize = 11.sp,
            color = Gris,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Usar otra cuenta
        TextButton(
            onClick = {
                auth?.signOut()
                onUsarOtraCuenta()
            }
        ){

            Text(
                text = "Usar otra cuenta",
                fontSize = 13.sp,
                color = AzulElectrico
            )
        }
    }
}

// Previwe
@Preview(
    showBackground = true,
    showSystemUi = true,
    device = "id:pixel_6",
    name = "Completar perfil HonduTaxi"
)
@Composable
fun CompletarPerfilPreview() {

    HonduTaxiTheme {

        CompletarPerfilScreen()

    }
}