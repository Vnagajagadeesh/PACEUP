package com.jd.fitness.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.jd.fitness.R
import com.jd.fitness.data.intelligence.PaceUpAdventureWorld

@Composable
fun PaceUpWorldHeader(
    world: PaceUpAdventureWorld,
    modifier: Modifier = Modifier
) {
    val bgRes = when (world) {
        PaceUpAdventureWorld.TRAINING_WORLD -> R.drawable.adventure_training_bg
        PaceUpAdventureWorld.NUTRITION_GARDEN -> R.drawable.adventure_nutrition_bg
        PaceUpAdventureWorld.RECOVERY_FOREST -> R.drawable.adventure_recovery_bg
        PaceUpAdventureWorld.HABIT_VILLAGE -> R.drawable.adventure_habit_bg
        else -> R.drawable.adventure_meadow_bg
    }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(68.dp)
            .clip(RoundedCornerShape(14.dp))
    ) {
        Image(
            painter = painterResource(id = bgRes),
            contentDescription = world.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(world.primaryHex).copy(alpha = 0.55f))
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(12.dp)
        ) {
            Text(
                text = world.title,
                style = MaterialTheme.typography.titleMedium,
                color = Color.White
            )
            Text(
                text = world.subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.9f)
            )
        }
    }
}
