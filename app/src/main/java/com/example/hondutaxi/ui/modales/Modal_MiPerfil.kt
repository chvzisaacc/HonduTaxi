package com.example.hondutaxi.ui.modales

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.hondutaxi.ui.theme.*

@Composable
fun Modal_MiPerfil(
    nombre: String,
    onCerrar: () -> Unit,
    onCerrarSesion: () -> Unit
) {
    Dialog(
        onDismissRequest = onCerrar,
        properties = DialogProperties(
            usePlatformDefaultWidth = false
        )
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.86f),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = Blanco
            )
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "Mi perfil",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Negro
                    )

                    IconButton(onClick = onCerrar) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = "Cerrar",
                            tint = Gris
                        )
                    }
                }

                Column(
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        nombre,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Negro
                    )
                    Text(
                        "Conductor de HonduTaxi",
                        fontSize = 13.sp,
                        color = Gris
                    )
                }

                HorizontalDivider(color = GrisClaro)

                TextButton(
                    onClick = onCerrarSesion,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        Icons.Default.Logout,
                        contentDescription = null,
                        tint = Negro
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        "Cerrar sesión",
                        color = Negro
                    )
                }

                TextButton(
                    onClick = onCerrar,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text(
                        "Volver al dashboard",
                        color = Gris,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}
