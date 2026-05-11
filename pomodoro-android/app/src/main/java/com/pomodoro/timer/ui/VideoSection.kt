package com.pomodoro.timer.ui

import android.annotation.SuppressLint
import android.net.Uri
import android.webkit.WebChromeClient
import android.webkit.WebView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import com.pomodoro.timer.viewmodel.VideoCommand

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun VideoSection(
    videoUrl: String,
    command: VideoCommand?,
    onCommandConsumed: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val webViewRef = remember { mutableStateOf<WebView?>(null) }
    val currentVideoId = remember(videoUrl) { extractYouTubeId(videoUrl) }
    val playerHtml = remember(currentVideoId) {
        currentVideoId?.let { buildYouTubePlayerHtml(it) }
    }

    LaunchedEffect(command) {
        val wv = webViewRef.value ?: return@LaunchedEffect
        val js = when (command) {
            VideoCommand.Play -> "if(window.player && player.playVideo) { player.playVideo(); }"
            VideoCommand.Pause -> "if(window.player && player.pauseVideo) { player.pauseVideo(); }"
            VideoCommand.Stop -> "if(window.player && player.stopVideo) { player.stopVideo(); }"
            null -> return@LaunchedEffect
        }
        wv.evaluateJavascript(js, null)
        onCommandConsumed()
    }

    DisposableEffect(Unit) {
        onDispose {
            webViewRef.value?.destroy()
            webViewRef.value = null
        }
    }

    AndroidView(
        modifier = modifier,
        factory = {
            WebView(context).apply {
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.mediaPlaybackRequiresUserGesture = false
                webChromeClient = WebChromeClient()
                if (playerHtml != null) {
                    loadDataWithBaseURL(
                        "https://www.youtube.com",
                        playerHtml,
                        "text/html",
                        "utf-8",
                        null,
                    )
                }
                webViewRef.value = this
            }
        },
        update = { wv ->
            if (playerHtml != null && wv.url == null) {
                wv.loadDataWithBaseURL(
                    "https://www.youtube.com",
                    playerHtml,
                    "text/html",
                    "utf-8",
                    null,
                )
            }
        },
    )
}

fun extractYouTubeId(url: String): String? {
    if (url.isBlank()) return null
    return try {
        val uri = Uri.parse(url)
        val host = uri.host?.removePrefix("www.") ?: return null
        when {
            host == "youtu.be" -> uri.pathSegments.firstOrNull()
            host == "youtube.com" || host == "m.youtube.com" -> when {
                uri.pathSegments.firstOrNull() == "embed" -> uri.pathSegments.getOrNull(1)
                uri.pathSegments.firstOrNull() == "shorts" -> uri.pathSegments.getOrNull(1)
                else -> uri.getQueryParameter("v")
            }
            else -> null
        }
    } catch (_: Exception) {
        null
    }
}

private fun buildYouTubePlayerHtml(videoId: String): String = """
<!DOCTYPE html>
<html>
<head>
  <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0">
  <style>
    * { margin: 0; padding: 0; box-sizing: border-box; }
    body { background: #000; width: 100vw; height: 100vh; overflow: hidden; }
    #player { width: 100%; height: 100%; }
  </style>
</head>
<body>
  <div id="player"></div>
  <script>
    var tag = document.createElement('script');
    tag.src = 'https://www.youtube.com/iframe_api';
    var firstScriptTag = document.getElementsByTagName('script')[0];
    firstScriptTag.parentNode.insertBefore(tag, firstScriptTag);

    var player;
    function onYouTubeIframeAPIReady() {
      player = new YT.Player('player', {
        videoId: '$videoId',
        playerVars: {
          autoplay: 0,
          controls: 1,
          rel: 0,
          modestbranding: 1,
          playsinline: 1
        },
        events: {
          onReady: function(e) { window.player = e.target; }
        }
      });
    }
  </script>
</body>
</html>
""".trimIndent()
