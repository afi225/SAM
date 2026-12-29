package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CosmicBorder
import com.example.ui.theme.CosmicNavy
import com.example.ui.theme.CosmicSurface
import com.example.ui.theme.CosmicVoid
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.CyanSecondary
import com.example.ui.theme.LocalCosmicConfig
import com.example.ui.theme.NebulaViolet
import com.example.ui.theme.StarlightMuted
import com.example.ui.theme.StarlightSlate
import com.example.ui.theme.StarlightWhite
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

private data class ParticleStar(
    val x: Float,
    val y: Float,
    val radius: Float,
    val baseAlpha: Float,
    val phase: Float,
    val speed: Float,
    val tintCyan: Boolean
)

@Composable
fun StarfieldBackground(
    modifier: Modifier = Modifier,
    starCount: Int = 72
) {
    val config = LocalCosmicConfig.current
    val stars = remember(starCount) {
        val rng = Random(4207)
        List(starCount) {
            ParticleStar(
                x = rng.nextFloat(),
                y = rng.nextFloat(),
                radius = 0.8f + rng.nextFloat() * 1.9f,
                baseAlpha = 0.25f + rng.nextFloat() * 0.65f,
                phase = rng.nextFloat() * (2f * PI.toFloat()),
                speed = 0.6f + rng.nextFloat() * 1.4f,
                tintCyan = rng.nextFloat() < 0.28f
            )
        }
    }

    val twinkle = if (config.reducedMotion) {
        0f
    } else {
        val infinite = rememberInfiniteTransition(label = "stars")
        val v by infinite.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 12000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "starPhase"
        )
        v
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(CosmicVoid, CosmicNavy, CosmicVoid)
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val glow = config.glowIntensity
            // Subtle radial nebula glow accents
            if (glow > 0.05f) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(CyanPrimary.copy(alpha = 0.11f * glow), Color.Transparent),
                        center = Offset(size.width * 0.18f, size.height * 0.15f),
                        radius = size.minDimension * 0.72f
                    ),
                    radius = size.minDimension * 0.72f,
                    center = Offset(size.width * 0.18f, size.height * 0.15f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(NebulaViolet.copy(alpha = 0.09f * glow), Color.Transparent),
                        center = Offset(size.width * 0.85f, size.height * 0.78f),
                        radius = size.minDimension * 0.65f
                    ),
                    radius = size.minDimension * 0.65f,
                    center = Offset(size.width * 0.85f, size.height * 0.78f)
                )
            }

            stars.forEach { star ->
                val wave = 0.65f + 0.35f * sin(twinkle * star.speed + star.phase)
                val alpha = (star.baseAlpha * wave).coerceIn(0.08f, 1f)
                val color = if (star.tintCyan) CyanPrimary.copy(alpha = alpha) else StarlightWhite.copy(alpha = alpha)
                drawCircle(
                    color = color,
                    radius = star.radius * density * 0.55f,
                    center = Offset(star.x * size.width, star.y * size.height)
                )
            }
        }
    }
}

/**
 * Custom inline vector-style SAM CLUB emblem: infinity-orbit + planetary ring + math glyphs (π Σ ∫)
 */
@Composable
fun SamClubLogo(
    modifier: Modifier = Modifier,
    size: Dp = 56.dp,
    showSymbols: Boolean = true
) {
    val config = LocalCosmicConfig.current
    val orbitAngle = if (config.reducedMotion) {
        0f
    } else {
        val infinite = rememberInfiniteTransition(label = "samLogo")
        val a by infinite.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(14000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "orbitAngle"
        )
        a
    }

    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val cx = w / 2f
            val cy = h / 2f
            val glow = config.glowIntensity

            if (glow > 0.05f) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(CyanPrimary.copy(alpha = 0.32f * glow), Color.Transparent),
                        center = Offset(cx, cy),
                        radius = w * 0.52f
                    ),
                    radius = w * 0.52f,
                    center = Offset(cx, cy)
                )
            }

            // Infinity-orbit figure-8 path
            val infPath = Path().apply {
                moveTo(cx, cy)
                cubicTo(cx - w * 0.22f, cy - h * 0.34f, cx - w * 0.48f, cy - h * 0.14f, cx - w * 0.38f, cy)
                cubicTo(cx - w * 0.48f, cy + h * 0.14f, cx - w * 0.22f, cy + h * 0.34f, cx, cy)
                cubicTo(cx + w * 0.22f, cy - h * 0.34f, cx + w * 0.48f, cy - h * 0.14f, cx + w * 0.38f, cy)
                cubicTo(cx + w * 0.48f, cy + h * 0.14f, cx + w * 0.22f, cy + h * 0.34f, cx, cy)
                close()
            }
            drawPath(
                path = infPath,
                brush = Brush.linearGradient(listOf(CyanPrimary, CyanSecondary, NebulaViolet)),
                style = Stroke(width = w * 0.06f, cap = StrokeCap.Round)
            )

            // Tilted planetary orbital ring
            rotate(degrees = -26f + orbitAngle * 0.1f, pivot = Offset(cx, cy)) {
                drawOval(
                    color = CyanPrimary.copy(alpha = 0.8f),
                    topLeft = Offset(cx - w * 0.44f, cy - h * 0.14f),
                    size = Size(w * 0.88f, h * 0.28f),
                    style = Stroke(width = w * 0.032f)
                )
            }

            // Orbiting node
            rotate(degrees = orbitAngle, pivot = Offset(cx, cy)) {
                drawCircle(
                    color = CyanPrimary,
                    radius = w * 0.045f,
                    center = Offset(cx + w * 0.40f, cy)
                )
            }

            // Core nucleus
            drawCircle(
                color = StarlightWhite,
                radius = w * 0.055f,
                center = Offset(cx, cy)
            )
            drawCircle(
                color = CyanPrimary.copy(alpha = 0.6f),
                radius = w * 0.095f,
                center = Offset(cx, cy),
                style = Stroke(width = w * 0.02f)
            )
        }
        if (showSymbols && size >= 56.dp) {
            Text(
                text = "π  Σ  ∫",
                color = CyanPrimary.copy(alpha = 0.85f),
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 1.dp)
            )
        }
    }
}

@Composable
fun CosmicCard(
    modifier: Modifier = Modifier,
    glowAccent: Color = CyanPrimary,
    highlighted: Boolean = false,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val config = LocalCosmicConfig.current
    val borderAlpha = if (highlighted) 0.65f * config.glowIntensity.coerceAtLeast(0.35f)
        else 0.22f + 0.16f * config.glowIntensity
    val shape = RoundedCornerShape(18.dp)

    Surface(
        modifier = modifier
            .then(
                if (highlighted && config.glowIntensity > 0.2f) {
                    Modifier.shadow(
                        elevation = (10 * config.glowIntensity).dp,
                        shape = shape,
                        ambientColor = glowAccent.copy(alpha = 0.3f),
                        spotColor = glowAccent.copy(alpha = 0.35f)
                    )
                } else Modifier
            )
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(
                        CosmicSurface.copy(alpha = 0.90f),
                        CosmicNavy.copy(alpha = 0.92f)
                    )
                )
            )
            .border(
                BorderStroke(
                    width = if (highlighted) 1.3.dp else 1.dp,
                    brush = Brush.linearGradient(
                        listOf(
                            glowAccent.copy(alpha = borderAlpha),
                            CosmicBorder.copy(alpha = 0.7f),
                            NebulaViolet.copy(alpha = borderAlpha * 0.6f)
                        )
                    )
                ),
                shape = shape
            ),
        color = Color.Transparent,
        shape = shape
    ) {
        Column(modifier = Modifier.padding(contentPadding), content = content)
    }
}

@Composable
fun CosmicButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    accent: Color = CyanPrimary
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(48.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = accent,
            contentColor = CosmicVoid,
            disabledContainerColor = CosmicBorder,
            disabledContentColor = StarlightMuted
        ),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp)
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun StatusBadge(
    text: String,
    color: Color = CyanPrimary,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = color.copy(alpha = 0.14f),
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, color.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .background(color, CircleShape)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                color = color,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    icon: ImageVector? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                Surface(
                    modifier = Modifier.size(34.dp),
                    color = CyanPrimary.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, CyanPrimary.copy(alpha = 0.3f))
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            icon,
                            contentDescription = null,
                            tint = CyanPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Spacer(Modifier.width(10.dp))
            }
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = StarlightWhite
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = StarlightMuted
                    )
                }
            }
        }
        if (trailing != null) {
            trailing()
        }
    }
}

@Composable
fun CosmicTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    singleLine: Boolean = true,
    minLines: Int = 1,
    leadingIcon: ImageVector? = null,
    trailingIcon: (@Composable () -> Unit)? = null
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        placeholder = if (placeholder.isNotEmpty()) {
            { Text(placeholder, color = StarlightMuted.copy(alpha = 0.65f)) }
        } else null,
        singleLine = singleLine,
        minLines = minLines,
        leadingIcon = leadingIcon?.let {
            { Icon(it, contentDescription = null, tint = CyanSecondary, modifier = Modifier.size(20.dp)) }
        },
        trailingIcon = trailingIcon,
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = CyanPrimary,
            unfocusedBorderColor = CosmicBorder,
            focusedLabelColor = CyanPrimary,
            unfocusedLabelColor = StarlightMuted,
            cursorColor = CyanPrimary,
            focusedTextColor = StarlightWhite,
            unfocusedTextColor = StarlightSlate,
            focusedContainerColor = CosmicVoid.copy(alpha = 0.6f),
            unfocusedContainerColor = CosmicVoid.copy(alpha = 0.45f)
        ),
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
fun EmptyStateView(
    icon: ImageVector,
    message: String,
    modifier: Modifier = Modifier
) {
    CosmicCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 20.dp, horizontal = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = CyanSecondary.copy(alpha = 0.7f),
                modifier = Modifier.size(40.dp)
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = StarlightMuted,
                textAlign = TextAlign.Center
            )
        }
    }
}
