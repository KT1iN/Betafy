package com.betafy.feature.chats.domain.model

data class ConversationRequest(
    val id: String,
    val senderId: String,
    val recipientId: String,
    val text: String,
    val status: String,
    val recipientUsername: String = ""
) {
    companion object {
        const val PENDING = "pending"
        const val ACCEPTED = "accepted"
        const val DECLINED = "declined"
        const val CHAT_PREFIX = "request:"
    }
}
