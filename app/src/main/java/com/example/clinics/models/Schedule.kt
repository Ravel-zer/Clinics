// app/src/main/java/com/example/clinics/models/Schedule.kt
package com.example.clinics.models

data class Schedule(
    val day: String,  // e.g., "Monday"
    val quota: Int    // Kuota antrian per hari
)
