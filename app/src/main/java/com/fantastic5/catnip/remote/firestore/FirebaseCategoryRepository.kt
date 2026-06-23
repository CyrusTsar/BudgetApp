package com.fantastic5.catnip.remote.firestore

import com.fantastic5.catnip.data.mapper.toCategory
import com.fantastic5.catnip.data.mapper.toDto
import com.fantastic5.catnip.data.model.Category
import com.fantastic5.catnip.remote.dto.CategoryDto
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirebaseCategoryRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    fun getCategories(userId: String): Flow<List<Category>> = callbackFlow {
        val listener = firestore
            .collection("users")
            .document(userId)
            .collection("categories")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                val categories = snapshot?.documents?.mapNotNull { document ->
                    document.toObject(CategoryDto::class.java)
                        ?.copy(categoryId = document.id)
                        ?.toCategory()
                } ?: emptyList()

                trySend(categories)
            }

        awaitClose {
            listener.remove()
        }
    }

    suspend fun addCategory(
        userId: String,
        category: Category
    ) {
        val document = firestore
            .collection("users")
            .document(userId)
            .collection("categories")
            .document()

        val categoryDto = category.copy(
            categoryId = document.id,
            userId = userId
        ).toDto()

        document.set(categoryDto).await()
    }

    suspend fun updateCategory(
        userId: String,
        category: Category
    ) {
        firestore
            .collection("users")
            .document(userId)
            .collection("categories")
            .document(category.categoryId)
            .set(category.toDto())
            .await()
    }

    suspend fun deleteCategory(
        userId: String,
        categoryId: String
    ) {
        firestore
            .collection("users")
            .document(userId)
            .collection("categories")
            .document(categoryId)
            .delete()
            .await()
    }
}