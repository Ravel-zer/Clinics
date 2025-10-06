package com.example.clinics.utils

import com.example.clinics.models.Urgency

object UrgencyClassifier {
    fun classify(symptoms: String): Urgency {
        val s = symptoms.lowercase()
        return when {
            listOf("severe", "bleeding", "unconscious", "breath", "chest").any { s.contains(it) } -> Urgency.URGENT
            listOf("follow", "control", "routine").any { s.contains(it) } -> Urgency.FOLLOW_UP
            else -> Urgency.NORMAL
        }
    }
}
