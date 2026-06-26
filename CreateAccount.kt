package com.example.project.data.repository

import android.util.Log
import com.example.project.data.model.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.tasks.await

class AuthRepository {
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val database: FirebaseDatabase = FirebaseDatabase.getInstance()
    private val userRef = database.getReference("Users")

    fun getCurrentUser(): FirebaseUser? = auth.currentUser

    fun signOut() {
        auth.signOut()
    }

    suspend fun login(email: String, password: String): Result<FirebaseUser> {
        return try {
            val result = auth.signInWithEmailAndPassword(email, password).await()
            val user = result.user
            if (user != null) {
                Result.success(user)
            } else {
                Result.failure(Exception("Login failed: User is null"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Login failed: Invalid Credentials"))
        }
    }

    suspend fun signup(
        fullName: String,
        email: String,
        password: String,
        phone: String,
        employeeId: String
    ): Result<FirebaseUser> {
        return try {
            val result = auth.createUserWithEmailAndPassword(email, password).await()
            val firebaseUser = result.user
            if (firebaseUser != null) {
                val newUser = User(
                    userId = firebaseUser.uid,
                    fullName = fullName,
                    email = email,
                    phone = phone,
                    employeeId = employeeId
                )
                userRef.child(firebaseUser.uid).setValue(newUser).await()
                Result.success(firebaseUser)
            } else {
                Result.failure(Exception("Signup failed: User is null"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getUserDetails(uid: String): Result<User> {
        return try {
            Log.d("AuthRepository", "Fetching details from Realtime DB for UID: $uid")
            val snapshot = userRef.child(uid).get().await()
//            val users = snapshot.children.mapNotNull { it.getValue(User::class.java) }

            if (snapshot.exists()) {
                val user = snapshot.getValue(User::class.java)
                if (user != null) {
                    Log.d("AuthRepository", "User found in RTDB: $user")
                    Result.success(user)
                } else {
                    Log.e("AuthRepository", "Failed to parse User object from snapshot")
                    Result.failure(Exception("Parsing error"))
                }
            } else {
                Log.e("AuthRepository", "No data found for UID: $uid in Realtime Database")
                Result.failure(Exception("User not found in database"))
            }
        } catch (e: Exception) {
            Log.e("AuthRepository", "Error fetching user details from RTDB", e)
            Result.failure(e)
        }
    }
}
