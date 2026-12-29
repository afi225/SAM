package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material.icons.rounded.ZoomOut
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ScientificCatalog
import com.example.data.StarNode
import com.example.i18n.SamStrings
import com.example.ui.components.CosmicCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.theme.CosmicBorder
import com.example.ui.theme.CosmicNavy
import com.example.ui.theme.CosmicVoid
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.CyanSecondary
import com.example.ui.theme.NebulaViolet
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.StarlightMuted
import com.example.ui.theme.StarlightSlate
import com.example.ui.theme.StarlightWhite
import kotlin.math.hypot
import kotlin.random.Random

@Composable
fun NightSkyScreen(isTamil: Boolean) {
    val allConstellations = ScientificCatalog.constellations
    var categoryFilter by remember { mutableStateOf("All") }
    val filtered = remember(categoryFilter) {
        if (categoryFilter == "All") allConstellations
        else allConstellations.filter { it.category == categoryFilter }
    }
    var selectedConstellationId by remember { mutableStateOf(allConstellations.first().id) }
    val constellation = filtered.find { it.id == selectedConstellationId } ?: filtered.first()
    var selectedStar by remember(constellation.id) { mutableStateOf<StarNode?>(constellation.stars.first()) }
    var zoom by remember { mutableFloatStateOf(1f) }

    val bgStars = remember {
        val rng = Random(9912)
        List(70) { Triple(rng.nextFloat(), rng.nextFloat(), 0.7f + rng.nextFloat() * 1.4f) }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWide = maxWidth >= 760.dp

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
        item {
            SectionHeader(
                title = SamStrings.get("sky_title", isTamil),
                subtitle = SamStrings.get("sky_coords", isTamil),
                icon = Icons.Rounded.Explore
            )
            Spacer(Modifier.height(6.dp))
            Surface(
                color = SolarAmber.copy(alpha = 0.12f),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, SolarAmber.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Info, contentDescription = null, tint = SolarAmber, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = SamStrings.get("sky_approx_note", isTamil),
                        style = MaterialTheme.typography.labelSmall,
                        color = SolarAmber
                    )
                }
            }
        }

        // Category filter
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf("All", "Equatorial", "Northern", "Southern")) { cat ->
                    FilterChip(
                        selected = categoryFilter == cat,
                        onClick = {
                            categoryFilter = cat
                            val first = if (cat == "All") allConstellations.first()
                            else allConstellations.first { it.category == cat }
                            selectedConstellationId = first.id
                        },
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

        // Constellation tabs
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(filtered) { c ->
                    val selected = c.id == constellation.id
                    Surface(
                        color = if (selected) CyanPrimary.copy(alpha = 0.18f) else CosmicNavy,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, if (selected) CyanPrimary else CosmicBorder),
                        modifier = Modifier
                            .height(48.dp)
                            .clickable {
                                selectedConstellationId = c.id
                                zoom = 1f
                            }
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                            Text(
                                text = if (isTamil) c.nameTa else c.nameEn,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) CyanPrimary else StarlightSlate
                            )
                        }
                    }
                }
            }
        }

        // Interactive Star Chart + Telemetry (side-by-side on wide screens)
        item {
            val chartCard: @Composable (Modifier) -> Unit = { mod ->
                CosmicCard(modifier = mod, highlighted = true, contentPadding = PaddingValues(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusBadge(text = constellation.category, color = CyanSecondary)
                        Row {
                            IconButton(
                                onClick = { zoom = (zoom - 0.2f).coerceAtLeast(0.8f) },
                                modifier = Modifier.testTag("sky_zoom_out")
                            ) {
                                Icon(Icons.Rounded.ZoomOut, contentDescription = SamStrings.get("zoom_out", isTamil), tint = CyanPrimary)
                            }
                            IconButton(
                                onClick = { zoom = 1f },
                                modifier = Modifier.testTag("sky_zoom_reset")
                            ) {
                                Icon(Icons.Rounded.CenterFocusStrong, contentDescription = SamStrings.get("reset_view", isTamil), tint = StarlightSlate)
                            }
                            IconButton(
                                onClick = { zoom = (zoom + 0.2f).coerceAtMost(1.6f) },
                                modifier = Modifier.testTag("sky_zoom_in")
                            ) {
                                Icon(Icons.Rounded.ZoomIn, contentDescription = SamStrings.get("zoom_in", isTamil), tint = CyanPrimary)
                            }
                        }
                    }

                    Spacer(Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1.15f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Brush.radialGradient(listOf(Color(0xFF0A1A3A), CosmicVoid)))
                    ) {
                        Canvas(
                            modifier = Modifier
                                .fillMaxSize()
                                .pointerInput(constellation.id, zoom) {
                                    detectTapGestures { offset ->
                                        val cx = size.width / 2f
                                        val cy = size.height / 2f
                                        val hit = constellation.stars.minByOrNull { star ->
                                            val sx = cx + (star.x - 0.5f) * size.width * 0.9f * zoom
                                            val sy = cy + (star.y - 0.5f) * size.height * 0.9f * zoom
                                            hypot(offset.x - sx, offset.y - sy)
                                        }
                                        if (hit != null) {
                                            val sx = cx + (hit.x - 0.5f) * size.width * 0.9f * zoom
                                            val sy = cy + (hit.y - 0.5f) * size.height * 0.9f * zoom
                                            if (hypot(offset.x - sx, offset.y - sy) < 90f) {
                                                selectedStar = hit
                                            }
                                        }
                                    }
                                }
                        ) {
                            val cx = size.width / 2f
                            val cy = size.height / 2f
                            listOf(0.22f, 0.36f, 0.48f).forEach { ratio ->
                                drawCircle(
                                    color = CyanPrimary.copy(alpha = 0.14f),
                                    radius = size.minDimension * ratio,
                                    center = Offset(cx, cy),
                                    style = Stroke(width = 1.2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 10f)))
                                )
                            }
                            drawLine(CyanPrimary.copy(alpha = 0.1f), Offset(0f, cy), Offset(size.width, cy), 1f)
                            drawLine(CyanPrimary.copy(alpha = 0.1f), Offset(cx, 0f), Offset(cx, size.height), 1f)
                            bgStars.forEach { (bx, by, r) ->
                                drawCircle(StarlightWhite.copy(alpha = 0.32f), r * density * 0.5f, Offset(bx * size.width, by * size.height))
                            }
                            val starMap = constellation.stars.associateBy { it.id }
                            constellation.edges.forEach { (fromId, toId) ->
                                val s1 = starMap[fromId] ?: return@forEach
                                val s2 = starMap[toId] ?: return@forEach
                                val p1 = Offset(cx + (s1.x - 0.5f) * size.width * 0.9f * zoom, cy + (s1.y - 0.5f) * size.height * 0.9f * zoom)
                                val p2 = Offset(cx + (s2.x - 0.5f) * size.width * 0.9f * zoom, cy + (s2.y - 0.5f) * size.height * 0.9f * zoom)
                                drawLine(Brush.linearGradient(listOf(CyanPrimary.copy(alpha = 0.7f), CyanSecondary.copy(alpha = 0.5f))), p1, p2, 2.4f)
                            }
                            constellation.stars.forEach { star ->
                                val p = Offset(cx + (star.x - 0.5f) * size.width * 0.9f * zoom, cy + (star.y - 0.5f) * size.height * 0.9f * zoom)
                                val isSelected = selectedStar?.id == star.id
                                val baseRadius = ((4.5f - star.magnitude * 0.7f).coerceIn(2.6f, 5.2f)) * density * 1.1f
                                val starColor = when {
                                    star.spectralClass.startsWith("M") -> Color(0xFFFF8A65)
                                    star.spectralClass.startsWith("K") -> Color(0xFFFFCA28)
                                    else -> CyanPrimary
                                }
                                drawCircle(
                                    Brush.radialGradient(listOf(starColor.copy(alpha = 0.5f), Color.Transparent), p, baseRadius * (if (isSelected) 3.8f else 2.5f)),
                                    baseRadius * (if (isSelected) 3.8f else 2.5f),
                                    p
                                )
                                if (isSelected) {
                                    drawCircle(CyanPrimary, baseRadius * 2.1f, p, style = Stroke(width = 2.2f))
                                }
                                drawCircle(StarlightWhite, baseRadius * 0.8f, p)
                            }
                        }
                        Text(
                            text = SamStrings.get("tap_star_hint", isTamil),
                            style = MaterialTheme.typography.labelSmall,
                            color = StarlightMuted,
                            modifier = Modifier.align(Alignment.BottomCenter).padding(8.dp)
                        )
                    }

                    Spacer(Modifier.height(10.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(constellation.stars) { star ->
                            val active = selectedStar?.id == star.id
                            Surface(
                                color = if (active) CyanPrimary.copy(alpha = 0.22f) else CosmicVoid.copy(alpha = 0.6f),
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.dp, if (active) CyanPrimary else CosmicBorder),
                                modifier = Modifier.height(48.dp).clickable { selectedStar = star }
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                                    Text(
                                        text = if (isTamil) "${star.tamilName} (${star.name})" else star.name,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (active) CyanPrimary else StarlightSlate
                                    )
                                }
                            }
                        }
                    }
                }
            }

            val telemetryPane: @Composable (Modifier) -> Unit = { mod ->
                Column(modifier = mod, verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    selectedStar?.let { star ->
                        CosmicCard(glowAccent = CyanPrimary, highlighted = true) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = if (isTamil) "${star.tamilName} • ${star.name}" else star.name,
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = CyanPrimary
                                    )
                                    Text("Mag ${star.magnitude}", style = MaterialTheme.typography.labelSmall, color = SolarAmber)
                                }
                                StatusBadge(text = star.spectralClass, color = NebulaViolet)
                            }
                            Spacer(Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                Column {
                                    Text(SamStrings.get("star_distance", isTamil), style = MaterialTheme.typography.labelSmall, color = StarlightMuted)
                                    Text(star.distanceLy, style = MaterialTheme.typography.titleMedium, color = StarlightWhite)
                                }
                                Column {
                                    Text(SamStrings.get("star_spectral", isTamil), style = MaterialTheme.typography.labelSmall, color = StarlightMuted)
                                    Text(star.spectralClass, style = MaterialTheme.typography.titleMedium, color = CyanSecondary)
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(if (isTamil) star.noteTa else star.noteEn, style = MaterialTheme.typography.bodyMedium, color = StarlightSlate)
                        }
                    }
                    CosmicCard(glowAccent = NebulaViolet) {
                        Text(
                            text = if (isTamil) constellation.nameTa else constellation.nameEn,
                            style = MaterialTheme.typography.titleLarge,
                            color = StarlightWhite,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "${SamStrings.get("season_visibility", isTamil)}: ${if (isTamil) constellation.seasonTa else constellation.seasonEn}",
                            style = MaterialTheme.typography.labelMedium,
                            color = CyanPrimary
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(if (isTamil) constellation.loreTa else constellation.loreEn, style = MaterialTheme.typography.bodyMedium, color = StarlightSlate)
                    }
                }
            }

            if (isWide) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    chartCard(Modifier.weight(1.25f))
                    telemetryPane(Modifier.weight(0.85f))
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    chartCard(Modifier.fillMaxWidth())
                    telemetryPane(Modifier.fillMaxWidth())
                }
            }
        }
        }
    }
}
