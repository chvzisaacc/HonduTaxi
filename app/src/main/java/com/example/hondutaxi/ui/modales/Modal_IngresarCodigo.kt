package com.example.hondutaxi.ui.modales

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import com.example.hondutaxi.ui.theme.Amarillo
import com.example.hondutaxi.ui.theme.AzulElectrico
import com.example.hondutaxi.ui.theme.GrisClaro
import com.example.hondutaxi.ui.theme.Negro

@Composable
fun IngresaCodigoModal(
    onDismiss: () -> Unit,
    onVerificar: (String) -> Unit,
    onReenviar: () -> Unit,
    onCambiarCorreo: () -> Unit
) {

    var codigo by remember { mutableStateOf("") }

    var mensaje by remember { mutableStateOf("") }

    val foco = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        foco.requestFocus()
    }

    ModalContenedor(
        titulo = "Ingresa el código",
        descripcion = "Escribe el código de 6 dígitos que enviamos a tu correo electrónico.",
        onDismiss = onDismiss
    ) {

        Text(
            text = "Código de recuperación",
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = Negro
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Código de 6 digitos
        BasicTextField(
            value = codigo,
            onValueChange = {
                codigo = it.filter { c -> c.isDigit() }.take(6)
            },
            modifier = Modifier
                .fillMaxWidth()
                .focusRequester(foco),
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.NumberPassword
            ),
            decorationBox = {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {

                    repeat(6) { indice ->

                        val activa = indice == codigo.length

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                                .background(
                                    GrisClaro,
                                    RoundedCornerShape(10.dp)
                                )
                                .border(
                                    1.dp,
                                    if (activa) Amarillo else Color.Transparent,
                                    RoundedCornerShape(10.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {

                            Text(
                                text = codigo.getOrNull(indice)?.toString() ?: "—",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color =
                                    if (indice < codigo.length)
                                        Negro
                                    else
                                        Color(0xFFBDBDBD)
                            )
                        }
                    }
                }
            }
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
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Amarillo,
                contentColor = Negro
            ),
            onClick = {

                if (codigo.length < 6) {

                    mensaje = "Ingresa los 6 dígitos"

                } else {

                    mensaje = ""

                    onVerificar(codigo)
                }
            }
        ) {

            Text(
                text = "Verificar código",
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        TextButton(
            onClick = onReenviar,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {

            Text(
                text = "¿No recibiste el código? Reenviar código",
                fontSize = 12.sp,
                color = AzulElectrico
            )
        }

        TextButton(
            onClick = onCambiarCorreo,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {

            Text(
                text = "Cambiar correo electrónico",
                fontSize = 12.sp,
                color = AzulElectrico
            )
        }
    }
}