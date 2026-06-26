package com.example.project.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import com.example.project.data.model.LostItem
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

class LostItemRepository {
    private val database = FirebaseDatabase.getInstance()
    private val lostItemsRef = database.getReference("LostItems")
    private val notificationsRef = database.getReference("Notifications")

    private fun uriToBase64(context: Context, uri: Uri): String {
        val inputStream = context.contentResolver.openInputStream(uri) // it actually reads the uri of physical image in the phone storage
        val bitmap = BitmapFactory.decodeStream(inputStream) // it takes raw data from the inputstream and converts into bitmap
        val outputStream = ByteArrayOutputStream() // its like an empty container
        bitmap.compress(Bitmap.CompressFormat.JPEG, 25, outputStream) // compressing it to 24% because realtimedatabase has size limit
        val byteArray = outputStream.toByteArray() // it takes compressed image from the outputstream and converts into byte array
        return Base64.encodeToString(byteArray, Base64.DEFAULT) // encoding the byteraay into a string to store as a string in realtime
    }

    suspend fun reportLostItem(context: Context, item: LostItem, imageUri: Uri?): Result<Unit> {
        return try {
            val imageBase64 = if (imageUri != null) {
                uriToBase64(context, imageUri)
            } else {
                ""
            }
            
            val id = lostItemsRef.push().key ?: UUID.randomUUID().toString()
            val itemWithData = item.copy(id = id, imageUrl = imageBase64)
            
            lostItemsRef.child(id).setValue(itemWithData).await()
            
            // Create Notification
            val notificationId = notificationsRef.push().key ?: UUID.randomUUID().toString()
            val notification = Notification(
                id = notificationId,
                title = "New Lost Item Reported",
                message = "${item.name} was lost at ${item.location}",
                itemId = id,
                itemType = "Lost"
            )
            notificationsRef.child(notificationId).setValue(notification).await()
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getAllLostItems(): Flow<List<LostItem>> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val items = snapshot.children.mapNotNull { it.getValue(LostItem::class.java) }
                trySend(items.sortedByDescending { it.timestamp })
            }
            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }
        lostItemsRef.addValueEventListener(listener)
        awaitClose { lostItemsRef.removeEventListener(listener) }
    }

    suspend fun updateItemStatus(itemId: String, newStatus: String): Result<Unit> {
        return try {
            lostItemsRef.child(itemId).child("status").setValue(newStatus).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
