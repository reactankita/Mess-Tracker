package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import com.example.messtracker.ui.MessViewModel
import com.example.messtracker.ui.navigation.MessBottomNavigation
import com.example.messtracker.ui.navigation.NavTab
import com.example.messtracker.ui.screens.*
import com.example.ui.theme.MessTrackerTheme

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith

enum class AppScreen {
    HOME,
    HISTORY,
    MENU,
    DIET,
    SETTINGS
}

class MainActivity : ComponentActivity() {
    private val viewModel: MessViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val userSettings by viewModel.userSettings.collectAsState()
            MessTrackerTheme(darkTheme = userSettings.isDarkMode) {
                // Stack of screen history, initialized with root HOME screen
                val backStack = remember { mutableStateListOf(AppScreen.HOME) }
                val currentScreen = backStack.lastOrNull() ?: AppScreen.HOME

                // Handle system Back press when not on the root HOME screen
                BackHandler(enabled = backStack.size > 1) {
                    if (backStack.size > 1) {
                        backStack.removeAt(backStack.lastIndex)
                    }
                }

                // Map current screen to bottom navigation tab
                val currentTab = when (currentScreen) {
                    AppScreen.HOME -> NavTab.HOME
                    AppScreen.HISTORY -> NavTab.HISTORY
                    AppScreen.MENU -> NavTab.MENU
                    AppScreen.DIET -> NavTab.DIET
                    AppScreen.SETTINGS -> {
                        // Maintain previous tab highlight while in Settings
                        backStack.reversed().firstOrNull { it != AppScreen.SETTINGS }?.let { prev ->
                            when (prev) {
                                AppScreen.HOME -> NavTab.HOME
                                AppScreen.HISTORY -> NavTab.HISTORY
                                AppScreen.MENU -> NavTab.MENU
                                AppScreen.DIET -> NavTab.DIET
                                AppScreen.SETTINGS -> NavTab.HOME
                            }
                        } ?: NavTab.HOME
                    }
                }

                val isSettingsOpen = (currentScreen == AppScreen.SETTINGS)

                fun navigateToTab(tab: NavTab) {
                    val targetScreen = when (tab) {
                        NavTab.HOME -> AppScreen.HOME
                        NavTab.HISTORY -> AppScreen.HISTORY
                        NavTab.MENU -> AppScreen.MENU
                        NavTab.DIET -> AppScreen.DIET
                    }

                    if (targetScreen == AppScreen.HOME) {
                        // Returning to root HOME clears backstack
                        backStack.clear()
                        backStack.add(AppScreen.HOME)
                    } else {
                        if (currentScreen == targetScreen) return
                        backStack.remove(targetScreen)
                        backStack.add(targetScreen)
                    }
                }

                fun openSettings() {
                    if (currentScreen != AppScreen.SETTINGS) {
                        backStack.add(AppScreen.SETTINGS)
                    }
                }

                fun closeSettings() {
                    if (currentScreen == AppScreen.SETTINGS && backStack.size > 1) {
                        backStack.removeAt(backStack.lastIndex)
                    } else if (currentScreen == AppScreen.SETTINGS) {
                        backStack.clear()
                        backStack.add(AppScreen.HOME)
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize()
                ) {
                    Crossfade(
                        targetState = isSettingsOpen,
                        animationSpec = tween(200),
                        label = "settings_fade"
                    ) { settingsOpen ->
                        if (settingsOpen) {
                            SettingsScreen(
                                viewModel = viewModel,
                                onBack = { closeSettings() }
                            )
                        } else {
                            Scaffold(
                                modifier = Modifier.fillMaxSize(),
                                bottomBar = {
                                    MessBottomNavigation(
                                        currentTab = currentTab,
                                        onTabSelected = { selectedTab ->
                                            navigateToTab(selectedTab)
                                        }
                                    )
                                }
                            ) { innerPadding ->
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(innerPadding)
                                ) {
                                    AnimatedContent(
                                        targetState = currentTab,
                                        transitionSpec = {
                                            fadeIn(animationSpec = tween(200)) togetherWith fadeOut(animationSpec = tween(200))
                                        },
                                        label = "tab_transition"
                                    ) { targetTab ->
                                        when (targetTab) {
                                            NavTab.HOME -> HomeScreen(
                                                viewModel = viewModel,
                                                onOpenSettings = { openSettings() }
                                            )
                                            NavTab.HISTORY -> HistoryScreen(
                                                viewModel = viewModel,
                                                onNavigateToDiet = {
                                                    if (currentScreen != AppScreen.DIET) {
                                                        backStack.remove(AppScreen.DIET)
                                                        backStack.add(AppScreen.DIET)
                                                    }
                                                }
                                            )
                                            NavTab.MENU -> MenuScreen(
                                                viewModel = viewModel
                                            )
                                            NavTab.DIET -> DietScreen(
                                                viewModel = viewModel
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

