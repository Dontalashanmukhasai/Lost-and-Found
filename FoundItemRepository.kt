package com.example.project.data.model

data class Notification(
    val id: String = "",
    val title: String = "",
    val message: String = "",
    val itemId: String = "",
    val itemType: String = "", // "Lost" or "Found"
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false
)
