package com.example.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.JobViewModel
import com.example.ui.screens.CreateJobScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.JobDetailScreen
import com.example.ui.screens.JobListScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.ServiceReportScreen
import com.example.ui.theme.BackgroundSlate
import com.example.ui.theme.GlassBg
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.NeonCoral
import com.example.ui.theme.SurfaceIndigo
import com.example.ui.theme.TextSecondary

@Composable
fun AppNavigation(
    viewModel: JobViewModel,
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()
    val isLoggedIn by viewModel.isLoggedIn.collectAsState()

    // Protected Route Handling reacting immediately to Auth session alterations
    val startDestination = if (isLoggedIn) "main" else "login"

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier.fillMaxSize().background(BackgroundSlate)
    ) {
        composable("login") {
            LoginScreen(
                viewModel = viewModel,
                onLoginSuccess = {
                    navController.navigate("main") {
                        popUpTo("login") { inclusive = true }
                    }
                }
            )
        }

        composable("main") {
            // Main structure featuring bottom navigation tabs
            var currentTab by remember { mutableStateOf(0) }

            Scaffold(
                bottomBar = {
                    NavigationBar(
                        containerColor = GlassBg,
                        contentColor = Color.White,
                        tonalElevation = 8.dp,
                        modifier = Modifier
                            .windowInsetsPadding(WindowInsets.navigationBars)
                            .border(1.dp, GlassBorder)
                    ) {
                        NavigationBarItem(
                            selected = currentTab == 0,
                            onClick = { currentTab = 0 },
                            icon = {
                                Icon(
                                    imageVector = Icons.Default.Dashboard,
                                    contentDescription = "Dashboard"
                                )
                            },
                            label = {
                                Text(
                                    "Metrics",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = NeonCoral,
                                unselectedIconColor = TextSecondary,
                                selectedTextColor = NeonCoral,
                                unselectedTextColor = TextSecondary,
                                indicatorColor = Color(0x11FF6B6B)
                            )
                        )

                        NavigationBarItem(
                            selected = currentTab == 1,
                            onClick = { currentTab = 1 },
                            icon = {
                                Icon(
                                    imageVector = Icons.Default.Assignment,
                                    contentDescription = "Job Queue"
                                )
                            },
                            label = {
                                Text(
                                    "Job Queue",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = NeonCoral,
                                unselectedIconColor = TextSecondary,
                                selectedTextColor = NeonCoral,
                                unselectedTextColor = TextSecondary,
                                indicatorColor = Color(0x11FF6B6B)
                            )
                        )
                    }
                },
                containerColor = Color(0xFF131424)
            ) { innerPadding ->
                Box(modifier = Modifier.padding(innerPadding)) {
                    if (currentTab == 0) {
                        DashboardScreen(
                            viewModel = viewModel,
                            onNavigateToQueue = { currentTab = 1 },
                            onNavigateToJobDetail = { jobId ->
                                navController.navigate("job_detail/$jobId")
                            }
                        )
                    } else {
                        JobListScreen(
                            viewModel = viewModel,
                            onNavigateToJobDetail = { jobId ->
                                navController.navigate("job_detail/$jobId")
                            },
                            onNavigateToCreateJob = {
                                navController.navigate("create_job")
                            }
                        )
                    }
                }
            }
        }

        composable(
            route = "job_detail/{jobId}",
            arguments = listOf(navArgument("jobId") { type = NavType.StringType })
        ) { backStackEntry ->
            val jobId = backStackEntry.arguments?.getString("jobId") ?: ""
            JobDetailScreen(
                jobId = jobId,
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onNavigateToReport = { id ->
                    navController.navigate("service_report/$id")
                }
            )
        }

        composable(
            route = "service_report/{jobId}",
            arguments = listOf(navArgument("jobId") { type = NavType.StringType })
        ) { backStackEntry ->
            val jobId = backStackEntry.arguments?.getString("jobId") ?: ""
            ServiceReportScreen(
                jobId = jobId,
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onSubmitSuccess = {
                    // Navigate back to Main Job queue list
                    navController.popBackStack("main", inclusive = false)
                }
            )
        }

        composable("create_job") {
            CreateJobScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onSubmitSuccess = {
                    navController.popBackStack()
                }
            )
        }
    }

    // Dynamic Auth backstack check - if logged out externally, instantly pop to login
    if (!isLoggedIn) {
        remember(isLoggedIn) {
            navController.navigate("login") {
                popUpTo(0) { inclusive = true }
            }
        }
    }
}
