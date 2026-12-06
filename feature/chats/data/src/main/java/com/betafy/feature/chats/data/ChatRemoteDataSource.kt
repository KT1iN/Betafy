package com.betafy.feature.chats.data

import android.util.Log
import com.betafy.feature.chats.domain.model.ChatMessage
import com.betafy.feature.chats.domain.model.ChatSummary
import com.betafy.feature.chats.domain.model.ConversationRequest
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout

class ChatRemoteDataSource(
    private val database: FirebaseDatabase
) {
    private val requests = ConversationRequestsDataSource(database)

    fun observeChats(userId: String): Flow<List<ChatSummary>> {
        if (userId.isBlank()) return flowOf(emptyList())
        return combine(observeCatalog(), requests.observe(userId)) { (matches, users), records ->
            ChatRecords.summaries(userId, emptyMap(), matches, users, records)
        }
    }

    fun observeConversationRequests(userId: String): Flow<List<ConversationRequest>> =
        if (userId.isBlank()) flowOf(emptyList())
        else combine(requests.observe(userId), observeNode(USERS)) { records, users ->
            ChatRecords.conversationRequests(records).map { request ->
                request.copy(recipientUsername = users[request.recipientId]?.get("username") as? String ?: "")
            }
        }

    suspend fun requestConversation(senderId: String, recipientId: String, text: String) =
        requests.send(senderId, recipientId, text)

    suspend fun answerConversationRequest(id: String, accepted: Boolean) =
        requests.answer(id, accepted)

    private fun observeCatalog() = combine(observeNode(MATCHES), observeNode(USERS), ::Pair)

    private fun observeNode(node: String): Flow<Map<String, Map<*, *>>> = callbackFlow {
        val ref = database.reference.child(node)
        val listener = nodeListener({ trySend(it) }) { error ->
            if (node == USERS) trySend(emptyMap()) else close(error.toException())
        }
        ref.addValueEventListener(listener)
        awaitClose { ref.removeEventListener(listener) }
    }

    fun observeMessages(chatId: String, userId: String): Flow<List<ChatMessage>> {
        if (chatId.isBlank()) return flowOf(emptyList())
        return callbackFlow {
            val query = messages(chatId)
            val listener = object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val rows = snapshot.children.mapNotNull { child ->
                        val id = child.key ?: return@mapNotNull null
                        val value = child.value as? Map<*, *> ?: return@mapNotNull null
                        id to value
                    }
                    trySend(ChatRecords.messages(userId, chatId, rows))
                }

                override fun onCancelled(error: DatabaseError) {
                    Log.w(TAG, "сообщения: ${error.message}")
                    close(error.toException())
                }
            }
            query.addValueEventListener(listener)
            awaitClose { query.removeEventListener(listener) }
        }
    }

    suspend fun ensureChat(chatId: String, matchId: String) {
        if (chatId.isBlank() || matchId.isBlank()) error("Не удалось открыть чат")
    }

    suspend fun send(chatId: String, senderId: String, text: String) {
        val ref = messages(chatId).push()
        val id = ref.key ?: error("Не удалось отправить сообщение")
        Log.i(TAG, "сообщение: $id чат $chatId")
        withTimeout(TIMEOUT_MS) {
            ref.setValue(ChatRecords.messageValues(chatId, senderId, text, System.currentTimeMillis())).await()
        }
    }

    suspend fun markRead(chatId: String, messageIds: List<String>) {
        val updates = mutableMapOf<String, Any?>()
        messageIds.forEach { id ->
            updates["$id/isRead"] = true
        }
        if (updates.isEmpty()) return
        Log.i(TAG, "прочитано: ${messageIds.size}")
        withTimeout(TIMEOUT_MS) {
            messages(chatId).updateChildren(updates).await()
        }
    }

    private fun nodeListener(
        onValue: (Map<String, Map<*, *>>) -> Unit,
        onCancelled: (DatabaseError) -> Unit
    ): ValueEventListener = object : ValueEventListener {
        override fun onDataChange(snapshot: DataSnapshot) {
            onValue(rows(snapshot))
        }

        override fun onCancelled(error: DatabaseError) {
            Log.w(TAG, error.message)
            onCancelled(error)
        }
    }

    private fun rows(snapshot: DataSnapshot): Map<String, Map<*, *>> =
        snapshot.children.mapNotNull { child ->
            val id = child.key ?: return@mapNotNull null
            val value = child.value as? Map<*, *> ?: return@mapNotNull null
            id to value
        }.toMap()

    private fun messages(chatId: String) =
        if (chatId.startsWith(ConversationRequest.CHAT_PREFIX)) requests.messages(chatId)
        else database.reference.child(MATCHES).child(chatId).child(MESSAGES)

    private companion object {
        const val TAG = "BetafyChat"
        const val TIMEOUT_MS = 15_000L
        const val MESSAGES = "messages"
        const val MATCHES = "matches"
        const val USERS = "Users"
    }
}
