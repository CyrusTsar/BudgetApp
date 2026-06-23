package com.fantastic5.catnip.remote.firestore

import com.fantastic5.catnip.data.model.Quest
import com.fantastic5.catnip.data.model.QuestEventType
import com.fantastic5.catnip.data.model.UserQuest
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class FirebaseQuestProgressService(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    suspend fun trackEvent(
        userId: String,
        eventType: QuestEventType,
        amount: Int = 1
    ) {
        val matchingQuests = firestore.collection("quests")
            .whereEqualTo("eventType", eventType.name)
            .get()
            .await()
            .documents
            .mapNotNull { doc ->
                doc.toObject(Quest::class.java)
                    ?.copy(questId = doc.id)
            }

        matchingQuests.forEach { quest ->
            val userQuestRef = firestore.collection("users")
                .document(userId)
                .collection("user_quests")
                .document(quest.questId)

            firestore.runTransaction { transaction ->
                val snapshot = transaction.get(userQuestRef)

                val current = snapshot.toObject(UserQuest::class.java)
                    ?: UserQuest(
                        userId = userId,
                        questId = quest.questId
                    )

                if (current.completed) {
                    return@runTransaction
                }

                val newProgress = (current.progress + amount)
                    .coerceAtMost(quest.target)

                transaction.set(
                    userQuestRef,
                    current.copy(
                        userId = userId,
                        questId = quest.questId,
                        progress = newProgress,
                        completed = newProgress >= quest.target
                    )
                )
            }.await()
        }
    }
}