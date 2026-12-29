package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AnnouncementEntity
import com.example.data.EventEntity
import com.example.data.MemberEntity
import com.example.data.ScientificCatalog
import com.example.i18n.SamStrings
import com.example.ui.components.CosmicButton
import com.example.ui.components.CosmicCard
import com.example.ui.components.EmptyStateView
import com.example.ui.components.SamClubLogo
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
import com.example.viewmodel.PortalRoute
import java.util.Calendar
import java.util.TimeZone

@Composable
fun DashboardScreen(
    user: MemberEntity,
    isTamil: Boolean,
    announcements: List<AnnouncementEntity>,
    events: List<EventEntity>,
    reportsCount: Int,
    doubtsCount: Int,
    approvedProjectsCount: Int,
    quizAttemptsCount: Int,
    onNavigate: (PortalRoute) -> Unit
) {
    val quote = remember { ScientificCatalog.quotes.first() }
    val previewHero = if (LocalInspectionMode.current) painterResource(R.drawable.img_hero_cosmos_1798562370791) else null
    val previewLab = if (LocalInspectionMode.current) painterResource(R.drawable.img_lab_banner_1798562372497) else null

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWide = maxWidth >= 720.dp

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
        // Hero banner with galaxy + orbital station + SAM emblem
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp)),
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.2.dp, CyanPrimary.copy(alpha = 0.45f)),
                color = CosmicNavy
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    AsyncImage(
                        model = R.drawable.img_hero_cosmos_1798562370791,
                        contentDescription = "SAM Club Cosmic Research Banner",
                        placeholder = previewHero,
                        error = previewHero,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .matchParentSize()
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        CosmicVoid.copy(alpha = 0.92f),
                                        CosmicVoid.copy(alpha = 0.72f),
                                        CosmicVoid.copy(alpha = 0.30f)
                                    )
                                )
                            )
                    )
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            SamClubLogo(size = 52.dp)
                            Spacer(Modifier.width(12.dp))
                            Column {
                                StatusBadge(
                                    text = "${SamStrings.get("welcome", isTamil)}, ${user.fullName}",
                                    color = CyanPrimary
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = SamStrings.get("full_form", isTamil),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CyanSecondary
                                )
                            }
                        }

                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = SamStrings.get("motto", isTamil),
                            style = MaterialTheme.typography.headlineMedium,
                            color = StarlightWhite
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "${SamStrings.get("institution", isTamil)} • ${SamStrings.get("location", isTamil)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = StarlightSlate
                        )

                        Spacer(Modifier.height(14.dp))
                        // Floating scientific quote card
                        Surface(
                            color = CosmicVoid.copy(alpha = 0.78f),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, CyanSecondary.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(Icons.Rounded.FormatQuote, contentDescription = null, tint = CyanPrimary, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = if (isTamil) quote.textTa else quote.textEn,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontStyle = FontStyle.Italic,
                                        color = StarlightWhite
                                    )
                                    Text(
                                        text = "— ${quote.author}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CyanSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Eight-Discipline Visual Ribbon
        item {
            SectionHeader(
                title = SamStrings.get("disciplines_title", isTamil),
                icon = Icons.Rounded.AutoAwesome
            )
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(ScientificCatalog.disciplines) { d ->
                    Surface(
                        color = d.accent.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, d.accent.copy(alpha = 0.45f)),
                        modifier = Modifier.clickable {
                            val target = when (d.id) {
                                "ast" -> PortalRoute.NIGHT_SKY
                                "mat" -> PortalRoute.MATH_SOLVER
                                "phy", "che", "bio" -> PortalRoute.SCIENCE_LAB
                                "res" -> PortalRoute.WEEKEND_REPORTS
                                else -> PortalRoute.THEORY_LIBRARY
                            }
                            onNavigate(target)
                        }
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalAlignment = Alignment.Start
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .background(d.accent, CircleShape)
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = if (isTamil) d.nameTa else d.nameEn,
                                style = MaterialTheme.typography.labelLarge,
                                color = StarlightWhite
                            )
                            Text(
                                text = if (isTamil) d.tagTa else d.tagEn,
                                style = MaterialTheme.typography.labelSmall,
                                color = d.accent
                            )
                        }
                    }
                }
            }
        }

        // Live DB Portal Metrics (Real counts only — zero fabricated stats)
        item {
            SectionHeader(
                title = SamStrings.get("portal_metrics", isTamil),
                icon = Icons.Rounded.Public
            )
            Spacer(Modifier.height(8.dp))
            if (isWide) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MetricTile(SamStrings.get("reports_archived", isTamil), reportsCount.toString(), CyanPrimary, Modifier.weight(1f))
                    MetricTile(SamStrings.get("doubts_open", isTamil), doubtsCount.toString(), CyanSecondary, Modifier.weight(1f))
                    MetricTile(SamStrings.get("projects_approved", isTamil), approvedProjectsCount.toString(), EmeraldVerified, Modifier.weight(1f))
                    MetricTile(SamStrings.get("quiz_logged", isTamil), quizAttemptsCount.toString(), NebulaViolet, Modifier.weight(1f))
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricTile(
                        label = SamStrings.get("reports_archived", isTamil),
                        value = reportsCount.toString(),
                        color = CyanPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    MetricTile(
                        label = SamStrings.get("doubts_open", isTamil),
                        value = doubtsCount.toString(),
                        color = CyanSecondary,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricTile(
                        label = SamStrings.get("projects_approved", isTamil),
                        value = approvedProjectsCount.toString(),
                        color = EmeraldVerified,
                        modifier = Modifier.weight(1f)
                    )
                    MetricTile(
                        label = SamStrings.get("quiz_logged", isTamil),
                        value = quizAttemptsCount.toString(),
                        color = NebulaViolet,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 3D Science Lab Preview + Latest Discoveries (2-column bento on wide screens)
        item {
            val labCard: @Composable (Modifier) -> Unit = { mod ->
                CosmicCard(modifier = mod, highlighted = true, contentPadding = PaddingValues(0.dp)) {
                    AsyncImage(
                        model = R.drawable.img_lab_banner_1798562372497,
                        contentDescription = "3D Science Lab Preview",
                        placeholder = previewLab,
                        error = previewLab,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                    )
                    Column(modifier = Modifier.padding(16.dp)) {
                        StatusBadge(text = "INTERACTIVE LAB", color = CyanPrimary)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = SamStrings.get("lab_preview_title", isTamil),
                            style = MaterialTheme.typography.headlineMedium,
                            color = StarlightWhite
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = SamStrings.get("lab_preview_desc", isTamil),
                            style = MaterialTheme.typography.bodyMedium,
                            color = StarlightSlate
                        )
                        Spacer(Modifier.height(12.dp))
                        CosmicButton(
                            text = SamStrings.get("open_lab", isTamil),
                            onClick = { onNavigate(PortalRoute.SCIENCE_LAB) },
                            icon = Icons.Rounded.Science,
                            modifier = Modifier.testTag("launch_lab_btn")
                        )
                    }
                }
            }

            val discoveriesColumn: @Composable (Modifier) -> Unit = { mod ->
                Column(modifier = mod, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(
                        title = SamStrings.get("latest_discoveries", isTamil),
                        icon = Icons.Rounded.RocketLaunch
                    )
                    ScientificCatalog.discoveries.forEach { d ->
                        CosmicCard(glowAccent = CyanSecondary) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                StatusBadge(text = d.field, color = CyanSecondary)
                                Text(d.year, style = MaterialTheme.typography.labelSmall, color = SolarAmber)
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = if (isTamil) d.titleTa else d.titleEn,
                                style = MaterialTheme.typography.titleMedium,
                                color = StarlightWhite
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = if (isTamil) d.summaryTa else d.summaryEn,
                                style = MaterialTheme.typography.bodySmall,
                                color = StarlightSlate
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "${SamStrings.get("reference_label", isTamil)}: ${d.source}",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyanPrimary.copy(alpha = 0.85f)
                            )
                        }
                    }
                }
            }

            if (isWide) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    labCard(Modifier.weight(1f))
                    discoveriesColumn(Modifier.weight(1f))
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    labCard(Modifier.fillMaxWidth())
                    discoveriesColumn(Modifier.fillMaxWidth())
                }
            }
        }

        // Bulletins + Upcoming Events (2-column on wide screens)
        item {
            val bulletinsBlock: @Composable (Modifier) -> Unit = { mod ->
                Column(modifier = mod, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(
                        title = SamStrings.get("bulletins_title", isTamil),
                        icon = Icons.Rounded.Campaign
                    )
                    if (announcements.isEmpty()) {
                        EmptyStateView(
                            icon = Icons.Rounded.Campaign,
                            message = SamStrings.get("no_bulletins", isTamil)
                        )
                    } else {
                        announcements.take(4).forEach { a ->
                            CosmicCard(glowAccent = SolarAmber) {
                                StatusBadge(text = a.category, color = SolarAmber)
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = if (isTamil) a.titleTa else a.titleEn,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = StarlightWhite
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = if (isTamil) a.bodyTa else a.bodyEn,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = StarlightSlate
                                )
                            }
                        }
                    }
                }
            }

            val eventsBlock: @Composable (Modifier) -> Unit = { mod ->
                Column(modifier = mod, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(
                        title = SamStrings.get("upcoming_events", isTamil),
                        icon = Icons.Rounded.CalendarMonth,
                        trailing = {
                            Text(
                                text = SamStrings.get("nav_calendar", isTamil),
                                style = MaterialTheme.typography.labelMedium,
                                color = CyanPrimary,
                                modifier = Modifier
                                    .clickable { onNavigate(PortalRoute.CALENDAR) }
                                    .padding(8.dp)
                            )
                        }
                    )
                    events.take(3).forEach { e ->
                        val days = computeDaysUntilIst(e.month, e.dayOfMonth, e.durationDays)
                        CosmicCard(glowAccent = EmeraldVerified) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isTamil) e.titleTa else e.titleEn,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = StarlightWhite
                                    )
                                    Text(
                                        text = if (isTamil) e.descriptionTa else e.descriptionEn,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = StarlightMuted,
                                        maxLines = 2
                                    )
                                }
                                Spacer(Modifier.width(10.dp))
                                StatusBadge(
                                    text = if (days == 0) SamStrings.get("happening_now", isTamil)
                                    else "$days ${SamStrings.get("days_remaining", isTamil)}",
                                    color = if (days == 0) EmeraldVerified else CyanPrimary
                                )
                            }
                        }
                    }
                }
            }

            if (isWide) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    bulletinsBlock(Modifier.weight(1f))
                    eventsBlock(Modifier.weight(1f))
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    bulletinsBlock(Modifier.fillMaxWidth())
                    eventsBlock(Modifier.fillMaxWidth())
                }
            }
        }

        // Confirmed Official Leadership (Only verified identity — zero invented profiles)
        item {
            SectionHeader(
                title = SamStrings.get("leadership_title", isTamil),
                icon = Icons.Rounded.VerifiedUser
            )
            Spacer(Modifier.height(8.dp))
            CosmicCard(glowAccent = NebulaViolet) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .background(NebulaViolet.copy(alpha = 0.22f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("PD", style = MaterialTheme.typography.titleMedium, color = NebulaViolet)
                    }
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text(
                            text = "P. DHILIPAN",
                            style = MaterialTheme.typography.titleMedium,
                            color = StarlightWhite,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Lead Administrator & Astrophysics Coordinator",
                            style = MaterialTheme.typography.bodySmall,
                            color = CyanSecondary
                        )
                        Text(
                            text = SamStrings.get("institution", isTamil),
                            style = MaterialTheme.typography.labelSmall,
                            color = StarlightMuted
                        )
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }
        }
    }
}

@Composable
private fun MetricTile(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    CosmicCard(modifier = modifier, glowAccent = color) {
        Text(
            text = value,
            style = MaterialTheme.typography.displayMedium,
            color = color
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = StarlightSlate
        )
    }
}

fun computeDaysUntilIst(month: Int, day: Int, durationDays: Int = 1): Int {
    val tz = TimeZone.getTimeZone("Asia/Kolkata")
    val today = Calendar.getInstance(tz).apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    val year = today.get(Calendar.YEAR)
    val start = Calendar.getInstance(tz).apply {
        set(year, month - 1, day, 0, 0, 0)
        set(Calendar.MILLISECOND, 0)
    }
    val end = (start.clone() as Calendar).apply {
        add(Calendar.DAY_OF_YEAR, (durationDays - 1).coerceAtLeast(0))
    }
    if (!today.before(start) && !today.after(end)) return 0
    if (today.after(end)) {
        start.add(Calendar.YEAR, 1)
    }
    val diffMs = start.timeInMillis - today.timeInMillis
    return (diffMs / (1000L * 60 * 60 * 24)).toInt().coerceAtLeast(0)
}
