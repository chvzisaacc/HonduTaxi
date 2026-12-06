package com.example.hondutaxi.activas

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.os.Build
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import kotlin.coroutines.resume

data class Direccion(
    val barrio: String,
    val ciudad: String,
    val departamento: String,
    val pais: String,
    val linea: String
)

object Ubicacion {
    const val NO_IDENTIFICADO = "No identificado"

    fun tienePermiso(context: Context): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED

    /** Ubicación actual o null si no hay permiso, el GPS está apagado o tarda demasiado. */
    @Suppress("MissingPermission")
    suspend fun actual(context: Context): Location? {
        if (!tienePermiso(context)) return null
        val cliente = LocationServices.getFusedLocationProviderClient(context)
        val cancelar = CancellationTokenSource()
        return try {
            withTimeoutOrNull(12_000) {
                cliente.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, cancelar.token).await()
            }
        } catch (e: Exception) {
            null
        } finally {
            cancelar.cancel()
        }
    }

    /** Geocoder es opcional: si falla, las coordenadas igual se guardan. */
    suspend fun direccion(context: Context, lat: Double, lon: Double): Direccion? {
        if (!Geocoder.isPresent()) return null
        val geocoder = Geocoder(context, Locale("es", "HN"))
        val direccion: Address? = try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                suspendCancellableCoroutine<Address?> { cont ->
                    geocoder.getFromLocation(lat, lon, 1, object : Geocoder.GeocodeListener {
                        override fun onGeocode(addresses: MutableList<Address>) {
                            cont.resume(addresses.firstOrNull())
                        }

                        override fun onError(errorMessage: String?) {
                            cont.resume(null)
                        }
                    })
                }
            } else {
                withContext(Dispatchers.IO) {
                    @Suppress("DEPRECATION")
                    geocoder.getFromLocation(lat, lon, 1)?.firstOrNull()
                }
            }
        } catch (e: Exception) {
            null
        }
        direccion ?: return null
        return Direccion(
            barrio = direccion.subLocality.orEmpty(),
            ciudad = direccion.locality.orEmpty(),
            departamento = direccion.adminArea.orEmpty(),
            pais = direccion.countryName.orEmpty(),
            linea = direccion.getAddressLine(0).orEmpty()
        )
    }

    fun distanciaMetros(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = FloatArray(1)
        Location.distanceBetween(lat1, lon1, lat2, lon2, r)
        return r[0].toDouble()
    }

    /** Distancia en km (línea recta origen-destino, como pide el PDF para el dashboard). */
    fun distanciaKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = FloatArray(1)
        Location.distanceBetween(lat1, lon1, lat2, lon2, r)
        return Math.round(r[0] / 1000.0 * 100.0) / 100.0
    }
}
