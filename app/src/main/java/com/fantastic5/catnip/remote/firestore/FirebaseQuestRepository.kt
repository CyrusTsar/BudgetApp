package com.fantastic5.catnip.remote.firestore

import com.fantastic5.catnip.data.model.Quest
import com.fantastic5.catnip.data.model.UserQuest
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirebaseQuestRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val walletRepository: FirebaseWalletRepository
) {
    fun getAllQuests(): Flow<List<Quest>> = callbackFlow {
        val listener = firestore.collection("quests")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                val quests = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(Quest::class.java)
                        ?.copy(questId = doc.id)
                } ?: emptyList()

                trySend(quests)
            }

        awaitClose { listener.remove() }
    }

    fun getUserQuests(userId: String): Flow<List<UserQuest>> = callbackFlow {
        val listener = firestore.collection("users")
            .document(userId)
            .collection("user_quests")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                val quests = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(UserQuest::class.java)
                        ?.copy(questId = doc.id)
                } ?: emptyList()

                trySend(quests)
            }

        awaitClose { listener.remove() }
    }

    suspend fun claimReward(userId: String, quest: Quest): Result<Unit> {
        val userQuestRef = firestore.collection("users")
            .document(userId)
            .collection("user_quests")
            .document(quest.questId)

        val snapshot = userQuestRef.get().await()
        val userQuest = snapshot.toObject(UserQuest::class.java)
            ?: return Result.failure(Exception("Quest not started"))

        if (!userQuest.completed) {
            return Result.failure(Exception("Quest not completed yet"))
        }

        if (userQuest.rewardClaimed) {
            return Result.failure(Exception("Reward already claimed"))
        }

        walletRepository.addCatnip(userId, quest.rewardCatnip)

        userQuestRef.set(
            userQuest.copy(
                userId = userId,
                questId = quest.questId,
                rewardClaimed = true
            )
        ).await()

        return Result.success(Unit)
    }
}