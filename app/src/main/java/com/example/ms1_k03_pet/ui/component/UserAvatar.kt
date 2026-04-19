package com.example.ms1_k03_pet.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ms1_k03_pet.R

@Composable
fun UserAvatar(
    initial: String,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    textSize: Float = 16f
) {
    Box(
        modifier = modifier
            .size(size)
            .background(
                color = colorResource(id = R.color.pink_primary),
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initial.take(1).uppercase(),
            color = Color.White,
            fontSize = textSize.sp,
            fontWeight = FontWeight.Bold
        )
    }
}