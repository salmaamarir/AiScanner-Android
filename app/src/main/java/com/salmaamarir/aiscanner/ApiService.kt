package com.salmaamarir.aiscanner

import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.POST

interface ApiService {
    @POST("api/scans")
    fun saveScan(@Body request: ScanRequest): Call<ScanResponse>
}
