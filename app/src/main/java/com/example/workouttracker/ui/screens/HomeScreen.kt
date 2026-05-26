package com.example.workouttracker.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.workouttracker.data.ExerciseCatalogItem
import com.example.workouttracker.data.ExerciseSetRequest
import com.example.workouttracker.data.ExerciseSetResponse
import com.example.workouttracker.data.UpdateExerciseSetRequest
import com.example.workouttracker.data.WorkoutExerciseResponse
import com.example.workouttracker.ui.WorkoutUiState
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

private data class SetEditorState(
    val setNumber: Int,
    val reps: Int,
    val weight: String,
    val isBodyWeight: Boolean
)

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    state: WorkoutUiState,
    onDateSelected: (LocalDate) -> Unit,
    onAddStrengthExercise: (String, List<ExerciseSetRequest>) -> Unit,
    onAddCardioExercise: (String, Double, Int) -> Unit,
    onDeleteExercise: (Int) -> Unit,
    onUpdateExercise: (
        WorkoutExerciseResponse,
        String,
        String,
        Double?,
        Int?,
        List<UpdateExerciseSetRequest>
    ) -> Unit,
    onDeleteSet: (Int) -> Unit,
    onUpdateSet: (Int, ExerciseSetRequest) -> Unit,
    onRefresh: () -> Unit
) {
    var showAddSheet by remember { mutableStateOf(false) }
    var editingExercise by remember { mutableStateOf<WorkoutExerciseResponse?>(null) }
    var editingSet by remember { mutableStateOf<ExerciseSetResponse?>(null) }

    LaunchedEffect(Unit) {
        onRefresh()
    }

    val backgroundBrush = Brush.verticalGradient(
        colors = listOf(
            MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
            MaterialTheme.colorScheme.background,
            MaterialTheme.colorScheme.background
        )
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundBrush)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(
            top = 18.dp,
            bottom = 28.dp
        )
    ) {
        item {
            HomeHeader(
                userName = state.user?.name ?: "Спортсмен"
            )
        }

        item {
            WeekCalendar(
                selectedDate = state.selectedDate,
                workoutDates = state.workoutDates,
                onDateSelected = onDateSelected
            )
        }

        if (state.error != null) {
            item {
                ErrorCard(text = state.error)
            }
        }

        val exercises = state.workout?.exercises ?: emptyList()

        if (exercises.isEmpty()) {
            item {
                EmptyDayCard(
                    selectedDate = state.selectedDate,
                    onAddClick = {
                        showAddSheet = true
                    }
                )
            }
        } else {
            item {
                ActiveWorkoutCard(
                    selectedDate = state.selectedDate,
                    exercisesCount = exercises.size,
                    onAddClick = {
                        showAddSheet = true
                    }
                )
            }

            items(
                items = exercises,
                key = { it.id }
            ) { exercise ->
                ExerciseCard(
                    exercise = exercise,
                    onDelete = {
                        onDeleteExercise(exercise.id)
                    },
                    onLongClick = {
                        editingExercise = exercise
                    },
                    onSetLongClick = {
                        editingSet = it
                    },
                    onSetDelete = {
                        onDeleteSet(it.id)
                    }
                )
            }
        }
    }

    if (showAddSheet) {
        AddExerciseSheet(
            catalog = state.exerciseCatalog,
            onDismiss = {
                showAddSheet = false
            },
            onAddStrength = { name, sets ->
                showAddSheet = false
                onAddStrengthExercise(name, sets)
            },
            onAddCardio = { name, distance, duration ->
                showAddSheet = false
                onAddCardioExercise(name, distance, duration)
            }
        )
    }

    editingExercise?.let { exercise ->
        EditExerciseSheet(
            exercise = exercise,
            catalog = state.exerciseCatalog,
            onDismiss = {
                editingExercise = null
            },
            onSave = { newName, newType, distance, duration, sets ->
                editingExercise = null

                onUpdateExercise(
                    exercise,
                    newName,
                    newType,
                    distance,
                    duration,
                    sets
                )
            }
        )
    }

    editingSet?.let { set ->
        EditSetDialog(
            set = set,
            onDismiss = {
                editingSet = null
            },
            onSave = { request ->
                editingSet = null
                onUpdateSet(set.id, request)
            }
        )
    }
}

@Composable
private fun HomeHeader(
    userName: String
) {
    Column {
        Text(
            text = "Привет, $userName 👋",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Выбери день и добавь упражнения",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun WeekCalendar(
    selectedDate: LocalDate,
    workoutDates: Set<String>,
    onDateSelected: (LocalDate) -> Unit
) {
    var weekStart by remember {
        mutableStateOf(
            selectedDate.minusDays(
                (selectedDate.dayOfWeek.value - 1).toLong()
            )
        )
    }

    val dates = (0..6).map {
        weekStart.plusDays(it.toLong())
    }

    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 10.dp,
                shape = RoundedCornerShape(28.dp),
                clip = false
            ),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilledTonalButton(
                    onClick = {
                        weekStart = weekStart.minusWeeks(1)
                    },
                    shape = CircleShape
                ) {
                    Text("‹")
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = weekStart.month.getDisplayName(
                            TextStyle.FULL_STANDALONE,
                            Locale("ru")
                        ).replaceFirstChar { it.uppercase() },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = weekStart.year.toString(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                FilledTonalButton(
                    onClick = {
                        weekStart = weekStart.plusWeeks(1)
                    },
                    shape = CircleShape
                ) {
                    Text("›")
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Button(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                onClick = {
                    val today = LocalDate.now()
                    weekStart = today.minusDays(
                        (today.dayOfWeek.value - 1).toLong()
                    )
                    onDateSelected(today)
                }
            ) {
                Text(
                    text = "Сегодня",
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                dates.forEach { date ->
                    val isSelected = date == selectedDate
                    val hasWorkout = workoutDates.contains(date.toString())

                    DayCard(
                        modifier = Modifier.weight(1f),
                        date = date,
                        isSelected = isSelected,
                        hasWorkout = hasWorkout,
                        onClick = {
                            onDateSelected(date)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun DayCard(
    modifier: Modifier = Modifier,
    date: LocalDate,
    isSelected: Boolean,
    hasWorkout: Boolean,
    onClick: () -> Unit
) {
    val backgroundColor = when {
        isSelected -> MaterialTheme.colorScheme.primary
        hasWorkout -> MaterialTheme.colorScheme.primaryContainer
        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f)
    }

    val contentColor = when {
        isSelected -> MaterialTheme.colorScheme.onPrimary
        hasWorkout -> MaterialTheme.colorScheme.onPrimaryContainer
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Card(
        modifier = modifier,
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = backgroundColor,
            contentColor = contentColor
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (isSelected) 8.dp else 0.dp
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = date.dayOfWeek.getDisplayName(
                    TextStyle.SHORT,
                    Locale("ru")
                ).replace(".", ""),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = date.dayOfMonth.toString(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(7.dp))

            Box(
                modifier = Modifier
                    .width(if (hasWorkout) 22.dp else 5.dp)
                    .height(5.dp)
                    .background(
                        color = if (hasWorkout) {
                            contentColor
                        } else {
                            contentColor.copy(alpha = 0.22f)
                        },
                        shape = RoundedCornerShape(50)
                    )
            )
        }
    }
}

@Composable
private fun EmptyDayCard(
    selectedDate: LocalDate,
    onAddClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(30.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primary
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 10.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(22.dp)
        ) {
            Text(
                text = "Пустой день",
                color = MaterialTheme.colorScheme.onPrimary,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Этот день не будет считаться тренировочным, пока ты не добавишь упражнение.",
                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.82f),
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = selectedDate.toString(),
                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.65f),
                style = MaterialTheme.typography.bodySmall
            )

            Spacer(modifier = Modifier.height(18.dp))

            Button(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.onPrimary,
                    contentColor = MaterialTheme.colorScheme.primary
                ),
                onClick = onAddClick
            ) {
                Text(
                    text = "Добавить упражнение",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun ActiveWorkoutCard(
    selectedDate: LocalDate,
    exercisesCount: Int,
    onAddClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(30.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primary
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 10.dp
        )
    ) {
        Row(
            modifier = Modifier.padding(22.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "Тренировка активна",
                    color = MaterialTheme.colorScheme.onPrimary,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Упражнений: $exercisesCount",
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.82f)
                )

                Text(
                    text = selectedDate.toString(),
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.65f),
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Button(
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.onPrimary,
                    contentColor = MaterialTheme.colorScheme.primary
                ),
                onClick = onAddClick
            ) {
                Text("+")
            }
        }
    }
}

@Composable
private fun ErrorCard(
    text: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.12f)
        )
    ) {
        Text(
            modifier = Modifier.padding(16.dp),
            text = text,
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalFoundationApi::class
)
@Composable
private fun ExerciseCard(
    exercise: WorkoutExerciseResponse,
    onDelete: () -> Unit,
    onLongClick: () -> Unit,
    onSetLongClick: (ExerciseSetResponse) -> Unit,
    onSetDelete: (ExerciseSetResponse) -> Unit
) {
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            if (value != SwipeToDismissBoxValue.Settled) {
                onDelete()
                true
            } else {
                false
            }
        }
    )

    SwipeToDismissBox(
        state = dismissState,
        backgroundContent = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        color = MaterialTheme.colorScheme.error.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(28.dp)
                    )
                    .padding(20.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                Text(
                    text = "Удалить",
                    color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .combinedClickable(
                    onClick = {},
                    onLongClick = onLongClick
                ),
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
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .background(
                                color = if (exercise.type == "CARDIO") {
                                    MaterialTheme.colorScheme.secondary.copy(alpha = 0.18f)
                                } else {
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                                },
                                shape = RoundedCornerShape(18.dp)
                            )
                            .padding(12.dp)
                    ) {
                        Text(
                            text = if (exercise.type == "CARDIO") "🏃" else "💪",
                            style = MaterialTheme.typography.titleLarge
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = exercise.exerciseName,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = when (exercise.type) {
                                "STRENGTH" -> "Силовое упражнение"
                                "CARDIO" -> "Кардио"
                                else -> exercise.type
                            },
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                if (exercise.type == "CARDIO") {
                    CardioInfo(
                        distanceKm = exercise.distanceKm ?: 0.0,
                        durationMinutes = exercise.durationMinutes ?: 0
                    )
                }

                if (exercise.sets.isNotEmpty()) {
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 12.dp)
                    )

                    exercise.sets.forEach { set ->
                        SetRow(
                            set = set,
                            onLongClick = {
                                onSetLongClick(set)
                            },
                            onDelete = {
                                onSetDelete(set)
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Долгий тап — редактировать • свайп — удалить",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
private fun CardioInfo(
    distanceKm: Double,
    durationMinutes: Int
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        MiniInfoCard(
            modifier = Modifier.weight(1f),
            title = "Дистанция",
            value = "$distanceKm км"
        )

        MiniInfoCard(
            modifier = Modifier.weight(1f),
            title = "Время",
            value = "$durationMinutes мин"
        )
    }
}

@Composable
private fun MiniInfoCard(
    modifier: Modifier = Modifier,
    title: String,
    value: String
) {
    Box(
        modifier = modifier
            .background(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                shape = RoundedCornerShape(18.dp)
            )
            .padding(14.dp)
    ) {
        Column {
            Text(
                text = title,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SetRow(
    set: ExerciseSetResponse,
    onLongClick: () -> Unit,
    onDelete: () -> Unit
) {
    val weightText = if (set.weightKg == null) {
        "Собственный вес"
    } else {
        "${set.weightKg} кг"
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = {},
                onLongClick = onLongClick
            )
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .background(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = CircleShape
                )
                .padding(
                    horizontal = 12.dp,
                    vertical = 8.dp
                )
        ) {
            Text(
                text = set.setNumber.toString(),
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = "${set.reps} повторений",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            Text(
                text = weightText,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall
            )
        }

        OutlinedButton(
            onClick = onDelete,
            shape = RoundedCornerShape(14.dp)
        ) {
            Text("Удалить")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddExerciseSheet(
    catalog: List<ExerciseCatalogItem>,
    onDismiss: () -> Unit,
    onAddStrength: (String, List<ExerciseSetRequest>) -> Unit,
    onAddCardio: (String, Double, Int) -> Unit
) {
    var type by remember {
        mutableStateOf("STRENGTH")
    }

    var name by remember {
        mutableStateOf("Жим лёжа")
    }

    var distance by remember {
        mutableStateOf("5")
    }

    var duration by remember {
        mutableStateOf("30")
    }

    val sets = remember {
        mutableStateListOf(
            SetEditorState(
                setNumber = 1,
                reps = 10,
                weight = "60",
                isBodyWeight = false
            )
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(
            topStart = 30.dp,
            topEnd = 30.dp
        )
    ) {
        LazyColumn(
            modifier = Modifier
                .navigationBarsPadding()
                .padding(horizontal = 20.dp),
            contentPadding = PaddingValues(
                top = 4.dp,
                bottom = 24.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text(
                    text = "Добавить упражнение",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
            }

            item {
                ExerciseTypeSelector(
                    selectedType = type,
                    onTypeSelected = {
                        type = it
                        name = if (it == "STRENGTH") "Жим лёжа" else "Беговая дорожка"
                    }
                )
            }

            item {
                ExerciseCatalogSelector(
                    catalog = catalog.filter { it.type == type },
                    selectedName = name,
                    onSelect = { selected ->
                        name = selected.name
                        type = selected.type
                    }
                )
            }

            item {
                ModernInput(
                    value = name,
                    onValueChange = {
                        name = it
                    },
                    label = "Название нового или выбранного упражнения"
                )
            }

            if (type == "STRENGTH") {
                item {
                    Text(
                        text = "Подходы",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                items(
                    count = sets.size,
                    key = { index -> index }
                ) { index ->
                    SetEditorRow(
                        state = sets[index],
                        onChange = { updated ->
                            sets[index] = updated
                        },
                        onRemove = {
                            if (sets.size > 1) {
                                sets.removeAt(index)
                            }
                        }
                    )
                }

                item {
                    OutlinedButton(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        onClick = {
                            sets.add(
                                SetEditorState(
                                    setNumber = sets.size + 1,
                                    reps = 10,
                                    weight = "0",
                                    isBodyWeight = false
                                )
                            )
                        }
                    ) {
                        Text("Добавить подход")
                    }
                }
            } else {
                item {
                    ModernInput(
                        value = distance,
                        onValueChange = {
                            distance = it
                        },
                        label = "Дистанция, км",
                        keyboardType = KeyboardType.Decimal
                    )
                }

                item {
                    ModernInput(
                        value = duration,
                        onValueChange = {
                            duration = it
                        },
                        label = "Время, минут",
                        keyboardType = KeyboardType.Number
                    )
                }
            }

            item {
                Button(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(18.dp),
                    onClick = {
                        if (type == "STRENGTH") {
                            onAddStrength(
                                name,
                                sets.map {
                                    ExerciseSetRequest(
                                        setNumber = it.setNumber,
                                        reps = it.reps,
                                        weightKg = if (it.isBodyWeight) {
                                            null
                                        } else {
                                            it.weight.toDoubleOrNull()
                                        }
                                    )
                                }
                            )
                        } else {
                            onAddCardio(
                                name,
                                distance.toDoubleOrNull() ?: 0.0,
                                duration.toIntOrNull() ?: 0
                            )
                        }
                    }
                ) {
                    Text(
                        text = "Сохранить",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ExerciseCatalogSelector(
    catalog: List<ExerciseCatalogItem>,
    selectedName: String,
    onSelect: (ExerciseCatalogItem) -> Unit
) {
    if (catalog.isEmpty()) {
        return
    }

    Column {
        Text(
            text = "Выбери из сохранённых",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(modifier = Modifier.height(8.dp))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            catalog.take(12).forEach { item ->
                FilterChip(
                    selected = selectedName == item.name,
                    onClick = {
                        onSelect(item)
                    },
                    label = {
                        Text(item.name)
                    }
                )
            }
        }
    }
}

@Composable
private fun ExerciseTypeSelector(
    selectedType: String,
    onTypeSelected: (String) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        TypeButton(
            modifier = Modifier.weight(1f),
            selected = selectedType == "STRENGTH",
            text = "💪 Силовое",
            onClick = {
                onTypeSelected("STRENGTH")
            }
        )

        TypeButton(
            modifier = Modifier.weight(1f),
            selected = selectedType == "CARDIO",
            text = "🏃 Кардио",
            onClick = {
                onTypeSelected("CARDIO")
            }
        )
    }
}

@Composable
private fun TypeButton(
    modifier: Modifier = Modifier,
    selected: Boolean,
    text: String,
    onClick: () -> Unit
) {
    Button(
        modifier = modifier.height(48.dp),
        shape = RoundedCornerShape(18.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (selected) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.surfaceVariant
            },
            contentColor = if (selected) {
                MaterialTheme.colorScheme.onPrimary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            }
        ),
        onClick = onClick
    ) {
        Text(text)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditExerciseSheet(
    exercise: WorkoutExerciseResponse,
    catalog: List<ExerciseCatalogItem>,
    onDismiss: () -> Unit,
    onSave: (
        String,
        String,
        Double?,
        Int?,
        List<UpdateExerciseSetRequest>
    ) -> Unit
) {
    var name by remember {
        mutableStateOf(exercise.exerciseName)
    }

    var type by remember {
        mutableStateOf(exercise.type)
    }

    var distance by remember {
        mutableStateOf(exercise.distanceKm?.toString() ?: "")
    }

    var duration by remember {
        mutableStateOf(exercise.durationMinutes?.toString() ?: "")
    }

    val sets = remember {
        mutableStateListOf(
            *exercise.sets.map {
                SetEditorState(
                    setNumber = it.setNumber,
                    reps = it.reps,
                    weight = it.weightKg?.toString() ?: "",
                    isBodyWeight = it.weightKg == null
                )
            }.toTypedArray()
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(
            topStart = 30.dp,
            topEnd = 30.dp
        )
    ) {
        LazyColumn(
            modifier = Modifier
                .navigationBarsPadding()
                .padding(horizontal = 20.dp),
            contentPadding = PaddingValues(
                top = 4.dp,
                bottom = 24.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text(
                    text = "Редактировать",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
            }

            item {
                ExerciseTypeSelector(
                    selectedType = type,
                    onTypeSelected = {
                        type = it
                    }
                )
            }

            item {
                ExerciseCatalogSelector(
                    catalog = catalog.filter { it.type == type },
                    selectedName = name,
                    onSelect = { selected ->
                        name = selected.name
                        type = selected.type
                    }
                )
            }

            item {
                ModernInput(
                    value = name,
                    onValueChange = {
                        name = it
                    },
                    label = "Название упражнения"
                )
            }

            if (type == "CARDIO") {
                item {
                    ModernInput(
                        value = distance,
                        onValueChange = {
                            distance = it
                        },
                        label = "Дистанция, км",
                        keyboardType = KeyboardType.Decimal
                    )
                }

                item {
                    ModernInput(
                        value = duration,
                        onValueChange = {
                            duration = it
                        },
                        label = "Время, минут",
                        keyboardType = KeyboardType.Number
                    )
                }
            } else {
                item {
                    Text(
                        text = "Подходы",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                items(
                    count = sets.size,
                    key = { index -> index }
                ) { index ->
                    SetEditorRow(
                        state = sets[index],
                        onChange = { updated ->
                            sets[index] = updated
                        },
                        onRemove = {
                            if (sets.size > 1) {
                                sets.removeAt(index)
                            }
                        }
                    )
                }

                item {
                    OutlinedButton(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        onClick = {
                            sets.add(
                                SetEditorState(
                                    setNumber = sets.size + 1,
                                    reps = 10,
                                    weight = "0",
                                    isBodyWeight = false
                                )
                            )
                        }
                    ) {
                        Text("Добавить подход")
                    }
                }
            }

            item {
                Button(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(18.dp),
                    onClick = {
                        onSave(
                            name,
                            type,
                            if (type == "CARDIO") {
                                distance.toDoubleOrNull()
                            } else {
                                null
                            },
                            if (type == "CARDIO") {
                                duration.toIntOrNull()
                            } else {
                                null
                            },
                            if (type == "STRENGTH") {
                                sets.map {
                                    UpdateExerciseSetRequest(
                                        id = null,
                                        setNumber = it.setNumber,
                                        reps = it.reps,
                                        weightKg = if (it.isBodyWeight) {
                                            null
                                        } else {
                                            it.weight.toDoubleOrNull()
                                        }
                                    )
                                }
                            } else {
                                emptyList()
                            }
                        )
                    }
                ) {
                    Text(
                        text = "Сохранить изменения",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SetEditorRow(
    state: SetEditorState,
    onChange: (SetEditorState) -> Unit,
    onRemove: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp)
        ) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ModernInput(
                    modifier = Modifier.width(90.dp),
                    value = state.setNumber.toString(),
                    onValueChange = {
                        onChange(
                            state.copy(
                                setNumber = it.toIntOrNull() ?: 1
                            )
                        )
                    },
                    label = "№",
                    keyboardType = KeyboardType.Number
                )

                ModernInput(
                    modifier = Modifier.width(120.dp),
                    value = state.reps.toString(),
                    onValueChange = {
                        onChange(
                            state.copy(
                                reps = it.toIntOrNull() ?: 1
                            )
                        )
                    },
                    label = "Повт.",
                    keyboardType = KeyboardType.Number
                )

                if (!state.isBodyWeight) {
                    ModernInput(
                        modifier = Modifier.width(120.dp),
                        value = state.weight,
                        onValueChange = {
                            onChange(
                                state.copy(
                                    weight = it
                                )
                            )
                        },
                        label = "Вес",
                        keyboardType = KeyboardType.Decimal
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    modifier = Modifier.weight(1f),
                    text = "Собственный вес",
                    style = MaterialTheme.typography.bodyMedium
                )

                Switch(
                    checked = state.isBodyWeight,
                    onCheckedChange = {
                        onChange(
                            state.copy(
                                isBodyWeight = it,
                                weight = if (it) "" else state.weight
                            )
                        )
                    }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedButton(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                onClick = onRemove
            ) {
                Text("Удалить подход")
            }
        }
    }
}

@Composable
private fun EditSetDialog(
    set: ExerciseSetResponse,
    onDismiss: () -> Unit,
    onSave: (ExerciseSetRequest) -> Unit
) {
    var number by remember {
        mutableStateOf(set.setNumber.toString())
    }

    var reps by remember {
        mutableStateOf(set.reps.toString())
    }

    var weight by remember {
        mutableStateOf(set.weightKg?.toString() ?: "")
    }

    var isBodyWeight by remember {
        mutableStateOf(set.weightKg == null)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(28.dp),
        title = {
            Text(
                text = "Редактировать подход",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column {
                ModernInput(
                    value = number,
                    onValueChange = {
                        number = it
                    },
                    label = "Номер подхода",
                    keyboardType = KeyboardType.Number
                )

                Spacer(modifier = Modifier.height(10.dp))

                ModernInput(
                    value = reps,
                    onValueChange = {
                        reps = it
                    },
                    label = "Повторения",
                    keyboardType = KeyboardType.Number
                )

                Spacer(modifier = Modifier.height(10.dp))

                if (!isBodyWeight) {
                    ModernInput(
                        value = weight,
                        onValueChange = {
                            weight = it
                        },
                        label = "Вес",
                        keyboardType = KeyboardType.Decimal
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        modifier = Modifier.weight(1f),
                        text = "Собственный вес"
                    )

                    Switch(
                        checked = isBodyWeight,
                        onCheckedChange = {
                            isBodyWeight = it
                        }
                    )
                }
            }
        },
        confirmButton = {
            Button(
                shape = RoundedCornerShape(16.dp),
                onClick = {
                    onSave(
                        ExerciseSetRequest(
                            setNumber = number.toIntOrNull() ?: set.setNumber,
                            reps = reps.toIntOrNull() ?: set.reps,
                            weightKg = if (isBodyWeight) {
                                null
                            } else {
                                weight.toDoubleOrNull()
                            }
                        )
                    )
                }
            ) {
                Text("Сохранить")
            }
        },
        dismissButton = {
            OutlinedButton(
                shape = RoundedCornerShape(16.dp),
                onClick = onDismiss
            ) {
                Text("Отмена")
            }
        }
    )
}

@Composable
private fun ModernInput(
    modifier: Modifier = Modifier,
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        modifier = modifier.fillMaxWidth(),
        value = value,
        onValueChange = onValueChange,
        label = {
            Text(label)
        },
        singleLine = true,
        shape = RoundedCornerShape(18.dp),
        keyboardOptions = KeyboardOptions(
            keyboardType = keyboardType
        ),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.surfaceVariant,
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
        )
    )
}