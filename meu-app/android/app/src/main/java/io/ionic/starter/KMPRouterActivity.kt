package io.ionic.starter

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.compose.material3.Text
import androidx.compose.material3.Button
import androidx.compose.foundation.layout.Column
import org.json.JSONObject

class KMPRouterActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val route = intent.getStringExtra("route") ?: "/"
        val params = intent.getStringExtra("params") ?: "{}"

        setContent {
            KMPApp(
                route = route,
                params = params,
                onGoBack = { resultData ->
                    val intent = Intent().apply {
                        putExtra("result", resultData.toString())
                    }
                    setResult(Activity.RESULT_OK, intent)
                    finish()
                }
            )
        }
    }
}

@Composable
fun KMPApp(route: String, params: String, onGoBack: (Any) -> Unit) {
    Column {
        Text("KMP Screen")
        Text("Route: $route")
        Text("Params: $params")
        Button(onClick = { onGoBack(JSONObject()) }) {
            Text("Go Back")
        }
    }
}

