package com.qadri.billingschedule.model

data class UserModel(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val photoUrl: String = "",
    val createdAt: Long = 0L
)