package com.example.smartlaundry

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.Surface
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.smartlaundry.ui.SmartLaundryApp
import com.example.smartlaundry.ui.theme.SmartLaundryTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SmartLaundryTheme {
                Surface {
                    SmartLaundryApp(viewModel = viewModel())
                }
            }
        }
    }
}
