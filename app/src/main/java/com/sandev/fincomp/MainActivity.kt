package com.sandev.fincomp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.sandev.fincomp.data.local.PreferencesManager
import com.sandev.fincomp.ui.components.BottomNavigationBar
import com.sandev.fincomp.ui.navigation.NavGraph
import com.sandev.fincomp.ui.navigation.Screen
import com.sandev.fincomp.ui.theme.FinCompTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.first
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var preferencesManager: PreferencesManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            var startDestination by remember { mutableStateOf<String?>(null) }

            LaunchedEffect(Unit) {
                val isLoggedIn = preferencesManager.isLoggedIn.first()
                startDestination = if (isLoggedIn) Screen.Home.route else Screen.Login.route
            }

            FinCompTheme {
                if (startDestination != null) {
                    val navController = rememberNavController()
                    Scaffold(
                        bottomBar = { BottomNavigationBar(navController) }
                    ) { paddingValues ->
                        Surface(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(paddingValues),
                            color = MaterialTheme.colorScheme.background
                        ) {
                            NavGraph(
                                navController = navController,
                                startDestination = startDestination!!
                            )
                        }
                    }
                } else {
                    // Splash screen or loading state
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
            }
        }
    }
}
