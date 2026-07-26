package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ui.screens.*
import com.example.ui.theme.AutoClickRpaTheme
import com.example.ui.viewmodel.WorkflowViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            AutoClickRpaTheme {
                val navController = rememberNavController()
                val workflowViewModel: WorkflowViewModel = viewModel()

                NavHost(
                    navController = navController,
                    startDestination = "home"
                ) {
                    composable("home") {
                        HomeScreen(
                            viewModel = workflowViewModel,
                            onNavigateToBuilder = { navController.navigate("builder") },
                            onNavigateToCanvas = { navController.navigate("canvas") },
                            onNavigateToSchedule = { navController.navigate("schedule") },
                            onNavigateToTemplates = { navController.navigate("templates") },
                            onNavigateToLogs = { navController.navigate("logs") },
                            onNavigateToPermissions = { navController.navigate("permissions") }
                        )
                    }

                    composable("builder") {
                        WorkflowBuilderScreen(
                            viewModel = workflowViewModel,
                            onNavigateBack = { navController.popBackStack() },
                            onNavigateToCanvas = { navController.navigate("canvas") }
                        )
                    }

                    composable("canvas") {
                        CanvasSimulatorScreen(
                            viewModel = workflowViewModel,
                            onNavigateBack = { navController.popBackStack() }
                        )
                    }

                    composable("schedule") {
                        ScheduleScreen(
                            viewModel = workflowViewModel,
                            onNavigateBack = { navController.popBackStack() }
                        )
                    }

                    composable("templates") {
                        TemplatesScreen(
                            viewModel = workflowViewModel,
                            onNavigateBack = { navController.popBackStack() },
                            onNavigateToBuilder = { navController.navigate("builder") }
                        )
                    }

                    composable("logs") {
                        LogsScreen(
                            viewModel = workflowViewModel,
                            onNavigateBack = { navController.popBackStack() }
                        )
                    }

                    composable("permissions") {
                        PermissionsGuideScreen(
                            onNavigateBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}
