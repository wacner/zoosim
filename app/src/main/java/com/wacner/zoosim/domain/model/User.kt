package com.wacner.zoosim.domain.model

data class User(
    val id: Long = 0,
    val fullName: String,
    val email: String,
    val idCard: String,
    val phone: String,
    val avatarPath: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)
