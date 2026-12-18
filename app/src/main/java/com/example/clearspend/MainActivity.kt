package com.example.clearspend

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.clearspend.ui.theme.ClearSpendTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT))
        setContent {
            ClearSpendTheme {
                val factory = remember { DashboardViewModelFactory(application) }
                val vm: DashboardViewModel = viewModel(factory = factory)
                val state by vm.uiState.collectAsStateWithLifecycle()
                ClearSpendApp(state, vm)
            }
        }
    }
}
