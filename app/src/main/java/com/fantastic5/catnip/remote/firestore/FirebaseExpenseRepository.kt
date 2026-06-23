package com.fantastic5.catnip.remote.firestore

import com.fantastic5.catnip.data.mapper.toDto
import com.fantastic5.catnip.data.mapper.toExpense
import com.fantastic5.catnip.data.model.Expense
import com.fantastic5.catnip.remote.dto.ExpenseDto
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirebaseExpenseRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    fun getExpenses(userId: String): Flow<List<Expense>> = callbackFlow {
        val listener = firestore
            .collection("users")
            .document(userId)
            .collection("expenses")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                val expenses = snapshot?.documents?.mapNotNull { document ->
                    document.toObject(ExpenseDto::class.java)
                        ?.copy(expenseId = document.id)
                        ?.toExpense()
                } ?: emptyList()

                trySend(expenses)
            }

        awaitClose { listener.remove() }
    }

    suspend fun addExpense(userId: String, expense: Expense) {
        val document = firestore
            .collection("users")
            .document(userId)
            .collection("expenses")
            .document()

        val expenseDto = expense.copy(
            expenseId = document.id,
            userId = userId
        ).toDto()

        document.set(expenseDto).await()
    }

    suspend fun updateExpense(userId: String, expense: Expense) {
        firestore
            .collection("users")
            .document(userId)
            .collection("expenses")
            .document(expense.expenseId)
            .set(expense.toDto())
            .await()
    }

    suspend fun deleteExpense(userId: String, expenseId: String) {
        firestore
            .collection("users")
            .document(userId)
            .collection("expenses")
            .document(expenseId)
            .delete()
            .await()
    }
}