package com.example.hondutaxi.activas

import java.text.Normalizer
import java.util.Locale

/** Detección automática del departamento y de la zona de bajada a partir del GPS. */
object ZonaAutomatica {

    fun normalizar(texto: String): String =
        Normalizer.normalize(texto, Normalizer.Form.NFD)
            .replace(Regex("\\p{M}+"), "")
            .lowercase(Locale.ROOT)
            .trim()

    /** Departamento según el Geocoder; si no hay, el del perfil del taxista. */
    fun departamentoDe(dir: Direccion?, respaldo: String?): String {
        val texto = normalizar(dir?.departamento.orEmpty())
        if (texto.isNotBlank()) {
            ActivasConfig.DEPARTAMENTOS.firstOrNull { texto.contains(normalizar(it)) }?.let { return it }
        }
        return respaldo.orEmpty()
    }

    /**
     * 1) Si las zonas tienen latitud/longitud: la más cercana dentro de su radio (1 km si no tiene radio).
     * 2) Si no: coincidencia por nombre con el barrio o la dirección del Geocoder.
     * Devuelve null si no se identifica (las coordenadas igual se guardan).
     */
    fun buscar(zonas: List<Zona>, lat: Double, lon: Double, dir: Direccion?): Zona? {
        val porGps = zonas.mapNotNull { z ->
            val la = z.latitud ?: return@mapNotNull null
            val lo = z.longitud ?: return@mapNotNull null
            val d = Ubicacion.distanciaMetros(lat, lon, la, lo)
            if (d <= (z.radio ?: 1000.0)) z to d else null
        }.minByOrNull { it.second }?.first
        if (porGps != null) return porGps

        val candidatos = buildList {
            dir?.barrio?.let { add(it) }
            dir?.linea?.split(",")?.forEach { add(it) }
        }.map { normalizar(it) }.filter { it.length >= 4 }

        return zonas.firstOrNull { z ->
            val n = normalizar(z.nombre)
            n.isNotBlank() && candidatos.any { it.contains(n) || n.contains(it) }
        }
    }
}
