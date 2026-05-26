package com.example.workouttracker.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.workouttracker.data.AddWorkoutExerciseRequest
import com.example.workouttracker.data.ExerciseCatalogItem
import com.example.workouttracker.data.ExerciseSetRequest
import com.example.workouttracker.data.ProfileStatisticsResponse
import com.example.workouttracker.data.UpdateExerciseSetRequest
import com.example.workouttracker.data.UpdateWorkoutExerciseRequest
import com.example.workouttracker.data.UserResponse
import com.example.workouttracker.data.WorkoutExerciseResponse
import com.example.workouttracker.data.WorkoutRepository
import com.example.workouttracker.data.WorkoutResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import com.example.workouttracker.data.ExerciseProgressResponse
data class WorkoutUiState(
    val isLoading: Boolean = false,
    val token: String? = null,
    val user: UserResponse? = null,
    val selectedDate: LocalDate = LocalDate.now(),
    val workout: WorkoutResponse? = null,
    val workoutDates: Set<String> = emptySet(),
    val exerciseCatalog: List<ExerciseCatalogItem> = emptyList(),
    val statistics: ProfileStatisticsResponse? = null,
    val exerciseProgress: ExerciseProgressResponse? = null,
    val isExerciseProgressLoading: Boolean = false,
    val error: String? = null,
    val isAuthorized: Boolean = false
)

class WorkoutViewModel(
    private val repository: WorkoutRepository
) : ViewModel() {

    private val _state = MutableStateFlow(WorkoutUiState())
    val state: StateFlow<WorkoutUiState> = _state

    init {
        checkSavedToken()
    }

    fun checkSavedToken() {
        viewModelScope.launch {
            runCatching {
                val token = repository.getSavedToken()

                if (token != null) {
                    val user = repository.getMe(token)

                    _state.value = _state.value.copy(
                        token = token,
                        user = user,
                        isAuthorized = true,
                        error = null
                    )

                    loadWorkoutForDate(_state.value.selectedDate)
                    loadStatistics()
                    loadWorkoutDates()
                    loadExerciseCatalog()
                }
            }.onFailure {
                _state.value = _state.value.copy(
                    token = null,
                    user = null,
                    isAuthorized = false,
                    error = null
                )
            }
        }
    }

    fun login(
        email: String,
        password: String
    ) {
        viewModelScope.launch {
            _state.value = _state.value.copy(
                isLoading = true,
                error = null
            )

            runCatching {
                repository.login(
                    email = email,
                    password = password
                )
            }.onSuccess { response ->
                _state.value = _state.value.copy(
                    isLoading = false,
                    token = response.token,
                    user = response.user,
                    isAuthorized = true,
                    error = null
                )

                loadWorkoutForDate(_state.value.selectedDate)
                loadStatistics()
                loadWorkoutDates()
                loadExerciseCatalog()
            }.onFailure { error ->
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = error.userMessage("Ошибка входа")
                )
            }
        }
    }

    fun register(
        name: String,
        email: String,
        password: String
    ) {
        viewModelScope.launch {
            _state.value = _state.value.copy(
                isLoading = true,
                error = null
            )

            runCatching {
                repository.register(
                    name = name,
                    email = email,
                    password = password
                )
            }.onSuccess { response ->
                _state.value = _state.value.copy(
                    isLoading = false,
                    token = response.token,
                    user = response.user,
                    isAuthorized = true,
                    error = null
                )

                loadWorkoutForDate(_state.value.selectedDate)
                loadStatistics()
                loadWorkoutDates()
                loadExerciseCatalog()
            }.onFailure { error ->
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = error.userMessage("Ошибка регистрации")
                )
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.logout()
            _state.value = WorkoutUiState()
        }
    }

    fun selectDate(date: LocalDate) {
        _state.value = _state.value.copy(
            selectedDate = date,
            workout = null,
            error = null
        )

        loadWorkoutForDate(date)
    }

    fun loadWorkoutForDate(date: LocalDate = _state.value.selectedDate) {
        val token = _state.value.token ?: return

        viewModelScope.launch {
            _state.value = _state.value.copy(
                isLoading = true,
                error = null
            )

            runCatching {
                repository.getWorkoutByDate(
                    token = token,
                    date = date.toString()
                )
            }.onSuccess { workout ->
                _state.value = _state.value.copy(
                    isLoading = false,
                    workout = workout,
                    error = null
                )
            }.onFailure { error ->
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = error.userMessage("Ошибка загрузки тренировки")
                )
            }
        }
    }

    fun loadExerciseProgress(exerciseName: String) {
        val token = _state.value.token ?: return

        viewModelScope.launch {
            _state.value = _state.value.copy(
                isExerciseProgressLoading = true,
                exerciseProgress = null,
                error = null
            )

            runCatching {
                repository.getExerciseProgress(
                    token = token,
                    exerciseName = exerciseName
                )
            }.onSuccess { progress ->
                _state.value = _state.value.copy(
                    isExerciseProgressLoading = false,
                    exerciseProgress = progress,
                    error = null
                )
            }.onFailure { error ->
                _state.value = _state.value.copy(
                    isExerciseProgressLoading = false,
                    error = error.userMessage("Ошибка загрузки прогресса упражнения")
                )
            }
        }
    }

    fun closeExerciseProgress() {
        _state.value = _state.value.copy(
            exerciseProgress = null,
            isExerciseProgressLoading = false,
            error = null
        )
    }

    fun loadWorkoutDates() {
        val token = _state.value.token ?: return

        viewModelScope.launch {
            runCatching {
                repository.getActiveWorkoutDates(token)
            }.onSuccess { dates ->
                _state.value = _state.value.copy(
                    workoutDates = dates.toSet(),
                    error = null
                )
            }.onFailure { error ->
                _state.value = _state.value.copy(
                    error = error.userMessage("Ошибка загрузки дат тренировок")
                )
            }
        }
    }

    fun loadExerciseCatalog() {
        val token = _state.value.token ?: return

        viewModelScope.launch {
            runCatching {
                repository.getExercises(token)
            }.onSuccess { exercises ->
                _state.value = _state.value.copy(
                    exerciseCatalog = exercises,
                    error = null
                )
            }.onFailure { error ->
                _state.value = _state.value.copy(
                    error = error.userMessage("Ошибка загрузки упражнений")
                )
            }
        }
    }

    fun addStrengthExercise(
        name: String,
        sets: List<ExerciseSetRequest>
    ) {
        val token = _state.value.token ?: return

        viewModelScope.launch {
            _state.value = _state.value.copy(error = null)

            runCatching {
                val workout = _state.value.workout
                    ?: repository.createWorkout(
                        token = token,
                        date = _state.value.selectedDate.toString()
                    )

                repository.addExercise(
                    token = token,
                    workoutId = workout.id,
                    request = AddWorkoutExerciseRequest(
                        exerciseName = name,
                        type = "STRENGTH",
                        sets = sets
                    )
                )
            }.onSuccess {
                loadWorkoutForDate()
                loadStatistics()
                loadWorkoutDates()
                loadExerciseCatalog()
            }.onFailure { error ->
                _state.value = _state.value.copy(
                    error = error.userMessage("Ошибка добавления упражнения")
                )
            }
        }
    }

    fun addCardioExercise(
        name: String,
        distanceKm: Double,
        durationMinutes: Int
    ) {
        val token = _state.value.token ?: return

        viewModelScope.launch {
            _state.value = _state.value.copy(error = null)

            runCatching {
                val workout = _state.value.workout
                    ?: repository.createWorkout(
                        token = token,
                        date = _state.value.selectedDate.toString()
                    )

                repository.addExercise(
                    token = token,
                    workoutId = workout.id,
                    request = AddWorkoutExerciseRequest(
                        exerciseName = name,
                        type = "CARDIO",
                        distanceKm = distanceKm,
                        durationMinutes = durationMinutes,
                        sets = emptyList()
                    )
                )
            }.onSuccess {
                loadWorkoutForDate()
                loadStatistics()
                loadWorkoutDates()
                loadExerciseCatalog()
            }.onFailure { error ->
                _state.value = _state.value.copy(
                    error = error.userMessage("Ошибка добавления кардио")
                )
            }
        }
    }

    fun updateExercise(
        exercise: WorkoutExerciseResponse,
        newName: String,
        newType: String,
        distanceKm: Double?,
        durationMinutes: Int?,
        sets: List<UpdateExerciseSetRequest>
    ) {
        val token = _state.value.token ?: return

        viewModelScope.launch {
            _state.value = _state.value.copy(error = null)

            runCatching {
                repository.updateExercise(
                    token = token,
                    exerciseId = exercise.id,
                    request = UpdateWorkoutExerciseRequest(
                        exerciseName = newName,
                        type = newType,
                        distanceKm = distanceKm,
                        durationMinutes = durationMinutes,
                        sets = sets
                    )
                )
            }.onSuccess {
                loadWorkoutForDate()
                loadStatistics()
                loadWorkoutDates()
                loadExerciseCatalog()
            }.onFailure { error ->
                _state.value = _state.value.copy(
                    error = error.userMessage("Ошибка редактирования упражнения")
                )
            }
        }
    }

    fun deleteExercise(exerciseId: Int) {
        val token = _state.value.token ?: return

        viewModelScope.launch {
            _state.value = _state.value.copy(error = null)

            runCatching {
                repository.deleteExercise(
                    token = token,
                    exerciseId = exerciseId
                )
            }.onSuccess {
                loadWorkoutForDate()
                loadStatistics()
                loadWorkoutDates()
            }.onFailure { error ->
                _state.value = _state.value.copy(
                    error = error.userMessage("Ошибка удаления упражнения")
                )
            }
        }
    }

    fun updateSet(
        setId: Int,
        request: ExerciseSetRequest
    ) {
        val token = _state.value.token ?: return

        viewModelScope.launch {
            _state.value = _state.value.copy(error = null)

            runCatching {
                repository.updateSet(
                    token = token,
                    setId = setId,
                    request = request
                )
            }.onSuccess {
                loadWorkoutForDate()
                loadStatistics()
                loadWorkoutDates()
            }.onFailure { error ->
                _state.value = _state.value.copy(
                    error = error.userMessage("Ошибка редактирования подхода")
                )
            }
        }
    }

    fun deleteSet(setId: Int) {
        val token = _state.value.token ?: return

        viewModelScope.launch {
            _state.value = _state.value.copy(error = null)

            runCatching {
                repository.deleteSet(
                    token = token,
                    setId = setId
                )
            }.onSuccess {
                loadWorkoutForDate()
                loadStatistics()
                loadWorkoutDates()
            }.onFailure { error ->
                _state.value = _state.value.copy(
                    error = error.userMessage("Ошибка удаления подхода")
                )
            }
        }
    }

    fun loadStatistics() {
        val token = _state.value.token ?: return

        viewModelScope.launch {
            runCatching {
                repository.getStatistics(token)
            }.onSuccess { statistics ->
                _state.value = _state.value.copy(
                    statistics = statistics,
                    error = null
                )
            }.onFailure { error ->
                _state.value = _state.value.copy(
                    error = error.userMessage("Ошибка загрузки статистики")
                )
            }
        }
    }
}

private fun Throwable.userMessage(defaultMessage: String): String {
    val text = message ?: return defaultMessage

    return when {
        text.contains("Failed to connect", ignoreCase = true) -> {
            "Не удалось подключиться к серверу. Проверь, что backend запущен"
        }

        text.contains("Connection refused", ignoreCase = true) -> {
            "Сервер не отвечает. Проверь, что backend запущен на порту 8080"
        }

        text.contains("timeout", ignoreCase = true) -> {
            "Превышено время ожидания ответа от сервера"
        }

        text.contains("Unable to resolve host", ignoreCase = true) -> {
            "Не удалось найти сервер"
        }

        text.contains("Cleartext HTTP traffic", ignoreCase = true) -> {
            "HTTP-запросы запрещены. Проверь network_security_config"
        }

        text.contains("fields [token, user] are required", ignoreCase = true) -> {
            "Ошибка авторизации. Проверь введённые данные"
        }

        text.startsWith("{") && text.contains("error") -> {
            "Ошибка запроса"
        }

        else -> text
    }
}