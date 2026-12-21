package ed.maevski.hwwach.common.extensions

import android.util.Log
import android.util.LruCache
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.size.Precision
import coil3.size.Scale
import coil3.size.Size
import ed.maevski.hwwach.BuildConfig
import ed.maevski.hwwach.domain.models.Photo
import me.saket.telephoto.zoomable.rememberZoomableState
import me.saket.telephoto.zoomable.zoomable
import kotlinx.coroutines.delay
import kotlin.math.sqrt

class ThumbnailCache {
    private val budget = minOf(Runtime.getRuntime().maxMemory() / 6, 32L * 1024 * 1024).toInt()
    // Allow room for 120 square ARGB thumbnails. Portrait and landscape use less.
    internal val edge = sqrt(budget / (120.0 * 4)).toInt().coerceIn(1, 256)
    private data class Entry(val painter: Painter, val bytes: Int)
    private val entries = object : LruCache<String, Entry>(budget) {
        override fun sizeOf(key: String, value: Entry) = value.bytes
    }

    internal operator fun get(key: String): Painter? = entries.get(key)?.painter

    internal fun put(key: String, painter: Painter, bytes: Long) {
        if (bytes > 0 && bytes <= budget) entries.put(key, Entry(painter, bytes.toInt()))
    }
}

@Composable
fun PriorityAsyncImage(
    photo: Photo,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    thumbnails: ThumbnailCache? = null,
) {
    PhotoImage(photo, "thumb", contentDescription, modifier, Modifier, contentScale, thumbnails)
}

@Composable
fun PriorityZoomableAsyncImage(
    photo: Photo,
    contentDescription: String?,
    modifier: Modifier = Modifier,
) = key(photo.clientId) {
    val zoom = rememberZoomableState()
    var original by remember { mutableStateOf(false) }
    val enlarged = (zoom.zoomFraction ?: 0f) > 0.02f
    LaunchedEffect(enlarged) { if (enlarged) original = true }
    PhotoImage(photo, if (original) "original" else "screen", contentDescription,
        modifier, Modifier.zoomable(zoom), ContentScale.Fit)
}

private enum class LoadState { Loading, Ready, Failed }

@Composable
private fun PhotoImage(
    photo: Photo,
    variant: String,
    description: String?,
    modifier: Modifier,
    imageModifier: Modifier,
    scale: ContentScale,
    thumbnails: ThumbnailCache? = null,
) {
    val url = photo.serverUuid?.let { "${BuildConfig.BASE_MAIN_URL}photos/$it/download" }
    val source = photo.localPath ?: url?.let { if (variant == "original") it else "$it?size=$variant" }
    val cacheKey = if (thumbnails != null && source != null) "${photo.clientId}:$source" else null
    val cached = remember(thumbnails, cacheKey) { cacheKey?.let { thumbnails?.get(it) } }
    if (cached != null) {
        Image(painter = cached, contentDescription = description, modifier = modifier, contentScale = scale)
        return
    }
    val context = LocalContext.current
    var previous by remember(photo.clientId) { mutableStateOf<Painter?>(null) }
    var attempt by remember(source) { mutableIntStateOf(0) }
    var state by remember(source, attempt) { mutableStateOf(LoadState.Loading) }
    val request = remember(source, variant, thumbnails) {
        ImageRequest.Builder(context).data(source).apply {
            if (thumbnails != null) {
                size(thumbnails.edge, thumbnails.edge)
                this.scale(Scale.FIT)
                precision(Precision.EXACT)
            }
            if (variant != "thumb") size(Size.ORIGINAL)
            if (photo.localPath == null && variant == "screen" && url != null) {
                placeholderMemoryCacheKey("$url?size=thumb")
            }
            if (source != null && photo.localPath == null) memoryCacheKey(source)
        }.build()
    }
    Box(modifier, contentAlignment = Alignment.Center) {
        Box(Modifier.fillMaxSize().then(imageModifier)) {
            key(source, attempt) {
                AsyncImage(
                    model = request, contentDescription = description, modifier = Modifier.fillMaxSize(),
                    contentScale = scale, placeholder = previous, error = previous,
                    onSuccess = {
                        if (cacheKey != null && it.result.image.shareable) {
                            thumbnails?.put(cacheKey, it.painter, it.result.image.size)
                        }
                        previous = it.painter
                        state = LoadState.Ready
                    },
                    onError = {
                        Log.w("HwWachPhoto", "Load failed: ${photo.serverUuid} $variant ${it.result.throwable.javaClass.simpleName}")
                        state = LoadState.Failed
                    },
                )
            }
        }
        when (state) {
            LoadState.Loading -> {
                var showProgress by remember(source, attempt) { mutableStateOf(thumbnails == null) }
                if (!showProgress) {
                    LaunchedEffect(source, attempt) {
                        delay(180)
                        showProgress = true
                    }
                } else {
                    CircularProgressIndicator(Modifier.size(24.dp))
                }
            }
            LoadState.Failed -> TextButton(onClick = { attempt++ }) { Text("Повторить") }
            LoadState.Ready -> Unit
        }
    }
}
