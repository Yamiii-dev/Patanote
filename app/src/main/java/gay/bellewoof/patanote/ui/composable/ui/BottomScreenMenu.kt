package gay.bellewoof.patanote.ui.composable.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import gay.bellewoof.patanote.R
import gay.bellewoof.patanote.ui.activity.main.MainViewModel
import gay.bellewoof.patanote.ui.composable.element.UiButton

@Composable
fun BottomScreenMenu(appVm: MainViewModel, saveFile: () -> Unit, loadFile: () -> Unit, newFile: () -> Unit) {
    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.4f))
            .pointerInput(Unit) {
                detectTapGestures {
                    appVm.bottomScreenMenuOpen = false
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(0.dp),
            tonalElevation = 6.dp,
            shadowElevation = 8.dp,
            modifier = Modifier
                .padding(24.dp)
                .widthIn(max = 360.dp)
        ) {
            Column(
                Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Menu", style = MaterialTheme.typography.titleMedium)

                UiButton(
                    onClick = {
                        appVm.previewing = !appVm.previewing
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (appVm.previewing) MaterialTheme.colorScheme.error
                        else MaterialTheme.colorScheme.primary
                    )
                ) {
                    Icon(
                        painterResource(
                            if (appVm.previewing) R.drawable.ic_stop_24dp
                            else R.drawable.ic_play_arrow_24dp
                        ),
                        contentDescription = null
                    )
                }
                FrameRateSelector(appVm)
                UiButton(
                    onClick = {
                        loadFile()
                    },
                    Modifier.fillMaxWidth()
                ) {
                    Icon(painterResource(R.drawable.ic_folder_open_24dp), contentDescription = null)
                }
                UiButton(
                    onClick = {
                        newFile()
                    },
                    Modifier.fillMaxWidth()
                ) {
                    Icon(painterResource(R.drawable.ic_insert_drive_file_24dp), contentDescription = null)
                }
                UiButton(
                    onClick = {
                        saveFile()
                    },
                    Modifier.fillMaxWidth()
                ) {
                    Icon(painterResource(R.drawable.ic_save_24dp), contentDescription = null)
                }
            }
        }
    }
}

@Composable
fun FrameRateSelector(appVm: MainViewModel) {
    val textFieldState = remember { TextFieldState(appVm.frameRate.toString()) }
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        UiButton(
            onClick = {
                appVm.frameRate--
                if (appVm.frameRate < 1) appVm.frameRate = 1
            },
            modifier = Modifier.weight(0.25f)
        ) {
            Text("-")
        }
        TextField(
            appVm.frameRate.toString(),
            onValueChange = {
                appVm.frameRate = it.toIntOrNull() ?: 1
            },
            keyboardOptions = KeyboardOptions.Default.copy(keyboardType = KeyboardType.Number),
            label = {
                Text("Frame Rate")
            },
            modifier = Modifier.weight(0.5f)
        )
        UiButton(
            onClick = {
                appVm.frameRate++
            },
            modifier = Modifier.weight(0.25f)
        ) {
            Text("+")
        }
    }
}