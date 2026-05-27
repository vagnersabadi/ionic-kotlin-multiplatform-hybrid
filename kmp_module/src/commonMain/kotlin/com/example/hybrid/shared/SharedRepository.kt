package com.example.hybrid.shared

interface SharedRepository {
    suspend fun fetchGreeting(params: String?): Map<String, Any?>
}
