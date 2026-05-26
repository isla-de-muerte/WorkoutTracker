package com.example.workouttracker.data

import kotlinx.serialization.Serializable

@Serializable
data class ErrorResponse(
    val error: String
)

@Serializable
data class UserResponse(
    val id: Int,
    val email: String,
    val name: String
)

@Serializable
data class AuthResponse(
    val token: String,
    val user: UserResponse
)

@Serializable
data class RegisterRequest(
    val email: String,
    val password: String,
    val name: String
)

@Serializable
data class LoginRequest(
    val email: String,
    val password: String
)

@Serializable
data class CreateWorkoutRequest(
    val date: String,
    val comment: String? = null
)

@Serializable
data class WorkoutResponse(
    val id: Int,
    val date: String,
    val comment: String? = null,
    val exercises: List<WorkoutExerciseResponse> = emptyList()
)

@Serializable
data class AddWorkoutExerciseRequest(
    val exerciseName: String,
    val type: String,
    val distanceKm: Double? = null,
    val durationMinutes: Int? = null,
    val sets: List<ExerciseSetRequest> = emptyList()
)

@Serializable
data class UpdateWorkoutExerciseRequest(
    val exerciseName: String,
    val type: String,
    val distanceKm: Double? = null,
    val durationMinutes: Int? = null,
    val sets: List<UpdateExerciseSetRequest> = emptyList()
)

@Serializable
data class ExerciseSetRequest(
    val setNumber: Int,
    val reps: Int,
    val weightKg: Double? = null
)

@Serializable
data class UpdateExerciseSetRequest(
    val id: Int? = null,
    val setNumber: Int,
    val reps: Int,
    val weightKg: Double? = null
)

@Serializable
data class WorkoutExerciseResponse(
    val id: Int,
    val exerciseId: Int,
    val exerciseName: String,
    val type: String,
    val distanceKm: Double? = null,
    val durationMinutes: Int? = null,
    val sets: List<ExerciseSetResponse> = emptyList()
)

@Serializable
data class ExerciseSetResponse(
    val id: Int,
    val setNumber: Int,
    val reps: Int,
    val weightKg: Double? = null
)

@Serializable
data class ProfileStatisticsResponse(
    val totalWorkouts: Int,
    val totalReps: Int,
    val totalWeightKg: Double,
    val totalDistanceKm: Double,
    val favoriteExercises: List<FavoriteExerciseResponse>
)

@Serializable
data class FavoriteExerciseResponse(
    val name: String,
    val count: Int
)

@Serializable
data class ExerciseCatalogItem(
    val name: String,
    val type: String
)
@Serializable
data class ExerciseProgressPointResponse(
    val date: String,
    val maxWeightKg: Double? = null,
    val totalReps: Int,
    val totalVolumeKg: Double,
    val bestSetReps: Int
)

@Serializable
data class ExerciseProgressResponse(
    val exerciseName: String,
    val points: List<ExerciseProgressPointResponse>
)