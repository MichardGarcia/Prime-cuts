package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.LuxuryAmber
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.NeutralLightGray
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureWhite
import kotlinx.coroutines.delay

@Composable
fun PrimeCutsSplashOverlay(
    visible: Boolean,
    onFinished: () -> Unit
) {
    var glowActive by remember { mutableStateOf(false) }

    val logoScale by animateFloatAsState(
        targetValue = if (glowActive) 1.0f else 0.84f,
        animationSpec = tween(durationMillis = 850, easing = FastOutSlowInEasing),
        label = "splash_logo_scale"
    )
    val logoAlpha by animateFloatAsState(
        targetValue = if (glowActive) 1.0f else 0.0f,
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label = "splash_logo_alpha"
    )
    val glowPulse by animateFloatAsState(
        targetValue = if (glowActive) 1.0f else 0.2f,
        animationSpec = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
        label = "splash_glow"
    )

    LaunchedEffect(Unit) {
        glowActive = true
        delay(1800)
        onFinished()
    }

    AnimatedVisibility(
        visible = visible,
        exit = fadeOut(animationSpec = tween(durationMillis = 550)) +
            scaleOut(targetScale = 1.06f, animationSpec = tween(durationMillis = 550))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianBlack),
            contentAlignment = Alignment.Center
        ) {
            // Radial golden glow behind emblem
            Box(
                modifier = Modifier
                    .size(280.dp)
                    .alpha(glowPulse * 0.55f)
                    .background(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                LuxuryGold.copy(alpha = 0.42f),
                                LuxuryAmber.copy(alpha = 0.14f),
                                Color.Transparent
                            )
                        ),
                        shape = CircleShape
                    )
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .scale(logoScale)
                    .alpha(logoAlpha)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_launcher_art_1797369769298),
                    contentDescription = "Logo oficial de Prime Cuts Barber Studio",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(124.dp)
                        .clip(CircleShape)
                        .border(1.5.dp, LuxuryGold.copy(alpha = 0.85f), CircleShape)
                )

                Spacer(modifier = Modifier.height(22.dp))

                Text(
                    text = "PRIME CUTS",
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = 30.sp,
                        letterSpacing = 5.sp,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = PureWhite,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "BARBER STUDIO  •  YEREMY BARBER",
                    style = MaterialTheme.typography.labelSmall.copy(
                        letterSpacing = 2.6.sp
                    ),
                    color = LuxuryGold,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "ESTÉTICA MASCULINA DE ALTA GAMA",
                    style = MaterialTheme.typography.labelSmall,
                    color = NeutralLightGray
                )
            }
        }
    }
}
