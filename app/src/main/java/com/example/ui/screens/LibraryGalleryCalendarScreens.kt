package com.example.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.EventEntity
import com.example.data.ProjectEntity
import com.example.data.ScientificCatalog
import com.example.i18n.SamStrings
import com.example.ui.components.CosmicButton
import com.example.ui.components.CosmicCard
import com.example.ui.components.CosmicTextField
import com.example.ui.components.EmptyStateView
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.theme.CosmicNavy
import com.example.ui.theme.CosmicVoid
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.CyanSecondary
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.NebulaViolet
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.StarlightMuted
import com.example.ui.theme.StarlightSlate
import com.example.ui.theme.StarlightWhite

@Composable
fun TheoryLibraryScreen(isTamil: Boolean) {
    val cats = listOf("All", "Physics", "Chemistry", "Mathematics", "Astronomy", "Space Science", "Research Methodology")
    var selectedCat by remember { mutableStateOf("All") }
    var search by remember { mutableStateOf("") }

    val filtered = remember(selectedCat, search) {
        ScientificCatalog.theoryLibrary.filter { entry ->
            (selectedCat == "All" || entry.category == selectedCat) &&
                (search.isBlank() || entry.titleEn.contains(search, true) ||
                    entry.titleTa.contains(search, true) ||
                    entry.formula.contains(search, true))
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader(
                title = SamStrings.get("nav_library", isTamil),
                subtitle = SamStrings.get("full_form", isTamil),
                icon = Icons.Rounded.MenuBook
            )
            Spacer(Modifier.height(8.dp))
            CosmicTextField(
                value = search,
                onValueChange = { search = it },
                label = SamStrings.get("search_placeholder", isTamil),
                leadingIcon = Icons.Rounded.Search
            )
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(cats) { c ->
                    FilterChip(
                        selected = selectedCat == c,
                        onClick = { selectedCat = c },
                        label = { Text(if (c == "All") SamStrings.get("all", isTamil) else c) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CyanPrimary.copy(alpha = 0.2f),
                            selectedLabelColor = CyanPrimary,
                            labelColor = StarlightSlate
                        )
                    )
                }
            }
        }

        items(filtered, key = { it.id }) { t ->
            CosmicCard(glowAccent = CyanSecondary) {
                StatusBadge(text = t.category, color = CyanSecondary)
                Spacer(Modifier.height(8.dp))
                Text(if (isTamil) t.titleTa else t.titleEn, style = MaterialTheme.typography.titleLarge, color = StarlightWhite)
                Spacer(Modifier.height(8.dp))
                Surface(
                    color = CosmicVoid.copy(alpha = 0.8f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, CyanPrimary.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = t.formula,
                        style = MaterialTheme.typography.titleMedium.copy(fontFamily = FontFamily.Monospace),
                        color = CyanPrimary,
                        modifier = Modifier.padding(12.dp)
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(if (isTamil) t.summaryTa else t.summaryEn, style = MaterialTheme.typography.bodyMedium, color = StarlightSlate)
                Spacer(Modifier.height(6.dp))
                Text(if (isTamil) t.notesTa else t.notesEn, style = MaterialTheme.typography.bodySmall, color = StarlightMuted)
                Spacer(Modifier.height(6.dp))
                Text("${SamStrings.get("reference_label", isTamil)}: ${t.reference}", style = MaterialTheme.typography.labelSmall, color = SolarAmber)
            }
        }
    }
}

@Composable
fun ProjectGalleryScreen(
    isTamil: Boolean,
    allProjects: List<ProjectEntity>,
    onSubmitProject: (
        title: String,
        subject: String,
        description: String,
        objective: String,
        methodology: String,
        results: String,
        attachmentNote: String,
        onSuccess: () -> Unit
    ) -> Unit
) {
    val approved = remember(allProjects) { allProjects.filter { it.status == "APPROVED" } }
    var showSubmit by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader(
                title = SamStrings.get("nav_gallery", isTamil),
                subtitle = if (isTamil) "ஒப்புதல் பெற்ற மாணவர் ஆராய்ச்சித் திட்டங்கள்" else "Approved student research showcases",
                icon = Icons.Rounded.RocketLaunch
            )
            Spacer(Modifier.height(8.dp))
            CosmicButton(
                text = SamStrings.get("submit_project", isTamil),
                onClick = { showSubmit = true },
                icon = Icons.Rounded.Add,
                modifier = Modifier.testTag("submit_project_btn")
            )
        }

        if (approved.isEmpty()) {
            item {
                EmptyStateView(icon = Icons.Rounded.RocketLaunch, message = SamStrings.get("no_projects", isTamil))
            }
        } else {
            items(approved, key = { it.id }) { p ->
                CosmicCard(highlighted = true, glowAccent = EmeraldVerified) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        StatusBadge(text = p.subject, color = CyanPrimary)
                        StatusBadge(text = SamStrings.get("approved", isTamil), color = EmeraldVerified)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(p.title, style = MaterialTheme.typography.titleLarge, color = StarlightWhite, fontWeight = FontWeight.Bold)
                    Text("Researcher: ${p.studentName}", style = MaterialTheme.typography.labelSmall, color = CyanSecondary)
                    Spacer(Modifier.height(6.dp))
                    Text(p.description, style = MaterialTheme.typography.bodyMedium, color = StarlightSlate)
                    Spacer(Modifier.height(6.dp))
                    Text("Objective: ${p.objective}", style = MaterialTheme.typography.bodySmall, color = StarlightWhite)
                    Text("Methodology: ${p.methodology}", style = MaterialTheme.typography.bodySmall, color = StarlightMuted)
                    Text("Results: ${p.results}", style = MaterialTheme.typography.bodySmall, color = EmeraldVerified)
                }
            }
        }
    }

    if (showSubmit) {
        var title by remember { mutableStateOf("") }
        var subject by remember { mutableStateOf("Physics") }
        var description by remember { mutableStateOf("") }
        var objective by remember { mutableStateOf("") }
        var methodology by remember { mutableStateOf("") }
        var results by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showSubmit = false },
            containerColor = CosmicNavy,
            titleContentColor = CyanPrimary,
            title = { Text(SamStrings.get("submit_project", isTamil)) },
            text = {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(listOf("Physics", "Astronomy", "Mathematics", "Chemistry", "Biology", "Technology")) { s ->
                                FilterChip(selected = subject == s, onClick = { subject = s }, label = { Text(s) })
                            }
                        }
                    }
                    item { CosmicTextField(title, { title = it }, "Project Title") }
                    item { CosmicTextField(description, { description = it }, "Description", singleLine = false, minLines = 2) }
                    item { CosmicTextField(objective, { objective = it }, "Research Objective") }
                    item { CosmicTextField(methodology, { methodology = it }, "Methodology", singleLine = false, minLines = 2) }
                    item { CosmicTextField(results, { results = it }, "Results / Observations", singleLine = false, minLines = 2) }
                }
            },
            confirmButton = {
                CosmicButton(
                    text = SamStrings.get("submit", isTamil),
                    onClick = {
                        onSubmitProject(title, subject, description, objective, methodology, results, "") {
                            showSubmit = false
                        }
                    }
                )
            },
            dismissButton = {
                TextButton(onClick = { showSubmit = false }) {
                    Text(SamStrings.get("cancel", isTamil), color = StarlightMuted)
                }
            }
        )
    }
}

@Composable
fun ActivityCalendarScreen(
    isTamil: Boolean,
    isAdmin: Boolean,
    events: List<EventEntity>,
    onAddEvent: (
        titleEn: String,
        titleTa: String,
        descEn: String,
        descTa: String,
        category: String,
        month: Int,
        day: Int,
        durationDays: Int,
        onSuccess: () -> Unit
    ) -> Unit
) {
    var showAdd by remember { mutableStateOf(false) }
    val monthNames = listOf("", "Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader(
                title = SamStrings.get("nav_calendar", isTamil),
                subtitle = SamStrings.get("ist_note", isTamil),
                icon = Icons.Rounded.CalendarMonth
            )
            if (isAdmin) {
                Spacer(Modifier.height(8.dp))
                CosmicButton(
                    text = SamStrings.get("add_event", isTamil),
                    onClick = { showAdd = true },
                    icon = Icons.Rounded.Add
                )
            }
        }

        items(events, key = { it.id }) { e ->
            val daysLeft = computeDaysUntilIst(e.month, e.dayOfMonth, e.durationDays)
            val dateRange = if (e.durationDays > 1) {
                "${monthNames[e.month.coerceIn(1, 12)]} ${e.dayOfMonth}–${e.dayOfMonth + e.durationDays - 1}"
            } else {
                "${monthNames[e.month.coerceIn(1, 12)]} ${e.dayOfMonth}"
            }

            CosmicCard(highlighted = daysLeft == 0, glowAccent = if (daysLeft == 0) EmeraldVerified else NebulaViolet) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusBadge(text = "$dateRange • ${e.category}", color = CyanSecondary)
                    StatusBadge(
                        text = if (daysLeft == 0) SamStrings.get("happening_now", isTamil)
                            else "$daysLeft ${SamStrings.get("days_remaining", isTamil)}",
                        color = if (daysLeft == 0) EmeraldVerified else SolarAmber
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(if (isTamil) e.titleTa else e.titleEn, style = MaterialTheme.typography.titleLarge, color = StarlightWhite)
                Spacer(Modifier.height(4.dp))
                Text(if (isTamil) e.descriptionTa else e.descriptionEn, style = MaterialTheme.typography.bodyMedium, color = StarlightSlate)
            }
        }
    }

    if (showAdd && isAdmin) {
        var titleEn by remember { mutableStateOf("") }
        var titleTa by remember { mutableStateOf("") }
        var descEn by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("Science") }
        var monthStr by remember { mutableStateOf("8") }
        var dayStr by remember { mutableStateOf("15") }
        var durStr by remember { mutableStateOf("1") }

        AlertDialog(
            onDismissRequest = { showAdd = false },
            containerColor = CosmicNavy,
            titleContentColor = CyanPrimary,
            title = { Text(SamStrings.get("add_event", isTamil)) },
            text = {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    item { CosmicTextField(titleEn, { titleEn = it }, "Event Title (English)") }
                    item { CosmicTextField(titleTa, { titleTa = it }, "Event Title (Tamil, optional)") }
                    item { CosmicTextField(descEn, { descEn = it }, "Description", singleLine = false, minLines = 2) }
                    item { CosmicTextField(category, { category = it }, "Category") }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            CosmicTextField(monthStr, { monthStr = it }, "Month (1-12)", modifier = Modifier.weight(1f))
                            CosmicTextField(dayStr, { dayStr = it }, "Day (1-31)", modifier = Modifier.weight(1f))
                            CosmicTextField(durStr, { durStr = it }, "Days", modifier = Modifier.weight(1f))
                        }
                    }
                }
            },
            confirmButton = {
                CosmicButton(
                    text = SamStrings.get("save", isTamil),
                    onClick = {
                        val m = monthStr.toIntOrNull() ?: 1
                        val d = dayStr.toIntOrNull() ?: 1
                        val dur = durStr.toIntOrNull() ?: 1
                        onAddEvent(titleEn, titleTa, descEn, descEn, category, m, d, dur) {
                            showAdd = false
                        }
                    }
                )
            },
            dismissButton = {
                TextButton(onClick = { showAdd = false }) {
                    Text(SamStrings.get("cancel", isTamil), color = StarlightMuted)
                }
            }
        )
    }
}
