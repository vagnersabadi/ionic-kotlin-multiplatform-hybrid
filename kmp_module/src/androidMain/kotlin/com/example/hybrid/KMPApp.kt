package com.example.hybrid

import androidx.compose.runtime.Composable
import org.json.JSONObject

@Composable
fun KMPApp(
    route: String,
    params: String,
    onGoBack: (JSONObject) -> Unit
) {
    when (route) {
        "/kmp-home" -> KMPHomeScreen(onGoBack = onGoBack)
        else -> {}
    }
}
