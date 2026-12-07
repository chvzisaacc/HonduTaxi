package com.example.hondutaxi.activas

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Timestamp
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout

sealed interface FaseFinalizar {
    data object Detectando : FaseFinalizar
    data object Listo : FaseFinalizar
    data object Finalizando : FaseFinalizar
    data object GpsNoDisponible : FaseFinalizar
    data class Error(val mensaje: String) : FaseFinalizar
}

/** Lo que se detectó automáticamente con el GPS al abrir el modal. */
data class DeteccionDestino(
    val latitud: Double,
    val longitud: Double,
    val precision: Double,
    val departamento: String,
    val barrio: String,
    val direccion: Direccion?
)

/** Estado del modal "Finalizar carrera". */
data class FinalizarUi(
    val carrera: Carrera,
    val fase: FaseFinalizar = FaseFinalizar.Detectando,
    val deteccion: DeteccionDestino? = null
)

data class AvisoFinalizada(val km: Double)

data class ActivasUiState(
    val carreras: List<Carrera> = emptyList(),
    val cargando: Boolean = true,
    val error: String? = null,
    val finalizando: FinalizarUi? = null,
    val aviso: AvisoFinalizada? = null
)

class ActivasViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = ActivasRepository()
    private val _ui = MutableStateFlow(ActivasUiState())
    val ui: StateFlow<ActivasUiState> = _ui.asStateFlow()

    private var uid: String? = null
    private var perfil: PerfilTaxista? = null

    fun iniciar(uid: String) {
        if (this.uid == uid) return
        this.uid = uid
        viewModelScope.launch { perfil = runCatching { repo.perfil(uid) }.getOrNull() }
        viewModelScope.launch {
            repo.carrerasActivas(uid)
                .catch { e -> _ui.update { it.copy(cargando = false, error = e.message ?: "Error al cargar") } }
                .collect { lista ->
                    _ui.update {
                        it.copy(
                            carreras = lista.sortedBy { c -> c.inicioViaje?.seconds ?: 0L },
                            cargando = false,
                            error = null
                        )
                    }
                }
        }
    }

    // ---------- Modal Finalizar ----------

    /** Abre el modal y detecta departamento y zona de bajada automáticamente. */
    fun abrirFinalizar(carrera: Carrera) {
        _ui.update { it.copy(finalizando = FinalizarUi(carrera)) }
        detectar()
    }

    /** Captura el GPS, consulta el Geocoder y busca la zona. También sirve para "Reintentar". */
    fun detectar() {
        val carrera = _ui.value.finalizando?.carrera ?: return
        modificar(carrera.id) { it.copy(fase = FaseFinalizar.Detectando, deteccion = null) }
        viewModelScope.launch {
            val contexto = getApplication<Application>()
            val loc = Ubicacion.actual(contexto)
            if (loc == null) {
                modificar(carrera.id) { it.copy(fase = FaseFinalizar.GpsNoDisponible) }
                return@launch
            }
            val dir = Ubicacion.direccion(contexto, loc.latitude, loc.longitude)
            val departamento = ZonaAutomatica.departamentoDe(
                dir, perfil?.departamento?.takeIf { it.isNotBlank() } ?: carrera.departamentoOrigen
            )
            val zonas = if (departamento.isBlank()) emptyList()
            else runCatching { repo.zonas(departamento) }.getOrDefault(emptyList())
            val zona = ZonaAutomatica.buscar(zonas, loc.latitude, loc.longitude, dir)
            val barrio = zona?.nombre
                ?: dir?.barrio?.takeIf { it.isNotBlank() }
                ?: Ubicacion.NO_IDENTIFICADO

            modificar(carrera.id) {
                it.copy(
                    fase = FaseFinalizar.Listo,
                    deteccion = DeteccionDestino(
                        latitud = loc.latitude,
                        longitud = loc.longitude,
                        precision = loc.accuracy.toDouble(),
                        departamento = departamento,
                        barrio = barrio,
                        direccion = dir
                    )
                )
            }
        }
    }

    fun cancelar() {
        // No se puede cerrar mientras se está guardando.
        if (_ui.value.finalizando?.fase == FaseFinalizar.Finalizando) return
        _ui.update { it.copy(finalizando = null) }
    }

    fun confirmar() {
        val f = _ui.value.finalizando ?: return
        val d = f.deteccion ?: return
        if (f.fase != FaseFinalizar.Listo && f.fase !is FaseFinalizar.Error) return
        val carrera = f.carrera

        modificar(carrera.id) { it.copy(fase = FaseFinalizar.Finalizando) }
        viewModelScope.launch {
            val km = Ubicacion.distanciaKm(
                carrera.latitudAbordaje, carrera.longitudAbordaje, d.latitud, d.longitud
            )
            val dir = d.direccion
            val datos = mapOf<String, Any>(
                "estado" to ActivasConfig.ESTADO_FINALIZADA,
                "finViaje" to Timestamp.now(),
                "latitudBajada" to d.latitud,
                "longitudBajada" to d.longitud,
                "precisionFin" to d.precision,
                "barrioDestino" to d.barrio,
                "ciudadDestino" to (dir?.ciudad?.ifBlank { null } ?: Ubicacion.NO_IDENTIFICADO),
                "departamentoDestino" to d.departamento.ifBlank { Ubicacion.NO_IDENTIFICADO },
                "paisDestino" to (dir?.pais?.ifBlank { null } ?: "Honduras"),
                "lugarBajada" to (dir?.linea?.ifBlank { null } ?: "${d.barrio}, ${d.departamento}, Honduras"),
                "distanciaRecorrida" to km
            )
            try {
                withTimeout(15_000) { repo.finalizar(carrera.id, datos) }
                _ui.update { it.copy(finalizando = null, aviso = AvisoFinalizada(km)) }
            } catch (e: Exception) {
                modificar(carrera.id) {
                    it.copy(fase = FaseFinalizar.Error("No se pudo finalizar. Revisa tu conexión e intenta de nuevo."))
                }
            }
        }
    }

    fun cerrarAviso() = _ui.update { it.copy(aviso = null) }

    /** Solo cambia el modal si sigue abierto para la misma carrera. */
    private fun modificar(carreraId: String, cambio: (FinalizarUi) -> FinalizarUi) =
        _ui.update { estado ->
            val f = estado.finalizando
            if (f != null && f.carrera.id == carreraId) estado.copy(finalizando = cambio(f)) else estado
        }

    // ---------- SOLO PRUEBAS ----------
    fun crearCarreraDePrueba() {
        val u = uid ?: return
        viewModelScope.launch {
            val barrios = listOf("Kennedy", "Miraflores", "Centro", "Comayagüela", "Lomas del Guijarro")
            runCatching { repo.crearCarreraDePrueba(u, ActivasConfig.PLACA_PRUEBA, barrios.random()) }
        }
    }
}
