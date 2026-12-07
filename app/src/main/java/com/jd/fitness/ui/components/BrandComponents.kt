package com.jd.fitness.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jd.fitness.R
import com.jd.fitness.ui.theme.HolographicGradient
import com.jd.fitness.ui.theme.LocalCadenceColors

/**
 * Theme-aware PACEUP vector logo mark (adapts between light and dark surfaces).
 */
@Composable
fun PaceUpLogoMark(
    modifier: Modifier = Modifier,
    size: Dp = 44.dp
) {
    val isDark = LocalCadenceColors.current.isDark
    val resId = if (isDark) R.drawable.ic_paceup_logo_dark else R.drawable.ic_paceup_logo_light
    Image(
        painter = painterResource(id = resId),
        contentDescription = "PACEUP Logo",
        modifier = modifier.size(size)
    )
}

/**
 * PACEUP gradient wordmark with optional tagline.
 */
@Composable
fun PaceUpWordmark(
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 24.sp,
    showTagline: Boolean = true
) {
    Column(modifier = modifier) {
        Text(
            text = "PACEUP",
            style = TextStyle(
                brush = HolographicGradient,
                fontSize = fontSize,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.6.sp
            )
        )
        if (showTagline) {
            Text(
                text = "Your pace. Your progress.",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
                letterSpacing = 0.6.sp
            )
        }
    }
}

/**
 * Compact horizontal lockup combining the PACEUP logo mark and wordmark.
 */
@Composable
fun PaceUpBrandLockup(
    modifier: Modifier = Modifier,
    logoSize: Dp = 36.dp,
    fontSize: TextUnit = 22.sp,
    showTagline: Boolean = true
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        PaceUpLogoMark(size = logoSize)
        Spacer(modifier = Modifier.width(10.dp))
        PaceUpWordmark(fontSize = fontSize, showTagline = showTagline)
    }
}

/**
 * Branded splash view displayed during initial DataStore hydration.
 */
@Composable
fun PaceUpSplashView(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            PaceUpLogoMark(size = 84.dp)
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "PACEUP",
                style = TextStyle(
                    brush = HolographicGradient,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 2.4.sp
                )
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Your pace. Your progress.",
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                letterSpacing = 0.6.sp
            )
        }
    }
}
