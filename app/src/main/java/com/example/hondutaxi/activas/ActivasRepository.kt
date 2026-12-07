package com.example.hondutaxi.activas

import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class ActivasRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    /**
     * Carreras ACTIVAS del taxista, en vivo. Al pasar una carrera a FINALIZADA
     * Firestore deja de entregarla aquí y sale de la lista de inmediato.
     * Dos filtros de igualdad: no requiere índice compuesto.
     */
    fun carrerasActivas(uid: String): Flow<List<Carrera>> = callbackFlow {
        val registro = db.collection(ActivasConfig.COL_CARRERAS)
            .whereEqualTo("uidTaxista", uid)
            .whereEqualTo("estado", ActivasConfig.ESTADO_ACTIVA)
            .addSnapshotListener { snap, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                trySend(snap?.documents?.map { it.aCarrera() }.orEmpty())
            }
        awaitClose { registro.remove() }
    }

    suspend fun perfil(uid: String): PerfilTaxista {
        val doc = db.collection(ActivasConfig.COL_TAXISTAS).document(uid).get().await()
        return PerfilTaxista(
            departamento = doc.getString("departamento").orEmpty(),
            placa = doc.getString("placa").orEmpty()
        )
    }

    /** Zonas activas del departamento (colección de Isaac). */
    suspend fun zonas(departamento: String): List<Zona> =
        db.collection(ActivasConfig.COL_ZONAS)
            .whereEqualTo("departamento", departamento)
            .get().await()
            .documents.map { it.aZona() }
            .filter { it.activa }
            .sortedBy { it.nombre }

    /** UNA sola operación update: estado + datos de cierre juntos (nunca quedan en ambos estados). */
    suspend fun finalizar(id: String, datos: Map<String, Any>) {
        db.collection(ActivasConfig.COL_CARRERAS).document(id).update(datos).await()
    }

    /** SOLO PRUEBAS: simula lo que hará "Nueva carrera" (Luis). Quitar al integrar. */
    suspend fun crearCarreraDePrueba(uid: String, placa: String, barrio: String) {
        val ref = db.collection(ActivasConfig.COL_CARRERAS).document()
        val datos = hashMapOf<String, Any>(
            "id" to ref.id,
            "uidTaxista" to uid,
            "placa" to placa,
            "estado" to ActivasConfig.ESTADO_ACTIVA,
            "inicioViaje" to Timestamp.now(),
            "latitudAbordaje" to 14.0818,
            "longitudAbordaje" to -87.2068,
            "precisionInicio" to 8.5,
            "barrioOrigen" to barrio,
            "ciudadOrigen" to "Tegucigalpa",
            "departamentoOrigen" to "Francisco Morazán",
            "paisOrigen" to "Honduras",
            "lugarAbordaje" to "$barrio, Tegucigalpa, Honduras",
            "latitudBajada" to 0.0,
            "longitudBajada" to 0.0,
            "precisionFin" to 0.0,
            "barrioDestino" to "",
            "ciudadDestino" to "",
            "departamentoDestino" to "",
            "paisDestino" to "",
            "lugarBajada" to "",
            "distanciaRecorrida" to 0.0
        )
        ref.set(datos).await()
    }
}
