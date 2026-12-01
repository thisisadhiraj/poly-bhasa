package com.infogiant.polybhasapro.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.infogiant.polybhasapro.R
import com.infogiant.polybhasapro.data.model.AppThemeMode
import com.infogiant.polybhasapro.data.model.ExamType
import com.infogiant.polybhasapro.data.model.UserPreferences
import com.infogiant.polybhasapro.ui.FeasibilityAssessment
import com.infogiant.polybhasapro.ui.theme.LocalBrandColors
import kotlin.math.roundToInt

@Composable
fun FastSplashScreen() {
    val brand = LocalBrandColors.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(brand.primary)
            .padding(horizontal = 24.dp, vertical = 32.dp)
    ) {
        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color.White,
                modifier = Modifier.size(112.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.polybhasa_logo),
                    contentDescription = "PolyBhasa Pro Logo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(10.dp)
                        .clip(RoundedCornerShape(16.dp))
                )
            }
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = "PolyBhasa Pro",
                color = brand.onPrimary,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "ABCD to IELTS 8.0 / PTE 79+",
                color = brand.onPrimary.copy(alpha = 0.9f),
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
        }

        // Bottom attribution pill/button with InfoGiant logo on its left
        Surface(
            shape = RoundedCornerShape(50),
            color = Color.White,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 12.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_infogiant_logo),
                    contentDescription = "InfoGiant Pte Ltd Logo",
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Powered by InfoGiant Pte Ltd",
                    color = brand.inkPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PolyBhasaTopBar(
    prefs: UserPreferences,
    onToggleTheme: () -> Unit,
    onOpenGoalPlanner: () -> Unit,
    onOpenReminder: () -> Unit
) {
    val brand = LocalBrandColors.current
    TopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = brand.primary,
            titleContentColor = brand.onPrimary,
            actionIconContentColor = brand.onPrimary
        ),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color.White,
                    modifier = Modifier.size(32.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.polybhasa_logo),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.padding(2.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "PolyBhasa Pro",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = brand.onPrimary
                    )
                    Text(
                        text = "${prefs.examType.label} ${formatScore(prefs.examType, prefs.currentScore)} → ${formatScore(prefs.examType, prefs.targetScore)}",
                        fontSize = 11.sp,
                        color = brand.onPrimary.copy(alpha = 0.88f)
                    )
                }
            }
        },
        actions = {
            IconButton(onClick = onOpenGoalPlanner) {
                Icon(
                    imageVector = Icons.Rounded.Tune,
                    contentDescription = "Change Score or Goal"
                )
            }
            IconButton(onClick = onOpenReminder) {
                Icon(
                    imageVector = Icons.Rounded.NotificationsActive,
                    contentDescription = "Daily Study Reminder"
                )
            }
            IconButton(onClick = onToggleTheme) {
                Icon(
                    imageVector = Icons.Rounded.Palette,
                    contentDescription = if (prefs.themeMode == AppThemeMode.TURQUOISE) {
                        "Switch to Blue Theme"
                    } else {
                        "Switch to Turquoise Theme"
                    }
                )
            }
        }
    )
}

@Composable
fun ScoreGoalPlannerDialog(
    initialPrefs: UserPreferences,
    assessFeasibility: (ExamType, Double, Double, Int) -> FeasibilityAssessment,
    onSaveGoal: (ExamType, Double, Double, Int) -> Unit,
    onRunDiagnostic: () -> Unit,
    onDismiss: () -> Unit
) {
    val brand = LocalBrandColors.current
    var examType by remember { mutableStateOf(initialPrefs.examType) }
    var currentScore by remember { mutableDoubleStateOf(initialPrefs.currentScore) }
    var targetScore by remember { mutableDoubleStateOf(initialPrefs.targetScore) }
    var months by remember { mutableIntStateOf(initialPrefs.timeframeMonths) }

    val assessment = remember(examType, currentScore, targetScore, months) {
        assessFeasibility(examType, currentScore, targetScore, months)
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = brand.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
            ) {
                Text(
                    text = "Score & Target Planner",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = brand.inkPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Set your current score and practical goal, or take the Placement Mock Test.",
                    fontSize = 13.sp,
                    color = brand.inkSecondary
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ExamType.entries.forEach { type ->
                        FilterChip(
                            selected = examType == type,
                            onClick = {
                                examType = type
                                if (type == ExamType.IELTS) {
                                    currentScore = 5.0
                                    targetScore = 6.0
                                } else {
                                    currentScore = 42.0
                                    targetScore = 58.0
                                }
                            },
                            label = { Text(type.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = brand.primary,
                                selectedLabelColor = brand.onPrimary
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (examType == ExamType.IELTS) {
                    Text(
                        text = "Current IELTS Band: ${String.format("%.1f", currentScore)}",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = brand.inkPrimary
                    )
                    Slider(
                        value = currentScore.toFloat(),
                        onValueChange = {
                            val snapped = (it * 2f).roundToInt() / 2.0
                            currentScore = snapped
                            if (targetScore <= snapped) {
                                targetScore = (snapped + 0.5).coerceAtMost(8.5)
                            }
                        },
                        valueRange = 4.0f..8.0f,
                        steps = 7,
                        colors = SliderDefaults.colors(
                            thumbColor = brand.primary,
                            activeTrackColor = brand.primary
                        )
                    )

                    Text(
                        text = "Target IELTS Band: ${String.format("%.1f", targetScore)}",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = brand.inkPrimary
                    )
                    Slider(
                        value = targetScore.toFloat(),
                        onValueChange = {
                            targetScore = ((it * 2f).roundToInt() / 2.0).coerceAtLeast(currentScore)
                        },
                        valueRange = 4.5f..8.5f,
                        steps = 7,
                        colors = SliderDefaults.colors(
                            thumbColor = brand.primary,
                            activeTrackColor = brand.primary
                        )
                    )
                } else {
                    Text(
                        text = "Current PTE Score: ${currentScore.toInt()}",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = brand.inkPrimary
                    )
                    Slider(
                        value = currentScore.toFloat(),
                        onValueChange = {
                            val snapped = it.roundToInt().toDouble()
                            currentScore = snapped
                            if (targetScore <= snapped) {
                                targetScore = (snapped + 10.0).coerceAtMost(90.0)
                            }
                        },
                        valueRange = 10f..85f,
                        colors = SliderDefaults.colors(
                            thumbColor = brand.primary,
                            activeTrackColor = brand.primary
                        )
                    )

                    Text(
                        text = "Target PTE Score: ${targetScore.toInt()}",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = brand.inkPrimary
                    )
                    Slider(
                        value = targetScore.toFloat(),
                        onValueChange = {
                            targetScore = it.roundToInt().toDouble().coerceAtLeast(currentScore)
                        },
                        valueRange = 30f..90f,
                        colors = SliderDefaults.colors(
                            thumbColor = brand.primary,
                            activeTrackColor = brand.primary
                        )
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Timeframe",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = brand.inkPrimary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(1, 2, 3).forEach { m ->
                        FilterChip(
                            selected = months == m,
                            onClick = { months = m },
                            label = { Text("$m Month${if (m > 1) "s" else ""}") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = brand.primary,
                                selectedLabelColor = brand.onPrimary
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = brand.softTint,
                    border = BorderStroke(1.dp, brand.primary.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = if (assessment.isRealistic) Icons.Rounded.CheckCircle else Icons.Rounded.WarningAmber,
                            contentDescription = null,
                            tint = brand.primaryDark,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = assessment.headline,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = brand.primaryDark
                            )
                            Text(
                                text = assessment.advice,
                                fontSize = 12.sp,
                                color = brand.inkPrimary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                OutlinedButton(
                    onClick = onRunDiagnostic,
                    border = BorderStroke(1.dp, brand.primary),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Take Placement Mock Test Instead",
                        color = brand.primaryDark,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Close", color = brand.inkSecondary)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { onSaveGoal(examType, currentScore, targetScore, months) },
                        colors = ButtonDefaults.buttonColors(containerColor = brand.primary)
                    ) {
                        Text("Save Plan", color = brand.onPrimary)
                    }
                }
            }
        }
    }
}

@Composable
fun ReminderDialog(
    enabled: Boolean,
    hour: Int,
    minute: Int,
    onSave: (Boolean, Int, Int) -> Unit,
    onDismiss: () -> Unit
) {
    val brand = LocalBrandColors.current
    var isEnabled by remember { mutableStateOf(enabled) }
    var selectedHour by remember { mutableIntStateOf(hour) }
    var selectedMinute by remember { mutableIntStateOf(minute) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = brand.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "Daily 60m Study Reminder",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = brand.inkPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Enable daily notification",
                        fontSize = 14.sp,
                        color = brand.inkPrimary
                    )
                    Switch(
                        checked = isEnabled,
                        onCheckedChange = { isEnabled = it }
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = brand.softTint,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Hour", fontSize = 11.sp, color = brand.inkSecondary)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "-",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier
                                        .clickable { selectedHour = (selectedHour + 23) % 24 }
                                        .padding(10.dp)
                                )
                                Text(
                                    text = selectedHour.toString().padStart(2, '0'),
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = brand.primaryDark,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = "+",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier
                                        .clickable { selectedHour = (selectedHour + 1) % 24 }
                                        .padding(10.dp)
                                )
                            }
                        }
                        Text(":", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Minute", fontSize = 11.sp, color = brand.inkSecondary)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "-",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier
                                        .clickable { selectedMinute = (selectedMinute + 55) % 60 }
                                        .padding(10.dp)
                                )
                                Text(
                                    text = selectedMinute.toString().padStart(2, '0'),
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = brand.primaryDark,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = "+",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier
                                        .clickable { selectedMinute = (selectedMinute + 5) % 60 }
                                        .padding(10.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel", color = brand.inkSecondary)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { onSave(isEnabled, selectedHour, selectedMinute) },
                        colors = ButtonDefaults.buttonColors(containerColor = brand.primary)
                    ) {
                        Text("Save Reminder", color = brand.onPrimary)
                    }
                }
            }
        }
    }
}

fun formatScore(examType: ExamType, score: Double): String {
    return if (examType == ExamType.IELTS) String.format("%.1f", score) else score.toInt().toString()
}
