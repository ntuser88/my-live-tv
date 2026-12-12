
package com.mylivetv.malaysia

import android.os.Bundle
import androidx.activity.ComponentActivity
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val DarkBg = Color(0xFF090E1A)
private val CardBg = Color(0xFF172238)
private val Accent = Color(0xFF00C8FF)

data class Channel(
    val name: String,
    val category: String,
    val number: String
)

val channels = listOf(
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
    var selected by remember { mutableStateOf("Live TV") }
    var currentChannel by remember { mutableStateOf("TV1") }

    MaterialTheme {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .background(DarkBg)
        ) {
            Column(
                modifier = Modifier
                    .width(190.dp)
                    .fillMaxHeight()
                    .background(Color(0xFF101A2D))
                    .padding(20.dp)
            ) {
                Text(
                    "MY LIVE TV",
                    color = Accent,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(40.dp))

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
                        color = if (selected == item) Accent
                                else Color.White,
                        fontSize = 17.sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selected = item }
                            .padding(vertical = 16.dp)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(28.dp)
            ) {
                Text(
                    "Selamat Datang ke MY LIVE TV",
                    color = Color.White,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(12.dp))

                Text(
                    "Saluran televisyen Malaysia",
                    color = Color.LightGray,
                    fontSize = 15.sp
                )

                Spacer(Modifier.height(25.dp))

                Text(
                    "Sedang dipilih: $currentChannel",
                    color = Accent,
                    fontSize = 18.sp
                )

                Spacer(Modifier.height(20.dp))

                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(channels.filter {
                        selected == "Live TV" ||
                        selected == "Kegemaran" ||
                        it.category == selected
                    }) { channel ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    CardBg,
                                    RoundedCornerShape(14.dp)
                                )
                                .clickable {
                                    currentChannel = channel.name
                                }
                                .padding(22.dp),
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
                                fontSize = 20.sp,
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
