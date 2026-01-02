package com.ruben.actividadfisica.model

data class ActivitySession(
    val name: String,
    val durationMinutes: Int,
    val timestampMillis: Long,
    val type: String
)
