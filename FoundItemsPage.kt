package com.example.project.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import com.example.project.data.model.FoundItem
import com.example.project.data.model.Notification
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.io.ByteArrayOutputStream
import java.util.*

class FoundItemRepository {
    private val database = FirebaseDatabase.getInstance()
    private val foundItemsRef = database.getReference("FoundItems")
    private val notificationsRef = database.getReference("Notifications")

    private fun uriToBase64(context: Context, uri: Uri): String {
        val inputStream = context.contentResolver.openInputStream(uri)
        val bitmap = BitmapFactory.decodeStream(inputStream)
        val outputStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 25, outputStream)
        val byteArray = outputStream.toByteArray()
        return Base64.encodeToString(byteArray, Base64.DEFAULT)
    }

    suspend fun reportFoundItem(context: Context, item: FoundItem, imageUri: Uri?): Result<Unit> {
        return try {
            val imageBase64 = if (imageUri != null) {
                uriToBase64(context, imageUri)
            } else {
                ""
            }
            
            val id = foundItemsRef.push().key ?: UUID.randomUUID().toString()
            val itemWithData = item.copy(id = id, imageUrl = imageBase64)
            
            foundItemsRef.child(id).setValue(itemWithData).await()
            
            // Create Notification
            val notificationId = notificationsRef.push().key ?: UUID.randomUUID().toString()
            val notification = Notification(
                id = notificationId,
                title = "New Found Item Reported",
                message = "${item.name} was found at ${item.location}",
                itemId = id,
                itemType = "Found"
            )
            notificationsRef.child(notificationId).setValue(notification).await()
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getAllFoundItems(): Flow<List<FoundItem>> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val items = snapshot.children.mapNotNull { it.getValue(FoundItem::class.java) }
                
                // Filter out items that were returned more than 24 hours ago
                val oneDayMillis = 24 * 60 * 60 * 1000L
                val currentTime = System.currentTimeMillis()
                val visibleItems = items.filter { item ->
                    item.status != "Returned" || (currentTime - item.returnedAt < oneDayMillis)
                }
                
                trySend(visibleItems.sortedByDescending { it.timestamp })
            }
            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }
        foundItemsRef.addValueEventListener(listener)
        awaitClose { foundItemsRef.removeEventListener(listener) }
    }

    suspend fun updateItemStatus(itemId: String, newStatus: String): Result<Unit> {
        return try {
            val updates = mutableMapOf<String, Any>(
                "status" to newStatus
            )
            if (newStatus == "Returned") {
                updates["returnedAt"] = System.currentTimeMillis()
            }
            
            foundItemsRef.child(itemId).updateChildren(updates).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
