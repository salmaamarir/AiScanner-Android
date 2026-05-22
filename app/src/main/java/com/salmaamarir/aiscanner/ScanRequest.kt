package com.salmaamarir.aiscanner

data class ScanRequest(
    val label: String,
    val latitude: Double,
    val longitude: Double,
    val imageBase64: String,
    val userId: String
)

data class ScanResponse(
    val message: String,
    val id: Int? = null
)
