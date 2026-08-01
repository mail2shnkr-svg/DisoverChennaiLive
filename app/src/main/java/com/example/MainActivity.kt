package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.Event
import com.example.di.ServiceLocator
import com.example.ui.AboutRoute
import com.example.ui.CalendarRoute
import com.example.ui.EventDetailRoute
import com.example.ui.EventListRoute
import com.example.ui.MainViewModel
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.CalendarScreen
import com.example.ui.screens.EventDetailScreen
import com.example.ui.screens.EventListScreen
import com.example.ui.theme.MyApplicationTheme

import androidx.navigation.toRoute

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        val repository = ServiceLocator.provideEventRepository(applicationContext)
        
        setContent {
            MyApplicationTheme {
                val viewModel: MainViewModel = viewModel(factory = MainViewModel.Factory(repository))
                MainApp(viewModel)
            }
        }
    }
}

@Composable
fun MainApp(viewModel: MainViewModel) {
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    
    // Determine if we should show the bottom bar (hide on detail screen)
    val showBottomBar = currentDestination?.route?.contains("EventDetailRoute") != true

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = com.example.ui.theme.ParchmentSurface,
                    contentColor = com.example.ui.theme.CharcoalText
                ) {
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.List, contentDescription = "Events") },
                        label = { Text("Events") },
                        selected = currentDestination?.hierarchy?.any { it.route?.contains("EventListRoute") == true } == true,
                        onClick = {
                            navController.navigate(EventListRoute) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        colors = NavigationBarItemDefaults.colors(
                            indicatorColor = com.example.ui.theme.SoftCaramel.copy(alpha = 0.3f),
                            selectedIconColor = com.example.ui.theme.TerracottaPrimary,
                            unselectedIconColor = com.example.ui.theme.CharcoalText.copy(alpha = 0.6f)
                        )
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.CalendarMonth, contentDescription = "Calendar") },
                        label = { Text("Calendar") },
                        selected = currentDestination?.hierarchy?.any { it.route?.contains("CalendarRoute") == true } == true,
                        onClick = {
                            navController.navigate(CalendarRoute) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        colors = NavigationBarItemDefaults.colors(
                            indicatorColor = com.example.ui.theme.SoftCaramel.copy(alpha = 0.3f),
                            selectedIconColor = com.example.ui.theme.TerracottaPrimary,
                            unselectedIconColor = com.example.ui.theme.CharcoalText.copy(alpha = 0.6f)
                        )
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Info, contentDescription = "About") },
                        label = { Text("About") },
                        selected = currentDestination?.hierarchy?.any { it.route?.contains("AboutRoute") == true } == true,
                        onClick = {
                            navController.navigate(AboutRoute) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        colors = NavigationBarItemDefaults.colors(
                            indicatorColor = com.example.ui.theme.SoftCaramel.copy(alpha = 0.3f),
                            selectedIconColor = com.example.ui.theme.TerracottaPrimary,
                            unselectedIconColor = com.example.ui.theme.CharcoalText.copy(alpha = 0.6f)
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = EventListRoute,
            modifier = Modifier.padding(innerPadding),
            enterTransition = { slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Left, animationSpec = tween(300)) },
            exitTransition = { slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Left, animationSpec = tween(300)) },
            popEnterTransition = { slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Right, animationSpec = tween(300)) },
            popExitTransition = { slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Right, animationSpec = tween(300)) }
        ) {
            composable<EventListRoute> {
                EventListScreen(
                    uiState = uiState,
                    onCategoryToggle = { viewModel.toggleCategory(it) },
                    onEventClick = { event ->
                        navController.navigate(EventDetailRoute(event.id))
                    },
                    onRefresh = { viewModel.refresh() }
                )
            }
            composable<EventDetailRoute> { backStackEntry ->
                val detailRoute = backStackEntry.toRoute<EventDetailRoute>()
                val eventId = detailRoute.eventId
                
                var event by remember { mutableStateOf<Event?>(null) }
                
                LaunchedEffect(eventId) {
                    if (eventId != null) {
                        event = viewModel.getEvent(eventId)
                    }
                }
                
                if (event != null) {
                    EventDetailScreen(
                        event = event!!,
                        onBack = { navController.popBackStack() }
                    )
                } else {
                    Box(modifier = Modifier.fillMaxSize()) // Loading or not found
                }
            }
            composable<CalendarRoute> {
                CalendarScreen(
                    uiState = uiState,
                    onEventClick = { event ->
                        navController.navigate(EventDetailRoute(event.id))
                    }
                )
            }
            composable<AboutRoute> {
                AboutScreen()
            }
        }
    }
}
