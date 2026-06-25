package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.example.data.AppDatabase
import com.example.data.AppRepository
import com.example.ui.MainViewModel
import com.example.ui.ViewModelFactory
import com.example.ui.screens.SmartAgriAppContent
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    // Initialize Room Database and Repository
    val database = AppDatabase.getDatabase(applicationContext)
    val repository = AppRepository(database)

    // Build MainViewModel via Factory
    val viewModel = ViewModelProvider(
      this,
      ViewModelFactory(repository)
    )[MainViewModel::class.java]

    setContent {
      MyApplicationTheme {
        SmartAgriAppContent(viewModel = viewModel)
      }
    }
  }
}
