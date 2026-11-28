package gay.bellewoof.patanote.utils

import android.content.Context
import android.net.Uri
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.shakster.gifkt.GifDecoder
import com.shakster.gifkt.GifEncoder
import com.shakster.gifkt.asRandomAccess
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.io.asSink
import kotlinx.io.buffered
import java.io.File
import kotlin.io.path.Path
import kotlin.time.Duration.Companion.milliseconds

object GifUtils {
    suspend fun saveGif(context: Context, uri: Uri, frames: List<ImageBitmap>, fps: Int) {
        withContext(Dispatchers.IO) {
            val outputStream = context.contentResolver.openOutputStream(uri)
                ?: error("Cound not open $uri")
            outputStream.asSink().buffered().use { sink ->
                val encoder = GifEncoder(sink)

                frames.forEach { frame ->
                    val bitmap = frame.asAndroidBitmap()
                    val duration = (1000 / fps).milliseconds
                    encoder.writeFrame(bitmap, duration)
                }

                encoder.close()
            }
        }
    }

    suspend fun loadGif(context: Context, uri: Uri): List<ImageBitmap> {
        return withContext(Dispatchers.IO) {
            val temp = File(context.cacheDir, "import.gif")
            context.contentResolver.openInputStream(uri)?.use { input ->
                temp.outputStream().use { input.copyTo(it) }
            } ?: error("Could not read $uri")

            val result = mutableListOf<ImageBitmap>()

            val decoder = GifDecoder(Path(temp.absolutePath).asRandomAccess())
            try {
                decoder.asSequence().forEach { frame ->
                    result.add(frame.toBitmap().asImageBitmap())
                }
            } finally {
                decoder.close()
                temp.delete()
            }
            return@withContext result
        }
    }
}