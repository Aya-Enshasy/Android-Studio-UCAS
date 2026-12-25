package edu.ucas.composenav

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.*

class MainActivity : ComponentActivity() {
    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        setContent { Home() }
    }
}

@Preview(showBackground = true)
@Composable
fun Home() {
    val nav = rememberNavController()
    MaterialTheme {
        NavHost(navController = nav, startDestination = "home") {
            composable("home") { Button({ nav.navigate("details") }) { Text("Details") } }
            composable("details") { Button({ nav.popBackStack() }) { Text("Back") } }
        }
    }
}
