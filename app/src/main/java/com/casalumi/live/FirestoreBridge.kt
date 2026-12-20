package com.casalumi.live

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration

class FirestoreBridge(
    private val onEstadoActualizado: (Map<String, Any?>) -> Unit,
    private val onError: (String) -> Unit = {}
) {

    private val db = FirebaseFirestore.getInstance()
    private var listener: ListenerRegistration? = null

    fun iniciar() {
        detener()

        listener = db.collection("casaLumi")
            .document("estadoActual")
            .addSnapshotListener { snapshot, error ->

                if (error != null) {
                    onError(error.message ?: "Error al recibir estado")
                    return@addSnapshotListener
                }

                if (snapshot != null && snapshot.exists()) {
                    val estado = snapshot.data ?: emptyMap()
                    onEstadoActualizado(estado)
                }
            }
    }

    fun detener() {
        listener?.remove()
        listener = null
    }
}
