package gay.bellewoof.patanote.ui.activity.main

import android.hardware.display.DisplayManager
import android.net.Uri
import android.os.Bundle
import android.view.Display
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialogDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.AndroidUiDispatcher
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.lifecycleScope
import gay.bellewoof.patanote.di.AppModule
import gay.bellewoof.patanote.ui.composable.base.BottomScreen
import gay.bellewoof.patanote.ui.composable.base.TopScreen
import gay.bellewoof.patanote.ui.composable.element.UiButton
import gay.bellewoof.patanote.ui.theme.PatanoteTheme
import gay.bellewoof.patanote.utils.GifUtils
import gay.bellewoof.patanote.utils.SecondScreenPresentation
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.koin.androidx.viewmodel.ext.android.viewModel
import org.koin.core.context.startKoin
import timber.log.Timber

class MainActivity : ComponentActivity() {

    var canvasCreated by mutableStateOf(false)

    val saveLauncher = registerForActivityResult(
        contract = ActivityResultContracts.CreateDocument("image/gif")
    ) { uri: Uri? ->
        if (uri == null) return@registerForActivityResult
        lifecycleScope.launch {
            GifUtils.saveGif(applicationContext, uri, viewModel.paintingCanvas.frames, viewModel.frameRate)
        }
    }

    val openLauncher = registerForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri == null) return@registerForActivityResult
        lifecycleScope.launch {
            val frames = GifUtils.loadGif(applicationContext, uri)
            viewModel.paintingCanvas.frames.clear()
            viewModel.paintingCanvas.frames.addAll(frames)
            viewModel.paintingCanvas.reloadFrame()
            viewModel.paintingCanvas.currentFrame = 0
            viewModel.previewScrollState.scrollToItem(0)
        }
    }

    private var presentation: SecondScreenPresentation? = null
    private val viewModel: MainViewModel by viewModel()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        startKoin {
            modules(AppModule)
        }

        Timber.plant(Timber.DebugTree())

        val windowInsetsController = WindowCompat.getInsetsController(window, window.decorView)

        windowInsetsController.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE

        windowInsetsController.hide(WindowInsetsCompat.Type.systemBars())

        enableEdgeToEdge()
        setContent {
            PatanoteTheme {
                TopScreen(viewModel)
            }
        }
    }

    fun CreateStartingCanvas(width: Int, height: Int) {
        if (!canvasCreated) {
            viewModel.CreateNewCanvas(width, height)
        }
    }

    override fun onStart() {
        super.onStart()
        val dm = getSystemService(DisplayManager::class.java)
        val secondScreen = dm.displays.firstOrNull { it.displayId != Display.DEFAULT_DISPLAY }

        val width = (secondScreen?.width ?: 0) / 5
        val height = (secondScreen?.height ?: 0) / 5
        if (secondScreen != null) {
            CreateStartingCanvas(width, height)
            canvasCreated = true
            presentation = SecondScreenPresentation(this, secondScreen) {
                var confirmationDialogOpen by remember { mutableStateOf(false) }
                PatanoteTheme {
                    BottomScreen(
                        viewModel, Modifier,
                        {
                            saveLauncher.launch("animation.gif")
                        },
                        {
                            openLauncher.launch(arrayOf("image/gif"))
                        },
                        {
                            confirmationDialogOpen = !confirmationDialogOpen
                        }
                    )
                    ConfirmationDialog(confirmationDialogOpen) {
                        confirmationDialogOpen = false
                    }
                }
            }.also { it.show() }
        }
    }

    @Composable
    private fun ConfirmationDialog(confirmationDialogOpen: Boolean, onCancel: () -> Unit) {
        if (confirmationDialogOpen) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.5f))
                    .pointerInput(Unit) { detectTapGestures { onCancel() } },
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    modifier = Modifier
                        .wrapContentSize()
                        .widthIn(0.dp, 400.dp),
                    shape = RoundedCornerShape(0.dp),
                    tonalElevation = AlertDialogDefaults.TonalElevation,
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("You're about to erase any existing work.\nContinue?")
                        Spacer(modifier = Modifier.height(24.dp))
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
                        ) {
                            UiButton(
                                onClick = { onCancel() },
                            ) {
                                Text("Cancel")
                            }
                            UiButton(
                                onClick = {
                                    viewModel.CreateNewCanvas()
                                    onCancel()
                                },
                            ) {
                                Text("Ok")
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onStop() {
        presentation?.dismiss()
        presentation = null
        super.onStop()
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        when (keyCode) {
            KeyEvent.KEYCODE_BUTTON_B -> {
                viewModel.paintingCanvas.undo()
                return true
            }

            KeyEvent.KEYCODE_BUTTON_X -> {
                viewModel.paintingCanvas.clear()
                return true
            }

            KeyEvent.KEYCODE_BUTTON_R1 -> {
                viewModel.paintingCanvas.nextColor()
                return true
            }

            KeyEvent.KEYCODE_BUTTON_L1 -> {
                viewModel.paintingCanvas.previousColor()
                return true
            }

            KeyEvent.KEYCODE_DPAD_RIGHT -> {
                viewModel.paintingCanvas.nextFrame()
                lifecycleScope.launch {
                    withContext(AndroidUiDispatcher.Main) {
                        viewModel.previewScrollState.animateScrollToItem(viewModel.paintingCanvas.currentFrame)
                    }
                }
                return true
            }

            KeyEvent.KEYCODE_DPAD_LEFT -> {
                viewModel.paintingCanvas.previousFrame()
                lifecycleScope.launch {
                    withContext(AndroidUiDispatcher.Main) {
                        viewModel.previewScrollState.animateScrollToItem(viewModel.paintingCanvas.currentFrame)
                    }
                }
                return true
            }

            KeyEvent.KEYCODE_BUTTON_SELECT -> {
                viewModel.bottomScreenMenuOpen = !viewModel.bottomScreenMenuOpen
                return true
            }
        }
        return super.onKeyDown(keyCode, event)
    }
}