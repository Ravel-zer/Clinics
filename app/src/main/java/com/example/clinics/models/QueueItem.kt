// app/src/main/java/com/example/clinics/models/QueueItem.kt
package com.example.clinics.models

import com.example.clinics.models.Status
import com.example.clinics.models.Urgency

data class QueueItem(
    val id: String,                    // ID unik (e.g., UUID atau generated)
    val queueNumber: String,           // Nomor antrian (e.g., "A-001")
    val patientName: String,           // Nama pasien
    val time: String,                  // Waktu estimasi (e.g., "09:00 AM")
    var position: Int = 0,             // Posisi dalam antrian (dari Repository)
    var status: Status = Status.WAITING, // Status antrian
    var urgency: Urgency = Urgency.NORMAL, // Tingkat urgensi
    val user: User? = null             // Referensi user (opsional, untuk pasien)
)
