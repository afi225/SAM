package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Functions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.i18n.SamStrings
import com.example.ui.components.CosmicCard
import com.example.ui.components.CosmicTextField
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.theme.CosmicVoid
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.CyanSecondary
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.NebulaViolet
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.StarlightMuted
import com.example.ui.theme.StarlightSlate
import com.example.ui.theme.StarlightWhite
import java.util.Locale
import kotlin.math.abs
import kotlin.math.sqrt

private data class QuadResult(
    val isValid: Boolean,
    val isLinear: Boolean,
    val equationText: String,
    val discriminant: Double?,
    val natureText: String,
    val vertexText: String,
    val axisText: String,
    val finalAnswer: String,
    val steps: List<String>,
    val vertexX: Double?,
    val vertexY: Double?,
    val realRoots: List<Double>
)

private fun fmt(v: Double): String {
    if (!v.isFinite()) return "undefined"
    val cleaned = if (abs(v) < 1e-9) 0.0 else v
    return String.format(Locale.US, "%.4f", cleaned).trimEnd('0').trimEnd('.')
}

private fun solveQuadratic(aStr: String, bStr: String, cStr: String, isTamil: Boolean): QuadResult {
    val a = aStr.trim().toDoubleOrNull()
    val b = bStr.trim().toDoubleOrNull()
    val c = cStr.trim().toDoubleOrNull()
    if (a == null || b == null || c == null || !a.isFinite() || !b.isFinite() || !c.isFinite()) {
        return QuadResult(
            isValid = false,
            isLinear = false,
            equationText = "Invalid coefficients",
            discriminant = null,
            natureText = if (isTamil) "செல்லுபடியாகும் எண்களை உள்ளிடவும்" else "Enter valid finite real numbers",
            vertexText = "—",
            axisText = "—",
            finalAnswer = "—",
            steps = emptyList(),
            vertexX = null,
            vertexY = null,
            realRoots = emptyList()
        )
    }

    // Degenerate case: a == 0 (never divide by zero!)
    if (abs(a) < 1e-12) {
        val eq = "f(x) = ${fmt(b)}x + (${fmt(c)})"
        if (abs(b) < 1e-12) {
            val isZero = abs(c) < 1e-12
            return QuadResult(
                isValid = true,
                isLinear = true,
                equationText = "f(x) = ${fmt(c)}",
                discriminant = null,
                natureText = if (isZero) {
                    if (isTamil) "முடிவில்லாத் தீர்வுகள் (0 = 0)" else "Identity: infinite solutions (0 = 0)"
                } else {
                    if (isTamil) "மாறிலிச் சார்பு — மூலங்கள் இல்லை" else "Constant function — no real roots"
                },
                vertexText = if (isTamil) "இல்லை (நேர்க்கோடு)" else "N/A (horizontal line)",
                axisText = "N/A",
                finalAnswer = if (isZero) "All x ∈ ℝ" else "No root",
                steps = listOf(
                    "a = 0, b = 0 → equation reduces to ${fmt(c)} = 0",
                    if (isZero) "Every real x satisfies 0 = 0." else "Contradiction: no x satisfies ${fmt(c)} = 0."
                ),
                vertexX = null,
                vertexY = null,
                realRoots = emptyList()
            )
        }
        val root = -c / b
        return QuadResult(
            isValid = true,
            isLinear = true,
            equationText = eq,
            discriminant = null,
            natureText = if (isTamil) "நேரியல் சமன்பாடு (a = 0)" else "Linear equation (a = 0, not quadratic)",
            vertexText = if (isTamil) "பொருந்தாது (நேர்க்கோடு)" else "N/A (line has no vertex)",
            axisText = "N/A",
            finalAnswer = "x = ${fmt(root)}",
            steps = listOf(
                "Since a = 0, equation simplifies to ${fmt(b)}x + ${fmt(c)} = 0",
                "${fmt(b)}x = ${fmt(-c)}",
                "x = ${fmt(-c)} / ${fmt(b)} = ${fmt(root)}"
            ),
            vertexX = null,
            vertexY = null,
            realRoots = listOf(root)
        )
    }

    val delta = b * b - 4.0 * a * c
    val h = -b / (2.0 * a)
    val k = a * h * h + b * h + c
    val eq = "f(x) = (${fmt(a)})x² + (${fmt(b)})x + (${fmt(c)})"

    val steps = mutableListOf(
        "Δ = b² − 4ac = (${fmt(b)})² − 4(${fmt(a)})(${fmt(c)})",
        "Δ = ${fmt(b * b)} − (${fmt(4.0 * a * c)}) = ${fmt(delta)}",
        "Vertex h = −b / (2a) = ${fmt(h)}, k = f(h) = ${fmt(k)}"
    )

    return when {
        abs(delta) < 1e-10 -> {
            steps.add("Δ = 0 → repeated real root x = −b / (2a) = ${fmt(h)}")
            QuadResult(
                isValid = true,
                isLinear = false,
                equationText = eq,
                discriminant = 0.0,
                natureText = if (isTamil) "இரு சமமான மெய் மூலங்கள்" else "One repeated real root (Δ = 0)",
                vertexText = "(${fmt(h)}, ${fmt(k)})",
                axisText = "x = ${fmt(h)}",
                finalAnswer = "x = ${fmt(h)} (multiplicity 2)",
                steps = steps,
                vertexX = h,
                vertexY = k,
                realRoots = listOf(h)
            )
        }
        delta > 0 -> {
            val sqrtD = sqrt(delta)
            val r1 = (-b + sqrtD) / (2.0 * a)
            val r2 = (-b - sqrtD) / (2.0 * a)
            steps.add("√Δ = √${fmt(delta)} = ${fmt(sqrtD)}")
            steps.add("x₁ = (${fmt(-b)} + ${fmt(sqrtD)}) / ${fmt(2.0 * a)} = ${fmt(r1)}")
            steps.add("x₂ = (${fmt(-b)} − ${fmt(sqrtD)}) / ${fmt(2.0 * a)} = ${fmt(r2)}")
            QuadResult(
                isValid = true,
                isLinear = false,
                equationText = eq,
                discriminant = delta,
                natureText = if (isTamil) "இரு வெவ்வேறு மெய் மூலங்கள்" else "Two distinct real roots (Δ > 0)",
                vertexText = "(${fmt(h)}, ${fmt(k)})",
                axisText = "x = ${fmt(h)}",
                finalAnswer = "x₁ = ${fmt(r1)},  x₂ = ${fmt(r2)}",
                steps = steps,
                vertexX = h,
                vertexY = k,
                realRoots = listOf(r1, r2)
            )
        }
        else -> {
            val imag = sqrt(-delta) / abs(2.0 * a)
            steps.add("√Δ = √(${fmt(delta)}) = ${fmt(sqrt(-delta))}i")
            steps.add("x = ${fmt(h)} ± ${fmt(imag)}i")
            QuadResult(
                isValid = true,
                isLinear = false,
                equationText = eq,
                discriminant = delta,
                natureText = if (isTamil) "இரு கலப்பெண் மூலங்கள் (மெய் மூலங்கள் இல்லை)" else "Two complex conjugate roots (Δ < 0)",
                vertexText = "(${fmt(h)}, ${fmt(k)})",
                axisText = "x = ${fmt(h)}",
                finalAnswer = "x = ${fmt(h)} ± ${fmt(imag)}i",
                steps = steps,
                vertexX = h,
                vertexY = k,
                realRoots = emptyList()
            )
        }
    }
}

@Composable
fun MathSolverScreen(isTamil: Boolean) {
    var aText by remember { mutableStateOf("1") }
    var bText by remember { mutableStateOf("-2") }
    var cText by remember { mutableStateOf("-3") }
    var xRange by remember { mutableFloatStateOf(8f) }

    val result = remember(aText, bText, cText, isTamil) {
        solveQuadratic(aText, bText, cText, isTamil)
    }

    val aVal = aText.trim().toDoubleOrNull() ?: 0.0
    val bVal = bText.trim().toDoubleOrNull() ?: 0.0
    val cVal = cText.trim().toDoubleOrNull() ?: 0.0

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWide = maxWidth >= 760.dp

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
        item {
            SectionHeader(
                title = SamStrings.get("math_title", isTamil),
                subtitle = SamStrings.get("equation_label", isTamil),
                icon = Icons.Rounded.Functions
            )
        }

        item {
            val graphCard: @Composable (Modifier) -> Unit = { mod ->
                CosmicCard(modifier = mod, highlighted = true, contentPadding = PaddingValues(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${SamStrings.get("range_label", isTamil)}: ±${xRange.toInt()}",
                            style = MaterialTheme.typography.labelMedium,
                            color = CyanSecondary
                        )
                        StatusBadge(
                            text = if (result.isLinear) "LINEAR" else "PARABOLA",
                            color = if (result.isLinear) SolarAmber else CyanPrimary
                        )
                    }
                    Slider(
                        value = xRange,
                        onValueChange = { xRange = it },
                        valueRange = 4f..20f,
                        colors = SliderDefaults.colors(thumbColor = CyanPrimary, activeTrackColor = CyanPrimary)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1.1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(CosmicVoid)
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val w = size.width
                            val h = size.height
                            val range = xRange.toDouble()
                            val minX = -range; val maxX = range
                            val minY = -range; val maxY = range
                            fun toScreenX(x: Double): Float = (((x - minX) / (maxX - minX)) * w).toFloat()
                            fun toScreenY(y: Double): Float = (h - ((y - minY) / (maxY - minY)) * h).toFloat()

                            val step = if (range > 12) 2 else 1
                            var gx = minX.toInt()
                            while (gx <= maxX.toInt()) {
                                val sx = toScreenX(gx.toDouble())
                                drawLine(Color(0xFF132240), Offset(sx, 0f), Offset(sx, h), 1f)
                                gx += step
                            }
                            var gy = minY.toInt()
                            while (gy <= maxY.toInt()) {
                                val sy = toScreenY(gy.toDouble())
                                drawLine(Color(0xFF132240), Offset(0f, sy), Offset(w, sy), 1f)
                                gy += step
                            }
                            val xAxisY = toScreenY(0.0)
                            val yAxisX = toScreenX(0.0)
                            drawLine(StarlightSlate.copy(alpha = 0.65f), Offset(0f, xAxisY), Offset(w, xAxisY), 2.2f)
                            drawLine(StarlightSlate.copy(alpha = 0.65f), Offset(yAxisX, 0f), Offset(yAxisX, h), 2.2f)

                            if (result.isValid) {
                                result.vertexX?.let { vx ->
                                    val sx = toScreenX(vx)
                                    drawLine(NebulaViolet.copy(alpha = 0.7f), Offset(sx, 0f), Offset(sx, h), 2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f)))
                                }
                                val path = Path()
                                var started = false
                                val samples = 240
                                for (i in 0..samples) {
                                    val x = minX + (maxX - minX) * i / samples
                                    val y = aVal * x * x + bVal * x + cVal
                                    if (!y.isFinite()) continue
                                    val px = toScreenX(x)
                                    val py = toScreenY(y).coerceIn(-h, h * 2)
                                    if (!started) { path.moveTo(px, py); started = true } else path.lineTo(px, py)
                                }
                                drawPath(path, CyanPrimary, style = Stroke(width = 3.2f))
                                result.realRoots.forEach { rx ->
                                    val p = Offset(toScreenX(rx), toScreenY(0.0))
                                    drawCircle(EmeraldVerified, 9f, p); drawCircle(CosmicVoid, 4f, p)
                                }
                                if (result.vertexX != null && result.vertexY != null) {
                                    val vp = Offset(toScreenX(result.vertexX), toScreenY(result.vertexY))
                                    drawCircle(SolarAmber, 10f, vp); drawCircle(StarlightWhite, 4f, vp)
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        StatusBadge(text = "● Vertex", color = SolarAmber)
                        StatusBadge(text = "● Real Roots", color = EmeraldVerified)
                        StatusBadge(text = "┆ Axis", color = NebulaViolet)
                    }
                }
            }

            val controlsAndSteps: @Composable (Modifier) -> Unit = { mod ->
                Column(modifier = mod, verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    CosmicCard(highlighted = true) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            CosmicTextField(aText, { aText = it }, "a", modifier = Modifier.weight(1f).testTag("quad_a_input"))
                            CosmicTextField(bText, { bText = it }, "b", modifier = Modifier.weight(1f).testTag("quad_b_input"))
                            CosmicTextField(cText, { cText = it }, "c", modifier = Modifier.weight(1f).testTag("quad_c_input"))
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(result.equationText, style = MaterialTheme.typography.titleLarge, color = if (result.isValid) CyanPrimary else CrimsonAlert)
                    }
                    CosmicCard(glowAccent = if (result.isValid) EmeraldVerified else CrimsonAlert) {
                        Text(SamStrings.get("final_answer", isTamil), style = MaterialTheme.typography.labelMedium, color = StarlightMuted)
                        Text(result.finalAnswer, style = MaterialTheme.typography.headlineMedium, color = if (result.isValid) EmeraldVerified else CrimsonAlert, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(10.dp))
                        Text("${SamStrings.get("discriminant_label", isTamil)}: ${result.discriminant?.let { fmt(it) } ?: "N/A"}", style = MaterialTheme.typography.bodyMedium, color = CyanPrimary)
                        Text("${SamStrings.get("nature_of_roots", isTamil)}: ${result.natureText}", style = MaterialTheme.typography.bodyMedium, color = StarlightWhite)
                        Text("${SamStrings.get("vertex_label", isTamil)}: ${result.vertexText}  •  ${SamStrings.get("axis_symmetry", isTamil)}: ${result.axisText}", style = MaterialTheme.typography.bodySmall, color = StarlightSlate)
                        if (result.steps.isNotEmpty()) {
                            Spacer(Modifier.height(12.dp))
                            Text(SamStrings.get("steps_label", isTamil), style = MaterialTheme.typography.titleMedium, color = CyanSecondary)
                            Spacer(Modifier.height(6.dp))
                            Surface(color = CosmicVoid.copy(alpha = 0.7f), shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, CyanPrimary.copy(alpha = 0.25f)), modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    result.steps.forEachIndexed { i, step ->
                                        Text("${i + 1}. $step", style = MaterialTheme.typography.bodySmall, color = StarlightSlate)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (isWide) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = androidx.compose.ui.Alignment.Top) {
                    graphCard(Modifier.weight(1.2f))
                    controlsAndSteps(Modifier.weight(0.95f))
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    controlsAndSteps(Modifier.fillMaxWidth())
                    graphCard(Modifier.fillMaxWidth())
                }
            }
        }
        }
    }
}
