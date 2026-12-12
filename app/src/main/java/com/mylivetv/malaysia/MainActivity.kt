
package com.mylivetv.malaysia

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

private val DarkBg = Color(0xFF090E1A)
private val CardBg = Color(0xFF172238)
private val Accent = Color(0xFF00C8FF)

data class Channel(
    val name: String,
    val category: String,
    val url: String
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

    content.lineSequence().forEach { rawLine ->
        val line = rawLine.trim()

        if (line.startsWith("#EXTINF", ignoreCase = true)) {
            channelName = line.substringAfterLast(",").trim()
                .ifBlank { "Saluran" }

            category = line
                .substringAfter("group-title=\"", "")
                .substringBefore("\"")
                .ifBlank { "Lain-lain" }

        } else if (
            line.startsWith("http://", ignoreCase = true) ||
            line.startsWith("https://", ignoreCase = true)
        ) {
            if (channelName.isNotBlank()) {
                result.add(
                    Channel(
                        name = channelName,
                        category = category,
                        url = line
                    )
                )
            }

            channelName = ""
            category = "Lain-lain"
        }
    }

    return result
}

private suspend fun loadPlaylist(url: String): List<Channel> {
    return withContext(Dispatchers.IO) {
        val connection =
            URL(url).openConnection() as HttpURLConnection

        try {
            connection.connectTimeout = 15000
            connection.readTimeout = 20000
            connection.requestMethod = "GET"
            connection.setRequestProperty(
                "User-Agent",
                "MY-LIVE-TV/3.0"
            )

            val response = connection.responseCode

            if (response !in 200..299) {
                throw Exception("Pelayan memberikan kod $response")
            }

            val content = connection.inputStream
                .bufferedReader()
                .use { it.readText() }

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

    var playlistUrl by remember { mutableStateOf("") }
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

    BackHandler(enabled = currentChannel != null) {
        exoPlayer.pause()
        currentChannel = null
    }

    fun playChannel(channel: Channel) {
        if (channel.url.substringBefore("?")
                .endsWith(".mpd", ignoreCase = true)
        ) {
            errorMessage =
                "Format DASH belum diaktifkan. Buat masa ini gunakan HLS atau format yang disokong."
            return
        }

        try {
            val mediaItem = MediaItem.Builder()
                .setUri(channel.url)
                .apply {
                    if (
                        channel.url.substringBefore("?")
                            .endsWith(".m3u8", ignoreCase = true)
                    ) {
                        setMimeType(MimeTypes.APPLICATION_M3U8)
                    }
                }
                .build()

            exoPlayer.setMediaItem(mediaItem)
            exoPlayer.prepare()
            exoPlayer.play()

            currentChannel = channel
            errorMessage = ""

        } catch (e: Exception) {
            errorMessage = "Tidak dapat memainkan saluran: ${e.message}"
        }
    }

    MaterialTheme {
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
                Text(
                    "MY LIVE TV",
                    color = Color.White,
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(6.dp))

                Text(
                    "Sistem IPTV Malaysia",
                    color = Color.LightGray,
                    fontSize = 14.sp
                )

                Spacer(Modifier.height(16.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = playlistUrl,
                        onValueChange = {
                            playlistUrl = it
                        },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        label = {
                            Text("URL Playlist M3U")
                        },
                        placeholder = {
                            Text("https://contoh.com/playlist.m3u")
                        }
                    )

                    Button(
                        enabled = !loading &&
                            playlistUrl.isNotBlank(),
                        onClick = {
                            scope.launch {
                                loading = true
                                errorMessage = ""

                                try {
                                    val result =
                                        loadPlaylist(playlistUrl.trim())

                                    channels = result

                                    if (result.isEmpty()) {
                                        errorMessage =
                                            "Tiada saluran dijumpai dalam playlist."
                                    } else {
                                        currentChannel = null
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
                    ) {
                        Text(
                            if (loading) "Memuat..." else "Muat Playlist"
                        )
                    }
                }

                if (errorMessage.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))

                    Text(
                        errorMessage,
                        color = Color(0xFFFF8585),
                        fontSize = 13.sp
                    )
                }

                if (currentChannel != null) {
                    Spacer(Modifier.height(14.dp))

                    Text(
                        "Sedang dimainkan: ${currentChannel?.name}",
                        color = Accent,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(8.dp))

                    AndroidView(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(230.dp)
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
                                ignoreCase = true
                            )
                        }
                    }

                if (channels.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "Masukkan URL playlist M3U untuk memaparkan saluran.",
                            color = Color.LightGray,
                            fontSize = 16.sp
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
                                    .padding(16.dp),
                                horizontalAlignment =
                                    Alignment.CenterHorizontally
                            ) {
                                Text(
                                    channel.name,
                                    color = Color.White,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                Spacer(Modifier.height(6.dp))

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
