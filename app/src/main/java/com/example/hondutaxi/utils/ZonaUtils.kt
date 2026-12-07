package com.example.hondutaxi.utils

import android.location.Address
import android.location.Location
import java.text.Normalizer
import java.util.Locale

val DEPARTAMENTOS_HONDURAS = listOf(
    "Atlántida", "Choluteca", "Colón", "Comayagua", "Copán", "Cortés",
    "El Paraíso", "Francisco Morazán", "Gracias a Dios", "Intibucá",
    "Islas de la Bahía", "La Paz", "Lempira", "Ocotepeque", "Olancho",
    "Santa Bárbara", "Valle", "Yoro"
)

data class ZonaRegistrada(
    val nombre: String,
    val latitud: Double?,
    val longitud: Double?,
    val radio: Double?
)

fun normalizarTexto(texto: String): String =
    Normalizer.normalize(texto, Normalizer.Form.NFD)
        .replace(Regex("\\p{M}+"), "")
        .lowercase(Locale.ROOT)
        .trim()

fun departamentoDeDireccion(direccion: Address?, respaldo: String): String {
    val texto = normalizarTexto(direccion?.adminArea.orEmpty())
    if (texto.isNotBlank()) {
        val encontrado = DEPARTAMENTOS_HONDURAS.firstOrNull { texto.contains(normalizarTexto(it)) }
        if (encontrado != null) return encontrado
    }
    return respaldo
}

fun buscarZonaDestino(
    zonas: List<ZonaRegistrada>,
    latitud: Double,
    longitud: Double,
    direccion: Address?
): ZonaRegistrada? {
    val porGps = zonas.mapNotNull { zona ->
        val lat = zona.latitud ?: return@mapNotNull null
        val lon = zona.longitud ?: return@mapNotNull null
        val resultado = FloatArray(1)
        Location.distanceBetween(latitud, longitud, lat, lon, resultado)
        val distancia = resultado[0].toDouble()
        if (distancia <= (zona.radio ?: 1000.0)) zona to distancia else null
    }.minByOrNull { it.second }?.first
    if (porGps != null) return porGps

    val candidatos = buildList {
        direccion?.subLocality?.let { add(it) }
        direccion?.getAddressLine(0)?.split(",")?.forEach { add(it) }
    }.map { normalizarTexto(it) }.filter { it.length >= 4 }

    return zonas.firstOrNull { zona ->
        val nombre = normalizarTexto(zona.nombre)
        nombre.isNotBlank() && candidatos.any { it.contains(nombre) || nombre.contains(it) }
    }
}
