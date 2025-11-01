package com.frc.scoutify

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.compose.rememberNavController
import com.frc.scoutify.data.UserPreferences
import com.frc.scoutify.data.database.ScoutifyDatabase
import com.frc.scoutify.data.repository.ScoutifyRepository
import com.frc.scoutify.navigation.NavGraph
import com.frc.scoutify.ui.theme.ScoutifyTheme
import com.frc.scoutify.ui.viewmodels.AuthViewModel
import com.frc.scoutify.ui.viewmodels.HomeViewModel
import com.frc.scoutify.ui.viewmodels.ScoutingViewModel
import com.frc.scoutify.ui.viewmodels.ViewModelFactory

class MainActivity : ComponentActivity() {
    private lateinit var repository: ScoutifyRepository
    private lateinit var userPreferences: UserPreferences
    private lateinit var viewModelFactory: ViewModelFactory

    private lateinit var authViewModel: AuthViewModel
    private lateinit var homeViewModel: HomeViewModel
    private lateinit var scoutingViewModel: ScoutingViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize database and repository
        val database = ScoutifyDatabase.getDatabase(applicationContext)
        repository = ScoutifyRepository(
            database.userDao(),
            database.matchDao(),
            database.matchDataDao()
        )

        // Initialize user preferences
        userPreferences = UserPreferences(applicationContext)

        // Initialize ViewModel factory
        viewModelFactory = ViewModelFactory(repository, userPreferences)

        // Initialize ViewModels
        authViewModel = ViewModelProvider(this, viewModelFactory)[AuthViewModel::class.java]
        homeViewModel = ViewModelProvider(this, viewModelFactory)[HomeViewModel::class.java]
        scoutingViewModel = ViewModelProvider(this, viewModelFactory)[ScoutingViewModel::class.java]

        enableEdgeToEdge()
        setContent {
            ScoutifyTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    NavGraph(
                        navController = navController,
                        authViewModel = authViewModel,
                        homeViewModel = homeViewModel,
                        scoutingViewModel = scoutingViewModel,
                        repository = repository
                    )
                }
            }
        }
    }
}
