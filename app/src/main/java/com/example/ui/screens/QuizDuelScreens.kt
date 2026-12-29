package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.QuizAttemptEntity
import com.example.data.QuizQuestion
import com.example.data.ScientificCatalog
import com.example.i18n.SamStrings
import com.example.ui.components.CosmicButton
import com.example.ui.components.CosmicCard
import com.example.ui.components.CosmicTextField
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.theme.CosmicBorder
import com.example.ui.theme.CosmicNavy
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.CyanSecondary
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.NebulaViolet
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.StarlightMuted
import com.example.ui.theme.StarlightSlate
import com.example.ui.theme.StarlightWhite
import kotlinx.coroutines.delay

@Composable
fun QuizArenaScreen(
    isTamil: Boolean,
    attempts: List<QuizAttemptEntity>,
    onFinishAttempt: (category: String, difficulty: String, score: Int, total: Int, elapsedSeconds: Int) -> Unit
) {
    val categories = listOf("All", "Astronomy", "Mathematics", "Physics")
    val difficulties = listOf("All", "Easy", "Medium", "Hard")

    var selectedCategory by remember { mutableStateOf("All") }
    var selectedDifficulty by remember { mutableStateOf("All") }
    var stage by remember { mutableStateOf("SETUP") } // SETUP, PLAYING, DONE
    var activeQuestions by remember { mutableStateOf<List<QuizQuestion>>(emptyList()) }
    var currentIndex by remember { mutableIntStateOf(0) }
    var selectedOption by remember { mutableStateOf<Int?>(null) }
    var score by remember { mutableIntStateOf(0) }
    var timeLeft by remember { mutableIntStateOf(25) }
    var totalElapsed by remember { mutableIntStateOf(0) }

    LaunchedEffect(stage, currentIndex, selectedOption) {
        if (stage == "PLAYING" && selectedOption == null) {
            timeLeft = 25
            while (timeLeft > 0) {
                delay(1000)
                timeLeft -= 1
                totalElapsed += 1
            }
            if (selectedOption == null) {
                selectedOption = -1 // timeout
            }
        }
    }

    fun startQuiz() {
        val pool = ScientificCatalog.quizBank.filter { q ->
            (selectedCategory == "All" || q.category == selectedCategory) &&
                (selectedDifficulty == "All" || q.difficulty == selectedDifficulty)
        }
        activeQuestions = if (pool.isNotEmpty()) pool.shuffled() else ScientificCatalog.quizBank.shuffled()
        currentIndex = 0
        score = 0
        selectedOption = null
        totalElapsed = 0
        stage = "PLAYING"
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader(
                title = SamStrings.get("nav_quiz", isTamil),
                subtitle = SamStrings.get("full_form", isTamil),
                icon = Icons.Rounded.Quiz
            )
        }

        when (stage) {
            "SETUP" -> {
                item {
                    CosmicCard(highlighted = true) {
                        Text(SamStrings.get("category", isTamil), style = MaterialTheme.typography.titleMedium, color = CyanPrimary)
                        Spacer(Modifier.height(6.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(categories) { c ->
                                FilterChip(
                                    selected = selectedCategory == c,
                                    onClick = { selectedCategory = c },
                                    label = { Text(if (c == "All") SamStrings.get("all", isTamil) else c) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = CyanPrimary.copy(alpha = 0.22f),
                                        selectedLabelColor = CyanPrimary,
                                        labelColor = StarlightSlate
                                    )
                                )
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Text(SamStrings.get("difficulty", isTamil), style = MaterialTheme.typography.titleMedium, color = CyanSecondary)
                        Spacer(Modifier.height(6.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(difficulties) { d ->
                                FilterChip(
                                    selected = selectedDifficulty == d,
                                    onClick = { selectedDifficulty = d },
                                    label = { Text(if (d == "All") SamStrings.get("all", isTamil) else d) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = NebulaViolet.copy(alpha = 0.22f),
                                        selectedLabelColor = NebulaViolet,
                                        labelColor = StarlightSlate
                                    )
                                )
                            }
                        }
                        Spacer(Modifier.height(16.dp))
                        CosmicButton(
                            text = SamStrings.get("start_quiz", isTamil),
                            onClick = { startQuiz() },
                            icon = Icons.Rounded.PlayArrow,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("start_quiz_btn")
                        )
                    }
                }

                item {
                    SectionHeader(title = SamStrings.get("score_history", isTamil), icon = Icons.Rounded.History)
                }
                if (attempts.isEmpty()) {
                    item {
                        CosmicCard {
                            Text(
                                text = if (isTamil) "இதுவரை பதிவுகள் இல்லை." else "No quiz attempts recorded yet.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = StarlightMuted
                            )
                        }
                    }
                } else {
                    items(attempts.take(10)) { att ->
                        CosmicCard(glowAccent = CyanSecondary) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("${att.category} • ${att.difficulty}", style = MaterialTheme.typography.titleMedium, color = StarlightWhite)
                                    Text("${att.memberName} • ${att.elapsedSeconds}s", style = MaterialTheme.typography.labelSmall, color = StarlightMuted)
                                }
                                StatusBadge(text = "${att.score}/${att.totalQuestions}", color = EmeraldVerified)
                            }
                        }
                    }
                }
            }

            "PLAYING" -> {
                val q = activeQuestions.getOrNull(currentIndex)
                if (q != null) {
                    item {
                        CosmicCard(highlighted = true) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                StatusBadge(text = "${currentIndex + 1} / ${activeQuestions.size} • ${q.category}", color = CyanPrimary)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Timer, contentDescription = null, tint = if (timeLeft <= 7) CrimsonAlert else SolarAmber)
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = "${timeLeft}s",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (timeLeft <= 7) CrimsonAlert else SolarAmber
                                    )
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = { timeLeft / 25f },
                                modifier = Modifier.fillMaxWidth(),
                                color = if (timeLeft <= 7) CrimsonAlert else CyanPrimary,
                                trackColor = CosmicBorder
                            )
                            Spacer(Modifier.height(14.dp))
                            Text(
                                text = if (isTamil) q.promptTa else q.promptEn,
                                style = MaterialTheme.typography.titleLarge,
                                color = StarlightWhite
                            )
                            Spacer(Modifier.height(14.dp))
                            val options = if (isTamil) q.optionsTa else q.optionsEn
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                options.forEachIndexed { idx, opt ->
                                    val answered = selectedOption != null
                                    val isCorrect = idx == q.correctIndex
                                    val isPicked = idx == selectedOption
                                    val borderColor = when {
                                        !answered -> CosmicBorder
                                        isCorrect -> EmeraldVerified
                                        isPicked && !isCorrect -> CrimsonAlert
                                        else -> CosmicBorder.copy(alpha = 0.5f)
                                    }
                                    val bgColor = when {
                                        !answered -> CosmicNavy
                                        isCorrect -> EmeraldVerified.copy(alpha = 0.16f)
                                        isPicked && !isCorrect -> CrimsonAlert.copy(alpha = 0.16f)
                                        else -> CosmicNavy.copy(alpha = 0.5f)
                                    }
                                    Surface(
                                        color = bgColor,
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(1.dp, borderColor),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable(enabled = !answered) {
                                                selectedOption = idx
                                                if (idx == q.correctIndex) score += 1
                                            }
                                            .testTag("quiz_option_$idx")
                                    ) {
                                        Text(
                                            text = opt,
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = StarlightWhite,
                                            modifier = Modifier.padding(14.dp)
                                        )
                                    }
                                }
                            }

                            if (selectedOption != null) {
                                Spacer(Modifier.height(14.dp))
                                Surface(
                                    color = CyanPrimary.copy(alpha = 0.10f),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, CyanPrimary.copy(alpha = 0.35f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = if (isTamil) q.explanationTa else q.explanationEn,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = StarlightSlate,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                                Spacer(Modifier.height(14.dp))
                                val isLast = currentIndex == activeQuestions.lastIndex
                                CosmicButton(
                                    text = SamStrings.get(if (isLast) "finish_quiz" else "next_question", isTamil),
                                    onClick = {
                                        if (isLast) {
                                            onFinishAttempt(
                                                selectedCategory,
                                                selectedDifficulty,
                                                score,
                                                activeQuestions.size,
                                                totalElapsed
                                            )
                                            stage = "DONE"
                                        } else {
                                            currentIndex += 1
                                            selectedOption = null
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            }

            "DONE" -> {
                item {
                    CosmicCard(highlighted = true, glowAccent = EmeraldVerified) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = SolarAmber, modifier = Modifier.padding(8.dp))
                            Text(
                                text = "$score / ${activeQuestions.size}",
                                style = MaterialTheme.typography.displayLarge,
                                color = EmeraldVerified
                            )
                            Text(
                                text = "${selectedCategory} • ${selectedDifficulty} • ${totalElapsed}s",
                                style = MaterialTheme.typography.bodyMedium,
                                color = StarlightSlate
                            )
                            Spacer(Modifier.height(16.dp))
                            CosmicButton(
                                text = SamStrings.get("rematch", isTamil),
                                onClick = { stage = "SETUP" },
                                icon = Icons.Rounded.Replay
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DuelScreen(isTamil: Boolean) {
    var p1Name by remember { mutableStateOf("Explorer A") }
    var p2Name by remember { mutableStateOf("Explorer B") }
    var p1Score by remember { mutableIntStateOf(0) }
    var p2Score by remember { mutableIntStateOf(0) }
    var stage by remember { mutableStateOf("SETUP") } // SETUP, PLAY, END
    var duelQuestions by remember { mutableStateOf<List<QuizQuestion>>(emptyList()) }
    var index by remember { mutableIntStateOf(0) }
    var picked by remember { mutableStateOf<Int?>(null) }

    fun launchDuel() {
        duelQuestions = ScientificCatalog.quizBank.shuffled().take(8)
        p1Score = 0
        p2Score = 0
        index = 0
        picked = null
        stage = "PLAY"
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader(
                title = SamStrings.get("nav_duel", isTamil),
                subtitle = if (isTamil) "1v1 நேரடி அறிவியல் & கணித போட்டி" else "Head-to-head 1v1 Science & Math Challenge",
                icon = Icons.Rounded.SportsEsports
            )
        }

        when (stage) {
            "SETUP" -> {
                item {
                    CosmicCard(highlighted = true) {
                        CosmicTextField(
                            value = p1Name,
                            onValueChange = { p1Name = it },
                            label = SamStrings.get("player_one", isTamil)
                        )
                        Spacer(Modifier.height(10.dp))
                        CosmicTextField(
                            value = p2Name,
                            onValueChange = { p2Name = it },
                            label = SamStrings.get("player_two", isTamil)
                        )
                        Spacer(Modifier.height(16.dp))
                        CosmicButton(
                            text = SamStrings.get("start_duel", isTamil),
                            onClick = { launchDuel() },
                            icon = Icons.Rounded.SportsEsports,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("start_duel_btn")
                        )
                    }
                }
            }

            "PLAY" -> {
                val isP1Turn = index % 2 == 0
                val currentPlayer = if (isP1Turn) p1Name.ifBlank { "Player 1" } else p2Name.ifBlank { "Player 2" }
                val q = duelQuestions[index]

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CosmicCard(
                            modifier = Modifier.weight(1f),
                            highlighted = isP1Turn,
                            glowAccent = CyanPrimary
                        ) {
                            Text(p1Name.ifBlank { "P1" }, style = MaterialTheme.typography.labelLarge, color = CyanPrimary)
                            Text(p1Score.toString(), style = MaterialTheme.typography.displayMedium, color = StarlightWhite)
                        }
                        CosmicCard(
                            modifier = Modifier.weight(1f),
                            highlighted = !isP1Turn,
                            glowAccent = NebulaViolet
                        ) {
                            Text(p2Name.ifBlank { "P2" }, style = MaterialTheme.typography.labelLarge, color = NebulaViolet)
                            Text(p2Score.toString(), style = MaterialTheme.typography.displayMedium, color = StarlightWhite)
                        }
                    }
                }

                item {
                    CosmicCard(highlighted = true, glowAccent = if (isP1Turn) CyanPrimary else NebulaViolet) {
                        StatusBadge(
                            text = "${SamStrings.get("turn_label", isTamil)}: $currentPlayer (${index + 1}/${duelQuestions.size})",
                            color = if (isP1Turn) CyanPrimary else NebulaViolet
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = if (isTamil) q.promptTa else q.promptEn,
                            style = MaterialTheme.typography.titleLarge,
                            color = StarlightWhite
                        )
                        Spacer(Modifier.height(12.dp))
                        val opts = if (isTamil) q.optionsTa else q.optionsEn
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            opts.forEachIndexed { i, opt ->
                                val answered = picked != null
                                val isCorrect = i == q.correctIndex
                                val bg = when {
                                    !answered -> CosmicNavy
                                    isCorrect -> EmeraldVerified.copy(alpha = 0.2f)
                                    picked == i && !isCorrect -> CrimsonAlert.copy(alpha = 0.2f)
                                    else -> CosmicNavy.copy(alpha = 0.5f)
                                }
                                Surface(
                                    color = bg,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, if (answered && isCorrect) EmeraldVerified else CosmicBorder),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable(enabled = !answered) {
                                            picked = i
                                            if (isCorrect) {
                                                if (isP1Turn) p1Score += 1 else p2Score += 1
                                            }
                                        }
                                ) {
                                    Text(opt, color = StarlightWhite, modifier = Modifier.padding(14.dp))
                                }
                            }
                        }

                        if (picked != null) {
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = if (isTamil) q.explanationTa else q.explanationEn,
                                style = MaterialTheme.typography.bodySmall,
                                color = StarlightSlate
                            )
                            Spacer(Modifier.height(12.dp))
                            CosmicButton(
                                text = SamStrings.get(if (index == duelQuestions.lastIndex) "finish_quiz" else "next_question", isTamil),
                                onClick = {
                                    if (index == duelQuestions.lastIndex) stage = "END"
                                    else {
                                        index += 1
                                        picked = null
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            "END" -> {
                val winnerText = when {
                    p1Score > p2Score -> "${SamStrings.get("winner_label", isTamil)}: ${p1Name.ifBlank { "Player 1" }}"
                    p2Score > p1Score -> "${SamStrings.get("winner_label", isTamil)}: ${p2Name.ifBlank { "Player 2" }}"
                    else -> SamStrings.get("tie_label", isTamil)
                }
                item {
                    CosmicCard(highlighted = true, glowAccent = SolarAmber) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(winnerText, style = MaterialTheme.typography.headlineLarge, color = SolarAmber, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(10.dp))
                            Text("${p1Name.ifBlank { "P1" }}: $p1Score  vs  ${p2Name.ifBlank { "P2" }}: $p2Score", style = MaterialTheme.typography.titleLarge, color = StarlightWhite)
                            Spacer(Modifier.height(16.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                CosmicButton(
                                    text = SamStrings.get("rematch", isTamil),
                                    onClick = { launchDuel() },
                                    icon = Icons.Rounded.Replay
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
