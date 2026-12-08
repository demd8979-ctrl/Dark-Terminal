package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.DarkTerminalDatabase
import com.example.data.local.SettingsDataStore
import com.example.data.repository.DarkTerminalRepository
import com.example.ui.DarkTerminalApp
import com.example.ui.MainViewModel

class MainActivity : ComponentActivity() {

    private val repository by lazy {
        val db = DarkTerminalDatabase.getInstance(applicationContext)
        val settings = SettingsDataStore(applicationContext)
        DarkTerminalRepository(applicationContext, db, settings)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            val viewModel: MainViewModel = viewModel(
                factory = MainViewModel.Factory(repository)
            )
            DarkTerminalApp(viewModel = viewModel)
        }
    }
}
