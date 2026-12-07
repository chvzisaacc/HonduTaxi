package com.example.hondutaxi.activas

/**
 * Nombres de colecciones y valores de estado en UN solo lugar.
 * Si el equipo decide otro nombre (p. ej. "carreras" en vez de "viajes"),
 * se cambia aquí y todo el módulo se ajusta.
 */
object ActivasConfig {
    // La guía de campos usa "viajes"; el PDF de distribución dice "carreras".
    const val COL_CARRERAS = "viajes"
    const val COL_ZONAS = "zonas"
    const val COL_TAXISTAS = "taxistas" // la guía dice "usuarios"; confirmar con Isaac

    const val ESTADO_ACTIVA = "ACTIVA"
    const val ESTADO_FINALIZADA = "FINALIZADA"

    /**
     * TEMPORAL: mientras Isaac no entregue el login, se usa este uid para probar.
     * Poner en false cuando se integre con la sesión real.
     */
    const val MODO_PRUEBA = true
    const val UID_PRUEBA = "uid_prueba_daniel"
    const val PLACA_PRUEBA = "HCH1234"

    val DEPARTAMENTOS = listOf(
        "Atlántida", "Choluteca", "Colón", "Comayagua", "Copán", "Cortés",
        "El Paraíso", "Francisco Morazán", "Gracias a Dios", "Intibucá",
        "Islas de la Bahía", "La Paz", "Lempira", "Ocotepeque", "Olancho",
        "Santa Bárbara", "Valle", "Yoro"
    )
}
