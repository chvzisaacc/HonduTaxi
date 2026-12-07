package com.example.hondutaxi.ui.theme

import androidx.compose.ui.graphics.Color

internal object Paleta {
    val Primario = Color(0xFFFFC107)
    val Secundario = Color(0xFF424242)
    val Acento = Color(0xFF2196F3)
    val Fondo = Color(0xFFF5F5F5)
    val Superficie = Color(0xFFFFFFFF)
    val Texto = Color(0xFF212121)

    val Amarillo = Primario
    val AmarilloSuave = Primario.copy(alpha = 0.2f)
    val Tarjeta = Superficie
    val Azul = Acento
    val Oscuro = Secundario

    val TextoSuave = Texto.copy(alpha = 0.6f)
    val Borde = Texto.copy(alpha = 0.12f)
    val Deshabilitado = Texto.copy(alpha = 0.08f)
    val TextoDeshabilitado = Texto.copy(alpha = 0.4f)

    val Verde = Acento
    val VerdeFondo = Acento.copy(alpha = 0.12f)
    val Rojo = Secundario
    val RojoFondo = Secundario.copy(alpha = 0.08f)
}
