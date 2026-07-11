package com.palmettodentalstudio.smile.core.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.palmettodentalstudio.smile.R
import androidx.compose.ui.graphics.vector.ImageVector

private data class BottomNavItem(val route: String, val labelRes: Int, val icon: ImageVector)

private val bottomNavItems = listOf(
    BottomNavItem(Routes.HOME, R.string.nav_home, Icons.Filled.Home),
    BottomNavItem(Routes.ASSESSMENT_START, R.string.nav_assessment, Icons.Filled.Spa),
    BottomNavItem(Routes.EXPLORE, R.string.nav_explore, Icons.Filled.Explore),
    BottomNavItem(Routes.APPOINTMENTS, R.string.nav_appointments, Icons.Filled.CalendarMonth),
    BottomNavItem(Routes.MORE, R.string.nav_more, Icons.Filled.MoreHoriz),
)

/** Only shown on the five top-level destinations; hidden once a patient is mid-flow in a wizard. */
val bottomNavRoutes: Set<String> = bottomNavItems.map { it.route }.toSet()

@Composable
fun PalmettoBottomNavBar(navController: NavHostController) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination

    NavigationBar {
        bottomNavItems.forEach { item ->
            val selected = currentRoute?.hierarchy?.any { it.route == item.route } == true
            NavigationBarItem(
                selected = selected,
                onClick = {
                    navController.navigate(item.route) {
                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = { Icon(item.icon, contentDescription = null) },
                label = { Text(stringResource(item.labelRes)) },
            )
        }
    }
}
