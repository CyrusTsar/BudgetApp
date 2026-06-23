package com.fantastic5.catnip.remote.firestore

import com.fantastic5.catnip.data.model.OwnedOutfit
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.tasks.await

class FirebaseOwnedOutfitRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {

    fun observeOwnedOutfits(userId: String): Flow<List<OwnedOutfit>> = callbackFlow {
        val listener = firestore.collection("users")
            .document(userId)
            .collection("owned_outfits")
            .addSnapshotListener { snapshot, error ->

                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                val outfits = snapshot?.documents
                    ?.mapNotNull { it.toObject(OwnedOutfit::class.java) }
                    ?: emptyList()

                trySend(outfits)
            }

        awaitClose { listener.remove() }
    }

    suspend fun unlockOutfit(userId: String, outfitId: String) {
        firestore.collection("users")
            .document(userId)
            .collection("owned_outfits")
            .document(outfitId)
            .set(
                OwnedOutfit(outfitId = outfitId)
            )
            .await()
    }

    //Save Outfit
    suspend fun saveEquippedOutfit(userId: String, outfitState: Map<String, Boolean>) {
        firestore.collection("users")
            .document(userId)
            .collection("configuration")
            .document("current_outfit")
            .set(outfitState)
            .await()
    }


    fun observeEquippedOutfit(userId: String): Flow<Map<String, Any>> = callbackFlow {
        val listener = firestore.collection("users")
            .document(userId)
            .collection("configuration")
            .document("current_outfit")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                trySend(snapshot?.data ?: emptyMap())
            }
        awaitClose { listener.remove() }
    }
}