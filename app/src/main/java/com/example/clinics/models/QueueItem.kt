package com.example.clinics.models

import java.util.UUID

enum class Urgency { URGENT, NORMAL, FOLLOW_UP }

data class QueueItem(
    val id: String = UUID.randomUUID().toString(),
    val userId: String,
    val name: String,
    val symptoms: String,
    var createdAt: Long = System.currentTimeMillis(),
    var status: Status = Status.WAITING,
    var position: Int = -1,
    var urgency: Urgency = Urgency.NORMAL
) {
    enum class Status { WAITING, CALLED, SKIPPED, SERVED }
}
