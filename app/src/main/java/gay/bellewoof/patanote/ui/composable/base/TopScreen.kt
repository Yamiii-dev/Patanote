package gay.bellewoof.patanote.ui.composable.base

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import gay.bellewoof.patanote.data.AppConstants
import gay.bellewoof.patanote.ui.activity.main.MainViewModel
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun TopScreen(appVm: MainViewModel) {
    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (!appVm.previewing) {
            ColorPicker(
                selected = appVm.paintingCanvas.color,
                colors = AppConstants.colors
            )
            FrameStrip(appVm)
        } else {
            PreviewPlayer(appVm)
        }
    }
}

@Composable
private fun ColorPicker(selected: Color, colors: List<Color>) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        colors.forEach { color ->
            val isSelected = color == selected
            val size by animateDpAsState(if (isSelected) 44.dp else 36.dp, label = "swatch")
            Box(
                Modifier.size(44.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier =
                        Modifier
                            .size(size)
                            .shadow(if (isSelected) 6.dp else 2.dp)
                            .background(color)
                            .border(
                                width = if (isSelected) 3.dp else 1.dp,
                                color = if (isSelected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                            )
                )
            }
        }
    }
}

@Composable
private fun FrameStrip(appVm: MainViewModel) {
    Column(
        modifier = Modifier
            .fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        LazyRow(
            state = appVm.previewScrollState,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .height(153.dp)
        ) {
            itemsIndexed(appVm.paintingCanvas.frames) { index, frame ->
                val isCurrent = index == appVm.paintingCanvas.currentFrame
                val height by animateDpAsState(if (isCurrent) 150.dp else 100.dp, label = "frame")

                Box(
                    Modifier
                        .height(height)
                        .border(
                            width = if (isCurrent) 3.dp else 1.dp,
                            color = if (isCurrent) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outline,
                        )
                ) {
                    Image(
                        frame,
                        contentDescription = "Frame ${index + 1}",
                        Modifier.fillMaxHeight(),
                        contentScale = ContentScale.FillHeight
                    )
                }
            }
        }

        val primaryColor = MaterialTheme.colorScheme.primary
        val lineColor = MaterialTheme.colorScheme.outline

        Canvas(Modifier.fillMaxWidth()) {
            val canvasWidth = size.width
            drawLine(lineColor, Offset(0f, 0f), Offset(canvasWidth, 0f), 5f)

            val width = canvasWidth / appVm.paintingCanvas.frames.size
            val startPosition = appVm.paintingCanvas.currentFrame * width
            val endPosition = (appVm.paintingCanvas.currentFrame + 1) * width
            drawLine(primaryColor, Offset(startPosition, 0f), Offset(endPosition, 0f), 15f)
        }
    }
}

@Composable
private fun PreviewPlayer(appVm: MainViewModel) {
    var currentFrame by remember { mutableIntStateOf(0) }

    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black),
        contentAlignment = Alignment.Center
    ) {
        Image(
            appVm.paintingCanvas.frames[currentFrame],
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize()
        )
    }

    LaunchedEffect(Unit) {
        while (true) {
            delay((1000 / appVm.frameRate).milliseconds)
            currentFrame++
            if (currentFrame >= appVm.paintingCanvas.frames.size) currentFrame = 0
        }
    }
}