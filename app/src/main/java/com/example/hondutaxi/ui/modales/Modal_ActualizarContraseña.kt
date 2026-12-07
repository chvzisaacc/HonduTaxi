package com.example.hondutaxi.ui.modales

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import com.example.hondutaxi.ui.theme.Amarillo
import com.example.hondutaxi.ui.theme.AzulElectrico
import com.example.hondutaxi.ui.theme.Gris
import com.example.hondutaxi.ui.theme.Negro

@Composable
fun ActualizaContrasenaModal(
    guardando: Boolean = false,
    onDismiss: () -> Unit,
    onActualizar: (String) -> Unit
) {

    var nueva by remember { mutableStateOf("") }

    var confirmar by remember { mutableStateOf("") }

    var mostrarNueva by remember { mutableStateOf(false) }

    var mostrarConfirmar by remember { mutableStateOf(false) }

    var mensaje by remember { mutableStateOf("") }

    ModalContenedor(
        titulo = "Actualiza tu contraseña",
        descripcion = "Crea una nueva contraseña para volver a acceder a tu cuenta.",
        onDismiss = onDismiss
    ) {

        // Nueva Contraseña
        Text(
            text = "Nueva contraseña",
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = Negro
        )

        Spacer(modifier = Modifier.height(6.dp))

        OutlinedTextField(
            value = nueva,
            onValueChange = {
                nueva = it
            },
            placeholder = {
                Text("Crea tu nueva contraseña")
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password
            ),
            visualTransformation =
                if (mostrarNueva)
                    VisualTransformation.None
                else
                    PasswordVisualTransformation(),
            trailingIcon = {

                // Ojito para ocultar
                IconButton(
                    onClick = {
                        mostrarNueva = !mostrarNueva
                    }
                ) {
                    Icon(
                        imageVector =
                            if (mostrarNueva)
                                Icons.Filled.VisibilityOff
                            else
                                Icons.Filled.Visibility,
                        contentDescription = null
                    )
                }
            },
            colors = colorCampoModal()
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Confirmar Contraseña
        Text(
            text = "Confirmar contraseña",
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = Negro
        )

        Spacer(modifier = Modifier.height(6.dp))

        OutlinedTextField(
            value = confirmar,
            onValueChange = {
                confirmar = it
            },
            placeholder = {
                Text("Repite tu nueva contraseña")
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password
            ),
            visualTransformation =
                if (mostrarConfirmar)
                    VisualTransformation.None
                else
                    PasswordVisualTransformation(),
            trailingIcon = {

                // ojito
                IconButton(
                    onClick = {
                        mostrarConfirmar = !mostrarConfirmar
                    }
                ) {

                    Icon(
                        imageVector =
                            if (mostrarConfirmar)
                                Icons.Filled.VisibilityOff
                            else
                                Icons.Filled.Visibility,
                        contentDescription = null
                    )
                }
            },
            colors = colorCampoModal()
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Usa al menos 8 caracteres.",
            fontSize = 11.sp,
            color = Gris
        )

        if (mensaje.isNotEmpty()) {

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = mensaje,
                color = MaterialTheme.colorScheme.error,
                fontSize = 12.sp
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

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

                if (nueva.isBlank() || confirmar.isBlank()) {

                    mensaje = "Completa los dos campos"

                } else if (nueva.length < 8) {

                    mensaje = "La contraseña debe tener al menos 8 caracteres"

                } else if (nueva != confirmar) {

                    mensaje = "Las contraseñas no coinciden"

                } else {

                    mensaje = ""

                    onActualizar(nueva)
                }
            }
        ) {

            Text(
                text = if (guardando) "Actualizando..." else "Actualizar contraseña",
                fontWeight = FontWeight.Bold
            )
        }

        TextButton(
            onClick = onDismiss,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {

            Text(
                text = "Cancelar",
                fontSize = 12.sp,
                color = AzulElectrico
            )
        }
    }
}