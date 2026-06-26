package com.example.project.data.model

import com.google.firebase.database.IgnoreExtraProperties
import com.google.firebase.database.PropertyName

@IgnoreExtraProperties
data class User(
    @get:PropertyName("userId") @set:PropertyName("userId") var userId: String = "",
    @get:PropertyName("fullName") @set:PropertyName("fullName") var fullName: String = "",
    @get:PropertyName("email") @set:PropertyName("email") var email: String = "",
    @get:PropertyName("phone") @set:PropertyName("phone") var phone: String = "",
    @get:PropertyName("employeeId") @set:PropertyName("employeeId") var employeeId: String = "",
    @get:PropertyName("profilePic") @set:PropertyName("profilePic") var profilePic: String = ""
) {
    // Required for Firebase
    constructor() : this("", "", "", "", "", "")
}
