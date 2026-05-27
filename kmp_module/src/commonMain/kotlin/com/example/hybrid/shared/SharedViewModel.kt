package com.example.hybrid.shared

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import org.json.JSONObject

class SharedViewModel(private val repo: SharedRepository) {
    private val scope = CoroutineScope(Dispatchers.Default)
    private val _message = MutableStateFlow("")
    val message: StateFlow<String> get() = _message

    fun load(params: String?) {
        scope.launch {
            val data = repo.fetchGreeting(params)
            val msg = (data["message"] as? String) ?: ""
            _message.value = msg
        }
    }

    fun makeResult(): JSONObject {
        val json = JSONObject()
        json.put("message", message.value)
        json.put("timestamp", System.currentTimeMillis())
        return json
    }
}
