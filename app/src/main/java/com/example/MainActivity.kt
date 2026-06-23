package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import com.example.data.AppDatabase
import com.example.data.DebtRepository
import com.example.ui.DebtAppUi
import com.example.ui.DebtViewModel
import com.example.ui.DebtViewModelFactory
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Setup Room Database, Dao & Repository
        val database = AppDatabase.getDatabase(applicationContext)
        val repository = DebtRepository(database.debtDao())

        // Initialize ViewModel using Factory
        val viewModel: DebtViewModel by viewModels {
            DebtViewModelFactory(repository)
        }

        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                DebtAppUi(
                    viewModel = viewModel,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}
