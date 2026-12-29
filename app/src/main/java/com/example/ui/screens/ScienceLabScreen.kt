package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ScientificCatalog
import com.example.i18n.SamStrings
import com.example.ui.components.CosmicCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.theme.CosmicBorder
import com.example.ui.theme.CosmicNavy
import com.example.ui.theme.CosmicVoid
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.CyanSecondary
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.LocalCosmicConfig
import com.example.ui.theme.NebulaIndigo
import com.example.ui.theme.NebulaViolet
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.StarlightMuted
import com.example.ui.theme.StarlightSlate
import com.example.ui.theme.StarlightWhite
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

@Composable
fun ScienceLabScreen(isTamil: Boolean) {
    var activeTab by remember { mutableIntStateOf(0) }
    val tabs = listOf(
        SamStrings.get("solar_system_tab", isTamil),
        SamStrings.get("pendulum_tab", isTamil),
        SamStrings.get("ph_tab", isTamil)
    )

    Column(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
            SectionHeader(
                title = SamStrings.get("nav_lab", isTamil),
                subtitle = SamStrings.get("full_form", isTamil),
                icon = Icons.Rounded.Science
            )
        }
        TabRow(
            selectedTabIndex = activeTab,
            containerColor = CosmicNavy,
            contentColor = CyanPrimary
        ) {
            tabs.forEachIndexed { idx, label ->
                Tab(
                    selected = activeTab == idx,
                    onClick = { activeTab = idx },
                    text = {
                        Text(
                            label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (activeTab == idx) CyanPrimary else StarlightMuted
                        )
                    }
                )
            }
        }
        when (activeTab) {
            0 -> SolarSystemLab(isTamil)
            1 -> PendulumLab(isTamil)
            else -> PhExplorerLab(isTamil)
        }
    }
}

@Composable
private fun SolarSystemLab(isTamil: Boolean) {
    val config = LocalCosmicConfig.current
    val planets = ScientificCatalog.planets
    var selectedPlanetId by remember { mutableStateOf("earth") }
    var speed by remember { mutableFloatStateOf(1f) }
    var tilt by remember { mutableFloatStateOf(0.45f) } // vertical flattening ratio
    val selected = planets.find { it.id == selectedPlanetId } ?: planets.first()

    val basePhase = if (config.reducedMotion) {
        0f
    } else {
        val inf = rememberInfiniteTransition(label = "solar")
        val p by inf.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(tween(24000, easing = LinearEasing), RepeatMode.Restart),
            label = "orbitPhase"
        )
        p
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWide = maxWidth >= 760.dp

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                StatusBadge(text = SamStrings.get("scale_warning", isTamil), color = SolarAmber)
            }

            item {
                val canvasPane: @Composable (Modifier) -> Unit = { mod ->
                    CosmicCard(modifier = mod, highlighted = true, contentPadding = PaddingValues(12.dp)) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1.18f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Brush.radialGradient(listOf(Color(0xFF0E1D3A), CosmicVoid)))
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val cx = size.width / 2f; val cy = size.height / 2f
                                val maxR = size.minDimension * 0.45f
                                planets.drop(1).forEach { p ->
                                    val rx = maxR * p.orbitRadiusRatio; val ry = rx * tilt
                                    val isSel = p.id == selected.id
                                    drawOval(
                                        color = if (isSel) CyanPrimary.copy(alpha = 0.7f) else CyanSecondary.copy(alpha = 0.25f),
                                        topLeft = Offset(cx - rx, cy - ry),
                                        size = Size(rx * 2f, ry * 2f),
                                        style = Stroke(width = if (isSel) 2.5f else 1.2f)
                                    )
                                }
                                val sun = planets.first()
                                drawCircle(Brush.radialGradient(listOf(SolarAmber, SolarAmber.copy(alpha = 0.35f), Color.Transparent), Offset(cx, cy), sun.visualRadiusDp * density * 0.9f), sun.visualRadiusDp * density * 0.9f, Offset(cx, cy))
                                drawCircle(SolarAmber, sun.visualRadiusDp * density * 0.42f, Offset(cx, cy))
                                planets.drop(1).forEach { p ->
                                    val rx = maxR * p.orbitRadiusRatio; val ry = rx * tilt
                                    val theta = basePhase * speed * p.angularSpeedFactor
                                    val px = cx + (rx * cos(theta)); val py = cy + (ry * sin(theta))
                                    val radius = p.visualRadiusDp * density * 0.55f
                                    if (p.id == selected.id) drawCircle(CyanPrimary, radius + 6f, Offset(px, py), style = Stroke(width = 2.4f))
                                    drawCircle(p.color, radius, Offset(px, py))
                                }
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Text("${SamStrings.get("orbital_speed", isTamil)}: ${String.format(Locale.US, "%.1f×", speed)}", style = MaterialTheme.typography.labelMedium, color = CyanPrimary)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(0.5f, 1f, 2.5f).forEach { preset ->
                                FilterChip(
                                    selected = speed == preset,
                                    onClick = { speed = preset },
                                    label = { Text("${preset}×") },
                                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = CyanPrimary.copy(alpha = 0.22f), selectedLabelColor = CyanPrimary, labelColor = StarlightSlate)
                                )
                            }
                        }
                        Slider(value = speed, onValueChange = { speed = it }, valueRange = 0.2f..4f, colors = SliderDefaults.colors(thumbColor = CyanPrimary, activeTrackColor = CyanPrimary))
                        Text("${SamStrings.get("tilt_angle", isTamil)}: ${(tilt * 100).toInt()}%", style = MaterialTheme.typography.labelMedium, color = CyanSecondary)
                        Slider(value = tilt, onValueChange = { tilt = it }, valueRange = 0.25f..0.95f, colors = SliderDefaults.colors(thumbColor = CyanSecondary, activeTrackColor = CyanSecondary))
                    }
                }

                val infoPane: @Composable (Modifier) -> Unit = { mod ->
                    Column(modifier = mod, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(planets) { p ->
                                val active = p.id == selected.id
                                Surface(
                                    color = if (active) p.color.copy(alpha = 0.22f) else CosmicNavy,
                                    shape = RoundedCornerShape(50),
                                    border = BorderStroke(1.dp, if (active) p.color else CosmicBorder),
                                    modifier = Modifier.height(48.dp).clickable { selectedPlanetId = p.id }
                                ) {
                                    Row(modifier = Modifier.padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Box(modifier = Modifier.size(10.dp).background(p.color, CircleShape))
                                        Spacer(Modifier.width(6.dp))
                                        Text(if (isTamil) p.nameTa else p.nameEn, color = if (active) StarlightWhite else StarlightSlate)
                                    }
                                }
                            }
                        }
                        CosmicCard(glowAccent = selected.color, highlighted = true) {
                            Text(if (isTamil) selected.nameTa else selected.nameEn, style = MaterialTheme.typography.headlineMedium, color = selected.color)
                            Spacer(Modifier.height(8.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                TelemetryPair("Distance", selected.distanceKm)
                                TelemetryPair("Diameter", selected.diameterKm)
                            }
                            Spacer(Modifier.height(6.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                TelemetryPair("Temp", selected.tempC)
                                TelemetryPair("Moons", selected.moons)
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(if (isTamil) selected.factTa else selected.factEn, style = MaterialTheme.typography.bodyMedium, color = StarlightSlate)
                        }
                    }
                }

                if (isWide) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.Top) {
                        canvasPane(Modifier.weight(1.2f))
                        infoPane(Modifier.weight(0.9f))
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        canvasPane(Modifier.fillMaxWidth())
                        infoPane(Modifier.fillMaxWidth())
                    }
                }
            }
        }
    }
}

@Composable
private fun TelemetryPair(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelSmall, color = StarlightMuted)
        Text(value, style = MaterialTheme.typography.bodyMedium, color = StarlightWhite, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun PendulumLab(isTamil: Boolean) {
    val config = LocalCosmicConfig.current
    var length by remember { mutableFloatStateOf(1.5f) }
    var gravity by remember { mutableFloatStateOf(9.81f) }
    val period = 2.0 * PI * sqrt((length / gravity).toDouble())
    val frequency = 1.0 / period

    val swing = if (config.reducedMotion) {
        0.25f
    } else {
        val inf = rememberInfiniteTransition(label = "pendulum")
        val s by inf.animateFloat(
            initialValue = -0.45f,
            targetValue = 0.45f,
            animationSpec = infiniteRepeatable(
                animation = tween((period * 500).toInt().coerceIn(300, 4000)),
                repeatMode = RepeatMode.Reverse
            ),
            label = "angle"
        )
        s
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWide = maxWidth >= 760.dp

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                val simCard: @Composable (Modifier) -> Unit = { mod ->
                    CosmicCard(modifier = mod, highlighted = true) {
                        Box(modifier = Modifier.fillMaxWidth().height(210.dp).clip(RoundedCornerShape(14.dp)).background(CosmicVoid)) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val pivotX = size.width / 2f; val pivotY = 26f
                                val visualLen = (60f + length * 28f).coerceAtMost(size.height - 52f)
                                val bobX = pivotX + visualLen * sin(swing)
                                val bobY = pivotY + visualLen * cos(swing)
                                drawLine(CyanSecondary, Offset(pivotX - 50f, pivotY), Offset(pivotX + 50f, pivotY), 5f)
                                drawLine(StarlightSlate, Offset(pivotX, pivotY), Offset(bobX, bobY), 3f)
                                drawCircle(Brush.radialGradient(listOf(CyanPrimary, NebulaIndigo)), 20f, Offset(bobX, bobY))
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Text("${SamStrings.get("pendulum_length", isTamil)}: ${String.format(Locale.US, "%.2f", length)} m", color = CyanPrimary)
                        Slider(value = length, onValueChange = { length = it }, valueRange = 0.2f..5.0f, colors = SliderDefaults.colors(thumbColor = CyanPrimary, activeTrackColor = CyanPrimary))
                        Text("${SamStrings.get("gravity_label", isTamil)}: ${String.format(Locale.US, "%.2f", gravity)} m/s²", color = CyanSecondary)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("Earth" to 9.81f, "Moon" to 1.62f, "Mars" to 3.72f, "Jupiter" to 24.79f).forEach { (name, g) ->
                                item { FilterChip(selected = gravity == g, onClick = { gravity = g }, label = { Text("$name ($g)") }) }
                            }
                        }
                    }
                }
                val calcCard: @Composable (Modifier) -> Unit = { mod ->
                    CosmicCard(modifier = mod, glowAccent = EmeraldVerified) {
                        Text("T = 2π√(L / g)", style = MaterialTheme.typography.headlineMedium, color = CyanPrimary)
                        Spacer(Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            TelemetryPair(SamStrings.get("time_period", isTamil), "${String.format(Locale.US, "%.3f", period)} s")
                            TelemetryPair(SamStrings.get("frequency_label", isTamil), "${String.format(Locale.US, "%.3f", frequency)} Hz")
                        }
                        Spacer(Modifier.height(10.dp))
                        Surface(color = CosmicVoid.copy(alpha = 0.7f), shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "1. L / g = ${String.format(Locale.US, "%.2f", length)} / ${String.format(Locale.US, "%.2f", gravity)} = ${String.format(Locale.US, "%.4f", length / gravity)}\n" +
                                    "2. √(L / g) = ${String.format(Locale.US, "%.4f", sqrt((length / gravity).toDouble()))}\n" +
                                    "3. T = 2π × √(L / g) = ${String.format(Locale.US, "%.3f", period)} s",
                                style = MaterialTheme.typography.bodySmall,
                                color = StarlightSlate,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
                if (isWide) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.Top) {
                        simCard(Modifier.weight(1.1f))
                        calcCard(Modifier.weight(0.95f))
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        simCard(Modifier.fillMaxWidth())
                        calcCard(Modifier.fillMaxWidth())
                    }
                }
            }
        }
    }
}

@Composable
private fun PhExplorerLab(isTamil: Boolean) {
    var ph by remember { mutableDoubleStateOf(7.0) }
    val classification = when {
        ph < 6.8 -> SamStrings.get("acidic", isTamil) to CrimsonAlert
        ph <= 7.2 -> SamStrings.get("neutral", isTamil) to EmeraldVerified
        else -> SamStrings.get("alkaline", isTamil) to NebulaViolet
    }
    val hConc = 10.0.pow(-ph)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            CosmicCard(highlighted = true, glowAccent = classification.second) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("pH ${String.format(Locale.US, "%.1f", ph)}", style = MaterialTheme.typography.displayMedium, color = classification.second)
                    StatusBadge(text = classification.first, color = classification.second)
                }
                Spacer(Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(24.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    Color(0xFFEF4444),
                                    Color(0xFFF59E0B),
                                    Color(0xFFEAB308),
                                    Color(0xFF10B981),
                                    Color(0xFF38BDF8),
                                    Color(0xFF6366F1),
                                    Color(0xFFA855F7)
                                )
                            )
                        )
                )
                Slider(
                    value = ph.toFloat(),
                    onValueChange = { ph = it.toDouble() },
                    valueRange = 0f..14f,
                    colors = SliderDefaults.colors(thumbColor = classification.second, activeTrackColor = classification.second)
                )
                Text(
                    text = "[H⁺] = 10⁻ᵖᴴ = ${String.format(Locale.US, "%.2e", hConc)} mol/L",
                    style = MaterialTheme.typography.titleMedium,
                    color = CyanPrimary
                )
            }
        }

        items(ScientificCatalog.phSubstances) { sub ->
            CosmicCard(
                glowAccent = if (sub.ph < 6.8) CrimsonAlert else if (sub.ph <= 7.2) EmeraldVerified else NebulaViolet,
                modifier = Modifier.clickable { ph = sub.ph }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(if (isTamil) sub.nameTa else sub.nameEn, style = MaterialTheme.typography.titleMedium, color = StarlightWhite)
                        Text(sub.formula, style = MaterialTheme.typography.labelSmall, color = CyanSecondary)
                        Text(if (isTamil) sub.descTa else sub.descEn, style = MaterialTheme.typography.bodySmall, color = StarlightMuted)
                    }
                    StatusBadge(
                        text = "pH ${sub.ph}",
                        color = if (sub.ph < 6.8) CrimsonAlert else if (sub.ph <= 7.2) EmeraldVerified else NebulaViolet
                    )
                }
            }
        }
    }
}
