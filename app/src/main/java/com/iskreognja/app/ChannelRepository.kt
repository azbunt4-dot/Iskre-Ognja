package com.iskreognja.app

import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await

data class ChannelMessage(
    val id: String = "",
    val sender: String = "Искре Огња",
    val text: String = "",
    val createdAt: Timestamp? = null
)

class ChannelRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private val messagesRef = db.collection("channels")
        .document("iskre_ognja")
        .collection("messages")

    fun listenMessages(
        onUpdate: (List<ChannelMessage>) -> Unit,
        onError: (Exception) -> Unit
    ): ListenerRegistration {
        return messagesRef
            .orderBy("createdAt", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    onError(error)
                    return@addSnapshotListener
                }
                val list = snapshot?.documents?.map { doc ->
                    ChannelMessage(
                        id = doc.id,
                        sender = doc.getString("sender") ?: "Искре Огња",
                        text = doc.getString("text") ?: "",
                        createdAt = doc.getTimestamp("createdAt")
                    )
                }.orEmpty()
                onUpdate(list)
            }
    }

    suspend fun sendMessage(sender: String, text: String) {
        val data = mapOf(
            "sender" to sender,
            "text" to text.trim(),
            "createdAt" to Timestamp.now()
        )
        messagesRef.add(data).await()
    }

    suspend fun updateMessage(messageId: String, newText: String) {
        messagesRef.document(messageId)
            .update("text", newText.trim())
            .await()
    }

    suspend fun deleteMessage(messageId: String) {
        messagesRef.document(messageId).delete().await()
    }
}
