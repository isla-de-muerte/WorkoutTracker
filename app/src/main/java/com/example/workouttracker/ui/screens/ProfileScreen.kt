package com.example.workouttracker.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.workouttracker.data.ExerciseProgressPointResponse
import com.example.workouttracker.data.ExerciseProgressResponse
import com.example.workouttracker.ui.WorkoutUiState

@Composable
fun ProfileScreen(
    modifier: Modifier = Modifier,
    state: WorkoutUiState,
    onLogout: () -> Unit,
    onRefresh: () -> Unit,
    onFavoriteExerciseClick: (String) -> Unit,
    onCloseExerciseProgress: () -> Unit
) {
    LaunchedEffect(Unit) {
        onRefresh()
    }

    if (state.exerciseProgress != null || state.isExerciseProgressLoading) {
        ExerciseProgressScreen(
            modifier = modifier,
            state = state,
            onBack = onCloseExerciseProgress
        )
        return
    }

    val backgroundBrush = Brush.verticalGradient(
        colors = listOf(
            MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
            MaterialTheme.colorScheme.background
        )
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundBrush)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Профиль",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
        }

        item {
            ProfileHeaderCard(
                name = state.user?.name ?: "Пользователь",
                email = state.user?.email ?: ""
            )
        }

        val stats = state.statistics

        if (stats != null) {
            item {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        StatSmallCard(
                            modifier = Modifier.weight(1f),
                            title = "Тренировки",
                            value = stats.totalWorkouts.toString(),
                            icon = "🔥"
                        )

                        StatSmallCard(
                            modifier = Modifier.weight(1f),
                            title = "Повторы",
                            value = stats.totalReps.toString(),
                            icon = "💪"
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        StatSmallCard(
                            modifier = Modifier.weight(1f),
                            title = "Вес",
                            value = "${stats.totalWeightKg} кг",
                            icon = "🏋️"
                        )

                        StatSmallCard(
                            modifier = Modifier.weight(1f),
                            title = "Дистанция",
                            value = "${stats.totalDistanceKm} км",
                            icon = "🏃"
                        )
                    }
                }
            }

            item {
                Text(
                    text = "Любимые упражнения",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            if (stats.favoriteExercises.isEmpty()) {
                item {
                    EmptyFavoritesCard()
                }
            } else {
                items(stats.favoriteExercises) { exercise ->
                    FavoriteExerciseCard(
                        name = exercise.name,
                        count = exercise.count,
                        onClick = {
                            onFavoriteExerciseClick(exercise.name)
                        }
                    )
                }
            }
        } else {
            item {
                EmptyFavoritesCard()
            }
        }

        item {
            HorizontalDivider()
        }

        item {
            Button(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(18.dp),
                onClick = onRefresh
            ) {
                Text("Обновить статистику")
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedButton(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                ),
                onClick = onLogout
            ) {
                Text("Выйти")
            }
        }
    }
}

@Composable
private fun ExerciseProgressScreen(
    modifier: Modifier = Modifier,
    state: WorkoutUiState,
    onBack: () -> Unit
) {
    val progress = state.exerciseProgress

    val backgroundBrush = Brush.verticalGradient(
        colors = listOf(
            MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
            MaterialTheme.colorScheme.background
        )
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundBrush)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            OutlinedButton(
                shape = RoundedCornerShape(16.dp),
                onClick = onBack
            ) {
                Text("← Назад")
            }
        }

        if (state.isExerciseProgressLoading) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            return@LazyColumn
        }

        if (progress == null) {
            item {
                EmptyFavoritesCard()
            }

            return@LazyColumn
        }

        item {
            Text(
                text = progress.exerciseName,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Прогресс по упражнению",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            ExerciseProgressSummary(progress)
        }

        item {
            ExerciseWeightChartCard(progress)
        }

        item {
            Text(
                text = "История",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }

        if (progress.points.isEmpty()) {
            item {
                EmptyProgressCard()
            }
        } else {
            items(progress.points.reversed()) { point ->
                ProgressHistoryCard(point)
            }
        }
    }
}

@Composable
private fun ExerciseProgressSummary(
    progress: ExerciseProgressResponse
) {
    val points = progress.points

    val bestWeight = points.mapNotNull { it.maxWeightKg }.maxOrNull()
    val totalReps = points.sumOf { it.totalReps }
    val totalVolume = points.sumOf { it.totalVolumeKg }
    val workoutsCount = points.size

    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatSmallCard(
                modifier = Modifier.weight(1f),
                title = "Лучший вес",
                value = if (bestWeight == null) "—" else "$bestWeight кг",
                icon = "🏆"
            )

            StatSmallCard(
                modifier = Modifier.weight(1f),
                title = "Тренировок",
                value = workoutsCount.toString(),
                icon = "📅"
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatSmallCard(
                modifier = Modifier.weight(1f),
                title = "Повторы",
                value = totalReps.toString(),
                icon = "💪"
            )

            StatSmallCard(
                modifier = Modifier.weight(1f),
                title = "Объём",
                value = "$totalVolume кг",
                icon = "📈"
            )
        }
    }
}

@Composable
private fun ExerciseWeightChartCard(
    progress: ExerciseProgressResponse
) {
    val weightPoints = progress.points
        .filter { it.maxWeightKg != null }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 5.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp)
        ) {
            Text(
                text = "Прогресс веса",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Максимальный вес за тренировочный день",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (weightPoints.size < 2) {
                Text(
                    text = "Недостаточно данных для диаграммы. Добавь это упражнение минимум в двух тренировках.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                WeightLineChart(points = weightPoints)
            }
        }
    }
}

@Composable
private fun WeightLineChart(
    points: List<ExerciseProgressPointResponse>
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val gridColor = MaterialTheme.colorScheme.surfaceVariant
    val textColor = MaterialTheme.colorScheme.onSurfaceVariant

    val weights = points.mapNotNull { it.maxWeightKg }

    val minWeight = weights.minOrNull() ?: 0.0
    val maxWeight = weights.maxOrNull() ?: 0.0
    val range = (maxWeight - minWeight).takeIf { it > 0.0 } ?: 1.0

    Column {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
        ) {
            val leftPadding = 42f
            val rightPadding = 18f
            val topPadding = 18f
            val bottomPadding = 36f

            val chartWidth = size.width - leftPadding - rightPadding
            val chartHeight = size.height - topPadding - bottomPadding

            repeat(4) { index ->
                val y = topPadding + chartHeight * index / 3f

                drawLine(
                    color = gridColor,
                    start = Offset(leftPadding, y),
                    end = Offset(size.width - rightPadding, y),
                    strokeWidth = 2f
                )
            }

            val offsets = points.mapIndexed { index, point ->
                val weight = point.maxWeightKg ?: minWeight

                val x = if (points.size == 1) {
                    leftPadding + chartWidth / 2f
                } else {
                    leftPadding + chartWidth * index / (points.size - 1)
                }

                val normalized = ((weight - minWeight) / range).toFloat()
                val y = topPadding + chartHeight * (1f - normalized)

                Offset(x, y)
            }

            offsets.zipWithNext().forEach { pair ->
                drawLine(
                    color = primaryColor,
                    start = pair.first,
                    end = pair.second,
                    strokeWidth = 6f,
                    cap = StrokeCap.Round
                )
            }

            offsets.forEach { offset ->
                drawCircle(
                    color = primaryColor,
                    radius = 9f,
                    center = offset
                )

                drawCircle(
                    color = primaryColor.copy(alpha = 0.18f),
                    radius = 18f,
                    center = offset,
                    style = Stroke(width = 4f)
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = points.firstOrNull()?.date ?: "",
                color = textColor,
                style = MaterialTheme.typography.bodySmall
            )

            Text(
                text = "max: $maxWeight кг",
                color = primaryColor,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = points.lastOrNull()?.date ?: "",
                color = textColor,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
private fun ProgressHistoryCard(
    point: ExerciseProgressPointResponse
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 3.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp)
        ) {
            Text(
                text = point.date,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Макс. вес")
                Text(
                    text = if (point.maxWeightKg == null) {
                        "Собственный вес"
                    } else {
                        "${point.maxWeightKg} кг"
                    },
                    fontWeight = FontWeight.Bold
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Повторы")
                Text(
                    text = point.totalReps.toString(),
                    fontWeight = FontWeight.Bold
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Объём")
                Text(
                    text = "${point.totalVolumeKg} кг",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun ProfileHeaderCard(
    name: String,
    email: String
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 12.dp,
                shape = RoundedCornerShape(28.dp),
                clip = false
            ),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primary
        )
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .background(
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.18f),
                        shape = RoundedCornerShape(22.dp)
                    )
                    .padding(18.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "👤",
                    style = MaterialTheme.typography.headlineSmall
                )
            }

            Spacer(modifier = Modifier.padding(8.dp))

            Column {
                Text(
                    text = name,
                    color = MaterialTheme.colorScheme.onPrimary,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = email,
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.78f),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@Composable
private fun StatSmallCard(
    modifier: Modifier = Modifier,
    title: String,
    value: String,
    icon: String
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 4.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = icon,
                style = MaterialTheme.typography.headlineSmall
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = title,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun FavoriteExerciseCard(
    name: String,
    count: Int,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                onClick()
            },
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 3.dp
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Нажми, чтобы открыть прогресс",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Box(
                modifier = Modifier
                    .background(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(16.dp)
                    )
                    .padding(
                        horizontal = 12.dp,
                        vertical = 8.dp
                    )
            ) {
                Text(
                    text = "$count раз",
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun EmptyFavoritesCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Пока нет статистики",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Добавь упражнения, чтобы увидеть прогресс",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun EmptyProgressCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Нет данных по упражнению",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Добавь это упражнение в тренировку, чтобы увидеть прогресс",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}