package com.example.tatatask.data.model

data class RandomTextItem(
    val localId: Long,
    val value: String,
    val length: Int,
    val created: String,
    val providerId: Long = -1L
)