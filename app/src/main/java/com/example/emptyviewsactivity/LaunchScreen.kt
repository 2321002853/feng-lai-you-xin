package com.example.emptyviewsactivity

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import kotlinx.coroutines.delay

@Composable
internal fun LaunchScreen(onFinished: () -> Unit) {
    val wind = remember { Animatable(0f) }
    val letter = remember { Animatable(0f) }
    val opacity = remember { Animatable(1f) }
    val appName = stringResource(R.string.app_name)

    LaunchedEffect(Unit) {
        wind.animateTo(1f, tween(900, easing = LinearEasing))
        letter.animateTo(1f, tween(900, easing = LinearEasing))
        delay(300)
        letter.animateTo(0f, tween(800, easing = LinearEasing))
        opacity.animateTo(0f, tween(700, easing = LinearEasing))
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer { alpha = opacity.value }
            .clearAndSetSemantics { contentDescription = appName }
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        awaitPointerEvent().changes.forEach { it.consume() }
                    }
                }
            },
    ) {
        Image(
            painter = painterResource(R.drawable.launch_background),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Image(
            painter = painterResource(R.drawable.launch_wind),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize().graphicsLayer {
                alpha = wind.value
                translationY = (-24f + (1f - wind.value) * 8f) * density
            },
        )
        Image(
            painter = painterResource(R.drawable.launch_letter),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize().graphicsLayer {
                alpha = letter.value
                translationY = -24f * density
            },
        )
    }
}
