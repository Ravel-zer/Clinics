// app/src/main/java/com/example/clinics/models/User.kt
package com.example.clinics.models

data class User(
    val id: String,
    val name: String,
    val role: String,  // e.g., "Doctor", "Patient"
    val phone: String,
    val email: String,
    val isAdmin: Boolean = false
)
