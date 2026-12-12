
package com.mylivetv.malaysia

import android.os.Bundle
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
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
    val url: String,
    val logoUrl: String = ""
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MyLiveTV()
        }
    }
}

private fun parseM3U(content: String): List<Channel> {
    val result = mutableListOf<Channel>()
    var channelName = ""
    var category = "Lain-lain"
    var logoUrl = ""

    content.lineSequence().forEach { rawLine ->
        val line = rawLine.trim()

        if (line.startsWith("#EXTINF", true)) {
            channelName = line.substringAfterLast(",")
                .trim().ifBlank { "Saluran" }

            category = Regex("""group-title="([^"]*)"""")
                .find(line)?.groupValues?.get(1)
                ?: "Lain-lain"

            logoUrl = Regex("""tvg-logo="([^"]*)"""")
                .find(line)?.groupValues?.get(1)
                ?: ""

        } else if (
            line.startsWith("http://", true) ||
            line.startsWith("https://", true)
        ) {
            if (channelName.isNotBlank()) {
                result.add(
                    Channel(
                        name = channelName,
                        category = category,
                        url = line,
                        logoUrl = logoUrl
                    )
                )
            }

            channelName = ""
            category = "Lain-lain"
            logoUrl = ""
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
                "User-Agent",
                "MY-LIVE-TV/5.0"
            )
            connection.setRequestProperty(
                "Cache-Control",
                "no-cache"
            )

            val response = connection.responseCode

            if (response !in 200..299) {
                throw Exception("Kod pelayan: $response")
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

@Composable
fun MyLiveTV() {
    val context = LocalContext.current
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
        mutableStateOf<List<Channel>>(emptyList())
    }

    var currentChannel by remember {
        mutableStateOf<Channel?>(null)
    }

    var selectedCategory by remember {
        mutableStateOf("Live TV")
    }

    var loading by remember {
        mutableStateOf(false)
    }

    var errorMessage by remember {
        mutableStateOf("")
    }

    var loaded by remember {
        mutableStateOf(false)
    }

    var fullscreen by remember {
        mutableStateOf(false)
    }

    fun refreshPlaylist() {
        if (loading) return

        scope.launch {
            loading = true
            errorMessage = ""

            try {
                val result = loadPlaylist()

                if (result.isEmpty()) {
                    errorMessage = "Tiada saluran dalam playlist."
                } else {
                    channels = result
                    loaded = true
                    currentChannel = null
                    fullscreen = false
                    exoPlayer.stop()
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

    BackHandler(enabled = currentChannel != null) {
        if (fullscreen) {
            fullscreen = false
        } else {
            exoPlayer.pause()
            currentChannel = null
        }
    }

    fun playChannel(channel: Channel) {
        if (channel.url.substringBefore("?")
                .endsWith(".mpd", true)
        ) {
            errorMessage = "Format DASH belum diaktifkan."
            return
        }

        try {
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
            errorMessage = ""

        } catch (e: Exception) {
            errorMessage =
                "Tidak dapat memainkan saluran: ${e.message}"
        }
    }

    MaterialTheme {
        if (fullscreen && currentChannel != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
            ) {
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { viewContext ->
                        PlayerView(viewContext).apply {
                            player = exoPlayer
                            useController = true
                        }
                    },
                    update = { view ->
                        view.player = exoPlayer
                    }
                )

                Column(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(16.dp)
                ) {
                    Button(
                        onClick = {
                            fullscreen = false
                        }
                    ) {
                        Text("Keluar Skrin Penuh")
                    }
                }

                Text(
                    currentChannel?.name ?: "",
                    color = Color.White,
                    fontSize = 17.sp,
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
                        "Hiburan",
                        "Lain-lain"
                    ).forEach { category ->
                        Text(
                            category,
                            color = if (
                                selectedCategory == category
                            ) Accent else Color.White,
                            fontSize = 16.sp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selectedCategory = category
                                }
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
                        horizontalArrangement =
                            Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                "MY LIVE TV",
                                color = Color.White,
                                fontSize = 25.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                "Sistem IPTV Malaysia",
                                color = Color.LightGray,
                                fontSize = 14.sp
                            )
                        }

                        Button(
                            onClick = { refreshPlaylist() },
                            enabled = !loading
                        ) {
                            Text(
                                if (loading) "Memuat..."
                                else "↻ Refresh"
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    if (loading) {
                        LinearProgressIndicator(
                            modifier = Modifier.fillMaxWidth(),
                            color = Accent
                        )
                    }

                    if (loaded && errorMessage.isBlank()) {
                        Text(
                            "Playlist berjaya dimuatkan • ${channels.size} saluran",
                            color = Color(0xFF65E6A5),
                            fontSize = 13.sp
                        )
                    }

                    if (errorMessage.isNotBlank()) {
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
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement =
                                Arrangement.SpaceBetween
                        ) {
                            Text(
                                "Sedang dimainkan: ${currentChannel?.name}",
                                color = Accent,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Button(
                                onClick = {
                                    fullscreen = true
                                }
                            ) {
                                Text("Skrin Penuh")
                            }
                        }

                        Spacer(Modifier.height(8.dp))

                        AndroidView(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp)
                                .background(Color.Black),
                            factory = { viewContext ->
                                PlayerView(viewContext).apply {
                                    player = exoPlayer
                                    useController = true
                                }
                            },
                            update = { view ->
                                view.player = exoPlayer
                            }
                        )
                    }

                    Spacer(Modifier.height(14.dp))

                    Text(
                        "Senarai Saluran (${channels.size})",
                        color = Accent,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(12.dp))

                    val filteredChannels =
                        if (selectedCategory == "Live TV") {
                            channels
                        } else {
                            channels.filter {
                                it.category.equals(
                                    selectedCategory,
                                    true
                                )
                            }
                        }

                    if (channels.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                if (loading) "Memuat playlist..."
                                else "Tiada saluran dipaparkan.",
                                color = Color.LightGray
                            )
                        }
                    } else if (filteredChannels.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "Tiada saluran dalam kategori ini.",
                                color = Color.LightGray
                            )
                        }
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(3),
                            horizontalArrangement =
                                Arrangement.spacedBy(12.dp),
                            verticalArrangement =
                                Arrangement.spacedBy(12.dp)
                        ) {
                            items(filteredChannels) { channel ->
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(
                                            CardBg,
                                            RoundedCornerShape(12.dp)
                                        )
                                        .clickable {
                                            playChannel(channel)
                                        }
                                        .focusable()
                                        .padding(12.dp),
                                    horizontalAlignment =
                                        Alignment.CenterHorizontally
                                ) {
                                    if (channel.logoUrl.isNotBlank()) {
                                        AsyncImage(
                                            model = channel.logoUrl,
                                            contentDescription =
                                                channel.name,
                                            modifier = Modifier.size(72.dp),
                                            contentScale = ContentScale.Fit
                                        )
                                    } else {
                                        Box(
                                            modifier = Modifier
                                                .size(72.dp)
                                                .background(
                                                    Color(0xFF263750),
                                                    RoundedCornerShape(10.dp)
                                                ),
                                            contentAlignment =
                                                Alignment.Center
                                        ) {
                                            Text(
                                                "TV",
                                                color = Accent,
                                                fontSize = 25.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }

                                    Spacer(Modifier.height(10.dp))

                                    Text(
                                        channel.name,
                                        color = Color.White,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold
                                    )

                                    Spacer(Modifier.height(5.dp))

                                    Text(
                                        channel.category,
                                        color = Accent,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
