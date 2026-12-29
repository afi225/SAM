package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.FactCheck
import androidx.compose.material.icons.rounded.Flip
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.MythBusterEntity
import com.example.i18n.SamStrings
import com.example.ui.components.CosmicButton
import com.example.ui.components.CosmicCard
import com.example.ui.components.CosmicTextField
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.theme.CosmicNavy
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.CyanSecondary
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.StarlightMuted
import com.example.ui.theme.StarlightSlate
import com.example.ui.theme.StarlightWhite

@Composable
fun MythBustersScreen(
    isTamil: Boolean,
    allMyths: List<MythBusterEntity>,
    onSubmitMyth: (
        category: String,
        mythEn: String,
        mythTa: String,
        factEn: String,
        factTa: String,
        explanationEn: String,
        explanationTa: String,
        reference: String,
        onSuccess: () -> Unit
    ) -> Unit
) {
    var categoryFilter by remember { mutableStateOf("All") }
    var showSubmitDialog by remember { mutableStateOf(false) }
    val revealedMap = remember { mutableStateMapOf<Int, Boolean>() }

    val approved = remember(allMyths, categoryFilter) {
        allMyths.filter { it.status == "APPROVED" && (categoryFilter == "All" || it.category == categoryFilter) }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader(
                title = SamStrings.get("nav_myths", isTamil),
                subtitle = if (isTamil) "அறிவியல் மற்றும் கணித உண்மைகள்" else "Interactive bilingual science & math flip cards",
                icon = Icons.Rounded.FactCheck
            )
            Spacer(Modifier.height(8.dp))
            CosmicButton(
                text = SamStrings.get("submit_myth", isTamil),
                onClick = { showSubmitDialog = true },
                icon = Icons.Rounded.Add,
                modifier = Modifier.testTag("submit_myth_btn")
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf("All", "Astronomy", "Physics", "Mathematics")) { cat ->
                    FilterChip(
                        selected = categoryFilter == cat,
                        onClick = { categoryFilter = cat },
                        label = { Text(if (cat == "All") SamStrings.get("all", isTamil) else cat) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CyanPrimary.copy(alpha = 0.2f),
                            selectedLabelColor = CyanPrimary,
                            labelColor = StarlightSlate
                        )
                    )
                }
            }
        }

        items(approved, key = { it.id }) { item ->
            val revealed = revealedMap[item.id] == true
            CosmicCard(
                highlighted = revealed,
                glowAccent = if (revealed) EmeraldVerified else CrimsonAlert
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusBadge(text = item.category, color = CyanSecondary)
                    StatusBadge(
                        text = SamStrings.get(if (revealed) "scientific_truth" else "popular_myth", isTamil),
                        color = if (revealed) EmeraldVerified else CrimsonAlert
                    )
                }
                Spacer(Modifier.height(12.dp))
                AnimatedContent(targetState = revealed, label = "mythFlip") { showFact ->
                    if (!showFact) {
                        Column {
                            Text(
                                text = "“${if (isTamil) item.mythTa else item.mythEn}”",
                                style = MaterialTheme.typography.titleLarge,
                                color = StarlightWhite
                            )
                        }
                    } else {
                        Column {
                            Text(
                                text = if (isTamil) item.factTa else item.factEn,
                                style = MaterialTheme.typography.titleMedium,
                                color = EmeraldVerified,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = if (isTamil) item.explanationTa else item.explanationEn,
                                style = MaterialTheme.typography.bodyMedium,
                                color = StarlightSlate
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "${SamStrings.get("reference_label", isTamil)}: ${item.reference}",
                                style = MaterialTheme.typography.labelSmall,
                                color = SolarAmber
                            )
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                OutlinedButton(
                    onClick = { revealedMap[item.id] = !revealed },
                    border = BorderStroke(1.dp, if (revealed) CyanSecondary else EmeraldVerified),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(48.dp)
                ) {
                    androidx.compose.material3.Icon(
                        Icons.Rounded.Flip,
                        contentDescription = null,
                        tint = if (revealed) CyanSecondary else EmeraldVerified
                    )
                    Spacer(Modifier.padding(4.dp))
                    Text(
                        text = SamStrings.get(if (revealed) "hide_fact" else "reveal_fact", isTamil),
                        color = if (revealed) CyanSecondary else EmeraldVerified
                    )
                }
            }
        }
    }

    if (showSubmitDialog) {
        var category by remember { mutableStateOf("Astronomy") }
        var mythEn by remember { mutableStateOf("") }
        var mythTa by remember { mutableStateOf("") }
        var factEn by remember { mutableStateOf("") }
        var factTa by remember { mutableStateOf("") }
        var explanationEn by remember { mutableStateOf("") }
        var reference by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showSubmitDialog = false },
            containerColor = CosmicNavy,
            titleContentColor = CyanPrimary,
            title = { Text(SamStrings.get("submit_myth", isTamil)) },
            text = {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(listOf("Astronomy", "Physics", "Mathematics")) { c ->
                                FilterChip(
                                    selected = category == c,
                                    onClick = { category = c },
                                    label = { Text(c) }
                                )
                            }
                        }
                    }
                    item { CosmicTextField(mythEn, { mythEn = it }, "Misconception (English)", singleLine = false, minLines = 2) }
                    item { CosmicTextField(mythTa, { mythTa = it }, "Misconception (Tamil, optional)", singleLine = false, minLines = 2) }
                    item { CosmicTextField(factEn, { factEn = it }, "Scientific Correction (English)", singleLine = false, minLines = 2) }
                    item { CosmicTextField(factTa, { factTa = it }, "Scientific Correction (Tamil, optional)", singleLine = false, minLines = 2) }
                    item { CosmicTextField(explanationEn, { explanationEn = it }, "Explanation / Proof", singleLine = false, minLines = 2) }
                    item { CosmicTextField(reference, { reference = it }, "Source / Reference") }
                }
            },
            confirmButton = {
                CosmicButton(
                    text = SamStrings.get("submit", isTamil),
                    onClick = {
                        onSubmitMyth(category, mythEn, mythTa, factEn, factTa, explanationEn, explanationEn, reference) {
                            showSubmitDialog = false
                        }
                    }
                )
            },
            dismissButton = {
                TextButton(onClick = { showSubmitDialog = false }) {
                    Text(SamStrings.get("cancel", isTamil), color = StarlightMuted)
                }
            }
        )
    }
}
