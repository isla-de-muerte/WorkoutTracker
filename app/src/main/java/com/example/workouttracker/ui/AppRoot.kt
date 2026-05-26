package com.example.workouttracker.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.workouttracker.data.TokenStore
import com.example.workouttracker.data.WorkoutApi
import com.example.workouttracker.data.WorkoutRepository
import com.example.workouttracker.ui.screens.AuthScreen
import com.example.workouttracker.ui.screens.HomeScreen
import com.example.workouttracker.ui.screens.ProfileScreen

enum class MainTab {
    HOME,
    PROFILE
}

@Composable
fun AppRoot() {
    val context = LocalContext.current

    val repository = remember {
        WorkoutRepository(
            api = WorkoutApi(),
            tokenStore = TokenStore(context)
        )
    }

    val viewModel: WorkoutViewModel = viewModel {
        WorkoutViewModel(repository)
    }

    val state by viewModel.state.collectAsState()

    if (!state.isAuthorized) {
        AuthScreen(
            state = state,
            onLogin = viewModel::login,
            onRegister = viewModel::register
        )
        return
    }

    val selectedTab = remember {
        mutableStateOf(MainTab.HOME)
    }

    Scaffold(
        bottomBar = {
            Surface(
                tonalElevation = 8.dp,
                shadowElevation = 12.dp
            ) {
                NavigationBar(
                    modifier = Modifier.clip(
                        RoundedCornerShape(
                            topStart = 28.dp,
                            topEnd = 28.dp
                        )
                    ),
                    tonalElevation = 0.dp
                ) {
                    NavigationBarItem(
                        selected = selectedTab.value == MainTab.HOME,
                        onClick = {
                            selectedTab.value = MainTab.HOME
                        },
                        label = {
                            Text("Главная")
                        },
                        icon = {
                            Text("🏋️")
                        },
                        colors = NavigationBarItemDefaults.colors()
                    )

                    NavigationBarItem(
                        selected = selectedTab.value == MainTab.PROFILE,
                        onClick = {
                            selectedTab.value = MainTab.PROFILE
                            viewModel.loadStatistics()
                            viewModel.loadWorkoutDates()
                        },
                        label = {
                            Text("Профиль")
                        },
                        icon = {
                            Text("👤")
                        },
                        colors = NavigationBarItemDefaults.colors()
                    )
                }
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier.padding(padding)
        ) {
            when (selectedTab.value) {
                MainTab.HOME -> HomeScreen(
                    state = state,
                    onDateSelected = viewModel::selectDate,
                    onAddStrengthExercise = viewModel::addStrengthExercise,
                    onAddCardioExercise = viewModel::addCardioExercise,
                    onDeleteExercise = viewModel::deleteExercise,
                    onUpdateExercise = viewModel::updateExercise,
                    onDeleteSet = viewModel::deleteSet,
                    onUpdateSet = viewModel::updateSet,
                    onRefresh = {
                        viewModel.loadWorkoutForDate()
                        viewModel.loadWorkoutDates()
                        viewModel.loadExerciseCatalog()
                    }
                )

                MainTab.PROFILE -> ProfileScreen(
                    state = state,
                    onLogout = viewModel::logout,
                    onRefresh = {
                        viewModel.loadStatistics()
                        viewModel.loadWorkoutDates()
                    },
                    onFavoriteExerciseClick = viewModel::loadExerciseProgress,
                    onCloseExerciseProgress = viewModel::closeExerciseProgress
                )
            }
        }
    }
}