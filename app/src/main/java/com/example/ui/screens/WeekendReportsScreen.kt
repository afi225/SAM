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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import com.example.data.WeekendReportEntity
import com.example.i18n.SamStrings
import com.example.ui.components.CosmicButton
import com.example.ui.components.CosmicCard
import com.example.ui.components.CosmicTextField
import com.example.ui.components.EmptyStateView
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.theme.CosmicNavy
import com.example.ui.theme.CosmicVoid
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.CyanSecondary
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.StarlightMuted
import com.example.ui.theme.StarlightSlate
import com.example.ui.theme.StarlightWhite
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * Permanent Weekend Report Archive.
 * STRICT ARCHIVAL PROTECTION: No delete button, no delete callback, backed by SQLite BEFORE DELETE/UPDATE triggers.
 */
@Composable
fun WeekendReportsScreen(
    isTamil: Boolean,
    isAdmin: Boolean,
    reports: List<WeekendReportEntity>,
    verifyIntegrity: (WeekendReportEntity) -> Boolean,
    onPublishReport: (title: String, summary: String, content: String, category: String, onSuccess: () -> Unit) -> Unit
) {
    var showPublishDialog by remember { mutableStateOf(false) }
    var readingReport by remember { mutableStateOf<WeekendReportEntity?>(null) }

    val dateFormatter = remember {
        SimpleDateFormat("dd MMM yyyy, hh:mm a 'IST'", Locale.ENGLISH).apply {
            timeZone = TimeZone.getTimeZone("Asia/Kolkata")
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader(
                title = SamStrings.get("reports_title", isTamil),
                subtitle = SamStrings.get("archive_locked", isTamil),
                icon = Icons.Rounded.Description
            )
            Spacer(Modifier.height(8.dp))
            Surface(
                color = EmeraldVerified.copy(alpha = 0.10f),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, EmeraldVerified.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
                    Icon(Icons.Rounded.Lock, contentDescription = null, tint = EmeraldVerified, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = SamStrings.get("immutability_note", isTamil),
                        style = MaterialTheme.typography.bodySmall,
                        color = EmeraldVerified
                    )
                }
            }

            if (isAdmin) {
                Spacer(Modifier.height(10.dp))
                CosmicButton(
                    text = SamStrings.get("publish_report", isTamil),
                    onClick = { showPublishDialog = true },
                    icon = Icons.Rounded.Add,
                    modifier = Modifier.testTag("publish_report_btn")
                )
            }
        }

        if (reports.isEmpty()) {
            item {
                EmptyStateView(
                    icon = Icons.Rounded.Description,
                    message = SamStrings.get("no_reports", isTamil)
                )
            }
        } else {
            items(reports, key = { it.id }) { report ->
                val isValid = remember(report.id, report.sha256Hash) { verifyIntegrity(report) }
                CosmicCard(highlighted = true, glowAccent = if (isValid) EmeraldVerified else CrimsonAlert) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusBadge(text = report.archiveCode, color = CyanPrimary)
                        StatusBadge(
                            text = SamStrings.get(if (isValid) "integrity_valid" else "integrity_mismatch", isTamil),
                            color = if (isValid) EmeraldVerified else CrimsonAlert
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = report.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = StarlightWhite,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "${report.authorName} • ${report.category} • ${dateFormatter.format(Date(report.publishedAt))}",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyanSecondary
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(report.summary, style = MaterialTheme.typography.bodyMedium, color = StarlightSlate)
                    Spacer(Modifier.height(8.dp))
                    Surface(
                        color = CosmicVoid.copy(alpha = 0.7f),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "SHA-256: ${report.sha256Hash}",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                            color = SolarAmber,
                            maxLines = 2,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = EmeraldVerified, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = SamStrings.get("archive_locked", isTamil),
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldVerified
                            )
                        }
                        OutlinedButton(
                            onClick = { readingReport = report },
                            border = BorderStroke(1.dp, CyanPrimary.copy(alpha = 0.55f)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text(SamStrings.get("read_report", isTamil), color = CyanPrimary)
                        }
                    }
                }
            }
        }
    }

    readingReport?.let { rep ->
        AlertDialog(
            onDismissRequest = { readingReport = null },
            containerColor = CosmicNavy,
            titleContentColor = CyanPrimary,
            title = { Text(rep.title) },
            text = {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    item { StatusBadge(text = "${rep.archiveCode} • ${rep.category}", color = CyanSecondary) }
                    item { Text("Author: ${rep.authorName} (${rep.authorRole})", style = MaterialTheme.typography.labelSmall, color = StarlightMuted) }
                    item { Text(rep.summary, style = MaterialTheme.typography.bodyMedium, color = CyanSecondary, fontWeight = FontWeight.SemiBold) }
                    item { Text(rep.content, style = MaterialTheme.typography.bodyMedium, color = StarlightWhite) }
                    item {
                        Text(
                            text = "SHA-256 Digest:\n${rep.sha256Hash}",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                            color = SolarAmber
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { readingReport = null }) {
                    Text(SamStrings.get("close", isTamil), color = CyanPrimary)
                }
            }
        )
    }

    if (showPublishDialog && isAdmin) {
        var title by remember { mutableStateOf("") }
        var summary by remember { mutableStateOf("") }
        var content by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("Astronomy") }

        AlertDialog(
            onDismissRequest = { showPublishDialog = false },
            containerColor = CosmicNavy,
            titleContentColor = CyanPrimary,
            title = { Text(SamStrings.get("publish_report", isTamil)) },
            text = {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        Text(
                            text = if (isTamil) "வெளியிட்டவுடன் இந்த அறிக்கை நிரந்தரமாகப் பூட்டப்படும்; நீக்க முடியாது."
                                else "Once published, this report is permanently locked and cannot be deleted.",
                            style = MaterialTheme.typography.labelSmall,
                            color = SolarAmber
                        )
                    }
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(listOf("Astronomy", "Physics", "Mathematics", "Chemistry", "Research")) { c ->
                                FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c) })
                            }
                        }
                    }
                    item { CosmicTextField(title, { title = it }, "Report Title") }
                    item { CosmicTextField(summary, { summary = it }, "Research Summary (10+ chars)", singleLine = false, minLines = 2) }
                    item { CosmicTextField(content, { content = it }, "Full Research Report (20+ chars)", singleLine = false, minLines = 4) }
                }
            },
            confirmButton = {
                CosmicButton(
                    text = SamStrings.get("submit", isTamil),
                    onClick = {
                        onPublishReport(title, summary, content, category) {
                            showPublishDialog = false
                        }
                    }
                )
            },
            dismissButton = {
                TextButton(onClick = { showPublishDialog = false }) {
                    Text(SamStrings.get("cancel", isTamil), color = StarlightMuted)
                }
            }
        )
    }
}
