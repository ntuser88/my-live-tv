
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
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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

private val DarkBg = Color(0xFF090E1A)
private val CardBg = Color(0xFF172238)
private val Accent = Color(0xFF00C8FF)

data class Channel(
    val name: String,
    val category: String,
    val url: String = "",
    val pageUrl: String = ""
)

private val defaultChannels = listOf(
    Channel(
        "TV1", "Nasional",
        pageUrl = "https://rtmklik.rtm.gov.my/live/tv/tv1"
    ),
    Channel(
        "TV2", "Nasional",
        pageUrl = "https://rtmklik.rtm.gov.my/live/tv/tv2"
    ),
    Channel(
        "TV Okey", "Nasional",
        pageUrl = "https://rtmklik.rtm.gov.my/live/tv/tvokey"
    ),
    Channel(
        "Berita RTM", "Berita",
        pageUrl = "https://rtmklik.rtm.gov.my/live/tv/beritartm"
    ),
    Channel(
        "Sukan RTM", "Sukan",
        pageUrl = "https://rtmklik.rtm.gov.my/live/tv/sukanrtm"
    ),
    Channel(
        "TV3", "Hiburan",
        pageUrl = "https://browse.tonton.com.my/live/tv3"
    ),
    Channel(
        "8TV", "Hiburan",
        pageUrl = "https://browse.tonton.com.my/live/8tv"
    ),
    Channel(
        "TV9", "Hiburan",
        pageUrl = "https://browse.tonton.com.my/live/tv9"
    ),
    Channel(
        "Bernama TV", "Berita",
        pageUrl = "https://www.youtube.com/watch?v=xhOiKF1eCI0"
    )
)

private fun parseM3U(content: String): List<Channel> {
    val result = mutableListOf<Channel>()
    var name = ""

    content.lineSequence().forEach { raw ->
        val line = raw.trim()

        if (line.startsWith("#EXTINF", true)) {
            name = line.substringAfterLast(",").trim()
        } else if (
            (line.startsWith("http://", true) ||
             line.startsWith("https://", true)) &&
            name.isNotBlank()
        ) {
            result.add(
                Channel(
                    name = name,
                    category = "Lain-lain",
                    url = line
                )
            )
            name = ""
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

private fun mergeChannels(playlist: List<Channel>): List<Channel> {
    return defaultChannels.map { default ->
        val match = playlist.firstOrNull {
            it.name.equals(default.name, ignoreCase = true)
        }

        default.copy(url = match?.url ?: "")
    }
}

private fun channelInitial(name: String): String {
    return when (name) {
        "TV Okey" -> "OKEY"
        "Berita RTM" -> "BERITA"
        "Sukan RTM" -> "SUKAN"
        "Bernama TV" -> "BERNAMA"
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
private fun ChannelLogo(channel: Channel) {
    Box(
        modifier = Modifier
            .size(82.dp)
            .background(
                channelColor(channel.name),
                RoundedCornerShape(14.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            channelInitial(channel.name),
            color = Color.White,
            fontSize = if (channel.name.length > 7) 12.sp else 21.sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

@Composable
fun MyLiveTV() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = rememberCoroutineScope()

    val exoPlayer = remember {
        val httpFactory = DefaultHttpDataSource.Factory()
            .setUserAgent(
                "Mozilla/5.0 (Linux; Android 15) AppleWebKit/537.36 " +
                    "(KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36"
            )
            .setAllowCrossProtocolRedirects(true)
            .setDefaultRequestProperties(
                mapOf(
                    "Referer" to "https://tvmalay.my/",
                    "Origin" to "https://tvmalay.my"
                )
            )

        val mediaSourceFactory = DefaultMediaSourceFactory(context)
            .setDataSourceFactory(httpFactory)

        ExoPlayer.Builder(context)
            .setMediaSourceFactory(mediaSourceFactory)
            .build()
    }

    DisposableEffect(exoPlayer) {
        onDispose { exoPlayer.release() }
    }

    var channels by remember {
        mutableStateOf(defaultChannels)
    }

    var currentChannel by remember {
        mutableStateOf<Channel?>(null)
    }

    var selectedCategory by remember {
        mutableStateOf("Live TV")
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
        currentChannel = null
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

                currentChannel = null
                fullscreen = false
                closeWebPlayer()
                exoPlayer.stop()

                val available = channels.count { it.url.isNotBlank() }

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

    BackHandler(enabled = currentChannel != null) {
        if (fullscreen) {
            fullscreen = false
        } else if (webPageUrl.isNotBlank()) {
            val browser = webViewRef
            if (browser != null && browser.canGoBack()) {
                browser.goBack()
            } else {
                closeWebPlayer()
            }
        } else {
            exoPlayer.pause()
            currentChannel = null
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
            exoPlayer.pause()
            fullscreen = false
            currentChannel = channel
            webPageUrl = channel.pageUrl
        } else {
            errorMessage = "${channel.name}: Sumber siaran belum tersedia."
        }
    }

    MaterialTheme {
        if (fullscreen && currentChannel != null && webPageUrl.isBlank()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
            ) {
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = {
                        PlayerView(it).apply {
                            player = exoPlayer
                            useController = true
                        }
                    },
                    update = { it.player = exoPlayer }
                )

                Button(
                    onClick = { fullscreen = false },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(16.dp)
                ) {
                    Text("Keluar Skrin Penuh")
                }

                Text(
                    currentChannel?.name ?: "",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(20.dp)
                )
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .background(DarkBg)
            ) {
                Column(
                    modifier = Modifier
                        .width(170.dp)
                        .fillMaxHeight()
                        .background(Color(0xFF101A2D))
                        .padding(16.dp)
                ) {
                    Text(
                        "MY LIVE TV",
                        color = Accent,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(30.dp))

                    listOf(
                        "Live TV",
                        "Nasional",
                        "Berita",
                        "Sukan",
                        "Hiburan"
                    ).forEach { category ->
                        Text(
                            category,
                            color = if (selectedCategory == category)
                                Accent else Color.White,
                            fontSize = 16.sp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selectedCategory = category
                                }
                                .focusable()
                                .padding(vertical = 13.dp)
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(22.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                "MY LIVE TV",
                                color = Color.White,
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                "Sistem IPTV Malaysia • Versi 7.0",
                                color = Color.LightGray,
                                fontSize = 14.sp
                            )
                        }

                        Button(
                            onClick = { refreshPlaylist() },
                            enabled = !loading
                        ) {
                            Text(if (loading) "Memuat..." else "↻ Refresh")
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    if (loading) {
                        LinearProgressIndicator(
                            modifier = Modifier.fillMaxWidth(),
                            color = Accent
                        )
                    }

                    val availableCount =
                        channels.count { it.url.isNotBlank() }

                    Text(
                        if (loaded)
                            "$availableCount daripada 9 saluran mempunyai pautan M3U"
                        else "9 saluran tersedia dalam senarai",
                        color = Color(0xFF65E6A5),
                        fontSize = 13.sp
                    )

                    if (errorMessage.isNotBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            errorMessage,
                            color = Color(0xFFFF8585),
                            fontSize = 13.sp
                        )
                    }

                    if (currentChannel != null) {
                        Spacer(Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Sedang dibuka: ${currentChannel?.name}",
                                color = Accent,
                                fontWeight = FontWeight.Bold
                            )

                            Row {
                                if (webPageUrl.isNotBlank()) {
                                    TextButton(
                                        onClick = {
                                            try {
                                                context.startActivity(
                                                    Intent(
                                                        Intent.ACTION_VIEW,
                                                        Uri.parse(webPageUrl)
                                                    )
                                                )
                                            } catch (_: Exception) {
                                                errorMessage =
                                                    "Tiada aplikasi untuk membuka pautan ini."
                                            }
                                        }
                                    ) {
                                        Text("Buka Luar")
                                    }
                                }

                                Button(
                                    onClick = {
                                        if (webPageUrl.isNotBlank()) {
                                            closeWebPlayer()
                                        } else {
                                            fullscreen = true
                                        }
                                    }
                                ) {
                                    Text(
                                        if (webPageUrl.isNotBlank())
                                            "Tutup"
                                        else "Skrin Penuh"
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(8.dp))

                        if (webPageUrl.isNotBlank()) {
                            AndroidView(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(360.dp)
                                    .background(Color.Black),
                                factory = { viewContext ->
                                    WebView(viewContext).apply {
                                        webViewRef = this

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

                                        loadUrl(webPageUrl)
                                    }
                                },
                                update = { view ->
                                    webViewRef = view
                                    if (view.tag != webPageUrl) {
                                        view.tag = webPageUrl
                                        view.loadUrl(webPageUrl)
                                    }
                                }
                            )
                        } else {
                            AndroidView(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(220.dp)
                                    .background(Color.Black),
                                factory = {
                                    PlayerView(it).apply {
                                        player = exoPlayer
                                        useController = true
                                    }
                                },
                                update = { it.player = exoPlayer }
                            )
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    Text(
                        "Senarai Saluran (${channels.size})",
                        color = Accent,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(12.dp))

                    val filteredChannels =
                        if (selectedCategory == "Live TV") {
                            channels
                        } else {
                            channels.filter {
                                it.category.equals(selectedCategory, true)
                            }
                        }

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(filteredChannels, key = { it.name }) { channel ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        CardBg,
                                        RoundedCornerShape(14.dp)
                                    )
                                    .clickable {
                                        playChannel(channel)
                                    }
                                    .focusable()
                                    .padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                ChannelLogo(channel)

                                Spacer(Modifier.height(10.dp))

                                Text(
                                    channel.name,
                                    color = Color.White,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                Spacer(Modifier.height(5.dp))

                                Text(
                                    channel.category,
                                    color = Accent,
                                    fontSize = 12.sp
                                )

                                Spacer(Modifier.height(5.dp))

                                Text(
                                    if (channel.url.isNotBlank())
                                        "Pautan M3U"
                                    else "Halaman rasmi",
                                    color = if (channel.url.isBlank())
                                        Color.LightGray
                                    else Color(0xFF65E6A5),
                                    fontSize = 10.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
