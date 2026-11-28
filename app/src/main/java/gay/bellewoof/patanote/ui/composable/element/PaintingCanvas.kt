package gay.bellewoof.patanote.ui.composable.element

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.toIntSize
import gay.bellewoof.patanote.data.AppConstants
import gay.bellewoof.patanote.utils.BoundedStack
import timber.log.Timber

enum class Tools {
    Brush,
}

class PaintingCanvas(val width: Int, val height: Int) : Painter() {
    val frames = mutableStateListOf<ImageBitmap>()
    private val bitmap = ImageBitmap(width, height)
    private val canvas = Canvas(bitmap)
    private val canvasScope = CanvasDrawScope()
    private val bitmapSize = Size(width.toFloat(), height.toFloat())

    override val intrinsicSize = bitmapSize

    private var version by mutableIntStateOf(0)

    private var editHistory = BoundedStack<ImageBitmap>(10)

    private var currentColor by mutableIntStateOf(0)

    private var currentTool by mutableStateOf(Tools.Brush)

    var currentFrame by mutableIntStateOf(0)

    init {
        createNewFrame()
        drawOnto {
            drawRect(Color.White)
        }
    }

    val color: Color
        get() {
            return AppConstants.colors[currentColor]
        }

    fun startEvent() {
        Timber.i("Saved State")
        val imageState = ImageBitmap(bitmap.width, bitmap.height)
        Canvas(imageState).drawImage(bitmap, Offset.Zero, Paint())
        editHistory.push(imageState)
    }

    fun draw(position: Offset, previousPosition: Offset, startPosition: Offset, scale: Float) {
        when (currentTool) {
            Tools.Brush -> brushTool(position * scale, previousPosition * scale)
        }
    }

    private fun brushTool(position: Offset, previousPosition: Offset) {
        drawOnto {
            drawLine(
                AppConstants.colors[currentColor],
                previousPosition,
                position,
                3f,
                StrokeCap.Round
            )
        }
    }

    fun drawOnto(block: DrawScope.() -> Unit) {
        canvasScope.draw(Density(1f), LayoutDirection.Ltr, canvas, bitmapSize, block)
        version++
        saveFrame()
    }

    fun undo() {
        val lastState = editHistory.pop() ?: return
        drawOnto {
            drawImage(lastState, blendMode = BlendMode.Src)
        }
        version++
    }

    fun clear() {
        drawOnto {
            drawRect(Color.White)
        }
    }

    fun nextColor() {
        currentColor++
        if (currentColor >= AppConstants.colors.size) currentColor = 0
    }

    fun previousColor() {
        currentColor--
        if (currentColor < 0) currentColor = AppConstants.colors.size - 1
    }

    private fun copyBitmap(bitmapToCopy: ImageBitmap): ImageBitmap {
        val newBitmap = ImageBitmap(bitmapToCopy.width, bitmapToCopy.height)
        Canvas(newBitmap).drawImage(bitmapToCopy, Offset.Zero, Paint())
        return newBitmap
    }

    fun nextFrame() {
        while (frames.size < currentFrame + 2) {
            createNewFrame()
        }
        currentFrame++
        drawOnto {
            drawRect(Color.White)
            drawImage(frames[currentFrame])
        }
        Timber.i("Current frame: $currentFrame")
        editHistory.clear()
    }

    fun previousFrame() {
        if (currentFrame - 1 < 0) return
        currentFrame--
        drawOnto {
            drawRect(Color.White)
            drawImage(frames[currentFrame])
        }
        Timber.i("Current frame: $currentFrame")
        editHistory.clear()
    }

    fun reloadFrame() {
        drawOnto {
            drawRect(Color.White)
            drawImage(frames[currentFrame])
        }
        editHistory.clear()
    }

    private fun saveFrame() {
        frames[currentFrame] = copyBitmap(bitmap)
    }

    private fun createNewFrame() {
        frames.add(ImageBitmap(bitmap.width, bitmap.height))
    }

    override fun DrawScope.onDraw() {
        version
        drawImage(
            bitmap,
            dstSize = size.toIntSize(),
            filterQuality = FilterQuality.None
        )
        if (currentFrame - 1 >= 0) {
            drawImage(
                frames[currentFrame - 1],
                dstSize = size.toIntSize(),
                filterQuality = FilterQuality.None,
                blendMode = BlendMode.Darken,
                alpha = 0.5f
            )
        }
    }
}