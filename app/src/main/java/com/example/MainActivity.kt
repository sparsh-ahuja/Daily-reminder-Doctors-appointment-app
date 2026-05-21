package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.DailyCareScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.CareViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val careViewModel: CareViewModel = viewModel(
                    factory = CareViewModel.provideFactory(LocalContext.current.applicationContext)
                )
                DailyCareScreen(viewModel = careViewModel)
            }
        }
    }
}
