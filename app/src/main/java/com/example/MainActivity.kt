package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.ui.VanFeeViewModel
import com.example.ui.VanFeeViewModelFactory
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.StudentsScreen
import com.example.ui.screens.ClassStudentsScreen
import com.example.ui.screens.FamilyDetailScreen
import com.example.ui.screens.FamilyFormScreen
import com.example.ui.screens.PaymentFormScreen
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                VanFeeApp()
            }
        }
    }
}

@Composable
fun VanFeeApp() {
    val context = LocalContext.current
    val application = context.applicationContext as VanFeeApplication
    val viewModel: VanFeeViewModel = viewModel(
        factory = VanFeeViewModelFactory(application.repository)
    )

    val navController = rememberNavController()
    
    val items = listOf(
        Pair("home", Icons.Default.Home to "Home"),
        Pair("students", Icons.Default.Group to "Students")
    )

    Scaffold(
        bottomBar = {
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentDestination = navBackStackEntry?.destination
            
            // Only show bottom bar on main screens
            val showBottomBar = currentDestination?.route in listOf("home", "students")
            
            if (showBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    items.forEach { (route, iconAndLabel) ->
                        val (icon, label) = iconAndLabel
                        NavigationBarItem(
                            icon = { Icon(icon, contentDescription = label) },
                            label = { Text(label) },
                            selected = currentDestination?.hierarchy?.any { it.route == route } == true,
                            onClick = {
                                navController.navigate(route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController, 
            startDestination = "home",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("home") {
                DashboardScreen(
                    viewModel = viewModel,
                    onNavigateToFamilyDetail = { familyId -> navController.navigate("family_detail/$familyId") },
                    onNavigateToRecordPayment = { familyId -> navController.navigate("record_payment/$familyId") }
                )
            }
            composable("students") {
                StudentsScreen(
                    viewModel = viewModel,
                    onNavigateToClass = { className -> navController.navigate("class_students/$className") },
                    onNavigateToAddFamily = { navController.navigate("add_family") },
                    onNavigateToFamilyDetail = { familyId -> navController.navigate("family_detail/$familyId") },
                    onNavigateToRecordPayment = { familyId -> navController.navigate("record_payment/$familyId") }
                )
            }
            composable(
                "class_students/{className}",
                arguments = listOf(navArgument("className") { type = NavType.StringType })
            ) { backStackEntry ->
                val className = backStackEntry.arguments?.getString("className") ?: return@composable
                ClassStudentsScreen(
                    className = className,
                    viewModel = viewModel,
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToFamilyDetail = { familyId -> navController.navigate("family_detail/$familyId") },
                    onNavigateToRecordPayment = { familyId -> navController.navigate("record_payment/$familyId") }
                )
            }
            composable(
                "family_detail/{familyId}",
                arguments = listOf(navArgument("familyId") { type = NavType.IntType })
            ) { backStackEntry ->
                val familyId = backStackEntry.arguments?.getInt("familyId") ?: return@composable
                FamilyDetailScreen(
                    familyId = familyId,
                    viewModel = viewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            composable("add_family") {
                FamilyFormScreen(
                    viewModel = viewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            composable(
                "record_payment/{familyId}",
                arguments = listOf(navArgument("familyId") { type = NavType.IntType })
            ) { backStackEntry ->
                val familyId = backStackEntry.arguments?.getInt("familyId") ?: return@composable
                PaymentFormScreen(
                    familyId = familyId,
                    viewModel = viewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }
    }
}
