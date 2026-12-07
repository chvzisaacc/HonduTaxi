package com.example.hondutaxi.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import com.example.hondutaxi.ui.theme.Amarillo
import com.example.hondutaxi.ui.theme.Blanco
import com.example.hondutaxi.ui.theme.Gris
import com.example.hondutaxi.ui.theme.Negro

@Composable
fun PortadaScreen(
    modifier: Modifier = Modifier,
    onComenzar: () -> Unit = {}
) {

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Amarillo)
    ) {

        // Brillo Superior
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(170.dp)
                .offset(y = (-70).dp)
                .background(
                    color = Blanco.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(
                        bottomStart = 300.dp,
                        bottomEnd = 300.dp
                    )
                )
        )

        // Texto y Logo Central
        Column(
            modifier = Modifier
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            Icon(
                imageVector = Icons.Filled.LocationOn,
                contentDescription = "Logo HonduTaxi",
                tint = Blanco,
                modifier = Modifier.size(96.dp)
            )

            Text(
                text = "HonduTaxi",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = Negro
            )

            Text(
                text = "Registra tus carreras. Controla tu día.",
                fontSize = 14.sp,
                color = Gris,
                fontWeight = FontWeight.Bold
            )
        }

        // Boton Comenzar
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            Button(
                onClick = onComenzar,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Blanco,
                    contentColor = Negro
                )
            ) {

                Text(
                    text = "Comenzar",
                    fontWeight = FontWeight.Bold
                )
            }

            Text(
                text = "v1.0",
                fontSize = 12.sp,
                color = Gris,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

// Preview
@Preview(
    showBackground = true,
    showSystemUi = true,
    device = "id:pixel_6",
    name = "Portada HonduTaxi"
)
@Composable
fun PortadaPreview() {

    com.example.hondutaxi.ui.theme.HonduTaxiTheme {

        PortadaScreen()

    }
}