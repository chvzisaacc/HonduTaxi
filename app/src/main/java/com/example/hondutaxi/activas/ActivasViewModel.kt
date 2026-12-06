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
    data object Editando : FaseFinalizar
    data object Finalizando : FaseFinalizar
    data object GpsNoDisponible : FaseFinalizar
    data class Error(val mensaje: String) : FaseFinalizar
}

/** Estado del modal "Finalizar carrera". */
data class FinalizarUi(
    val carrera: Carrera,
    val departamento: String,
    val zonas: List<Zona> = emptyList(),
    val cargandoZonas: Boolean = true,
    val busqueda: String = "",
    val zona: Zona? = null,
    val fase: FaseFinalizar = FaseFinalizar.Editando
) {
    val zonasFiltradas: List<Zona>
        get() = if (busqueda.isBlank() || zona != null) zonas
        else zonas.filter { it.nombre.contains(busqueda, ignoreCase = true) }
}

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

    fun abrirFinalizar(carrera: Carrera) {
        val dep = perfil?.departamento?.takeIf { it.isNotBlank() }
            ?: carrera.departamentoOrigen.takeIf { it.isNotBlank() }
            ?: "Francisco Morazán"
        _ui.update { it.copy(finalizando = FinalizarUi(carrera, dep)) }
        cargarZonas(dep)
    }

    fun cambiarDepartamento(dep: String) {
        modificar { it.copy(departamento = dep, zona = null, busqueda = "", zonas = emptyList(), cargandoZonas = true) }
        cargarZonas(dep)
    }

    private fun cargarZonas(dep: String) {
        viewModelScope.launch {
            val zonas = runCatching { repo.zonas(dep) }.getOrDefault(emptyList())
            // Ignora la respuesta si mientras tanto cambió de departamento.
            modificar { if (it.departamento == dep) it.copy(zonas = zonas, cargandoZonas = false) else it }
        }
    }

    fun buscar(texto: String) = modificar { it.copy(busqueda = texto, zona = null, fase = FaseFinalizar.Editando) }

    fun seleccionarZona(zona: Zona) =
        modificar { it.copy(zona = zona, busqueda = zona.nombre, fase = FaseFinalizar.Editando) }

    fun cancelar() {
        // No se puede cerrar mientras se está guardando.
        if (_ui.value.finalizando?.fase == FaseFinalizar.Finalizando) return
        _ui.update { it.copy(finalizando = null) }
    }

    fun gpsDenegado() = modificar { it.copy(fase = FaseFinalizar.GpsNoDisponible) }

    fun confirmar() {
        val f = _ui.value.finalizando ?: return
        val zona = f.zona ?: return
        if (f.fase == FaseFinalizar.Finalizando) return
        val carrera = f.carrera

        modificar { it.copy(fase = FaseFinalizar.Finalizando) }
        viewModelScope.launch {
            val contexto = getApplication<Application>()
            val loc = Ubicacion.actual(contexto)
            if (loc == null) {
                modificar { it.copy(fase = FaseFinalizar.GpsNoDisponible) }
                return@launch
            }
            val dir = Ubicacion.direccion(contexto, loc.latitude, loc.longitude)
            val km = Ubicacion.distanciaKm(
                carrera.latitudAbordaje, carrera.longitudAbordaje, loc.latitude, loc.longitude
            )
            val datos = mapOf<String, Any>(
                "estado" to ActivasConfig.ESTADO_FINALIZADA,
                "finViaje" to Timestamp.now(),
                "latitudBajada" to loc.latitude,
                "longitudBajada" to loc.longitude,
                "precisionFin" to loc.accuracy.toDouble(),
                // La zona elegida por el taxista manda sobre el barrio del Geocoder.
                "barrioDestino" to zona.nombre,
                "ciudadDestino" to (dir?.ciudad?.ifBlank { null } ?: Ubicacion.NO_IDENTIFICADO),
                "departamentoDestino" to f.departamento,
                "paisDestino" to (dir?.pais?.ifBlank { null } ?: "Honduras"),
                "lugarBajada" to (dir?.linea?.ifBlank { null } ?: "${zona.nombre}, ${f.departamento}, Honduras"),
                "distanciaRecorrida" to km
            )
            try {
                withTimeout(15_000) { repo.finalizar(carrera.id, datos) }
                _ui.update { it.copy(finalizando = null, aviso = AvisoFinalizada(km)) }
            } catch (e: Exception) {
                modificar {
                    it.copy(fase = FaseFinalizar.Error("No se pudo finalizar. Revisa tu conexión e intenta de nuevo."))
                }
            }
        }
    }

    fun cerrarAviso() = _ui.update { it.copy(aviso = null) }

    private fun modificar(cambio: (FinalizarUi) -> FinalizarUi) =
        _ui.update { estado -> estado.finalizando?.let { estado.copy(finalizando = cambio(it)) } ?: estado }

    // ---------- SOLO PRUEBAS ----------
    fun crearCarreraDePrueba() {
        val u = uid ?: return
        viewModelScope.launch {
            val barrios = listOf("Kennedy", "Miraflores", "Centro", "Comayagüela", "Lomas del Guijarro")
            runCatching { repo.crearCarreraDePrueba(u, ActivasConfig.PLACA_PRUEBA, barrios.random()) }
        }
    }
}
