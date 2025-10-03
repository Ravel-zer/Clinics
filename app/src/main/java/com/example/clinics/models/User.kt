package com.example.clinics.models

data class User(
    val id: String,
    var name: String,
    var phone: String,
    var email: String?,
    var isAdmin: Boolean = false
)
