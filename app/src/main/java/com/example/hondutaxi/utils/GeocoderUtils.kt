package com.example.hondutaxi.utils

import android.content.Context
import android.location.Address
import android.location.Geocoder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale
@Suppress("DEPRECATION")
suspend fun obtenerDireccion(
    context: Context,
    latitud: Double,
    longitud: Double
): Address? = withContext(Dispatchers.IO) {
    try {
        if (!Geocoder.isPresent()) {
            return@withContext null
        }
        val geocoder = Geocoder(context, Locale("es", "HN"))
        val resultados = geocoder.getFromLocation(
            latitud, longitud, 1
        )
        resultados?.firstOrNull()
    } catch (e: java.io.IOException) {
        null
    } catch (e: IllegalArgumentException) {
        null
    }
}