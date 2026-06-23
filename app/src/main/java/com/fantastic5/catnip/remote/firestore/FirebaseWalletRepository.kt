package com.fantastic5.catnip.remote.firestore

import com.fantastic5.catnip.data.model.UserWallet
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirebaseWalletRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    fun observeWallet(userId: String): Flow<UserWallet?> = callbackFlow {
        val listener = firestore.collection("users")
            .document(userId)
            .collection("wallet")
            .document("main")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                trySend(snapshot?.toObject(UserWallet::class.java))
            }

        awaitClose { listener.remove() }
    }

    suspend fun addCatnip(userId: String, amount: Int) {
        val walletRef = firestore.collection("users")
            .document(userId)
            .collection("wallet")
            .document("main")

        firestore.runTransaction { transaction ->
            val current = transaction.get(walletRef)
                .toObject(UserWallet::class.java)

            val newAmount = (current?.catnip ?: 0) + amount

            transaction.set(
                walletRef,
                UserWallet(userId = userId, catnip = newAmount)
            )
        }.await()
    }

    suspend fun spendCatnip(userId: String, amount: Int) {
        val walletRef = firestore.collection("users")
            .document(userId)
            .collection("wallet")
            .document("main")

        firestore.runTransaction { transaction ->
            val current = transaction.get(walletRef)
                .toObject(UserWallet::class.java)

            val currentAmount = current?.catnip ?: 0

            if (currentAmount >= amount) {
                transaction.set(
                    walletRef,
                    UserWallet(
                        userId = userId,
                        catnip = currentAmount - amount
                    )
                )
            }
        }.await()
    }
}