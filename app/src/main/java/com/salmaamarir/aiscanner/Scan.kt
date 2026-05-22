package com.salmaamarir.aiscanner

data class Scan(
    val id: String? = null,
    val label: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val timestamp: Long? = null,
    val imageBase64: String? = null
)
