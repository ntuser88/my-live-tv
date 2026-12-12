
package com.mylivetv.malaysia

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.ParserException
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.datasource.HttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.ui.PlayerView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.SocketTimeoutException
import java.net.URL

private const val PLAYLIST_URL =
    "https://raw.githubusercontent.com/ntuser88/my-live-tv/main/playlist.m3u"

private const val DEFAULT_USER_AGENT =
    "Mozilla/5.0 (Linux; Android 15) AppleWebKit/537.36 " +
    "(KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36"

private val DarkBg = Color(0xFF090E1A)
private val CardBg = Color(0xFF172238)
private val Accent = Color(0xFF00C8FF)
private val SelectedChannelBg = Color(0xFF087FA5)
private val SelectedChannelBorder = Color(0xFF80E5FF)
private val FocusChannelBg = Color(0xFF00C8FF)
private val FocusChannelBorder = Color.White

data class Channel(
    val name: String,
    val category: String,
    val url: String = "",
    val pageUrl: String = "",
    val userAgent: String = "",
    val referrer: String = ""
)

private val defaultChannels = listOf(
    Channel("TV1", "Nasional",
        pageUrl = "https://rtmklik.rtm.gov.my/live/tv/tv1"),
    Channel("TV2", "Nasional",
        pageUrl = "https://rtmklik.rtm.gov.my/live/tv/tv2"),
    Channel("TV Okey", "Nasional",
        pageUrl = "https://rtmklik.rtm.gov.my/live/tv/tvokey"),
    Channel("Berita RTM", "Berita",
        pageUrl = "https://rtmklik.rtm.gov.my/live/tv/beritartm"),
    Channel("Sukan RTM", "Sukan",
        pageUrl = "https://rtmklik.rtm.gov.my/live/tv/sukanrtm"),
    Channel("TV6", "Nasional",
        pageUrl = "https://rtmklik.rtm.gov.my/"),

    // MEDIA PRIMA
    Channel("TV3", "Hiburan",
        pageUrl = "https://tvmalay.my/tv3/"),
    Channel("8TV", "Hiburan",
        pageUrl = "https://browse.tonton.com.my/live/8tv"),
    Channel("TV9", "Hiburan",
        pageUrl = "https://browse.tonton.com.my/live/tv9"),

    // BERITA
    Channel("Bernama TV", "Berita",
        pageUrl = "https://www.youtube.com/watch?v=xhOiKF1eCI0"),

    // SALURAN TAMBAHAN
    Channel("Awesome TV", "Hiburan",
        pageUrl = "https://awesometv.my/livetv"),
    Channel("TV AlHijrah", "Nasional"),
    Channel("TVS", "Nasional"),
    Channel("Suke TV", "Hiburan")
)

private fun cleanChannelName(name: String): String {
    return name.substringBefore(" [").trim()
}

private fun parseM3U(content: String): List<Channel> {
    val result = mutableListOf<Channel>()
    var name = ""
    var userAgent = ""
    var referrer = ""

    content.lineSequence().forEach { raw ->
        val line = raw.trim()

        when {
            line.startsWith("#EXTVLCOPT:", true) -> {
                val option = line.substringAfter(":")
                val key = option.substringBefore("=")
                    .trim().lowercase()
                val value = option.substringAfter("=", "").trim()

                when (key) {
                    "http-user-agent" -> userAgent = value
                    "http-referrer" -> referrer = value
                }
            }

            line.startsWith("#EXTINF", true) -> {
                name = cleanChannelName(
                    line.substringAfterLast(",").trim()
                )
            }

            (line.startsWith("http://", true) ||
             line.startsWith("https://", true)) &&
                name.isNotBlank() -> {

                result.add(
                    Channel(
                        name = name,
                        category = "Lain-lain",
                        url = line,
                        userAgent = userAgent,
                        referrer = referrer
                    )
                )

                name = ""
                userAgent = ""
                referrer = ""
            }
        }
    }

    return result
}

private suspend fun loadPlaylist(): List<Channel> {
    return withContext(Dispatchers.IO) {
        val connection =
            URL(PLAYLIST_URL).openConnection() as HttpURLConnection

        try {
            connection.connectTimeout = 15000
            connection.readTimeout = 20000
            connection.requestMethod = "GET"
            connection.setRequestProperty(
                "User-Agent", "MY-LIVE-TV/7.0"
            )

            if (connection.responseCode !in 200..299) {
                throw Exception("Kod pelayan: ${connection.responseCode}")
            }

            val content = connection.inputStream
                .bufferedReader()
                .use { it.readText() }

            if (!content.trimStart().startsWith("#EXTM3U")) {
                throw Exception("Fail M3U tidak sah.")
            }

            parseM3U(content)
        } finally {
            connection.disconnect()
        }
    }
}

private fun mergeChannels(playlist: List<Channel>): List<Channel> {
    return defaultChannels.map { default ->

        // TV3 mesti menggunakan laman WebView.
        // Jangan ambil pautan token M3U yang mungkin luput.
        if (default.name.equals("TV3", ignoreCase = true)) {
            default
        } else {
            val match = playlist.firstOrNull {
                cleanChannelName(it.name).equals(
                    default.name,
                    ignoreCase = true
                )
            }

            if (match != null) {
                default.copy(
                    url = match.url,
                    userAgent = match.userAgent,
                    referrer = match.referrer
                )
            } else {
                default
            }
        }
    }
}

private fun createChannelMediaSource(
    context: android.content.Context,
    channel: Channel
): androidx.media3.exoplayer.source.MediaSource {

    val selectedUserAgent =
        channel.userAgent.ifBlank { DEFAULT_USER_AGENT }

    val headers = mutableMapOf<String, String>()

    if (channel.referrer.isNotBlank()) {
        headers["Referer"] = channel.referrer

        try {
            val referrerUri = Uri.parse(channel.referrer)
            val scheme = referrerUri.scheme
            val host = referrerUri.host

            if (!scheme.isNullOrBlank() && !host.isNullOrBlank()) {
                headers["Origin"] = "$scheme://$host"
            }
        } catch (_: Exception) {
        }
    }

    val httpFactory = DefaultHttpDataSource.Factory()
        .setUserAgent(selectedUserAgent)
        .setAllowCrossProtocolRedirects(true)
        .setDefaultRequestProperties(headers)

    val mediaSourceFactory = DefaultMediaSourceFactory(context)
        .setDataSourceFactory(httpFactory)

    val mediaItem = MediaItem.Builder()
        .setUri(channel.url)
        .apply {
            if (channel.url.substringBefore("?")
                    .endsWith(".m3u8", true)
            ) {
                setMimeType(MimeTypes.APPLICATION_M3U8)
            }
        }
        .build()

    return mediaSourceFactory.createMediaSource(mediaItem)
}

private fun formatPlaybackError(error: PlaybackException): String {
    var cause: Throwable? = error

    while (cause != null) {
        val currentCause = cause

        when (currentCause) {
            is HttpDataSource.InvalidResponseCodeException -> {
                return when (currentCause.responseCode) {
                    401 -> "HTTP 401: Pelayan memerlukan pengesahan."
                    403 -> "HTTP 403: Akses ditolak oleh pelayan."
                    404 -> "HTTP 404: Pautan siaran tidak dijumpai."
                    408 -> "HTTP 408: Sambungan terlalu lama."
                    429 -> "HTTP 429: Terlalu banyak permintaan."
                    in 500..599 ->
                        "HTTP ${currentCause.responseCode}: Masalah pelayan."
                    else ->
                        "HTTP ${currentCause.responseCode}: Permintaan gagal."
                }
            }

            is SocketTimeoutException ->
                return "TIMEOUT: Pelayan tidak memberi respons."

            is ParserException ->
                return "FORMAT: Format video tidak dapat dibaca."
        }

        cause = currentCause.cause
    }

    return "Ralat ${error.errorCodeName}: " +
        (error.message ?: "Tidak diketahui")
}

private fun channelInitial(name: String): String {
    return when (name) {
        "TV Okey" -> "OKEY"
        "Berita RTM" -> "BERITA"
        "Sukan RTM" -> "SUKAN"
        "Bernama TV" -> "BERNAMA"
        "Awesome TV" -> "AWESOME"
        "TV AlHijrah" -> "ALHIJRAH"
        "TVS" -> "TVS"
        "Suke TV" -> "SUKE"
        else -> name.uppercase()
    }
}

private fun channelColor(name: String): Color {
    return when (name) {
        "TV1" -> Color(0xFF1565C0)
        "TV2" -> Color(0xFF7B1FA2)
        "TV Okey" -> Color(0xFF00897B)
        "Berita RTM" -> Color(0xFFB71C1C)
        "Sukan RTM" -> Color(0xFF2E7D32)
        "TV6" -> Color(0xFFEF6C00)
        "TV3" -> Color(0xFF3949AB)
        "8TV" -> Color(0xFFAD1457)
        "TV9" -> Color(0xFF00838F)
        "Bernama TV" -> Color(0xFF455A64)
        "Awesome TV" -> Color(0xFF6A1B9A)
        "TV AlHijrah" -> Color(0xFF00897B)
        "TVS" -> Color(0xFF1565C0)
        "Suke TV" -> Color(0xFFE65100)
        else -> Color(0xFF263750)
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MyLiveTV()
        }
    }
}

@Composable
private fun ChannelLogo(
    channel: Channel,
    size: androidx.compose.ui.unit.Dp = 52.dp
) {
    Box(
        modifier = Modifier
            .size(size)
            .background(
                channelColor(channel.name),
                RoundedCornerShape(12.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            channelInitial(channel.name),
            color = Color.White,
            fontSize = if (channel.name.length > 7) 9.sp else 16.sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

// WEBVIEW DALAMAN - COOKIE, JAVASCRIPT DAN SESI LAMAN
@Composable
private fun WebChannelView(
    url: String,
    modifier: Modifier = Modifier,
    onWebViewCreated: (WebView) -> Unit,
    onStreamUrlDetected: (String) -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current

    AndroidView(
        modifier = modifier,
        factory = { viewContext ->
            WebView(viewContext).apply {

                onWebViewCreated(this)

                settings.apply {
                    javaScriptEnabled = true
                    domStorageEnabled = true
                    databaseEnabled = true

                    mediaPlaybackRequiresUserGesture = false
                    loadsImagesAutomatically = true
                    javaScriptCanOpenWindowsAutomatically = true
                    setSupportMultipleWindows(false)

                    mixedContentMode =
                        WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE

                    cacheMode = WebSettings.LOAD_DEFAULT
                    builtInZoomControls = false
                    displayZoomControls = false
                }

                // PEMBETULAN: gunakan this, bukan this@WebView
                CookieManager.getInstance().apply {
                    setAcceptCookie(true)
                    setAcceptThirdPartyCookies(this@WebChannelView, true)
                }

                webChromeClient = WebChromeClient()

                webViewClient = object : WebViewClient() {

                    override fun shouldInterceptRequest(
                        view: WebView?,
                        request: WebResourceRequest?
                    ): WebResourceResponse? {

                        val target =
                            request?.url?.toString() ?: ""

                        val path = Uri.parse(target)
                            .path?.lowercase() ?: ""

                        if (
                            path.endsWith(".m3u8") ||
                            path.endsWith(".mpd")
                        ) {
                            Handler(Looper.getMainLooper()).post {
                                onStreamUrlDetected(target)
                            }
                        }

                        return super.shouldInterceptRequest(view, request)
                    }

                    override fun shouldOverrideUrlLoading(
                        view: WebView?,
                        request: WebResourceRequest?
                    ): Boolean {
                        val target =
                            request?.url?.toString() ?: return false

                        return if (
                            target.startsWith("http://") ||
                            target.startsWith("https://")
                        ) {
                            false
                        } else {
                            try {
                                context.startActivity(
                                    Intent(
                                        Intent.ACTION_VIEW,
                                        Uri.parse(target)
                                    )
                                )
                            } catch (_: Exception) {
                            }
                            true
                        }
                    }
                }

                tag = url
                loadUrl(url)
            }
        },
        update = { view ->
            onWebViewCreated(view)

            if (view.tag != url) {
                view.tag = url
                view.loadUrl(url)
            }
        }
    )
}

@Composable
fun MyLiveTV() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = rememberCoroutineScope()

    val exoPlayer = remember {
        ExoPlayer.Builder(context).build()
    }

    DisposableEffect(exoPlayer) {
        onDispose {
            exoPlayer.release()
        }
    }

    var channels by remember {
        mutableStateOf(defaultChannels)
    }

    var currentChannel by remember {
        mutableStateOf<Channel?>(null)
    }

    var loading by remember { mutableStateOf(false) }
    var loaded by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var fullscreen by remember { mutableStateOf(false) }
    var webPageUrl by remember { mutableStateOf("") }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    var detectedStreamUrl by remember {
        mutableStateOf("")
    }

    DisposableEffect(exoPlayer) {
        val playerListener = object : Player.Listener {

            override fun onPlayerError(error: PlaybackException) {
                errorMessage =
                    "${currentChannel?.name ?: "Siaran"}: " +
                    formatPlaybackError(error)
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_BUFFERING ||
                    playbackState == Player.STATE_READY
                ) {
                    errorMessage = ""
                }
            }
        }

        exoPlayer.addListener(playerListener)

        onDispose {
            exoPlayer.removeListener(playerListener)
        }
    }

    fun closeWebPlayer() {
        webViewRef?.stopLoading()
        webViewRef?.destroy()
        webViewRef = null
        webPageUrl = ""
    }

    fun closePlayer() {
        closeWebPlayer()
        exoPlayer.pause()
        exoPlayer.clearMediaItems()
        currentChannel = null
        fullscreen = false
        detectedStreamUrl = ""
    }

    fun refreshPlaylist() {
        if (loading) return

        scope.launch {
            loading = true
            errorMessage = ""

            try {
                val playlist = loadPlaylist()
                channels = mergeChannels(playlist)
                loaded = true

                closePlayer()
                exoPlayer.stop()

                val available = channels.count {
                    it.url.isNotBlank()
                }

                if (available == 0) {
                    errorMessage =
                        "Playlist dimuatkan. Pautan M3U belum tersedia."
                }
            } catch (e: Exception) {
                errorMessage =
                    "Gagal memuat playlist: ${e.message}"
            } finally {
                loading = false
            }
        }
    }

    LaunchedEffect(Unit) {
        refreshPlaylist()
    }

    BackHandler(enabled = fullscreen || currentChannel != null) {
        if (fullscreen) {
            fullscreen = false
        } else if (webPageUrl.isNotBlank()) {
            val browser = webViewRef

            if (browser != null && browser.canGoBack()) {
                browser.goBack()
            } else {
                closePlayer()
            }
        } else {
            closePlayer()
        }
    }

    fun playChannel(channel: Channel) {
        errorMessage = ""
        detectedStreamUrl = ""

        // TV3 sentiasa dibuka melalui laman WebView.
        // Tidak menggunakan URL M3U walaupun playlist menyediakannya.
        if (
            channel.name.equals("TV3", ignoreCase = true) &&
            channel.pageUrl.isNotBlank()
        ) {
            closeWebPlayer()
            exoPlayer.pause()

            currentChannel = channel
            webPageUrl = channel.pageUrl
            fullscreen = false

        } else if (channel.url.isNotBlank()) {

            if (channel.url.substringBefore("?")
                    .endsWith(".mpd", true)
            ) {
                errorMessage = "Format DASH belum diaktifkan."
                return
            }

            try {
                closeWebPlayer()

                exoPlayer.pause()
                exoPlayer.clearMediaItems()

                val mediaSource = createChannelMediaSource(
                    context,
                    channel
                )

                exoPlayer.setMediaSource(mediaSource)
                exoPlayer.prepare()
                exoPlayer.play()

                currentChannel = channel
                fullscreen = false

            } catch (e: Exception) {
                errorMessage = "Ralat pemain: ${e.message}"
            }

        } else if (channel.pageUrl.isNotBlank()) {
            closeWebPlayer()
            exoPlayer.pause()

            currentChannel = channel
            webPageUrl = channel.pageUrl
            fullscreen = false

        } else {
            errorMessage =
                "${channel.name}: Sumber siaran belum tersedia."
        }
    }

    MaterialTheme {
        if (fullscreen && currentChannel != null) {

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
            ) {
                if (webPageUrl.isNotBlank()) {
                    WebChannelView(
                        url = webPageUrl,
                        modifier = Modifier.fillMaxSize(),
                        onWebViewCreated = {
                            webViewRef = it
                        },
                        onStreamUrlDetected = {
                            detectedStreamUrl = it
                        }
                    )
                } else {
                    AndroidView(
                        modifier = Modifier.fillMaxSize(),
                        factory = {
                            PlayerView(it).apply {
                                player = exoPlayer
                                useController = true
                            }
                        },
                        update = {
                            it.player = exoPlayer
                        }
                    )
                }

                IconButton(
                    onClick = {
                        fullscreen = false
                    },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                        .size(38.dp)
                        .background(
                            Color(0x99000000),
                            RoundedCornerShape(50)
                        )
                ) {
                    Text(
                        "✕",
                        color = Color.White,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Text(
                    currentChannel?.name ?: "",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(20.dp)
                        .background(
                            Color(0x99000000),
                            RoundedCornerShape(8.dp)
                        )
                        .padding(10.dp)
                )
            }

        } else {

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .background(DarkBg)
            ) {

                // MENU SALURAN KIRI
                Column(
                    modifier = Modifier
                        .width(175.dp)
                        .fillMaxHeight()
                        .background(Color(0xFF101A2D))
                        .padding(12.dp)
                ) {
                    Text(
                        "MY LIVE TV",
                        color = Accent,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.ExtraBold
                    )

                    Spacer(Modifier.height(6.dp))

                    Text(
                        "SEMUA SALURAN",
                        color = Color.LightGray,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(14.dp))

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                            .focusGroup()
                    ) {
                        channels.forEach { channel ->

                            val selected =
                                currentChannel?.name == channel.name

                            var focused by remember(channel.name) {
                                mutableStateOf(false)
                            }

                            val itemBackground = when {
                                focused -> FocusChannelBg
                                selected -> SelectedChannelBg
                                else -> CardBg
                            }

                            val itemBorder = when {
                                focused -> FocusChannelBorder
                                selected -> SelectedChannelBorder
                                else -> Color.Transparent
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 8.dp)
                                    .background(
                                        itemBackground,
                                        RoundedCornerShape(10.dp)
                                    )
                                    .onFocusChanged {
                                        focused = it.isFocused
                                    }
                                    .focusable()
                                    .clickable {
                                        playChannel(channel)
                                    }
                                    .then(
                                        if (focused || selected) {
                                            Modifier.padding(2.dp)
                                                .background(
                                                    itemBorder,
                                                    RoundedCornerShape(9.dp)
                                                )
                                        } else Modifier
                                    )
                                    .padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ChannelLogo(channel, 42.dp)

                                Spacer(Modifier.width(9.dp))

                                Column(
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        channel.name,
                                        color = Color.White,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )

                                    Text(
                                        if (channel.url.isNotBlank())
                                            "M3U" else "Web",
                                        color = if (channel.url.isNotBlank())
                                            Color(0xFF65E6A5)
                                        else Color.White,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                if (selected) {
                                    Text(
                                        "✓",
                                        color = Color.White,
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    Button(
                        onClick = { refreshPlaylist() },
                        enabled = !loading,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            if (loading) "Memuat..." else "↻ Refresh",
                            fontSize = 12.sp
                        )
                    }

                    Text(
                        "${channels.count { it.url.isNotBlank() }}/${channels.size} M3U",
                        color = Color.LightGray,
                        fontSize = 10.sp,
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .padding(top = 6.dp)
                    )
                }

                // PEMAIN VIDEO SEBELAH KANAN
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .background(DarkBg)
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                "MY LIVE TV",
                                color = Accent,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.ExtraBold
                            )

                            Text(
                                currentChannel?.name
                                    ?: "Sistem IPTV Malaysia",
                                color = Color.LightGray,
                                fontSize = 13.sp
                            )
                        }

                        if (currentChannel != null) {
                            Button(
                                onClick = {
                                    fullscreen = true
                                    if (webPageUrl.isBlank()) {
                                        exoPlayer.play()
                                    }
                                },
                                contentPadding = PaddingValues(
                                    horizontal = 12.dp,
                                    vertical = 8.dp
                                )
                            ) {
                                Text("⛶ Skrin Penuh", fontSize = 12.sp)
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .background(
                                Color.Black,
                                RoundedCornerShape(12.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (currentChannel != null) {

                            if (webPageUrl.isNotBlank()) {
                                WebChannelView(
                                    url = webPageUrl,
                                    modifier = Modifier.fillMaxSize(),
                                    onWebViewCreated = {
                                        webViewRef = it
                                    },
                                    onStreamUrlDetected = {
                                        detectedStreamUrl = it
                                    }
                                )
                            } else {
                                AndroidView(
                                    modifier = Modifier.fillMaxSize(),
                                    factory = {
                                        PlayerView(it).apply {
                                            player = exoPlayer
                                            useController = true
                                        }
                                    },
                                    update = {
                                        it.player = exoPlayer
                                    }
                                )
                            }

                        } else {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    "MY LIVE TV",
                                    color = Accent,
                                    fontSize = 28.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )

                                Spacer(Modifier.height(10.dp))

                                Text(
                                    "Pilih saluran di sebelah kiri",
                                    color = Color.LightGray,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    if (detectedStreamUrl.isNotBlank()) {
                        Text(
                            "PAUTAN VIDEO DIKESAN:",
                            color = Color(0xFF65E6A5),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(Modifier.height(4.dp))

                        SelectionContainer {
                            Text(
                                detectedStreamUrl,
                                color = Color.White,
                                fontSize = 10.sp
                            )
                        }

                        Spacer(Modifier.height(8.dp))
                    }

                    if (loading) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = Accent,
                                strokeWidth = 2.dp
                            )

                            Spacer(Modifier.width(10.dp))

                            Text(
                                "Memuat playlist...",
                                color = Color.White,
                                fontSize = 12.sp
                            )
                        }
                    }

                    if (errorMessage.isNotBlank()) {
                        Text(
                            errorMessage,
                            color = Color(0xFFFF8585),
                            fontSize = 12.sp
                        )
                    }

                    if (loaded) {
                        Text(
                            "Playlist berjaya dikemas kini",
                            color = Color(0xFF65E6A5),
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }
    }
}
