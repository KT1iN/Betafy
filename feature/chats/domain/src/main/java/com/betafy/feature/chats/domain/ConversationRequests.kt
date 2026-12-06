package com.betafy.feature.chats.domain

import com.betafy.feature.chats.domain.model.ConversationRequest

class ConversationRequests(private val repository: ChatRepository) {
    fun observe(userId: String) = repository.observeConversationRequests(userId)

    suspend fun send(senderId: String, recipientId: String, text: String): Result<Unit> {
        val message = text.trim()
        val problem = when {
            senderId.isBlank() -> "Войдите, чтобы отправить запрос"
            recipientId.isBlank() || senderId == recipientId -> "Выберите другого пользователя"
            message.isEmpty() -> "Введите сообщение"
            message.length > 1000 -> "Сообщение должно быть не длиннее 1000 знаков"
            else -> null
        }
        if (problem != null) return Result.failure(IllegalArgumentException(problem))
        return repository.requestConversation(senderId, recipientId, message)
    }

    suspend fun answer(id: String, accepted: Boolean): Result<String?> =
        repository.answerConversationRequest(id, accepted).map {
            if (accepted) ConversationRequest.CHAT_PREFIX + id else null
        }
}
