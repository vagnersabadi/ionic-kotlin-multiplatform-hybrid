package com.example.hybrid

import com.example.hybrid.shared.SharedRepository

class AndroidRepository : SharedRepository {
    override suspend fun fetchGreeting(params: String?): Map<String, Any?> {
        val src = params ?: "{}"
        return mapOf(
            "message" to "Hello from SharedViewModel (Android)",
            "params" to src,
            "timestamp" to System.currentTimeMillis()
        )
    }
}
