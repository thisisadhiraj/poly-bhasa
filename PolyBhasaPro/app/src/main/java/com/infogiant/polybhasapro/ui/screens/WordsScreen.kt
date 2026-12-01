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
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SlowMotionVideo
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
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
import com.infogiant.polybhasapro.data.model.VocabWord
import com.infogiant.polybhasapro.ui.theme.LocalBrandColors

@Composable
fun WordsScreen(
    words: List<VocabWord>,
    masteredWordIds: Set<Int>,
    onToggleMastered: (Int) -> Unit,
    onSpeak: (String, Boolean) -> Unit
) {
    val brand = LocalBrandColors.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("All") }
    var selectedPos by remember { mutableStateOf("All POS") }
    var revealedWordIds by remember { mutableStateOf(setOf<Int>()) }

    val filterOptions = listOf("All", "Days 1-10", "Days 11-20", "Days 21-25", "IELTS 6.0-8.0+")
    val posOptions = listOf("All POS", "Verb", "Adjective", "Noun", "Adverb")

    val filteredWords = remember(words, searchQuery, selectedFilter, selectedPos) {
        words.filter { word ->
            val matchesQuery = searchQuery.isBlank() ||
                word.word.contains(searchQuery, ignoreCase = true) ||
                word.meaningEn.contains(searchQuery, ignoreCase = true)
            val matchesRange = when (selectedFilter) {
                "Days 1-10" -> word.day in 1..10
                "Days 11-20" -> word.day in 11..20
                "Days 21-25" -> word.day in 21..25
                "IELTS 6.0-8.0+" -> word.day >= 26 || word.tier.contains("IELTS", ignoreCase = true)
                else -> true
            }
            val matchesPos = selectedPos == "All POS" ||
                word.partOfSpeech.contains(selectedPos, ignoreCase = true)
            matchesQuery && matchesRange && matchesPos
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search 270+ English words...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(filterOptions, key = { it }) { option ->
                    FilterChip(
                        selected = selectedFilter == option,
                        onClick = { selectedFilter = option },
                        label = { Text(option, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = brand.primary,
                            selectedLabelColor = brand.onPrimary
                        )
                    )
                }
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(posOptions, key = { it }) { pos ->
                    FilterChip(
                        selected = selectedPos == pos,
                        onClick = { selectedPos = pos },
                        label = { Text(pos, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = brand.primaryDark,
                            selectedLabelColor = brand.onPrimary
                        )
                    )
                }
            }
            Text(
                text = "${filteredWords.size} words · Tap any card to reveal Nepali meaning",
                fontSize = 12.sp,
                color = brand.inkSecondary,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(filteredWords, key = { it.id }) { item ->
                val isRevealed = revealedWordIds.contains(item.id)
                val isMastered = masteredWordIds.contains(item.id)

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = brand.surface,
                    border = BorderStroke(1.dp, if (isMastered) brand.primary else brand.hairlineBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            revealedWordIds = if (isRevealed) {
                                revealedWordIds - item.id
                            } else {
                                revealedWordIds + item.id
                            }
                        }
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Day ${item.day} · ${item.partOfSpeech} · ${item.tier}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = brand.primaryDark
                                )
                                Text(
                                    text = item.word,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = brand.inkPrimary
                                )
                                Text(
                                    text = item.pronunciationGuide,
                                    fontSize = 12.sp,
                                    color = brand.inkSecondary
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = { onSpeak("${item.word}. ${item.exampleSentence}", false) }) {
                                    Icon(
                                        imageVector = Icons.Rounded.VolumeUp,
                                        contentDescription = "Listen Normal Speed",
                                        tint = brand.primary
                                    )
                                }
                                IconButton(onClick = { onSpeak(item.word, true) }) {
                                    Icon(
                                        imageVector = Icons.Rounded.SlowMotionVideo,
                                        contentDescription = "Listen Slow Speed",
                                        tint = brand.primaryDark
                                    )
                                }
                                IconButton(onClick = { onToggleMastered(item.id) }) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = "Toggle Mastered",
                                        tint = if (isMastered) brand.primary else brand.hairlineBorder
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = item.meaningEn,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = brand.inkPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "\"${item.exampleSentence}\"",
                            fontSize = 12.sp,
                            color = brand.inkSecondary
                        )

                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isRevealed) brand.primary else brand.softTint,
                            border = BorderStroke(1.dp, brand.primary.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Translate,
                                        contentDescription = null,
                                        tint = if (isRevealed) brand.onPrimary else brand.primaryDark,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (isRevealed) {
                                            "Nepali: ${item.meaningNeOnTap.ifBlank { item.meaningNeHi }}"
                                        } else {
                                            "Tap card to reveal Nepali meaning"
                                        },
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (isRevealed) brand.onPrimary else brand.primaryDark
                                    )
                                }
                                Text(
                                    text = if (isRevealed) "Hide" else "Reveal",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isRevealed) brand.onPrimary else brand.primaryDark
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
