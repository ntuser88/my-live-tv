
package com.mylivetv.malaysia

import android.os.Bundle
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
import androidx.compose.foundation.focusable
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.key

private val DarkBg = Color(0xFF090E1A)
private val CardBg = Color(0xFF172238)
private val Accent = Color(0xFF00C8FF)

private const val TEST_STREAM =
    "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8"

data class Channel(
    val name: String,
    val category: String,
    val number: String
)

private val channels = listOf(
    Channel("TV1", "Nasional", "01"),
    Channel("TV2", "Nasional", "02"),
    Channel("TV Okey", "Nasional", "03"),
    Channel("TV6", "Nasional", "04"),
    Channel("Berita RTM", "Berita", "05"),
    Channel("Sukan RTM", "Sukan", "06"),
    Channel("TV3", "Hiburan", "07"),
    Channel("8TV", "Hiburan", "08"),
    Channel("TV9", "Hiburan", "09"),
    Channel("Bernama TV", "Berita", "10")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MyLiveTV()
        }
    }
}

@Composable
fun MyLiveTV() {
    val context = LocalContext.current

    val exoPlayer = remember {
        ExoPlayer.Builder(context).build()
    }

    DisposableEffect(exoPlayer) {
        onDispose {
            exoPlayer.release()
        }
    }

    var selected by remember { mutableStateOf("Live TV") }
    var currentChannel by remember { mutableStateOf("TV1") }
    var isPlayerOpen by remember { mutableStateOf(false) }
    var isTestPlaying by remember { mutableStateOf(false) }

    BackHandler(enabled = isPlayerOpen) {
        exoPlayer.pause()
        isPlayerOpen = false
        isTestPlaying = false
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
                    "Berita",
                    "Hiburan",
                    "Sukan",
                    "Kegemaran",
                    "Tetapan"
                ).forEach { item ->
                    Text(
                        item,
                        color = if (selected == item)
                            Accent else Color.White,
                        fontSize = 16.sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                selected = item
                                isPlayerOpen = false
                            }
                            .padding(vertical = 13.dp)
                    )
                }
            }

            if (isPlayerOpen) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp)
                ) {
                    Text(
                        currentChannel,
                        color = Accent,
                        fontSize = 25.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(2f)
                                .fillMaxHeight()
                                .background(
                                    Color.Black,
                                    RoundedCornerShape(12.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isTestPlaying) {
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
                            } else {
                                Text(
                                    "MY LIVE TV\n\nSiaran belum dipilih",
                                    color = Color.White,
                                    fontSize = 19.sp,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                            }
                        }

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                "UJIAN PEMAIN",
                                color = Accent,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(Modifier.height(12.dp))

                            Text(
                                "Mainkan video demonstrasi HLS untuk menguji ExoPlayer.",
                                color = Color.LightGray,
                                fontSize = 14.sp
                            )

                            Spacer(Modifier.height(18.dp))

                            Button(
                                onClick = {
                                    val mediaItem = MediaItem.Builder()
                                        .setUri(TEST_STREAM)
                                        .setMimeType(MimeTypes.APPLICATION_M3U8)
                                        .build()

                                    exoPlayer.setMediaItem(mediaItem)
                                    exoPlayer.prepare()
                                    exoPlayer.play()
                                    isTestPlaying = true
                                }
                            ) {
                                Text("Uji Pemain")
                            }

                            Spacer(Modifier.height(10.dp))

                            Button(
                                onClick = {
                                    exoPlayer.pause()
                                }
                            ) {
                                Text("Pause")
                            }

                            Spacer(Modifier.height(10.dp))

                            OutlinedButton(
                                onClick = {
                                    exoPlayer.stop()
                                    isTestPlaying = false
                                    isPlayerOpen = false
                                }
                            ) {
                                Text("Kembali")
                            }
                        }
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp)
                ) {
                    Text(
                        "Selamat Datang ke MY LIVE TV",
                        color = Color.White,
                        fontSize = 25.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(10.dp))

                    Text(
                        "Saluran televisyen Malaysia",
                        color = Color.LightGray,
                        fontSize = 15.sp
                    )

                    Spacer(Modifier.height(18.dp))

                    Text(
                        "Pilih saluran untuk membuka pemain",
                        color = Accent,
                        fontSize = 17.sp
                    )

                    Spacer(Modifier.height(16.dp))

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(
                            channels.filter {
                                selected == "Live TV" ||
                                selected == "Kegemaran" ||
                                it.category == selected
                            }
                        ) { channel ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        CardBg,
                                        RoundedCornerShape(14.dp)
                                    )
                                    .clickable {
                                        currentChannel = channel.name
                                        isPlayerOpen = true
                                        isTestPlaying = false
                                        exoPlayer.stop()
                                    }
                                    .focusable()
                                    .padding(18.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    channel.number,
                                    color = Accent,
                                    fontSize = 13.sp
                                )

                                Spacer(Modifier.height(8.dp))

                                Text(
                                    channel.name,
                                    color = Color.White,
                                    fontSize = 19.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                Spacer(Modifier.height(6.dp))

                                Text(
                                    channel.category,
                                    color = Color.LightGray,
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
