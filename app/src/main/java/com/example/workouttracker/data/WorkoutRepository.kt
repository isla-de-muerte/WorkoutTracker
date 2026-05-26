package com.example.workouttracker.data

class WorkoutRepository(
    private val api: WorkoutApi,
    private val tokenStore: TokenStore
) {
    suspend fun register(
        name: String,
        email: String,
        password: String
    ): AuthResponse {
        val response = api.register(
            RegisterRequest(
                name = name,
                email = email,
                password = password
            )
        )

        tokenStore.saveToken(response.token)
        return response
    }

    suspend fun login(
        email: String,
        password: String
    ): AuthResponse {
        val response = api.login(
            LoginRequest(
                email = email,
                password = password
            )
        )

        tokenStore.saveToken(response.token)
        return response
    }

    suspend fun logout() {
        tokenStore.clearToken()
    }

    suspend fun getSavedToken(): String? {
        return tokenStore.getToken()
    }

    suspend fun getMe(token: String): UserResponse {
        return api.me(token)
    }

    suspend fun getExercises(token: String): List<ExerciseCatalogItem> {
        return api.getExercises(token)
    }

    suspend fun getWorkoutByDate(
        token: String,
        date: String
    ): WorkoutResponse? {
        val list = api.getWorkoutByDate(token, date)
        return list.firstOrNull()
    }

    suspend fun createWorkout(
        token: String,
        date: String
    ): WorkoutResponse {
        return api.createWorkout(
            token = token,
            request = CreateWorkoutRequest(date = date)
        )
    }

    suspend fun getActiveWorkoutDates(token: String): List<String> {
        return api.getActiveWorkoutDates(token)
    }

    suspend fun addExercise(
        token: String,
        workoutId: Int,
        request: AddWorkoutExerciseRequest
    ): WorkoutExerciseResponse {
        return api.addExercise(
            token = token,
            workoutId = workoutId,
            request = request
        )
    }

    suspend fun updateExercise(
        token: String,
        exerciseId: Int,
        request: UpdateWorkoutExerciseRequest
    ): WorkoutExerciseResponse {
        return api.updateExercise(
            token = token,
            exerciseId = exerciseId,
            request = request
        )
    }

    suspend fun deleteExercise(
        token: String,
        exerciseId: Int
    ) {
        api.deleteExercise(
            token = token,
            exerciseId = exerciseId
        )
    }

    suspend fun addSet(
        token: String,
        workoutExerciseId: Int,
        request: ExerciseSetRequest
    ): ExerciseSetResponse {
        return api.addSet(
            token = token,
            workoutExerciseId = workoutExerciseId,
            request = request
        )
    }
    suspend fun getExerciseProgress(
        token: String,
        exerciseName: String
    ): ExerciseProgressResponse {
        return api.getExerciseProgress(
            token = token,
            exerciseName = exerciseName
        )
    }
    suspend fun updateSet(
        token: String,
        setId: Int,
        request: ExerciseSetRequest
    ): ExerciseSetResponse {
        return api.updateSet(
            token = token,
            setId = setId,
            request = request
        )
    }

    suspend fun deleteSet(
        token: String,
        setId: Int
    ) {
        api.deleteSet(
            token = token,
            setId = setId
        )
    }

    suspend fun getStatistics(token: String): ProfileStatisticsResponse {
        return api.getStatistics(token)
    }
}