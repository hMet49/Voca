package com.example.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ComicCard(
    modifier: Modifier = Modifier,
    backgroundColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = MaterialTheme.colorScheme.onBackground,
    shadowColor: Color = MaterialTheme.colorScheme.onBackground,
    elevation: Dp = 4.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val animatedOffset by animateDpAsState(
        targetValue = if (isPressed && onClick != null) 1.dp else elevation,
        label = "elevationAnimated"
    )

    Box(
        modifier = modifier
            .padding(end = elevation, bottom = elevation)
    ) {
        // Flat solid background shadow plate
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = animatedOffset, y = animatedOffset)
                .background(shadowColor, RoundedCornerShape(16.dp))
        )
        // Front content plate
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(backgroundColor, RoundedCornerShape(16.dp))
                .border(2.5.dp, borderColor, RoundedCornerShape(16.dp))
                .clip(RoundedCornerShape(16.dp))
                .then(
                    if (onClick != null) {
                        Modifier.clickable(
                            interactionSource = interactionSource,
                            indication = null, // disable standard ripple to keep comic style crisp
                            onClick = onClick
                        )
                    } else Modifier
                )
                .padding(16.dp),
            content = content
        )
    }
}

@Composable
fun ComicButton(
    modifier: Modifier = Modifier,
    text: String,
    containerColor: Color = MaterialTheme.colorScheme.primary, 
    contentColor: Color = MaterialTheme.colorScheme.onPrimary,
    borderColor: Color = MaterialTheme.colorScheme.onBackground,
    shadowColor: Color = MaterialTheme.colorScheme.onBackground,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val elevation = if (enabled) 4.dp else 1.dp
    val animatedOffset by animateDpAsState(
        targetValue = if (isPressed && enabled) 1.dp else elevation,
        label = "buttonElevation"
    )

    Box(
        modifier = modifier
            .padding(end = elevation, bottom = elevation)
    ) {
        // Shadow Plate
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = animatedOffset, y = animatedOffset)
                .background(if (enabled) shadowColor else shadowColor.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
        )
        // Main Button Plate
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(if (enabled) containerColor else containerColor.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                .border(2.5.dp, borderColor, RoundedCornerShape(12.dp))
                .clip(RoundedCornerShape(12.dp))
                .then(
                    if (enabled) {
                        Modifier.clickable(
                            interactionSource = interactionSource,
                            indication = null,
                            onClick = onClick
                        )
                    } else Modifier
                )
                .padding(vertical = 14.dp, horizontal = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium,
                color = contentColor,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

@Composable
fun ComicProgressBar(
    modifier: Modifier = Modifier,
    progress: Float, // 0.0 to 1.0
    fillColor: Color = Color.Black,
    backgroundColor: Color = MaterialTheme.colorScheme.background,
    borderColor: Color = MaterialTheme.colorScheme.onBackground
) {
    val coercedProgress = progress.coerceIn(0f, 1f)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(24.dp)
            .background(backgroundColor, RoundedCornerShape(12.dp))
            .border(2.dp, borderColor, RoundedCornerShape(12.dp))
            .clip(RoundedCornerShape(12.dp))
    ) {
        // Fill portion
        if (coercedProgress > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(coercedProgress)
                    .background(fillColor)
            ) {
                if (coercedProgress < 1f) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .width(2.dp)
                            .background(borderColor)
                            .align(Alignment.CenterEnd)
                    )
                }
            }
        }
        
        // Progress text overlay inside
        Text(
            text = "${(coercedProgress * 100).toInt()}%",
            color = if (coercedProgress > 0.5f && fillColor == MaterialTheme.colorScheme.onBackground) 
                MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.onBackground,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.align(Alignment.Center)
        )
    }
}

@Composable
fun LevelBadge(
    level: String,
    modifier: Modifier = Modifier,
    borderColor: Color = MaterialTheme.colorScheme.onBackground
) {
    val bgColor = when (level.uppercase()) {
        "A1" -> Color(0xFFA7F3D0) // Soft Pastel Green
        "A2" -> Color(0xFFBFDBFE) // Soft Pastel Blue
        "B1" -> Color(0xFFFEF08A) // Soft Pastel Yellow
        else -> MaterialTheme.colorScheme.surface
    }

    Box(
        modifier = modifier
            .background(bgColor, RoundedCornerShape(8.dp))
            .border(1.5.dp, borderColor, RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = level,
            color = Color.Black,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.ExtraBold
        )
    }
}
