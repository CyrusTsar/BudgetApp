package com.fantastic5.catnip.remote.firestore

import android.util.Log
import com.fantastic5.catnip.data.mapper.toDto
import com.fantastic5.catnip.data.mapper.toSpendingGoal
import com.fantastic5.catnip.data.model.Category
import com.fantastic5.catnip.data.model.SpendingGoalEntity
import com.fantastic5.catnip.remote.dto.SpendingGoalDto
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.tasks.await

class FirebaseGoalRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val categoryRepository: FirebaseCategoryRepository
) {
    suspend fun getMonthlyGoal(
        userId: String,
        month: Int,
        year: Int
    ): SpendingGoalEntity? {
        return firestore.collection("users")
            .document(userId)
            .collection("goals")
            .whereEqualTo("categoryId", "OVERALL")
            .whereEqualTo("month", month)
            .whereEqualTo("year", year)
            .get()
            .await()
            .documents
            .firstOrNull()
            ?.toObject(SpendingGoalDto::class.java)
            ?.toSpendingGoal()
    }

    suspend fun getCategoryGoals(
        userId: String,
        month: Int,
        year: Int
    ): List<SpendingGoalEntity> {
        return firestore.collection("users")
            .document(userId)
            .collection("goals")
            .whereNotEqualTo("categoryId", "OVERALL")
            .whereEqualTo("month", month)
            .whereEqualTo("year", year)
            .get()
            .await()
            .documents
            .mapNotNull { doc ->
                doc.toObject(SpendingGoalDto::class.java)
                    ?.copy(goalId = doc.id)
                    ?.toSpendingGoal()
            }
    }

    suspend fun getAllMonthlyGoals(userId: String): List<SpendingGoalEntity> {
        return firestore.collection("users")
            .document(userId)
            .collection("goals")
            .whereEqualTo("categoryId", "OVERALL")
            .get()
            .await()
            .documents
            .mapNotNull { doc ->
                doc.toObject(SpendingGoalDto::class.java)
                    ?.copy(goalId = doc.id)
                    ?.toSpendingGoal()
            }
    }

    suspend fun getCategories(userId: String): List<Category> {
        return categoryRepository.getCategories(userId).first()
    }

    suspend fun getGoalForCategory(
        userId: String,
        categoryId: String,
        month: Int,
        year: Int
    ): SpendingGoalEntity? {

        val document = firestore.collection("users")
            .document(userId)
            .collection("goals")
            .whereEqualTo("categoryId", categoryId)
            .whereEqualTo("month", month)
            .whereEqualTo("year", year)
            .get()
            .await()
            .documents
            .firstOrNull()

        return document
            ?.toObject(SpendingGoalDto::class.java)
            ?.copy(goalId = document.id)
            ?.toSpendingGoal()
    }

    suspend fun saveGoal(goal: SpendingGoalEntity) {
        val goalsRef = firestore.collection("users")
            .document(goal.userId)
            .collection("goals")

        Log.d("FIRESTORE_GOAL", "Saving goal: $goal")

        val existing = getGoalForCategory(
            userId = goal.userId,
            categoryId = goal.categoryId,
            month = goal.month,
            year = goal.year
        )

        val document = if (existing == null) {
            goalsRef.document()
        } else {
            goalsRef.document(existing.goalId)
        }

        val goalWithId = goal.copy(goalId = document.id)

        document.set(goalWithId.toDto()).await()

        Log.d("FIRESTORE_GOAL", "Goal saved with id: ${document.id}")
    }

    suspend fun deleteGoal(goalId: String, userId: String) {
        firestore.collection("users")
            .document(userId)
            .collection("goals")
            .document(goalId)
            .delete()
            .await()
    }
}