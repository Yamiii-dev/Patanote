package gay.bellewoof.patanote.ui.activity.main

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import gay.bellewoof.patanote.ui.composable.element.PaintingCanvas

class MainViewModel : ViewModel() {
    var paintingCanvas by mutableStateOf(PaintingCanvas(1, 1))

    fun CreateNewCanvas(width: Int, height: Int) {
        paintingCanvas = PaintingCanvas(width, height)
    }

    fun CreateNewCanvas() {
        paintingCanvas = PaintingCanvas(paintingCanvas.width, paintingCanvas.height)
    }

    var previewScrollState: LazyListState = LazyListState()

    var bottomScreenMenuOpen by mutableStateOf(false)

    var previewing by mutableStateOf(false)

    var frameRate by mutableIntStateOf(20)
}