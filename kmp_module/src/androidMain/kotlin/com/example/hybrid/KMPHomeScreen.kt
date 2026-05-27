package com.example.hybrid

import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.json.JSONObject
import com.example.hybrid.shared.SharedViewModel

@Composable
fun KMPHomeScreen(onGoBack: (JSONObject) -> Unit) {
    val viewModel = remember { SharedViewModel(AndroidRepository()) }
    val messageState = viewModel.message.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.load(null)
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Tela KMP 🚀")

        Spacer(modifier = Modifier.height(12.dp))

        Text(messageState.value)

        Spacer(modifier = Modifier.height(24.dp))

        Button(onClick = {
            val data = viewModel.makeResult()
            onGoBack(data)
        }) {
            Text("Voltar para Ionic")
        }
    }
}
