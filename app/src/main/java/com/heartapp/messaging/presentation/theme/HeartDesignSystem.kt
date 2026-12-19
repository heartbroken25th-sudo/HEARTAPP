package com.heartapp.messaging.presentation.theme

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.heartapp.messaging.R

object HeartColors {
    val MidnightBlack = Color(0xFF05070E)
    val DeepNavy = Color(0xFF0A1128)
    val GlassNavy = Color(0xCC0B1533)
    val GlassNavyLight = Color(0xCC111E45)
    val CardSurface = Color(0xFF0D1736)

    val ElectricBlue = Color(0xFF00B4FF)
    val CyanGlow = Color(0xFF00F0FF)
    val NeonPurple = Color(0xFF9D4EDD)
    val PurpleBright = Color(0xFFB26BFF)

    val TextWhite = Color(0xFFFFFFFF)
    val TextSoftGrey = Color(0xFF8A9BB8)
    val TextMuted = Color(0xFF627399)
    val OnlineGreen = Color(0xFF22C55E)
    val ErrorRed = Color(0xFFFF4D6D)
    val WarningAmber = Color(0xFFFFB020)
}

object HeartBrushes {
    val ambientBackground = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF04060D),
            Color(0xFF070D20),
            Color(0xFF0A1230),
            Color(0xFF05070E)
        )
    )

    val cyanToPurpleBorder = Brush.linearGradient(
        colors = listOf(
            HeartColors.CyanGlow,
            HeartColors.ElectricBlue,
            HeartColors.NeonPurple,
            HeartColors.PurpleBright
        )
    )

    val purpleToCyanBorder = Brush.linearGradient(
        colors = listOf(
            HeartColors.NeonPurple,
            HeartColors.ElectricBlue,
            HeartColors.CyanGlow
        )
    )

    val glassCardFill = Brush.verticalGradient(
        colors = listOf(
            Color(0xCC0F1D46),
            Color(0xCC081029)
        )
    )

    val primaryButtonFill = Brush.horizontalGradient(
        colors = listOf(
            HeartColors.ElectricBlue,
            HeartColors.NeonPurple
        )
    )

    val softBlueGlow = Brush.radialGradient(
        colors = listOf(
            Color(0x4400B4FF),
            Color(0x229D4EDD),
            Color.Transparent
        )
    )
}

val GlassCardShape = RoundedCornerShape(20.dp)
val PillShape = RoundedCornerShape(50)
val SmallPillShape = RoundedCornerShape(14.dp)

@Composable
fun HeartBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(HeartBrushes.ambientBackground)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(HeartBrushes.softBlueGlow)
        )
        content()
    }
}

fun Modifier.heartGlowBorder(
    radius: Int = 20,
    width: Float = 1.5f,
    brush: Brush = HeartBrushes.cyanToPurpleBorder
): Modifier = this
    .clip(RoundedCornerShape(radius.dp))
    .border(width = width.dp, brush = brush, shape = RoundedCornerShape(radius.dp))

fun Modifier.heartPillBorder(
    brush: Brush = HeartBrushes.cyanToPurpleBorder
): Modifier = this
    .clip(PillShape)
    .border(width = 1.5.dp, brush = brush, shape = PillShape)

@Composable
fun HeartGlassCard(
    modifier: Modifier = Modifier,
    borderBrush: Brush = HeartBrushes.cyanToPurpleBorder,
    contentPadding: Int = 16,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(GlassCardShape)
            .background(HeartBrushes.glassCardFill)
            .border(1.5.dp, borderBrush, GlassCardShape)
            .padding(contentPadding.dp),
        content = content
    )
}

@Composable
fun HeartSectionHeader(
    title: String,
    actionText: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(20.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(HeartBrushes.cyanToPurpleBorder)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = title,
                color = HeartColors.TextWhite,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
        }

        if (actionText != null && onActionClick != null) {
            Text(
                text = actionText,
                color = HeartColors.ElectricBlue,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.clickable(onClick = onActionClick)
            )
        }
    }
}

@Composable
fun HeartCircleIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    showOnlineDot: Boolean = false,
    enabled: Boolean = true
) {
    Box(modifier = modifier) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(HeartColors.GlassNavy)
                .border(1.2.dp, HeartBrushes.cyanToPurpleBorder, CircleShape)
                .clickable(enabled = enabled, onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = HeartColors.TextWhite,
                modifier = Modifier.size(21.dp)
            )
        }

        if (showOnlineDot) {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(HeartColors.OnlineGreen)
                    .border(2.dp, HeartColors.MidnightBlack, CircleShape)
                    .align(Alignment.BottomEnd)
            )
        }
    }
}

@Composable
fun HeartGlowButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    filled: Boolean = true
) {
    Box(
        modifier = modifier
            .heartPillBorder()
            .background(
                if (filled) HeartBrushes.primaryButtonFill else SolidColor(HeartColors.GlassNavy)
            )
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 13.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (enabled) HeartColors.TextWhite else HeartColors.TextMuted,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                color = if (enabled) HeartColors.TextWhite else HeartColors.TextMuted,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp
            )
        }
    }
}

@Composable
fun HeartToggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    enabled: Boolean = true
) {
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        enabled = enabled,
        colors = SwitchDefaults.colors(
            checkedThumbColor = HeartColors.TextWhite,
            checkedTrackColor = HeartColors.ElectricBlue,
            uncheckedThumbColor = HeartColors.TextSoftGrey,
            uncheckedTrackColor = HeartColors.CardSurface,
            uncheckedBorderColor = HeartColors.NeonPurple
        )
    )
}

@Composable
fun HeartDefaultAvatar(
    modifier: Modifier = Modifier
) {
    Image(
        painter = painterResource(id = R.drawable.ic_heartapp_mark),
        contentDescription = "HEARTAPP default avatar",
        contentScale = ContentScale.Crop,
        modifier = modifier
    )
}
