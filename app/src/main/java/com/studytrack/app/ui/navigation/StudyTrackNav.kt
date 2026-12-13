package com.studytrack.app.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.studytrack.app.R
import com.studytrack.app.StudyTrackApplication
import com.studytrack.app.ui.screens.ExamsScreen
import com.studytrack.app.ui.screens.HomeScreen
import com.studytrack.app.ui.screens.RemindersScreen
import com.studytrack.app.ui.screens.SettingsScreen
import com.studytrack.app.ui.screens.StatisticsScreen
import com.studytrack.app.ui.screens.SubjectDetailScreen
import com.studytrack.app.ui.screens.SubjectsScreen
import com.studytrack.app.ui.viewmodel.ExamsViewModel
import com.studytrack.app.ui.viewmodel.HomeViewModel
import com.studytrack.app.ui.viewmodel.RemindersViewModel
import com.studytrack.app.ui.viewmodel.SettingsViewModel
import com.studytrack.app.ui.viewmodel.StatisticsViewModel
import com.studytrack.app.ui.viewmodel.StudyTrackViewModelFactory
import com.studytrack.app.ui.viewmodel.SubjectsViewModel

sealed class Screen(val route: String) {
    data object Home : Screen("home")
    data object Subjects : Screen("subjects")
    data object SubjectDetail : Screen("subject_detail/{subjectId}") {
        fun createRoute(subjectId: Long) = "subject_detail/$subjectId"
    }
    data object Reminders : Screen("reminders")
    data object Statistics : Screen("statistics")
    data object Exams : Screen("exams")
    data object Settings : Screen("settings")
}

private data class BottomNavItem(
    val screen: Screen,
    val labelRes: Int,
    val icon: ImageVector
)

@Composable
fun StudyTrackNav(app: StudyTrackApplication) {
    val navController = rememberNavController()
    val factory = StudyTrackViewModelFactory(app)

    val homeViewModel: HomeViewModel = viewModel(factory = factory)
    val subjectsViewModel: SubjectsViewModel = viewModel(factory = factory)
    val remindersViewModel: RemindersViewModel = viewModel(factory = factory)
    val statisticsViewModel: StatisticsViewModel = viewModel(factory = factory)
    val examsViewModel: ExamsViewModel = viewModel(factory = factory)
    val settingsViewModel: SettingsViewModel = viewModel(factory = factory)

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val bottomItems = listOf(
        BottomNavItem(Screen.Home, R.string.nav_home, Icons.Default.Home),
        BottomNavItem(Screen.Subjects, R.string.nav_subjects, Icons.Default.Book),
        BottomNavItem(Screen.Reminders, R.string.nav_reminders, Icons.Default.Notifications),
        BottomNavItem(Screen.Statistics, R.string.nav_statistics, Icons.Default.BarChart),
        BottomNavItem(Screen.Exams, R.string.nav_exams, Icons.Default.Event)
    )

    val showBottomBar = currentRoute in bottomItems.map { it.screen.route }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomItems.forEach { item ->
                        NavigationBarItem(
                            selected = currentRoute == item.screen.route,
                            onClick = {
                                navController.navigate(item.screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = stringResource(item.labelRes)
                                )
                            },
                            label = {
                                Text(
                                    text = stringResource(item.labelRes),
                                    fontSize = 11.sp,
                                    softWrap = false,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Home.route) {
                HomeScreen(
                    homeViewModel = homeViewModel,
                    subjectsViewModel = subjectsViewModel,
                    remindersViewModel = remindersViewModel,
                    onOpenSettings = { navController.navigate(Screen.Settings.route) },
                    onOpenExams = {
                        navController.navigate(Screen.Exams.route) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onOpenReminders = {
                        navController.navigate(Screen.Reminders.route) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }

            composable(Screen.Subjects.route) {
                SubjectsScreen(
                    subjectsViewModel = subjectsViewModel,
                    onSubjectClick = { subjectId ->
                        navController.navigate(Screen.SubjectDetail.createRoute(subjectId))
                    }
                )
            }

            composable(
                route = Screen.SubjectDetail.route,
                arguments = listOf(navArgument("subjectId") { type = NavType.LongType })
            ) { backStackEntry ->
                val subjectId = backStackEntry.arguments?.getLong("subjectId") ?: 0L
                SubjectDetailScreen(
                    subjectId = subjectId,
                    subjectsViewModel = subjectsViewModel,
                    remindersViewModel = remindersViewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.Reminders.route) {
                RemindersScreen(remindersViewModel = remindersViewModel)
            }

            composable(Screen.Statistics.route) {
                StatisticsScreen(statisticsViewModel = statisticsViewModel)
            }

            composable(Screen.Exams.route) {
                ExamsScreen(examsViewModel = examsViewModel)
            }

            composable(Screen.Settings.route) {
                SettingsScreen(
                    settingsViewModel = settingsViewModel,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
