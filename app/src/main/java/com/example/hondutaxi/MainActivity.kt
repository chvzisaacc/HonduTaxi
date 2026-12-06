package com.example.hondutaxi

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.hondutaxi.ui.screens.Screen_Login
import com.example.hondutaxi.ui.screens.Screen_Dashboard
import com.example.hondutaxi.ui.theme.HonduTaxiTheme


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            HonduTaxiTheme {
                var mostrarDashboard by remember {
                    mutableStateOf(false)
                }

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    if (mostrarDashboard) {
                        Screen_Dashboard(
                            onCerrarSesion = {
                                mostrarDashboard = false
                            }
                        )
                    } else {
                        Screen_Login(
                            onLoginExitoso = {
                                mostrarDashboard = true
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    HonduTaxiTheme {
        Greeting("Android")
    }
}
