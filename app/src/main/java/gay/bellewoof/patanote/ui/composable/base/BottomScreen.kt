package gay.bellewoof.patanote.ui.composable.base

import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import gay.bellewoof.patanote.ui.activity.main.MainViewModel
import gay.bellewoof.patanote.ui.composable.ui.BottomScreenMenu

@Composable
fun BottomScreen(appVm: MainViewModel, modifier: Modifier = Modifier, saveFile: () -> Unit, loadFile: () -> Unit, newFile: () -> Unit) {
    Box(modifier.fillMaxSize()) {
        var startDragPosition = remember { Offset.Zero }
        Image(
            painter = appVm.paintingCanvas,
            contentDescription = null,
            Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = { position ->
                            appVm.paintingCanvas.startEvent()
                            startDragPosition = position
                        },
                        onDrag = { change, _ ->
                            val scale = appVm.paintingCanvas.intrinsicSize.width / size.width
                            appVm.paintingCanvas.draw(change.position, change.previousPosition, startDragPosition, scale)
                        }
                    )
                }
        )
        if (appVm.bottomScreenMenuOpen) {
            BottomScreenMenu(appVm, saveFile, loadFile, newFile)
        }
    }
}