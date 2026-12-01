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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.infogiant.polybhasapro.data.model.OfflineCourseDatabase
import com.infogiant.polybhasapro.data.model.ProficiencyTier
import com.infogiant.polybhasapro.data.model.ProgressionPath
import com.infogiant.polybhasapro.data.model.UserPreferences
import com.infogiant.polybhasapro.ui.FeasibilityAssessment
import com.infogiant.polybhasapro.ui.SessionTimerState
import com.infogiant.polybhasapro.ui.StudyBlock
import com.infogiant.polybhasapro.ui.components.formatScore
import com.infogiant.polybhasapro.ui.theme.LocalBrandColors

@Composable
fun PathScreen(
    db: OfflineCourseDatabase,
    prefs: UserPreferences,
    currentTier: ProficiencyTier?,
    recommendedPath: ProgressionPath?,
    feasibility: FeasibilityAssessment,
    studyBlocks: List<StudyBlock>,
    timerState: SessionTimerState,
    onSelectBlock: (Int) -> Unit,
    onToggleTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onCompleteBlock: () -> Unit,
    onOpenGoalPlanner: () -> Unit,
    onStartDiagnostic: () -> Unit
) {
    val brand = LocalBrandColors.current
    val activeBlock = studyBlocks[timerState.activeBlockIndex]
    val minutes = timerState.secondsRemaining / 60
    val seconds = timerState.secondsRemaining % 60
    val formattedClock = "${minutes.toString().padStart(2, '0')}:${seconds.toString().padStart(2, '0')}"

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Score & Target Card
        item(key = "goal_summary") {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = brand.primary,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${prefs.examType.label} Target Plan",
                                fontSize = 12.sp,
                                color = brand.onPrimary.copy(alpha = 0.85f)
                            )
                            Text(
                                text = "${formatScore(prefs.examType, prefs.currentScore)} → ${formatScore(prefs.examType, prefs.targetScore)} in ${prefs.timeframeMonths} mo",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = brand.onPrimary
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = brand.primaryDark,
                            modifier = Modifier.clickable { onOpenGoalPlanner() }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Tune,
                                    contentDescription = null,
                                    tint = brand.onPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Edit Goal",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = brand.onPrimary
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "${feasibility.headline}: ${feasibility.advice}",
                        fontSize = 13.sp,
                        color = brand.onPrimary.copy(alpha = 0.95f)
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Words: ${prefs.masteredWordIds.size}/${db.vocabulary.size}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = brand.onPrimary
                        )
                        Text("·", color = brand.onPrimary.copy(alpha = 0.6f))
                        Text(
                            text = "Lessons: ${prefs.completedLessonIds.size}/${db.grammarLessons.size}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = brand.onPrimary
                        )
                        Text("·", color = brand.onPrimary.copy(alpha = 0.6f))
                        Text(
                            text = "Best Quiz: ${prefs.bestQuizScore}/${if (prefs.bestQuizTotal > 0) prefs.bestQuizTotal else db.exercisesAndQuizzes.size}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = brand.onPrimary
                        )
                    }
                }
            }
        }

        // 2. 60-Minute Daily Session Timer (4 Blocks)
        item(key = "session_timer") {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = brand.surface,
                border = BorderStroke(1.dp, brand.hairlineBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Timer,
                                contentDescription = null,
                                tint = brand.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "60-Minute Daily Session",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = brand.inkPrimary
                            )
                        }
                        Text(
                            text = "${timerState.completedBlockIds.size}/4 done",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = brand.primaryDark
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { timerState.completedBlockIds.size / 4f },
                        color = brand.primary,
                        trackColor = brand.softTint,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                    )

                    Spacer(modifier = Modifier.height(14.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = brand.softTint,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "${activeBlock.title} (${activeBlock.durationMinutes} min)",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = brand.primaryDark
                            )
                            Text(
                                text = formattedClock,
                                fontSize = 36.sp,
                                fontWeight = FontWeight.Bold,
                                color = brand.inkPrimary
                            )
                            Text(
                                text = activeBlock.detail,
                                fontSize = 12.sp,
                                color = brand.inkSecondary
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = onToggleTimer,
                                    colors = ButtonDefaults.buttonColors(containerColor = brand.primary)
                                ) {
                                    Icon(
                                        imageVector = if (timerState.isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(if (timerState.isRunning) "Pause" else "Start")
                                }
                                OutlinedButton(
                                    onClick = onResetTimer,
                                    border = BorderStroke(1.dp, brand.hairlineBorder)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Refresh,
                                        contentDescription = "Reset Timer",
                                        tint = brand.inkSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                OutlinedButton(
                                    onClick = onCompleteBlock,
                                    border = BorderStroke(1.dp, brand.primary)
                                ) {
                                    Text("Done", color = brand.primaryDark)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    studyBlocks.forEachIndexed { index, block ->
                        val isActive = index == timerState.activeBlockIndex
                        val isDone = timerState.completedBlockIds.contains(block.id)
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isActive) brand.softTint else brand.surface,
                            border = BorderStroke(
                                1.dp,
                                if (isActive) brand.primary else brand.hairlineBorder
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                                .clickable { onSelectBlock(index) }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${index + 1}. ${block.title}",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = brand.inkPrimary
                                    )
                                    Text(
                                        text = block.detail,
                                        fontSize = 11.sp,
                                        color = brand.inkSecondary
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "${block.durationMinutes}m",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = brand.primaryDark
                                    )
                                    if (isDone) {
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = "Completed",
                                            tint = brand.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3. Recommended Tier & Blueprint
        if (currentTier != null) {
            item(key = "current_tier") {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = brand.surface,
                    border = BorderStroke(1.dp, brand.hairlineBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Assigned Tier · IELTS ${currentTier.ieltsEquiv} / PTE ${currentTier.pteEquiv}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = brand.primaryDark
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = currentTier.levelName,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = brand.inkPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = currentTier.description,
                            fontSize = 13.sp,
                            color = brand.inkSecondary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        currentTier.coreFocus.forEach { focus ->
                            Text(
                                text = "• $focus",
                                fontSize = 12.sp,
                                color = brand.inkPrimary,
                                modifier = Modifier.padding(vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        }

        if (recommendedPath != null) {
            item(key = "daily_blueprint") {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = brand.softTint,
                    border = BorderStroke(1.dp, brand.primary.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "${recommendedPath.exam} Blueprint: ${recommendedPath.startScore} → ${recommendedPath.targetScore} (${recommendedPath.feasibleWindow})",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = brand.primaryDark
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = recommendedPath.dailyBlueprint,
                            fontSize = 13.sp,
                            color = brand.inkPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Key Upgrade: ${recommendedPath.keyUpgrade}",
                            fontSize = 12.sp,
                            color = brand.inkSecondary
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = onStartDiagnostic,
                            border = BorderStroke(1.dp, brand.primary)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Quiz,
                                contentDescription = null,
                                tint = brand.primaryDark,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Re-test Level with Diagnostic", color = brand.primaryDark)
                        }
                    }
                }
            }
        }

        item(key = "all_tiers_header") {
            Text(
                text = "Full ABCD to IELTS 8.0 Roadmap",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = brand.inkPrimary,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        items(db.proficiencyTiers, key = { it.tierId }) { tier ->
            val isCurrent = tier.tierId == currentTier?.tierId
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = brand.surface,
                border = BorderStroke(if (isCurrent) 2.dp else 1.dp, if (isCurrent) brand.primary else brand.hairlineBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "${tier.levelName} (${tier.recommendedWeeks} weeks)",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isCurrent) brand.primaryDark else brand.inkPrimary
                    )
                    Text(
                        text = "IELTS ${tier.ieltsEquiv} · PTE ${tier.pteEquiv}",
                        fontSize = 12.sp,
                        color = brand.inkSecondary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = tier.description,
                        fontSize = 12.sp,
                        color = brand.inkPrimary
                    )
                }
            }
        }
    }
}
