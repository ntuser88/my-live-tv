
package com.mylivetv.malaysia

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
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
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.ui.PlayerView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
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
private val FocusChannelBorder = Color(0xFFFFFFFF)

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

    // SALURAN TAMBAHAN RTM
    Channel("TV6", "Nasional",
        pageUrl = "https://rtmklik.rtm.gov.my/live/tv/tv6"),
    Channel("Dewan Rakyat", "Parlimen",
        pageUrl = "https://rtmparlimen.rtm.gov.my/dewannegara.html"),
    Channel("Dewan Negara", "Parlimen",
        pageUrl = "https://rtmparlimen.rtm.gov.my/dewannegara.html"),

    Channel("TV3", "Hiburan",
        pageUrl = "https://browse.tonton.com.my/live/tv3"),
    Channel("8TV", "Hiburan",
        pageUrl = "https://browse.tonton.com.my/live/8tv"),
    Channel("TV9", "Hiburan",
        pageUrl = "https://browse.tonton.com.my/live/tv9"),
    Channel("Bernama TV", "Berita",
        pageUrl = "https://www.youtube.com/watch?v=xhOiKF1eCI0")
)

// BACA NAMA SALURAN TANPA LABEL TAMBAHAN
private fun cleanChannelName(name: String): String {
    return name.substringBefore(" [").trim()
}

// PARSE PLAYLIST M3U DAN ARAHAN EXTVLCOPT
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
                val key = option.substringBefore("=").trim().lowercase()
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

                // RESET ARAHAN UNTUK SALURAN SETERUSNYA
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
            connection.setRequestProperty("User-Agent", "MY-LIVE-TV/7.0")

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

// PADANKAN PLAYLIST DENGAN SENARAI SALURAN APLIKASI
private fun mergeChannels(playlist: List<Channel>): List<Channel> {
    return defaultChannels.map { default ->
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

private fun channelInitial(name: String): String {
    return when (name) {
        "TV Okey" -> "OKEY"
        "Berita RTM" -> "BERITA"
        "Sukan RTM" -> "SUKAN"
        "Bernama TV" -> "BERNAMA"
        "Dewan Rakyat" -> "RAKYAT"
        "Dewan Negara" -> "NEGARA"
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
        "Dewan Rakyat" -> Color(0xFF455A64)
        "Dewan Negara" -> Color(0xFF6D4C41)
        "TV3" -> Color(0xFF3949AB)
        "8TV" -> Color(0xFFAD1457)
        "TV9" -> Color(0xFF00838F)
        "Bernama TV" -> Color(0xFF455A64)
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

@Composable
private fun WebChannelView(
    url: String,
    modifier: Modifier = Modifier,
    onWebViewCreated: (WebView) -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current

    AndroidView(
        modifier = modifier,
        factory = { viewContext ->
            WebView(viewContext).apply {
                onWebViewCreated(this)

                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.mediaPlaybackRequiresUserGesture = false
                settings.loadsImagesAutomatically = true
                settings.javaScriptCanOpenWindowsAutomatically = true
                settings.setSupportMultipleWindows(false)

                webChromeClient = WebChromeClient()

                webViewClient = object : WebViewClient() {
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

    // HTTP FACTORY BOLEH DIUBAH MENGIKUT SALURAN
    val httpFactory = remember {
        DefaultHttpDataSource.Factory()
            .setUserAgent(DEFAULT_USER_AGENT)
            .setAllowCrossProtocolRedirects(true)
            .setDefaultRequestProperties(
                mapOf(
                    "Referer" to "https://tvmalay.my/",
                    "Origin" to "https://tvmalay.my"
                )
            )
    }

    val exoPlayer = remember {
        val mediaSourceFactory = DefaultMediaSourceFactory(context)
            .setDataSourceFactory(httpFactory)

        ExoPlayer.Builder(context)
            .setMediaSourceFactory(mediaSourceFactory)
            .build()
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
                        "Playlist dimuatkan. Pautan M3U belum tersedia; halaman rasmi boleh dicuba."
                }
            } catch (e: Exception) {
                errorMessage = "Gagal memuat playlist: ${e.message}"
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

        if (channel.url.isNotBlank()) {
            if (channel.url.substringBefore("?").endsWith(".mpd", true)) {
                errorMessage = "Format DASH belum diaktifkan."
                return
            }

            try {
                closeWebPlayer()

                // GUNA USER-AGENT DARIPADA EXTVLCOPT
                val selectedUserAgent =
                    channel.userAgent.ifBlank { DEFAULT_USER_AGENT }

                httpFactory.setUserAgent(selectedUserAgent)

                // GUNA REFERER DARIPADA EXTVLCOPT
                val requestHeaders = if (channel.referrer.isNotBlank()) {
                    mapOf(
                        "Referer" to channel.referrer
                    )
                } else {
                    mapOf(
                        "Referer" to "https://tvmalay.my/",
                        "Origin" to "https://tvmalay.my"
                    )
                }

                httpFactory.setDefaultRequestProperties(requestHeaders)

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

                exoPlayer.setMediaItem(mediaItem)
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
            errorMessage = "${channel.name}: Sumber siaran belum tersedia."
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
                                        } else {
                                            Modifier
                                        }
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
                                            "M3U"
                                        else
                                            "Web",
                                        color = if (channel.url.isNotBlank())
                                            Color(0xFF65E6A5)
                                        else
                                            Color.White,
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
                                currentChannel?.name ?: "Sistem IPTV Malaysia",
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
