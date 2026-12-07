package com.delta.pt3.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.EventBusy
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.delta.pt3.practice.MistakeNoteItem
import com.delta.pt3.practice.PracticeDayKind
import com.delta.pt3.practice.PracticeDaySpec
import com.delta.pt3.practice.PracticePlanCatalog
import com.delta.pt3.practice.PracticeTickItemSpec
import com.delta.pt3.practice.PracticeUiSnapshot
import com.delta.pt3.ui.animatePillColor
import com.delta.pt3.ui.animateProgressValue
import com.delta.pt3.ui.pressScaleClick
import com.delta.pt3.ui.rememberLevelUpScale
import com.delta.pt3.ui.rememberTickPopScale
import com.delta.pt3.ui.staggeredEntrance
import com.delta.pt3.ui.theme.LocalPT3Palette
import com.delta.pt3.ui.theme.PT3NearBlack
import com.delta.pt3.ui.theme.PT3White
import java.time.LocalDate
import com.delta.pt3.data.KOLKATA

@Composable
fun PracticePlanSubScreen(
    practiceSnapshot: PracticeUiSnapshot,
    onTogglePracticeTick: (itemId: String, day: PracticeDaySpec) -> Unit,
    onAddMistake: (text: String, subjectTag: String) -> Unit,
    onToggleMistakeResolved: (mistakeId: String) -> Unit,
    onDeleteMistake: (mistakeId: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPT3Palette.current
    var searchQuery by remember { mutableStateOf("") }
    var mistakeFilter by remember { mutableStateOf("ALL") } // ALL, OPEN, RESOLVED
    val todayIso = remember { LocalDate.now(KOLKATA).toString() }

    val filteredSchedule = remember(searchQuery) {
        if (searchQuery.isBlank()) {
            PracticePlanCatalog.schedule
        } else {
            PracticePlanCatalog.schedule.filter { day ->
                day.dateLabel.contains(searchQuery, ignoreCase = true) ||
                    day.dayOfWeekLabel.contains(searchQuery, ignoreCase = true) ||
                    day.statusTitle.contains(searchQuery, ignoreCase = true) ||
                    day.encouragingLine.contains(searchQuery, ignoreCase = true) ||
                    day.items.any { it.title.contains(searchQuery, ignoreCase = true) }
            }
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("practice_plan_list"),
        contentPadding = PaddingValues(bottom = 130.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. YELLOW Hero Progress Card (#FDE68A, 24.dp corners): "X/13 din done" + Playful Hinglish microcopy
        item(key = "practice_yellow_hero_card") {
            PracticeYellowHeroCard(
                snapshot = practiceSnapshot,
                modifier = Modifier.staggeredEntrance(index = 0)
            )
        }

        // 2. PURPLE Golden Rules Card (#D8B4FE, 24.dp corners): Maths, Hindi, Science/SST rules
        item(key = "practice_purple_rules_card") {
            PracticePurpleRulesCard(
                modifier = Modifier.staggeredEntrance(index = 1)
            )
        }

        // 3. Dedicated MISTAKE NOTEBOOK Card (Free text add, tick when re-solved, delete, local persistence)
        item(key = "mistake_notebook_section_card") {
            MistakeNotebookSectionCard(
                mistakes = practiceSnapshot.mistakes,
                selectedFilter = mistakeFilter,
                onSelectFilter = { mistakeFilter = it },
                onAddMistake = onAddMistake,
                onToggleMistakeResolved = onToggleMistakeResolved,
                onDeleteMistake = onDeleteMistake,
                modifier = Modifier.staggeredEntrance(index = 2)
            )
        }

        // 4. Rounded-Full Search Pill + Schedule Section Heading
        item(key = "practice_schedule_search_header") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .staggeredEntrance(index = 3),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "27 Nov – 15 Dec Schedule",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = palette.ink
                    )
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(palette.primaryBlue)
                            .padding(horizontal = 12.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = "${practiceSnapshot.completedDaysCount}/13 din done",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = PT3White,
                                fontWeight = FontWeight.ExtraBold
                            )
                        )
                    }
                }

                // Dropbox Demo Rounded-Full Search Pill
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .clip(CircleShape)
                        .background(palette.pillGrey)
                        .padding(horizontal = 16.dp)
                        .testTag("practice_search_pill"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search practice schedule",
                        tint = palette.subtleText,
                        modifier = Modifier.size(20.dp)
                    )
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (searchQuery.isEmpty()) {
                            Text(
                                text = "Search Trigo, Patra, Sample Paper, date...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.mutedText
                            )
                        }
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(color = palette.ink),
                            cursorBrush = SolidColor(palette.primaryBlue),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (searchQuery.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(palette.cardGrey)
                                .pressScaleClick { searchQuery = "" },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Clear search",
                                tint = palette.ink,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                }
            }
        }

        // 5. Daily Practice Cards (27 Nov – 15 Dec 2026)
        itemsIndexed(
            items = filteredSchedule,
            key = { _, day -> day.id }
        ) { index, day ->
            PracticeDayCard(
                day = day,
                isToday = day.isoDate == todayIso,
                isDayDone = practiceSnapshot.isDayComplete(day),
                isItemTicked = practiceSnapshot::isItemTicked,
                onToggleItem = { itemId -> onTogglePracticeTick(itemId, day) },
                modifier = Modifier.staggeredEntrance(index = 4 + (index % 6))
            )
        }
    }
}

@Composable
private fun PracticeYellowHeroCard(
    snapshot: PracticeUiSnapshot,
    modifier: Modifier = Modifier
) {
    val palette = LocalPT3Palette.current
    val animatedProgress by animateProgressValue(snapshot.progressFraction)
    val badgePopScale = rememberLevelUpScale(triggerKey = snapshot.completedDaysCount)
    val titleColor = if (palette.isDark) PT3White else PT3NearBlack

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(palette.yellowCard)
            .border(
                width = if (palette.isDark) 1.dp else 0.dp,
                color = if (palette.isDark) palette.borderGrey else Color.Transparent,
                shape = RoundedCornerShape(24.dp)
            )
            .padding(20.dp)
            .testTag("practice_hero_card")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(PT3NearBlack)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "PRE-BOARD SPEED + WRITING PLAN",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = Color(0xFFFDE68A),
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 10.sp
                        )
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Maths Speed + Hindi Writing",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontSize = 24.sp,
                        lineHeight = 29.sp,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = titleColor
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            // "X/13 din done" Pill Header Badge with spring bounce on increment
            Box(
                modifier = Modifier
                    .graphicsLayer {
                        scaleX = badgePopScale
                        scaleY = badgePopScale
                    }
                    .clip(CircleShape)
                    .background(palette.primaryBlue)
                    .padding(horizontal = 14.dp, vertical = 8.dp)
                    .testTag("practice_progress_header_badge")
            ) {
                Text(
                    text = "${snapshot.completedDaysCount}/13 din done",
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = PT3White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Playful Hinglish microcopy from user prompt
        Text(
            text = PracticePlanCatalog.HEADER_TAGLINE,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.SemiBold,
                lineHeight = 20.sp
            ),
            color = palette.yellowOnCardText
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Smooth animated progress bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(12.dp)
                .clip(CircleShape)
                .background(if (palette.isDark) Color(0xFF18181B) else PT3White)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedProgress.coerceAtLeast(0.04f))
                    .height(12.dp)
                    .clip(CircleShape)
                    .background(palette.primaryBlue)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${snapshot.totalItemsTickedCount}/${snapshot.totalTickableItemsCount} drills ticked • 0 XP local focus",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = palette.yellowOnCardText
            )
            Text(
                text = "${snapshot.resolvedMistakesCount}/${snapshot.mistakes.size} mistakes fixed",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = titleColor
            )
        }
    }
}

@Composable
private fun PracticePurpleRulesCard(
    modifier: Modifier = Modifier
) {
    val palette = LocalPT3Palette.current
    val titleColor = if (palette.isDark) PT3White else PT3NearBlack

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(palette.purpleCard)
            .border(
                width = if (palette.isDark) 1.dp else 0.dp,
                color = if (palette.isDark) palette.borderGrey else Color.Transparent,
                shape = RoundedCornerShape(24.dp)
            )
            .padding(20.dp)
            .testTag("practice_rules_card"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "95+ Practice Golden Rules",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 19.sp
                ),
                color = titleColor
            )
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(PT3NearBlack)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "NO CHEATING ⚡",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = Color(0xFFD8B4FE),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 10.sp
                    )
                )
            }
        }

        RuleBulletRow(
            subject = "Maths",
            ruleText = PracticePlanCatalog.RULE_MATHS
        )
        RuleBulletRow(
            subject = "Hindi",
            ruleText = PracticePlanCatalog.RULE_HINDI
        )
        RuleBulletRow(
            subject = "Science/SST answers",
            ruleText = PracticePlanCatalog.RULE_SCIENCE_SST
        )
    }
}

@Composable
private fun RuleBulletRow(
    subject: String,
    ruleText: String
) {
    val palette = LocalPT3Palette.current
    val cardBg = if (palette.isDark) Color(0xFF1F1633) else PT3White
    val textColor = if (palette.isDark) PT3White else PT3NearBlack

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(cardBg)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(palette.primaryBlue)
                .padding(horizontal = 9.dp, vertical = 3.dp)
        ) {
            Text(
                text = subject,
                style = MaterialTheme.typography.labelMedium.copy(
                    color = PT3White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 11.sp
                )
            )
        }
        Text(
            text = ruleText,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.SemiBold,
                lineHeight = 19.sp
            ),
            color = textColor,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun MistakeNotebookSectionCard(
    mistakes: List<MistakeNoteItem>,
    selectedFilter: String,
    onSelectFilter: (String) -> Unit,
    onAddMistake: (text: String, subjectTag: String) -> Unit,
    onToggleMistakeResolved: (String) -> Unit,
    onDeleteMistake: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPT3Palette.current
    var mistakeInput by remember { mutableStateOf("") }
    var selectedSubjectTag by remember { mutableStateOf("Maths") }
    val subjectTags = remember { listOf("Maths", "Hindi", "Science", "SST") }

    val filteredMistakes = remember(mistakes, selectedFilter) {
        when (selectedFilter) {
            "OPEN" -> mistakes.filter { !it.isResolved }
            "RESOLVED" -> mistakes.filter { it.isResolved }
            else -> mistakes
        }
    }

    val openCount = mistakes.count { !it.isResolved }
    val resolvedCount = mistakes.count { it.isResolved }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(palette.cardGrey)
            .border(1.dp, palette.borderGrey, RoundedCornerShape(24.dp))
            .padding(20.dp)
            .testTag("mistake_notebook_card"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(palette.primaryBlue),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.EditNote,
                        contentDescription = "Mistake Notebook",
                        tint = PT3White,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column {
                    Text(
                        text = "Mistake Notebook",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 20.sp
                        ),
                        color = palette.ink
                    )
                    Text(
                        text = "Galti pakdo, yahan likho, aur 7 Dec tak re-solve karo!",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.subtleText
                    )
                }
            }

            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(if (openCount == 0 && mistakes.isNotEmpty()) palette.greenSuccess else PT3NearBlack)
                    .padding(horizontal = 11.dp, vertical = 5.dp)
            ) {
                Text(
                    text = if (mistakes.isEmpty()) "0 Notes" else "$resolvedCount/${mistakes.size} Fixed",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = PT3White,
                        fontWeight = FontWeight.ExtraBold
                    )
                )
            }
        }

        // Subject Tag Selector Row
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(subjectTags) { subject ->
                val isSelected = selectedSubjectTag == subject
                val bg by animatePillColor(if (isSelected) palette.ink else palette.background)
                val fg by animatePillColor(if (isSelected) palette.background else palette.ink)
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(bg)
                        .border(1.dp, palette.borderGrey, CircleShape)
                        .pressScaleClick { selectedSubjectTag = subject }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = subject,
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = fg,
                            fontWeight = FontWeight.ExtraBold
                        )
                    )
                }
            }
        }

        // Rounded-Full Free Text Mistake Input Pill + Blue Add Button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .clip(CircleShape)
                .background(palette.background)
                .border(1.dp, palette.borderGrey, CircleShape)
                .padding(start = 16.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart
            ) {
                if (mistakeInput.isEmpty()) {
                    Text(
                        text = "Write $selectedSubjectTag mistake (e.g. forgot ± in root, spelling)...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.mutedText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                BasicTextField(
                    value = mistakeInput,
                    onValueChange = { mistakeInput = it },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = palette.ink),
                    cursorBrush = SolidColor(palette.primaryBlue),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            if (mistakeInput.isNotBlank()) {
                                onAddMistake(mistakeInput.trim(), selectedSubjectTag)
                                mistakeInput = ""
                            }
                        }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("mistake_notebook_input")
                )
            }

            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(palette.primaryBlue)
                    .pressScaleClick {
                        if (mistakeInput.isNotBlank()) {
                            onAddMistake(mistakeInput.trim(), selectedSubjectTag)
                            mistakeInput = ""
                        }
                    }
                    .testTag("mistake_notebook_add_btn"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add Mistake",
                    tint = PT3White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // Filter Pills (All | Open | Re-solved)
        if (mistakes.isNotEmpty()) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    "ALL" to "All (${mistakes.size})",
                    "OPEN" to "To Re-solve ($openCount)",
                    "RESOLVED" to "Re-solved ✓ ($resolvedCount)"
                ).forEach { (key, label) ->
                    val active = selectedFilter == key
                    val bg by animatePillColor(if (active) palette.primaryBlue else palette.background)
                    val fg by animatePillColor(if (active) PT3White else palette.subtleText)
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(bg)
                            .pressScaleClick { onSelectFilter(key) }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = fg,
                                fontWeight = FontWeight.ExtraBold
                            )
                        )
                    }
                }
            }
        }

        // Mistakes List or Friendly Hinglish Empty State
        if (filteredMistakes.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(palette.background)
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (mistakes.isEmpty()) {
                        "Abhi koi mistake note nahi hai — Maths solve karte waqt ya Hindi likhte waqt jo bhi galti pakdo, yahan likh lo! ✨"
                    } else {
                        "Shabash! Is filter me koi pending mistake nahi bachi 🔥"
                    },
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Medium,
                        lineHeight = 20.sp
                    ),
                    color = palette.subtleText
                )
            }
        } else {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                filteredMistakes.forEach { item ->
                    MistakeNoteRow(
                        item = item,
                        onToggleResolved = { onToggleMistakeResolved(item.id) },
                        onDelete = { onDeleteMistake(item.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun MistakeNoteRow(
    item: MistakeNoteItem,
    onToggleResolved: () -> Unit,
    onDelete: () -> Unit
) {
    val palette = LocalPT3Palette.current
    val tickScale = rememberTickPopScale(checked = item.isResolved)
    val checkBg by animatePillColor(if (item.isResolved) palette.greenSuccess else palette.pillGrey)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(palette.background)
            .border(1.dp, palette.borderGrey, RoundedCornerShape(18.dp))
            .pressScaleClick(onClick = onToggleResolved)
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .testTag("mistake_row_${item.id}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .graphicsLayer {
                    scaleX = tickScale
                    scaleY = tickScale
                }
                .clip(CircleShape)
                .background(checkBg)
                .border(
                    width = if (item.isResolved) 0.dp else 1.5.dp,
                    color = if (item.isResolved) Color.Transparent else palette.mutedText,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            if (item.isResolved) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Re-solved",
                    tint = PT3White,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(
                            if (item.subjectTag == "Maths") palette.purpleCard else palette.yellowCard
                        )
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = item.subjectTag,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = PT3NearBlack,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 10.sp
                        )
                    )
                }
                Text(
                    text = if (item.isResolved) "Re-solved ✓" else "Tap when re-solved",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = if (item.isResolved) palette.greenSuccess else palette.mutedText
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = item.text,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    textDecoration = if (item.isResolved) TextDecoration.LineThrough else TextDecoration.None
                ),
                color = if (item.isResolved) palette.mutedText else palette.ink
            )
        }

        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(palette.pillGrey)
                .pressScaleClick(onClick = onDelete)
                .testTag("mistake_delete_${item.id}"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.DeleteOutline,
                contentDescription = "Delete mistake",
                tint = palette.subtleText,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun PracticeDayCard(
    day: PracticeDaySpec,
    isToday: Boolean,
    isDayDone: Boolean,
    isItemTicked: (String) -> Boolean,
    onToggleItem: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPT3Palette.current
    val dayDoneBadgeScale = rememberTickPopScale(checked = isDayDone)

    when (day.kind) {
        PracticeDayKind.EXAM_STATUS_ONLY -> {
            // Exam Day Status Card — NEVER tickable
            val isPreBoards = day.id == "day_2026_12_10_15"
            val cardBg = if (isPreBoards) palette.purpleCard else palette.yellowCard
            val textColor = if (palette.isDark) PT3White else PT3NearBlack

            Column(
                modifier = modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(cardBg)
                    .border(
                        width = if (isToday) 2.dp else 1.dp,
                        color = if (isToday) palette.primaryBlue else palette.borderGrey,
                        shape = RoundedCornerShape(24.dp)
                    )
                    .padding(18.dp)
                    .testTag("practice_exam_status_${day.id}"),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(PT3NearBlack)
                                .padding(horizontal = 11.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = "${day.dateLabel} • ${day.dayOfWeekLabel}",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = PT3White,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            )
                        }
                        if (isToday) {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(palette.primaryBlue)
                                    .padding(horizontal = 9.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "TODAY",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = PT3White,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                )
                            }
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(PT3NearBlack.copy(alpha = 0.12f))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.EventBusy,
                            contentDescription = "Exam Mode",
                            tint = textColor,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "EXAM STATUS ONLY",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = textColor,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 10.sp
                            )
                        )
                    }
                }

                Text(
                    text = day.statusTitle,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 17.sp
                    ),
                    color = textColor
                )

                Text(
                    text = day.encouragingLine,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = textColor.copy(alpha = 0.82f)
                )
            }
        }

        PracticeDayKind.SPEED_RUN_SINGLE,
        PracticeDayKind.NORMAL_DUAL -> {
            val isSpeedRun = day.kind == PracticeDayKind.SPEED_RUN_SINGLE
            val borderColor = when {
                isDayDone -> palette.greenSuccess
                isToday -> palette.primaryBlue
                isSpeedRun -> palette.primaryBlue
                else -> palette.borderGrey
            }
            val borderWidth = if (isToday || isDayDone || isSpeedRun) 1.5.dp else 1.dp

            Column(
                modifier = modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(palette.cardGrey)
                    .border(borderWidth, borderColor, RoundedCornerShape(24.dp))
                    .padding(18.dp)
                    .testTag("practice_day_card_${day.id}"),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Top Row: Date Pill + Today/SpeedRun Badge + Day Done Status
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(palette.ink)
                                .padding(horizontal = 12.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = "${day.dateLabel} ${day.dayOfWeekLabel}",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = palette.background,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            )
                        }

                        if (isToday) {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(palette.primaryBlue)
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "AAJ KA TARGET",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = PT3White,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 10.sp
                                    )
                                )
                            }
                        } else if (isSpeedRun) {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(palette.yellowCard)
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "3-HR SPEED RUN ⚡",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = PT3NearBlack,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 10.sp
                                    )
                                )
                            }
                        }
                    }

                    // Day completion pill with bounce scale
                    val doneItemsCount = day.items.count { isItemTicked(it.id) }
                    Box(
                        modifier = Modifier
                            .graphicsLayer {
                                scaleX = dayDoneBadgeScale
                                scaleY = dayDoneBadgeScale
                            }
                            .clip(CircleShape)
                            .background(if (isDayDone) palette.greenSuccess else palette.pillGrey)
                            .padding(horizontal = 11.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (isDayDone) "DIN DONE 🔥" else "$doneItemsCount/${day.items.size} Done",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (isDayDone) PT3White else palette.ink,
                                fontWeight = FontWeight.ExtraBold
                            )
                        )
                    }
                }

                // Encouraging Hinglish Day Line
                Text(
                    text = day.encouragingLine,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = palette.subtleText
                )

                // Tickable Items (2 items on normal days, 1 big item on 6 Dec)
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    day.items.forEach { itemSpec ->
                        PracticeTickItemRow(
                            item = itemSpec,
                            isTicked = isItemTicked(itemSpec.id),
                            isBigSpeedRun = isSpeedRun,
                            onToggle = { onToggleItem(itemSpec.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PracticeTickItemRow(
    item: PracticeTickItemSpec,
    isTicked: Boolean,
    isBigSpeedRun: Boolean = false,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPT3Palette.current
    val tickScale = rememberTickPopScale(checked = isTicked)
    val checkBg by animatePillColor(if (isTicked) palette.primaryBlue else palette.pillGrey)
    val rowBg = when {
        isBigSpeedRun && !isTicked -> palette.yellowCard.copy(alpha = if (palette.isDark) 0.25f else 0.55f)
        else -> palette.background
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(rowBg)
            .border(
                width = 1.dp,
                color = if (isTicked) palette.primaryBlue.copy(alpha = 0.45f) else palette.borderGrey,
                shape = RoundedCornerShape(18.dp)
            )
            .pressScaleClick(onClick = onToggle)
            .padding(horizontal = 14.dp, vertical = if (isBigSpeedRun) 15.dp else 12.dp)
            .testTag("practice_tick_${item.id}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Bouncy Spring Checkbox Circle
        Box(
            modifier = Modifier
                .size(if (isBigSpeedRun) 32.dp else 28.dp)
                .graphicsLayer {
                    scaleX = tickScale
                    scaleY = tickScale
                }
                .clip(CircleShape)
                .background(checkBg)
                .border(
                    width = if (isTicked) 0.dp else 1.5.dp,
                    color = if (isTicked) Color.Transparent else palette.mutedText,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            if (isTicked) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Ticked",
                    tint = PT3White,
                    modifier = Modifier.size(if (isBigSpeedRun) 18.dp else 16.dp)
                )
            }
        }

        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val badgeBg = if (item.isMaths) palette.purpleCard else palette.yellowCard
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(badgeBg)
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = item.badgeLabel,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = PT3NearBlack,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 10.sp
                        )
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        imageVector = if (item.isMaths) Icons.Default.Timer else Icons.Default.MenuBook,
                        contentDescription = null,
                        tint = palette.subtleText,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = item.durationBadge,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        ),
                        color = palette.subtleText
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = item.title,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = if (isBigSpeedRun) FontWeight.ExtraBold else FontWeight.Bold,
                    fontSize = if (isBigSpeedRun) 15.sp else 14.sp,
                    textDecoration = if (isTicked) TextDecoration.LineThrough else TextDecoration.None
                ),
                color = if (isTicked) palette.mutedText else palette.ink
            )
        }
    }
}
