package com.infogiant.polybhasapro.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.infogiant.polybhasapro.audio.SpeechUiState
import com.infogiant.polybhasapro.data.model.OfflineCourseDatabase
import com.infogiant.polybhasapro.data.model.UserPreferences
import com.infogiant.polybhasapro.ui.theme.LocalBrandColors

@Composable
fun SpeakAndQuizScreen(
    db: OfflineCourseDatabase,
    prefs: UserPreferences,
    speechState: SpeechUiState,
    initialDiagnosticMode: Boolean,
    onDiagnosticModeConsumed: () -> Unit,
    onPlayModelAnswer: (String, Boolean) -> Unit,
    onStartListening: () -> Unit,
    onStopListening: () -> Unit,
    onClearTranscript: () -> Unit,
    onMarkSpeakingDone: (String) -> Unit,
    onSaveQuizScore: (Int, Int) -> Unit,
    onSaveDiagnosticBand: (Double) -> Unit
) {
    val brand = LocalBrandColors.current
    var subTab by remember { mutableIntStateOf(0) }
    var quizMode by remember { mutableStateOf("quiz") } // "quiz" or "diagnostic"

    LaunchedEffect(initialDiagnosticMode) {
        if (initialDiagnosticMode) {
            subTab = 1
            quizMode = "diagnostic"
            onDiagnosticModeConsumed()
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(
            selectedTabIndex = subTab,
            containerColor = brand.surface,
            contentColor = brand.primaryDark
        ) {
            Tab(
                selected = subTab == 0,
                onClick = { subTab = 0 },
                text = { Text("Speaking Practice", fontWeight = FontWeight.SemiBold) }
            )
            Tab(
                selected = subTab == 1,
                onClick = { subTab = 1 },
                text = { Text("Quiz & Diagnostic", fontWeight = FontWeight.SemiBold) }
            )
        }

        if (subTab == 0) {
            SpeakingPracticeTab(
                db = db,
                completedSpeakingIds = prefs.completedSpeakingIds,
                speechState = speechState,
                onPlayModelAnswer = onPlayModelAnswer,
                onStartListening = onStartListening,
                onStopListening = onStopListening,
                onClearTranscript = onClearTranscript,
                onMarkSpeakingDone = onMarkSpeakingDone
            )
        } else {
            QuizAndDiagnosticTab(
                db = db,
                quizMode = quizMode,
                onChangeQuizMode = { quizMode = it },
                onSaveQuizScore = onSaveQuizScore,
                onSaveDiagnosticBand = onSaveDiagnosticBand
            )
        }
    }
}

@Composable
private fun SpeakingPracticeTab(
    db: OfflineCourseDatabase,
    completedSpeakingIds: Set<String>,
    speechState: SpeechUiState,
    onPlayModelAnswer: (String, Boolean) -> Unit,
    onStartListening: () -> Unit,
    onStopListening: () -> Unit,
    onClearTranscript: () -> Unit,
    onMarkSpeakingDone: (String) -> Unit
) {
    val brand = LocalBrandColors.current
    var selectedPromptIndex by remember { mutableIntStateOf(0) }
    val activePrompt = db.speakingPrompts[selectedPromptIndex]
    val checklistState = remember(activePrompt.promptId) { mutableStateMapOf<Int, Boolean>() }

    val matchedKeywords = remember(speechState.transcript, activePrompt.targetKeywords) {
        val spokenLower = speechState.transcript.lowercase()
        activePrompt.targetKeywords.filter { kw -> spokenLower.contains(kw.lowercase()) }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "prompt_selector") {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(db.speakingPrompts.size) { index ->
                    val item = db.speakingPrompts[index]
                    FilterChip(
                        selected = index == selectedPromptIndex,
                        onClick = {
                            selectedPromptIndex = index
                            onClearTranscript()
                        },
                        label = { Text("${item.bandLabel}", fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = brand.primary,
                            selectedLabelColor = brand.onPrimary
                        )
                    )
                }
            }
        }

        item(key = "prompt_card") {
            val isDone = completedSpeakingIds.contains(activePrompt.promptId)
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = brand.surface,
                border = BorderStroke(1.dp, if (isDone) brand.primary else brand.hairlineBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${activePrompt.bandLabel} · ${activePrompt.category}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = brand.primaryDark
                        )
                        if (isDone) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Done",
                                tint = brand.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = activePrompt.promptText,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = brand.inkPrimary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Tip: ${activePrompt.followUpTips}",
                        fontSize = 12.sp,
                        color = brand.inkSecondary
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = brand.softTint,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "Model Answer",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = brand.primaryDark
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = activePrompt.modelAnswer,
                                fontSize = 13.sp,
                                color = brand.inkPrimary
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = { onPlayModelAnswer(activePrompt.modelAnswer, false) },
                                    border = BorderStroke(1.dp, brand.primary)
                                ) {
                                    Icon(Icons.Rounded.VolumeUp, contentDescription = null, tint = brand.primary, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Listen Model Answer", fontSize = 12.sp, color = brand.primaryDark)
                                }
                                OutlinedButton(
                                    onClick = { onPlayModelAnswer(activePrompt.modelAnswer, true) },
                                    border = BorderStroke(1.dp, brand.hairlineBorder)
                                ) {
                                    Text("0.7x Slow", fontSize = 12.sp, color = brand.inkSecondary)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                if (speechState.isListening) onStopListening() else onStartListening()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = brand.primary),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = if (speechState.isListening) Icons.Rounded.Stop else Icons.Rounded.Mic,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (speechState.isListening) "Stop Mic" else "Speak Now")
                        }
                    }

                    if (speechState.transcript.isNotBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = brand.softTint,
                            border = BorderStroke(1.dp, brand.primary.copy(alpha = 0.3f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "Your Spoken Transcript (${matchedKeywords.size}/${activePrompt.targetKeywords.size} target keywords matched)",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = brand.primaryDark
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = speechState.transcript,
                                    fontSize = 13.sp,
                                    color = brand.inkPrimary
                                )
                            }
                        }
                    }

                    if (!speechState.errorMessage.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = speechState.errorMessage,
                            fontSize = 12.sp,
                            color = brand.inkSecondary
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Fluency & Clarity Self-Check (Offline Safe)",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = brand.inkPrimary
                    )
                    activePrompt.fluencyChecklist.forEachIndexed { idx, checkText ->
                        val checked = checklistState[idx] == true
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { checklistState[idx] = !checked }
                        ) {
                            Checkbox(
                                checked = checked,
                                onCheckedChange = { checklistState[idx] = it }
                            )
                            Text(text = checkText, fontSize = 12.sp, color = brand.inkPrimary)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = { onMarkSpeakingDone(activePrompt.promptId) },
                        border = BorderStroke(1.dp, brand.primary),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (isDone) "Spoken Practice Recorded" else "Mark Spoken Practice Done",
                            color = brand.primaryDark,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuizAndDiagnosticTab(
    db: OfflineCourseDatabase,
    quizMode: String,
    onChangeQuizMode: (String) -> Unit,
    onSaveQuizScore: (Int, Int) -> Unit,
    onSaveDiagnosticBand: (Double) -> Unit
) {
    val brand = LocalBrandColors.current
    val selectedAnswers = remember(quizMode) { mutableStateMapOf<String, Int>() }
    var submitted by remember(quizMode) { mutableStateOf(false) }

    val items = if (quizMode == "diagnostic") {
        db.diagnosticMockTest.map {
            Triple(it.qId, "${it.skill} · Band ${it.bandWeight}", it)
        }
    } else {
        emptyList()
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "quiz_mode_switcher") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = quizMode == "quiz",
                    onClick = { onChangeQuizMode("quiz") },
                    label = { Text("Practice Quiz (${db.exercisesAndQuizzes.size})") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = brand.primary,
                        selectedLabelColor = brand.onPrimary
                    )
                )
                FilterChip(
                    selected = quizMode == "diagnostic",
                    onClick = { onChangeQuizMode("diagnostic") },
                    label = { Text("Placement Diagnostic (${db.diagnosticMockTest.size})") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = brand.primary,
                        selectedLabelColor = brand.onPrimary
                    )
                )
            }
        }

        if (quizMode == "diagnostic") {
            items(items, key = { it.first }) { (id, subtitle, q) ->
                QuestionCard(
                    category = subtitle,
                    question = q.question,
                    options = q.options,
                    selectedIndex = selectedAnswers[id],
                    correctIndex = q.correctIndex,
                    explanation = q.explanation,
                    showResult = submitted || selectedAnswers[id] != null,
                    onSelectOption = { selectedAnswers[id] = it }
                )
            }
            item(key = "diag_submit") {
                val correctCount = db.diagnosticMockTest.count { selectedAnswers[it.qId] == it.correctIndex }
                val estimatedBand = when {
                    correctCount <= 1 -> 3.5
                    correctCount == 2 -> 4.5
                    correctCount == 3 -> 5.5
                    correctCount == 4 -> 6.5
                    correctCount == 5 -> 7.0
                    else -> 8.0
                }
                Button(
                    onClick = {
                        submitted = true
                        onSaveDiagnosticBand(estimatedBand)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = brand.primary),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (submitted) {
                            "Estimated Level Saved: IELTS Band $estimatedBand ($correctCount/${db.diagnosticMockTest.size})"
                        } else {
                            "Finish Placement Test & Assign Path"
                        },
                        color = brand.onPrimary
                    )
                }
            }
        } else {
            items(db.exercisesAndQuizzes, key = { it.id }) { q ->
                QuestionCard(
                    category = "${q.category} · ${q.type}",
                    question = q.question,
                    options = q.options,
                    selectedIndex = selectedAnswers[q.id],
                    correctIndex = q.correctIndex,
                    explanation = q.explanation,
                    showResult = submitted || selectedAnswers[q.id] != null,
                    onSelectOption = { selectedAnswers[q.id] = it }
                )
            }
            item(key = "quiz_submit") {
                val score = db.exercisesAndQuizzes.count { selectedAnswers[it.id] == it.correctIndex }
                Button(
                    onClick = {
                        submitted = true
                        onSaveQuizScore(score, db.exercisesAndQuizzes.size)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = brand.primary),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (submitted) {
                            "Score Saved: $score / ${db.exercisesAndQuizzes.size}"
                        } else {
                            "Save Quiz Score ($score/${db.exercisesAndQuizzes.size})"
                        },
                        color = brand.onPrimary
                    )
                }
            }
        }
    }
}

@Composable
private fun QuestionCard(
    category: String,
    question: String,
    options: List<String>,
    selectedIndex: Int?,
    correctIndex: Int,
    explanation: String,
    showResult: Boolean,
    onSelectOption: (Int) -> Unit
) {
    val brand = LocalBrandColors.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = brand.surface,
        border = BorderStroke(1.dp, brand.hairlineBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = category,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = brand.primaryDark
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = question,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = brand.inkPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))
            options.forEachIndexed { idx, opt ->
                val isSelected = selectedIndex == idx
                val isCorrect = idx == correctIndex
                val borderColor = when {
                    showResult && isCorrect -> brand.primary
                    isSelected -> brand.primaryDark
                    else -> brand.hairlineBorder
                }
                val bgColor = when {
                    showResult && isSelected && isCorrect -> brand.softTint
                    isSelected -> brand.softTint
                    else -> brand.surface
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = bgColor,
                    border = BorderStroke(1.dp, borderColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp)
                        .clickable { onSelectOption(idx) }
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = opt,
                            fontSize = 13.sp,
                            color = brand.inkPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        if (showResult && isCorrect) {
                            Text(
                                text = "Correct",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = brand.primaryDark
                            )
                        } else if (showResult && isSelected) {
                            Text(
                                text = "Review",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = brand.inkSecondary
                            )
                        }
                    }
                }
            }
            if (showResult && selectedIndex != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = brand.softTint,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = explanation,
                        fontSize = 12.sp,
                        color = brand.inkPrimary,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        }
    }
}
