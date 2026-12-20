package com.ooredoo_robot_app.ui.components

import com.ooredoo_robot_app.R
import androidx.compose.ui.res.stringResource
import android.annotation.SuppressLint
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.VideoView
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import com.ooredoo_robot_app.core.design_system.theme.BrandRed
import com.ooredoo_robot_app.core.design_system.theme.OoredooShapes
import com.ooredoo_robot_app.core.design_system.theme.OoredooTheme
import com.ooredoo_robot_app.core.design_system.theme.Ooredoo_Robot_AppTheme
import com.ooredoo_robot_app.core.design_system.theme.PillShape
import com.ooredoo_robot_app.core.design_system.theme.RoundShape
import com.ooredoo_robot_app.utils.PreviewDimen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.URL
import java.util.Locale

/**
 * Plays direct video URLs with Android's native player and YouTube URLs in an embedded player.
 */
@Composable
fun OoredooVideoView(
    videoUrl: String,
    modifier: Modifier = Modifier,
    title: String = "How to set up your eSIM",
    subtitle: String = "Step-by-step · English & Arabic captions",
    duration: String = "1:24"
)
{
    val youtubeVideoId = remember(videoUrl) { extractYouTubeVideoId(videoUrl) }
    if (youtubeVideoId == null) {
        DirectVideoPlayer(videoUrl = videoUrl, modifier = modifier)
        return
    }

    val spacing = OoredooTheme.spacing
    var isPlaying by remember(videoUrl) { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(390f / 210f)
            .clip(OoredooShapes.extraLarge)
            .background(Color(0xFF1A1A1A))
    ) {
        if (isPlaying) {
            YouTubePlayer(videoId = youtubeVideoId, modifier = Modifier.fillMaxSize())
        } else {
            val thumbnail = rememberYouTubeThumbnail(youtubeVideoId)

            ConstraintLayout(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable { isPlaying = true }
            ) {
                val (thumbnailRef, overlayRef, playRef, durationRef, titleRef, subtitleRef) = createRefs()

                /* Thumbnail (dark background shows while it loads, or offline) */
                thumbnail?.let {
                    Image(
                        bitmap = it,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.constrainAs(thumbnailRef) {
                            start.linkTo(parent.start)
                            end.linkTo(parent.end)
                            top.linkTo(parent.top)
                            bottom.linkTo(parent.bottom)
                            width = Dimension.fillToConstraints
                            height = Dimension.fillToConstraints
                        }
                    )
                }

                /* Dark gradient at the bottom so the text is readable */
                Box(
                    modifier = Modifier
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.85f))
                            )
                        )
                        .constrainAs(overlayRef) {
                            start.linkTo(parent.start)
                            end.linkTo(parent.end)
                            top.linkTo(parent.top)
                            bottom.linkTo(parent.bottom)
                            width = Dimension.fillToConstraints
                            height = Dimension.fillToConstraints
                        }
                )

                /* Play button */
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(96.dp)
                        .clip(RoundShape)
                        .background(BrandRed)
                        .constrainAs(playRef) {
                            start.linkTo(parent.start)
                            end.linkTo(parent.end)
                            top.linkTo(parent.top)
                            bottom.linkTo(parent.bottom)
                        }
                ) {
                    // FIXME: replace the Material play icon with the play icon from Figma
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = stringResource(R.string.video_play_description),
                        tint = Color.White,
                        modifier = Modifier.size(56.dp)
                    )
                }

                /* Duration chip */
                DurationChip(
                    text = duration,
                    modifier = Modifier.constrainAs(durationRef) {
                        end.linkTo(parent.end, margin = spacing.md)
                        top.linkTo(parent.top, margin = spacing.md)
                    }
                )

                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    modifier = Modifier.constrainAs(titleRef) {
                        start.linkTo(parent.start, margin = spacing.lg)
                        end.linkTo(parent.end, margin = spacing.lg)
                        bottom.linkTo(subtitleRef.top, margin = spacing.xs)
                        width = Dimension.fillToConstraints
                    }
                )

                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.75f),
                    modifier = Modifier.constrainAs(subtitleRef) {
                        start.linkTo(titleRef.start)
                        end.linkTo(titleRef.end)
                        bottom.linkTo(parent.bottom, margin = spacing.lg)
                        width = Dimension.fillToConstraints
                    }
                )
            }
        }
    }
}

@Composable
private fun DirectVideoPlayer(videoUrl: String, modifier: Modifier) {
    var playbackError by remember(videoUrl) { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(390f / 210f)
            .clip(OoredooShapes.extraLarge)
            .background(Color.Black)
    ) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { context ->
                VideoView(context).apply {
                    tag = videoUrl
                    setOnPreparedListener { player -> player.start() }
                    setOnErrorListener { _, what, extra ->
                        playbackError = true
                        Log.e("OoredooVideoView", "Video playback failed (what=$what, extra=$extra)")
                        true
                    }
                    setVideoURI(Uri.parse(videoUrl))
                }
            },
            update = { view ->
                if (view.tag != videoUrl) {
                    playbackError = false
                    view.tag = videoUrl
                    view.stopPlayback()
                    view.setVideoURI(Uri.parse(videoUrl))
                }
            },
            onRelease = VideoView::stopPlayback
        )
        if (playbackError) {
            Text(
                text = stringResource(R.string.idle_video_error),
                color = Color.White,
                modifier = Modifier.align(Alignment.Center)
            )
        }
    }
}

private fun extractYouTubeVideoId(videoUrl: String): String? {
    val uri = Uri.parse(videoUrl)
    val host = uri.host?.lowercase(Locale.ROOT) ?: return null
    val pathSegments = uri.pathSegments

    val videoId = when {
        host == "youtu.be" -> pathSegments.firstOrNull()
        host in YOUTUBE_HOSTS && uri.path == "/watch" -> uri.getQueryParameter("v")
        host in YOUTUBE_HOSTS && pathSegments.firstOrNull()?.let { it in YOUTUBE_VIDEO_PATHS } == true ->
            pathSegments.getOrNull(1)
        else -> null
    }

    return videoId?.takeIf { it.isNotBlank() && it.matches(YOUTUBE_ID_REGEX) }
}

private val YOUTUBE_HOSTS = setOf(
    "youtube.com",
    "www.youtube.com",
    "m.youtube.com",
    "music.youtube.com",
    "youtube-nocookie.com",
    "www.youtube-nocookie.com"
)
private val YOUTUBE_VIDEO_PATHS = setOf("embed", "shorts", "live", "v")
private val YOUTUBE_ID_REGEX = Regex("[A-Za-z0-9_-]{6,}")

/** Small dark pill with a clock icon and the video length. */
@Composable
private fun DurationChip(text: String, modifier: Modifier = Modifier) {
    ConstraintLayout(
        modifier = modifier
            .clip(PillShape)
            .background(Color.Black.copy(alpha = 0.6f))
            .padding(horizontal = OoredooTheme.spacing.sm, vertical = OoredooTheme.spacing.xs)
    ) {
        val (iconRef, textRef) = createRefs()

        // FIXME: replace the Material icon with the clock icon from Figma
        Icon(
            imageVector = Icons.Default.Refresh,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier
                .size(18.dp)
                .constrainAs(iconRef) {
                    start.linkTo(parent.start)
                    top.linkTo(parent.top)
                    bottom.linkTo(parent.bottom)
                }
        )
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = Color.White,
            modifier = Modifier.constrainAs(textRef) {
                start.linkTo(iconRef.end, margin = OoredooTheme.spacing.xs)
                end.linkTo(parent.end)
                top.linkTo(parent.top)
                bottom.linkTo(parent.bottom)
            }
        )
    }
}

/**
 * Loads the YouTube thumbnail (no library needed, it is just an image URL).
 * Returns null while loading, when offline, and in Android Studio previews.
 */
@Composable
private fun rememberYouTubeThumbnail(videoId: String): ImageBitmap? {
    if (LocalInspectionMode.current) return null

    val thumbnail by produceState<ImageBitmap?>(initialValue = null, videoId) {
        value = withContext(Dispatchers.IO) {
            // maxresdefault does not exist for every video, hqdefault always does
            listOf("maxresdefault", "hqdefault").firstNotNullOfOrNull { name ->
                runCatching {
                    URL("https://img.youtube.com/vi/$videoId/$name.jpg").openStream().use {
                        BitmapFactory.decodeStream(it)?.asImageBitmap()
                    }
                }.getOrNull()
            }
        }
    }
    return thumbnail
}

/** The embedded YouTube player (an iframe inside a WebView), starts playing automatically. */
@SuppressLint("SetJavaScriptEnabled")


@Composable
fun YouTubePlayer(
    videoId: String,
    modifier: Modifier = Modifier
) {
    AndroidView(
        modifier = modifier,
        factory = { context ->
            WebView(context).apply {
                setBackgroundColor(android.graphics.Color.BLACK)

                settings.apply {
                    javaScriptEnabled = true
                    domStorageEnabled = true
                    mediaPlaybackRequiresUserGesture = false
                }

                webViewClient = WebViewClient()
                webChromeClient = WebChromeClient()

                loadUrl("https://www.youtube.com/embed/$videoId?autoplay=1&playsinline=1&rel=0")
            }
        },
        onRelease = { webView ->
            webView.stopLoading()
            webView.loadUrl("about:blank")
            webView.destroy()
        }
    )
}


//@Composable
//private fun YouTubePlayer(videoId: String, modifier: Modifier = Modifier) {
////    if (LocalInspectionMode.current) {
////        Box(
////            modifier = modifier.background(Color.Black)
////        )
////        return
////    }
//
//    val context = LocalContext.current
//
//    if (LocalInspectionMode.current) {
//        Box(modifier = modifier.background(Color.Black))
//        return
//    }
//
//    AndroidView(
//        modifier = modifier,
//        factory = { context ->
//
//            WebView(context).apply {
//
//                setBackgroundColor(android.graphics.Color.BLACK)
//
//                settings.apply {
//                    javaScriptEnabled = true
//                    domStorageEnabled = true
//                    mediaPlaybackRequiresUserGesture = false
//                }
//
//                webViewClient = object : WebViewClient() {
//
//                    override fun onReceivedError(
//                        view: WebView,
//                        request: WebResourceRequest,
//                        error: WebResourceError
//                    ) {
//                        Log.e(
//                            "YouTubePlayer",
//                            "Web error: ${error.description}"
//                        )
//                    }
//                }
//
//                webChromeClient = object : WebChromeClient() {
//
//                    override fun onConsoleMessage(
//                        message: ConsoleMessage
//                    ): Boolean {
//                        Log.d(
//                            "YouTubePlayer",
//                            "JS: ${message.message()}"
//                        )
//                        return true
//                    }
//                }
//
//                val html = """
//                    <!DOCTYPE html>
//                    <html>
//                    <head>
//                        <meta name="viewport"
//                              content="width=device-width,
//                              initial-scale=1.0">
//
//                        <style>
//                            html, body {
//                                margin: 0;
//                                padding: 0;
//                                width: 100%;
//                                height: 100%;
//                                background: black;
//                                overflow: hidden;
//                            }
//
//                            #player {
//                                width: 100%;
//                                height: 100%;
//                            }
//                        </style>
//                    </head>
//
//                    <body>
//                        <div id="player"></div>
//
//                        <script>
//                            var tag = document.createElement('script');
//                            tag.src =
//                              "https://www.youtube.com/iframe_api";
//
//                            document.head.appendChild(tag);
//
//                            var player;
//
//                            function onYouTubeIframeAPIReady() {
//
//                                player = new YT.Player('player', {
//                                    width: '100%',
//                                    height: '100%',
//
//                                    videoId: '$videoId',
//
//                                    playerVars: {
//                                        autoplay: 1,
//                                        playsinline: 1,
//                                        rel: 0,
//                                        controls: 1
//                                    },
//
//                                    events: {
//                                        onReady: function(event) {
//                                            console.log(
//                                                'YouTube player ready'
//                                            );
//                                            event.target.playVideo();
//                                        },
//
//                                        onError: function(event) {
//                                            console.error(
//                                                'YouTube error code: '
//                                                + event.data
//                                            );
//                                        }
//                                    }
//                                });
//                            }
//                        </script>
//                    </body>
//                    </html>
//                """.trimIndent()
//
//                loadDataWithBaseURL(
//                    "https://www.youtube.com",
//                    html,
//                    "text/html",
//                    "UTF-8",
//                    null
//                )
//            }
//        },
//
//        onRelease = { webView ->
//            webView.stopLoading()
//            webView.loadUrl("about:blank")
//            webView.destroy()
//        }
//    )
//
//
//
//
////    if (LocalInspectionMode.current) {
////        Box(modifier = modifier.background(Color.Black))
////        return
////    }
////
////    AndroidView(
////        modifier = modifier,
////        factory = { context ->
////            WebView(context).apply {
////                setBackgroundColor(android.graphics.Color.BLACK)
////                settings.javaScriptEnabled = true
////                settings.mediaPlaybackRequiresUserGesture = false
////                webViewClient = WebViewClient()
////                webChromeClient = WebChromeClient()
////
////                val html = """
////                    <html><body style="margin:0;background:#000">
////                    <iframe width="100%" height="100%" frameborder="0" allowfullscreen
////                        allow="autoplay; encrypted-media"
////                        src="https://www.youtube.com/embed/$videoId?autoplay=1&playsinline=1&rel=0">
////                    </iframe>
////                    </body></html>
////                """.trimIndent()
////                // the youtube.com base URL lets the embed identify the app (avoids "video unavailable")
////                loadDataWithBaseURL("https://www.youtube.com", html, "text/html", "utf-8", null)
////            }
////        },
////        // stop playback and free the WebView when the card leaves the screen or is tapped away
////        onRelease = { webView ->
////            webView.loadUrl("about:blank")
////            webView.destroy()
////        }
////    )
//}

@Preview(
    showBackground = true,
    backgroundColor = 0xFFF6F4F3,
    name = PreviewDimen.name,
    device = PreviewDimen.device
)
@Composable
fun OoredooVideoViewPreview() {
    Ooredoo_Robot_AppTheme(darkTheme = false) {
        OoredooVideoView(
            videoUrl = "https://www.youtube.com/watch?v=dQw4w9WgXcQ",
            modifier = Modifier.padding(24.dp)
        )
    }
}
