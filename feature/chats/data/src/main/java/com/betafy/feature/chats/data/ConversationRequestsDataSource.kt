package com.betafy.feature.chats.data

import android.util.Log
import com.betafy.feature.chats.domain.model.ConversationRequest
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.Query
import com.google.firebase.database.ServerValue
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.retryWhen
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout

internal class ConversationRequestsDataSource(database: FirebaseDatabase) {
    private val root = database.reference.child("conversation_requests")

    fun observe(userId: String): Flow<Map<String, Map<*, *>>> = combine(
        observe(root.orderByChild("recipientId").equalTo(userId)),
        observe(root.orderByChild("senderId").equalTo(userId))
    ) { received, sent -> received + sent }

    suspend fun send(senderId: String, recipientId: String, text: String) {
        val id = listOf(senderId, recipientId).sorted().joinToString(":")
        val ref = root.child(id)
        withTimeout(TIMEOUT_MS) {
            val previous = ref.get().await()
            if (previous.exists()) {
                if (previous.child("senderId").value == senderId &&
                    previous.child("text").value == text &&
                    previous.child("status").value == ConversationRequest.PENDING) return@withTimeout
                error("Для этой пары уже есть запрос на переписку")
            }
            ref.setValue(
                mapOf(
                    "senderId" to senderId,
                    "recipientId" to recipientId,
                    "text" to text,
                    "status" to ConversationRequest.PENDING,
                    "createdAt" to ServerValue.TIMESTAMP
                )
            ).await()
        }
    }

    suspend fun answer(id: String, accepted: Boolean) {
        val status = if (accepted) ConversationRequest.ACCEPTED else ConversationRequest.DECLINED
        withTimeout(TIMEOUT_MS) { root.child(id).child("status").setValue(status).await() }
    }

    fun messages(chatId: String) =
        root.child(chatId.removePrefix(ConversationRequest.CHAT_PREFIX)).child("messages")

    private fun observe(query: Query): Flow<Map<String, Map<*, *>>> =
        callbackFlow<Map<String, Map<*, *>>> {
            val listener = object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    trySend(snapshot.children.mapNotNull { child ->
                        val id = child.key ?: return@mapNotNull null
                        val record = child.value as? Map<*, *> ?: return@mapNotNull null
                        id to record
                    }.toMap())
                }

                override fun onCancelled(error: DatabaseError) {
                    Log.w("BetafyChat", "Запросы на переписку: ${error.message}")
                    close(error.toException())
                }
            }
            query.addValueEventListener(listener)
            awaitClose { query.removeEventListener(listener) }
        }.retryWhen { _, attempt ->
            delay((attempt + 1).coerceAtMost(6) * 5_000)
            true
        }.onStart { emit(emptyMap()) }

    private companion object {
        const val TIMEOUT_MS = 15_000L
    }
}
