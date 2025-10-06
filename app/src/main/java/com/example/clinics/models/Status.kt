// app/src/main/java/com/example/clinics/models/Status.kt
package com.example.clinics.models

enum class Status {
    WAITING,    // Menunggu dipanggil
    CALLED,     // Sudah dipanggil
    SKIPPED,    // Dilewati
    SERVED      // Sudah dilayani
}
