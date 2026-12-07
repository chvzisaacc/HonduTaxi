package com.example.hondutaxi.ui.modales

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

import com.example.hondutaxi.ui.theme.Amarillo
import com.example.hondutaxi.ui.theme.Blanco
import com.example.hondutaxi.ui.theme.Gris
import com.example.hondutaxi.ui.theme.GrisClaro
import com.example.hondutaxi.ui.theme.Negro

// Colores para todos los modales
@Composable
fun colorCampoModal() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = GrisClaro,
    unfocusedContainerColor = GrisClaro,
    focusedTextColor = Negro,
    unfocusedTextColor = Negro,
    cursorColor = Negro,
    focusedBorderColor = Amarillo,
    unfocusedBorderColor = Color.Transparent
)

// Contenedor para todos los modales
@Composable
fun ModalContenedor(
    titulo: String,
    descripcion: String,
    onDismiss: () -> Unit,
    contenido: @Composable ColumnScope.() -> Unit
) {

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false
        )
    ) {

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = Blanco
            )
        ) {

            Column(
                modifier = Modifier.padding(24.dp)
            ) {

                // Encabezado y boton cerrar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {

                    Text(
                        text = titulo,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = Negro,
                        modifier = Modifier.weight(1f)
                    )

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(24.dp)
                    ) {

                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Cerrar",
                            tint = Negro
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = descripcion,
                    fontSize = 13.sp,
                    color = Gris
                )

                Spacer(modifier = Modifier.height(20.dp))

                contenido()
            }
        }
    }
}