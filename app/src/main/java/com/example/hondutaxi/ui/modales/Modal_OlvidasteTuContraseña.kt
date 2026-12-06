package com.example.hondutaxi.ui.modales

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import com.example.hondutaxi.ui.theme.Amarillo
import com.example.hondutaxi.ui.theme.AzulElectrico
import com.example.hondutaxi.ui.theme.Gris
import com.example.hondutaxi.ui.theme.Negro

@Composable
fun OlvidasteContrasenaModal(
    enviando: Boolean = false,
    onDismiss: () -> Unit,
    onEnviar: (String) -> Unit,
    onVolverLogin: () -> Unit
) {

    var correo by remember { mutableStateOf("") }

    var mensaje by remember { mutableStateOf("") }

    ModalContenedor(
        titulo = "¿Olvidaste tu contraseña?",
        descripcion = "Ingresa el correo de tu cuenta y te enviaremos un enlace para restablecer tu contraseña.",
        onDismiss = onDismiss
    ) {

        Text(
            text = "Correo electrónico",
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = Negro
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
            colors = colorCampoModal()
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
            enabled = !enviando,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Amarillo,
                contentColor = Negro
            ),
            onClick = {

                if (correo.isBlank()) {

                    mensaje = "Escribe tu correo electrónico"

                } else {

                    mensaje = ""

                    onEnviar(correo.trim())
                }
            }
        ) {

            Text(
                text = if (enviando) "Enviando..." else "Enviar código de recuperación",
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Revisa también tu carpeta de spam\no correo no deseado.",
            fontSize = 11.sp,
            color = Gris,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        TextButton(
            onClick = onVolverLogin,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {

            Text(
                text = "Volver a iniciar sesión",
                fontSize = 12.sp,
                color = AzulElectrico
            )
        }
    }
}