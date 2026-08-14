package com.example.messtracker.ui.navigation

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag

enum class NavTab(
    val route: String,
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("home", "HOME", Icons.Filled.Home, Icons.Outlined.Home),
    HISTORY("history", "HISTORY", Icons.Filled.CalendarMonth, Icons.Outlined.CalendarMonth),
    MENU("menu", "MENU", Icons.Filled.RestaurantMenu, Icons.Outlined.RestaurantMenu),
    DIET("diet", "DIET", Icons.Filled.BarChart, Icons.Outlined.BarChart)
}

@Composable
fun MessBottomNavigation(
    currentTab: NavTab,
    onTabSelected: (NavTab) -> Unit
) {
    NavigationBar {
        NavTab.values().forEach { tab ->
            val isSelected = currentTab == tab
            val iconScale by animateFloatAsState(
                targetValue = if (isSelected) 1.15f else 1.0f,
                animationSpec = spring(dampingRatio = 0.6f, stiffness = 400f),
                label = "nav_icon_scale"
            )
            NavigationBarItem(
                selected = isSelected,
                onClick = { onTabSelected(tab) },
                icon = {
                    Icon(
                        imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                        contentDescription = tab.title,
                        modifier = Modifier.scale(iconScale)
                    )
                },
                label = { Text(tab.title) },
                modifier = Modifier.testTag("nav_tab_${tab.route}")
            )
        }
    }
}
