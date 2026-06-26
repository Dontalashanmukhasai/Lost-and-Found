package com.example.project.data.model

import com.google.firebase.database.IgnoreExtraProperties

@IgnoreExtraProperties
data class LostItem(
    val id: String = "",
    val name: String = "",
    val description: String = "",
    val category: String = "",
    val location: String = "",
    val date: String = "",
    val imageUrl: String = "",
    val reporterId: String = "",
    val reporterName: String = "",
    val status: String = "Lost",
    val timestamp: Long = System.currentTimeMillis()
) {
    constructor() : this("", "", "", "", "", "", "", "", "", "Lost", 0L)
}
