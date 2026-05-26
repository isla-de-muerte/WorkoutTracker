package com.example.workouttracker.data

import io.ktor.client.call.body
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import io.ktor.client.request.parameter
class WorkoutApi {
    private val client = ApiClient.client
    private val baseUrl = ApiClient.BASE_URL

    suspend fun register(request: RegisterRequest): AuthResponse {
        return client.post("$baseUrl/auth/register") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()
    }

    suspend fun login(request: LoginRequest): AuthResponse {
        return client.post("$baseUrl/auth/login") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()
    }

    suspend fun me(token: String): UserResponse {
        return client.get("$baseUrl/auth/me") {
            auth(token)
        }.body()
    }

    suspend fun getExercises(token: String): List<ExerciseCatalogItem> {
        return client.get("$baseUrl/exercises") {
            auth(token)
        }.body()
    }

    suspend fun getWorkoutByDate(
        token: String,
        date: String
    ): List<WorkoutResponse> {
        return client.get("$baseUrl/workouts?date=$date") {
            auth(token)
        }.body()
    }

    suspend fun getActiveWorkoutDates(token: String): List<String> {
        return client.get("$baseUrl/workouts/active-dates") {
            auth(token)
        }.body()
    }

    suspend fun createWorkout(
        token: String,
        request: CreateWorkoutRequest
    ): WorkoutResponse {
        return client.post("$baseUrl/workouts") {
            auth(token)
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()
    }

    suspend fun addExercise(
        token: String,
        workoutId: Int,
        request: AddWorkoutExerciseRequest
    ): WorkoutExerciseResponse {
        return client.post("$baseUrl/workouts/$workoutId/exercises") {
            auth(token)
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()
    }

    suspend fun updateExercise(
        token: String,
        exerciseId: Int,
        request: UpdateWorkoutExerciseRequest
    ): WorkoutExerciseResponse {
        return client.put("$baseUrl/workout-exercises/$exerciseId") {
            auth(token)
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()
    }

    suspend fun deleteExercise(
        token: String,
        exerciseId: Int
    ) {
        client.delete("$baseUrl/workout-exercises/$exerciseId") {
            auth(token)
        }
    }

    suspend fun addSet(
        token: String,
        workoutExerciseId: Int,
        request: ExerciseSetRequest
    ): ExerciseSetResponse {
        return client.post("$baseUrl/workout-exercises/$workoutExerciseId/sets") {
            auth(token)
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()
    }

    suspend fun updateSet(
        token: String,
        setId: Int,
        request: ExerciseSetRequest
    ): ExerciseSetResponse {
        return client.put("$baseUrl/exercise-sets/$setId") {
            auth(token)
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()
    }

    suspend fun deleteSet(
        token: String,
        setId: Int
    ) {
        client.delete("$baseUrl/exercise-sets/$setId") {
            auth(token)
        }
    }

    suspend fun getExerciseProgress(
        token: String,
        exerciseName: String
    ): ExerciseProgressResponse {
        return client.get("$baseUrl/statistics/exercise-progress") {
            auth(token)
            parameter("exerciseName", exerciseName)
        }.body()
    }

    suspend fun getStatistics(token: String): ProfileStatisticsResponse {
        return client.get("$baseUrl/statistics/profile") {
            auth(token)
        }.body()
    }

    private fun HttpRequestBuilder.auth(token: String) {
        header(HttpHeaders.Authorization, "Bearer $token")
    }
}