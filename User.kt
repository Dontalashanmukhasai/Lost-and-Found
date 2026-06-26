package com.example.project.data.model

import com.google.firebase.database.IgnoreExtraProperties

@IgnoreExtraProperties
data class FoundItem(
    val id: String = "",
    val name: String = "",
    val description: String = "",
    val category: String = "",
    val location: String = "",
    val date: String = "",
    val imageUrl: String = "",
    val reporterId: String = "",
    val reporterName: String = "",
    val reporterProfilePic: String = "",
    val status: String = "Found",
    val timestamp: Long = System.currentTimeMillis(),
    val returnedAt: Long = 0L
) {
    constructor() : this("", "", "", "", "", "", "", "", "", "", "Found", 0L, 0L)
}
