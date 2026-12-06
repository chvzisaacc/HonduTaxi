package com.example.hondutaxi.activas

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot

/** Carrera (documento de la colección viajes). Nombres idénticos a la guía de campos. */
data class Carrera(
    val id: String = "",
    val uidTaxista: String = "",
    val placa: String = "",
    val estado: String = ActivasConfig.ESTADO_ACTIVA,
    val inicioViaje: Timestamp? = null,
    val finViaje: Timestamp? = null,
    val latitudAbordaje: Double = 0.0,
    val longitudAbordaje: Double = 0.0,
    val precisionInicio: Double = 0.0,
    val barrioOrigen: String = "",
    val ciudadOrigen: String = "",
    val departamentoOrigen: String = "",
    val paisOrigen: String = "",
    val lugarAbordaje: String = "",
    val latitudBajada: Double = 0.0,
    val longitudBajada: Double = 0.0,
    val precisionFin: Double = 0.0,
    val barrioDestino: String = "",
    val ciudadDestino: String = "",
    val departamentoDestino: String = "",
    val paisDestino: String = "",
    val lugarBajada: String = "",
    val distanciaRecorrida: Double = 0.0
)

data class Zona(
    val id: String = "",
    val nombre: String = "",
    val sector: String = "",
    val activa: Boolean = true,
    val departamento: String = "",
    // Opcionales: si la zona tiene punto central (y radio en metros) se detecta por GPS.
    val latitud: Double? = null,
    val longitud: Double? = null,
    val radio: Double? = null
)

/** Datos del perfil del taxista que este módulo necesita. */
data class PerfilTaxista(val departamento: String = "", val placa: String = "")

fun DocumentSnapshot.aCarrera(): Carrera = Carrera(
    id = id,
    uidTaxista = getString("uidTaxista").orEmpty(),
    placa = getString("placa").orEmpty(),
    estado = getString("estado").orEmpty(),
    inicioViaje = getTimestamp("inicioViaje"),
    finViaje = getTimestamp("finViaje"),
    latitudAbordaje = getDouble("latitudAbordaje") ?: 0.0,
    longitudAbordaje = getDouble("longitudAbordaje") ?: 0.0,
    precisionInicio = getDouble("precisionInicio") ?: 0.0,
    barrioOrigen = getString("barrioOrigen").orEmpty(),
    ciudadOrigen = getString("ciudadOrigen").orEmpty(),
    departamentoOrigen = getString("departamentoOrigen").orEmpty(),
    paisOrigen = getString("paisOrigen").orEmpty(),
    lugarAbordaje = getString("lugarAbordaje").orEmpty(),
    latitudBajada = getDouble("latitudBajada") ?: 0.0,
    longitudBajada = getDouble("longitudBajada") ?: 0.0,
    precisionFin = getDouble("precisionFin") ?: 0.0,
    barrioDestino = getString("barrioDestino").orEmpty(),
    ciudadDestino = getString("ciudadDestino").orEmpty(),
    departamentoDestino = getString("departamentoDestino").orEmpty(),
    paisDestino = getString("paisDestino").orEmpty(),
    lugarBajada = getString("lugarBajada").orEmpty(),
    distanciaRecorrida = getDouble("distanciaRecorrida") ?: 0.0
)

fun DocumentSnapshot.aZona(): Zona = Zona(
    id = id,
    nombre = getString("nombre").orEmpty(),
    sector = getString("sector").orEmpty(),
    activa = getBoolean("activa") ?: true,
    departamento = getString("departamento").orEmpty(),
    latitud = getDouble("latitud") ?: getDouble("lat"),
    longitud = getDouble("longitud") ?: getDouble("lng"),
    radio = getDouble("radio")
)
