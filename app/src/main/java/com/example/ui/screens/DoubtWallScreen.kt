package com.example.ui.screens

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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.DoubtAnswerEntity
import com.example.data.DoubtEntity
import com.example.i18n.SamStrings
import com.example.ui.components.CosmicButton
import com.example.ui.components.CosmicCard
import com.example.ui.components.CosmicTextField
import com.example.ui.components.EmptyStateView
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.theme.CosmicBorder
import com.example.ui.theme.CosmicNavy
import com.example.ui.theme.CosmicVoid
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.CyanSecondary
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.StarlightMuted
import com.example.ui.theme.StarlightSlate
import com.example.ui.theme.StarlightWhite

@Composable
fun DoubtWallScreen(
    isTamil: Boolean,
    isAdmin: Boolean,
    doubts: List<DoubtEntity>,
    answers: List<DoubtAnswerEntity>,
    onPostDoubt: (subject: String, question: String, onSuccess: () -> Unit) -> Unit,
    onUpvote: (Int) -> Unit,
    onPostAnswer: (doubtId: Int, text: String, onSuccess: () -> Unit) -> Unit,
    onToggleVerify: (answerId: Int, verified: Boolean) -> Unit
) {
    val subjects = listOf("All", "Astronomy", "Physics", "Mathematics", "Chemistry", "Biology", "Space Science")
    var filter by remember { mutableStateOf("All") }
    var search by remember { mutableStateOf("") }
    var showAskDialog by remember { mutableStateOf(false) }
    var activeReplyDoubtId by remember { mutableStateOf<Int?>(null) }

    val filtered = remember(doubts, filter, search) {
        doubts.filter { d ->
            (filter == "All" || d.subject == filter) &&
                (search.isBlank() || d.questionText.contains(search, ignoreCase = true) ||
                    d.authorName.contains(search, ignoreCase = true))
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader(
                title = SamStrings.get("nav_doubts", isTamil),
                subtitle = if (isTamil) "மாணவர் கேள்வி-பதில் தளம்" else "Peer Q&A scientific learning wall",
                icon = Icons.Rounded.Forum
            )
            Spacer(Modifier.height(8.dp))
            CosmicButton(
                text = SamStrings.get("ask_question", isTamil),
                onClick = { showAskDialog = true },
                icon = Icons.Rounded.Add,
                modifier = Modifier.testTag("ask_doubt_btn")
            )
        }

        item {
            CosmicTextField(
                value = search,
                onValueChange = { search = it },
                label = SamStrings.get("search_placeholder", isTamil),
                leadingIcon = Icons.Rounded.Search
            )
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(subjects) { s ->
                    FilterChip(
                        selected = filter == s,
                        onClick = { filter = s },
                        label = { Text(if (s == "All") SamStrings.get("all", isTamil) else s) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CyanPrimary.copy(alpha = 0.2f),
                            selectedLabelColor = CyanPrimary,
                            labelColor = StarlightSlate
                        )
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                EmptyStateView(
                    icon = Icons.Rounded.Forum,
                    message = SamStrings.get("no_doubts", isTamil)
                )
            }
        } else {
            items(filtered, key = { it.id }) { doubt ->
                val doubtAnswers = answers.filter { it.doubtId == doubt.id }
                CosmicCard(glowAccent = CyanSecondary) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusBadge(text = doubt.subject, color = CyanSecondary)
                        Surface(
                            color = SolarAmber.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, SolarAmber.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .height(48.dp)
                                .clickable { onUpvote(doubt.id) }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.Star, contentDescription = "Upvote", tint = SolarAmber, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("${doubt.stars}", style = MaterialTheme.typography.labelLarge, color = SolarAmber)
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = doubt.questionText,
                        style = MaterialTheme.typography.titleMedium,
                        color = StarlightWhite
                    )
                    Text(
                        text = "— ${doubt.authorName}",
                        style = MaterialTheme.typography.labelSmall,
                        color = StarlightMuted
                    )

                    Spacer(Modifier.height(10.dp))
                    HorizontalDivider(color = CosmicBorder)
                    Spacer(Modifier.height(8.dp))

                    Text(
                        text = "${SamStrings.get("answers_label", isTamil)} (${doubtAnswers.size})",
                        style = MaterialTheme.typography.labelMedium,
                        color = CyanPrimary
                    )
                    if (doubtAnswers.isEmpty()) {
                        Text(
                            text = SamStrings.get("no_answers", isTamil),
                            style = MaterialTheme.typography.bodySmall,
                            color = StarlightMuted
                        )
                    } else {
                        Spacer(Modifier.height(6.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            doubtAnswers.forEach { ans ->
                                Surface(
                                    color = CosmicVoid.copy(alpha = 0.65f),
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(
                                        1.dp,
                                        if (ans.isVerified) EmeraldVerified.copy(alpha = 0.5f) else CosmicBorder
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "${ans.authorName} (${ans.authorRole})",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = CyanSecondary
                                            )
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                if (ans.isVerified) {
                                                    StatusBadge(text = SamStrings.get("verified", isTamil), color = EmeraldVerified)
                                                }
                                                if (isAdmin) {
                                                    IconButton(onClick = { onToggleVerify(ans.id, !ans.isVerified) }) {
                                                        Icon(
                                                            Icons.Rounded.Verified,
                                                            contentDescription = SamStrings.get("verify", isTamil),
                                                            tint = if (ans.isVerified) EmeraldVerified else StarlightMuted,
                                                            modifier = Modifier.size(20.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                        Spacer(Modifier.height(4.dp))
                                        Text(ans.answerText, style = MaterialTheme.typography.bodySmall, color = StarlightSlate)
                                    }
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    TextButton(onClick = { activeReplyDoubtId = doubt.id }) {
                        Text(SamStrings.get("post_answer", isTamil), color = CyanPrimary)
                    }
                }
            }
        }
    }

    if (showAskDialog) {
        var subject by remember { mutableStateOf("Astronomy") }
        var question by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAskDialog = false },
            containerColor = CosmicNavy,
            titleContentColor = CyanPrimary,
            title = { Text(SamStrings.get("ask_question", isTamil)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(subjects.drop(1)) { s ->
                            FilterChip(selected = subject == s, onClick = { subject = s }, label = { Text(s) })
                        }
                    }
                    CosmicTextField(
                        value = question,
                        onValueChange = { question = it },
                        label = SamStrings.get("ask_question", isTamil),
                        singleLine = false,
                        minLines = 3
                    )
                }
            },
            confirmButton = {
                CosmicButton(
                    text = SamStrings.get("submit", isTamil),
                    onClick = {
                        onPostDoubt(subject, question) { showAskDialog = false }
                    }
                )
            },
            dismissButton = {
                TextButton(onClick = { showAskDialog = false }) {
                    Text(SamStrings.get("cancel", isTamil), color = StarlightMuted)
                }
            }
        )
    }

    activeReplyDoubtId?.let { dId ->
        var answerText by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { activeReplyDoubtId = null },
            containerColor = CosmicNavy,
            titleContentColor = CyanPrimary,
            title = { Text(SamStrings.get("post_answer", isTamil)) },
            text = {
                CosmicTextField(
                    value = answerText,
                    onValueChange = { answerText = it },
                    label = SamStrings.get("answers_label", isTamil),
                    singleLine = false,
                    minLines = 3
                )
            },
            confirmButton = {
                CosmicButton(
                    text = SamStrings.get("submit", isTamil),
                    onClick = {
                        onPostAnswer(dId, answerText) { activeReplyDoubtId = null }
                    }
                )
            },
            dismissButton = {
                TextButton(onClick = { activeReplyDoubtId = null }) {
                    Text(SamStrings.get("cancel", isTamil), color = StarlightMuted)
                }
            }
        )
    }
}
