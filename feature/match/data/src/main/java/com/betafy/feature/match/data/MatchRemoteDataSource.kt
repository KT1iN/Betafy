package com.betafy.feature.match.data

import android.util.Log
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout

class MatchRemoteDataSource(
    private val database: FirebaseDatabase
) {
    suspend fun read(node: String): Map<String, Any?> {
        Log.i(TAG, "$node чтение: старт")
        try {
            val snapshot = withTimeout(TIMEOUT_MS) {
                database.reference.child(node).get().await()
            }
            if (!snapshot.exists()) {
                Log.i(TAG, "$node чтение: пусто")
                return emptyMap()
            }
            val map = snapshot.value.asNodeMap()
            Log.i(TAG, "$node чтение: ${map.size}")
            return map
        } catch (error: Exception) {
            Log.i(TAG, "$node чтение: ошибка ${error.javaClass.simpleName}: ${error.message}")
            throw error
        }
    }

    suspend fun createMatch(requestId: String, readerId: String, values: Map<String, Any>) {
        val ref = database.reference.child(MATCHES).push()
        val id = ref.key ?: error("Не удалось создать запрос")
        try {
            withTimeout(TIMEOUT_MS) {
                database.reference.updateChildren(
                    mapOf("$MATCHES/$id" to values, "match_slots/$requestId/$readerId" to id)
                ).await()
            }
            Log.i(TAG, "matches/${ref.key} запись: сохранено, полей ${values.size}")
        } catch (error: Exception) {
            Log.i(TAG, "matches/${ref.key} запись: ошибка ${error.javaClass.simpleName}: ${error.message}")
            throw error
        }
    }

    fun observeMatches() = callbackFlow {
        val ref = database.reference.child(MATCHES)
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                trySend(MatchSnapshotParser.storedMatches(snapshot.value.asNodeMap()))
            }

            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }
        ref.addValueEventListener(listener)
        awaitClose { ref.removeEventListener(listener) }
    }

    suspend fun answerMatch(id: String, status: String) {
        withTimeout(TIMEOUT_MS) {
            database.reference.child(MATCHES).child(id).child("status").setValue(status).await()
        }
    }

    private companion object {
        const val TAG = "BetafyMatch"
        const val TIMEOUT_MS = 15_000L
        const val MATCHES = "matches"
    }
}
