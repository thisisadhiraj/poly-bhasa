package com.infogiant.polybhasapro.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.rounded.SlowMotionVideo
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.infogiant.polybhasapro.data.model.OfflineCourseDatabase
import com.infogiant.polybhasapro.ui.theme.LocalBrandColors

private enum class LearnSection(val label: String) {
    GRAMMAR("Grammar (12)"),
    ABCD_POS("ABCD & POS"),
    PRONUNCIATION("Pronunciation"),
    IELTS_UPGRADES("IELTS 6–8")
}

@Composable
fun LearnScreen(
    db: OfflineCourseDatabase,
    completedLessonIds: Set<String>,
    onToggleLessonDone: (String) -> Unit,
    onSpeak: (String, Boolean) -> Unit
) {
    val brand = LocalBrandColors.current
    var activeSection by remember { mutableStateOf(LearnSection.GRAMMAR) }

    Column(modifier = Modifier.fillMaxSize()) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(LearnSection.entries, key = { it.name }) { section ->
                FilterChip(
                    selected = activeSection == section,
                    onClick = { activeSection = section },
                    label = { Text(section.label, maxLines = 1) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = brand.primary,
                        selectedLabelColor = brand.onPrimary
                    )
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (activeSection) {
                LearnSection.GRAMMAR -> {
                    items(db.grammarLessons, key = { it.lessonId }) { lesson ->
                        val isDone = completedLessonIds.contains(lesson.lessonId)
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
                                        text = "Day ${lesson.day}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = brand.primaryDark
                                    )
                                    OutlinedButton(
                                        onClick = { onToggleLessonDone(lesson.lessonId) },
                                        border = BorderStroke(1.dp, if (isDone) brand.primary else brand.hairlineBorder),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        if (isDone) {
                                            Icon(
                                                imageVector = Icons.Rounded.CheckCircle,
                                                contentDescription = null,
                                                tint = brand.primary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                        }
                                        Text(
                                            text = if (isDone) "Completed" else "Mark Done",
                                            fontSize = 12.sp,
                                            color = if (isDone) brand.primaryDark else brand.inkSecondary
                                        )
                                    }
                                }
                                Text(
                                    text = lesson.title,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = brand.inkPrimary
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = brand.softTint,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "Formula: ${lesson.formula}",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = brand.primaryDark,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = lesson.explanation,
                                    fontSize = 13.sp,
                                    color = brand.inkPrimary
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                lesson.examples.forEach { ex ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = ex.en,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = brand.inkPrimary
                                            )
                                            Text(
                                                text = ex.neHi,
                                                fontSize = 12.sp,
                                                color = brand.inkSecondary
                                            )
                                        }
                                        IconButton(onClick = { onSpeak(ex.en, false) }) {
                                            Icon(
                                                imageVector = Icons.Rounded.VolumeUp,
                                                contentDescription = "Listen",
                                                tint = brand.primary
                                            )
                                        }
                                        IconButton(onClick = { onSpeak(ex.en, true) }) {
                                            Icon(
                                                imageVector = Icons.Rounded.SlowMotionVideo,
                                                contentDescription = "Listen Slowly",
                                                tint = brand.primaryDark
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                LearnSection.ABCD_POS -> {
                    item(key = "abcd_header") {
                        Text(
                            text = "ABCD Phonics & Sounds (A1 Foundation)",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = brand.inkPrimary
                        )
                    }
                    items(db.abcdPhonicsBasics, key = { "abc_${it.letter}" }) { item ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = brand.surface,
                            border = BorderStroke(1.dp, brand.hairlineBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = brand.softTint,
                                    modifier = Modifier.size(46.dp)
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center,
                                        modifier = Modifier.fillMaxSize()
                                    ) {
                                        Text(
                                            text = item.letter,
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = brand.primaryDark
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${item.phonetic} · ${item.bridge}",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = brand.inkPrimary
                                    )
                                    Text(
                                        text = item.tip,
                                        fontSize = 12.sp,
                                        color = brand.inkSecondary
                                    )
                                }
                                IconButton(onClick = { onSpeak("${item.letter}. ${item.bridge}", false) }) {
                                    Icon(
                                        imageVector = Icons.Rounded.VolumeUp,
                                        contentDescription = "Listen letter sound",
                                        tint = brand.primary
                                    )
                                }
                            }
                        }
                    }

                    item(key = "pos_header") {
                        Text(
                            text = "8 Core Parts of Speech",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = brand.inkPrimary,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                    }
                    items(db.partsOfSpeech, key = { it.id }) { pos ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = brand.surface,
                            border = BorderStroke(1.dp, brand.hairlineBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = pos.name,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = brand.primaryDark
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = pos.simpleDefinition,
                                    fontSize = 13.sp,
                                    color = brand.inkPrimary
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Nepali/Hindi Bridge: ${pos.nepaliHindiTip}",
                                    fontSize = 12.sp,
                                    color = brand.inkSecondary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Memory Trick: ${pos.trick}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = brand.primaryDark
                                )
                            }
                        }
                    }
                }

                LearnSection.PRONUNCIATION -> {
                    items(db.pronunciationTips, key = { it.id }) { tip ->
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
                                    Text(
                                        text = tip.title,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = brand.inkPrimary,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(onClick = { onSpeak(tip.practicePairs.joinToString(", "), true) }) {
                                        Icon(
                                            imageVector = Icons.Rounded.VolumeUp,
                                            contentDescription = "Listen Practice Pairs",
                                            tint = brand.primary
                                        )
                                    }
                                }
                                Text(
                                    text = "Common Trap: ${tip.problem}",
                                    fontSize = 12.sp,
                                    color = brand.inkSecondary
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Rule: ${tip.rule}",
                                    fontSize = 13.sp,
                                    color = brand.inkPrimary
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = brand.softTint,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = tip.devanagariBridge,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = brand.primaryDark,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                tip.practicePairs.forEach { pair ->
                                    Text(
                                        text = "• $pair",
                                        fontSize = 12.sp,
                                        color = brand.inkPrimary
                                    )
                                }
                            }
                        }
                    }
                }

                LearnSection.IELTS_UPGRADES -> {
                    items(db.ieltsBandUpgrades, key = { it.id }) { item ->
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
                                    Text(
                                        text = "${item.bandJump} · ${item.category}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = brand.primaryDark
                                    )
                                    IconButton(onClick = { onSpeak(item.upgradedSentence, false) }) {
                                        Icon(
                                            imageVector = Icons.Rounded.VolumeUp,
                                            contentDescription = "Listen Upgraded Sentence",
                                            tint = brand.primary
                                        )
                                    }
                                }
                                Text(
                                    text = "Basic: ${item.basicSentence}",
                                    fontSize = 13.sp,
                                    color = brand.inkSecondary
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = brand.softTint,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "Band 7–8 Upgrade: ${item.upgradedSentence}",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = brand.inkPrimary,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = item.whyItScoresHigher,
                                    fontSize = 12.sp,
                                    color = brand.inkSecondary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
