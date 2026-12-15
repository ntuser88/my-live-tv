package com.mylivetv.malaysia

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.provider.DocumentsContract
import android.provider.OpenableColumns
import android.util.Base64
import android.util.Xml
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.Image
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.Format
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.ParserException
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.TrackGroup
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.Tracks
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.datasource.HttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.drm.DefaultDrmSessionManager
import androidx.media3.exoplayer.drm.FrameworkMediaDrm
import androidx.media3.exoplayer.drm.LocalMediaDrmCallback
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import org.xmlpull.v1.XmlPullParser
import java.io.ByteArrayInputStream
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.net.ConnectException
import java.net.HttpURLConnection
import java.net.NoRouteToHostException
import java.net.SocketException
import java.net.SocketTimeoutException
import java.net.URL
import java.net.URLDecoder
import java.net.UnknownHostException
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import java.util.zip.GZIPInputStream
import javax.net.ssl.SSLException

private const val PLAYLIST_URL =
    "https://raw.githubusercontent.com/ntuser88/my-live-tv/main/playlist.m3u"

private const val DEFAULT_USER_AGENT =
    "Mozilla/5.0 (Linux; Android 15) AppleWebKit/537.36 " +
        "(KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36"

private const val PREFS_NAME = "my_live_tv_playlists"

private const val BROKEN_FOLDER_ID = "folder_broken_channels"
private const val BROKEN_FOLDER_NAME = "⚠ Faulty"

private const val TAB_KEY_FAVORITES = "tab_favorites"
private const val TAB_PREFIX_FOLDER = "tab_folder_"
private const val TAB_PREFIX_PLAYLIST = "tab_playlist_"

private val DarkBg = Color(0xFF070B16)
private val CardBg = Color(0xFF151F32)
private val Accent = Color(0xFF19C8F5)
private val FavoriteGold = Color(0xFFFFC266)
private val FolderPurple = Color(0xFFB794F6)
private val DangerRed = Color(0xFFFF8585)
private val SelectedChannelBg = Color(0xFF123B55)
private val SelectedChannelBorder = Color(0xFF19C8F5)
private val FocusChannelBg = Color(0xFF1E789C)
private val FocusChannelBorder = Color(0xFFB8F2FF)

@Composable
private fun darkInputColors(): TextFieldColors = OutlinedTextFieldDefaults.colors(
    focusedTextColor = Color.White,
    unfocusedTextColor = Color.White,
    disabledTextColor = Color(0xFF91A4C0),
    cursorColor = Accent,
    focusedBorderColor = Accent,
    unfocusedBorderColor = Color(0x6691A4C0),
    focusedLabelColor = Accent,
    unfocusedLabelColor = Color(0xFFB8C7DC),
    focusedContainerColor = Color(0xFF101C30),
    unfocusedContainerColor = Color(0xFF0D1727)
)

@Composable
private fun Modifier.settingNavHighlight(
    scrollState: ScrollState,
    coroutineScope: CoroutineScope,
    idleBg: Color,
    idleBorder: Color,
    shape: RoundedCornerShape = RoundedCornerShape(12.dp),
    focusedBg: Color = FocusChannelBg,
    focusedBorder: Color = FocusChannelBorder
): Modifier {
    var focused by remember { mutableStateOf(false) }
    var posY by remember { mutableFloatStateOf(0f) }

    return this
        .onGloballyPositioned { coords ->
            posY = coords.positionInParent().y
        }
        .onFocusChanged { state ->
            focused = state.isFocused
            if (state.isFocused) {
                coroutineScope.launch {
                    val target = (posY - 90f).toInt().coerceAtLeast(0)
                    scrollState.animateScrollTo(target)
                }
            }
        }
        .background(
            color = if (focused) focusedBg else idleBg,
            shape = shape
        )
        .border(
            width = if (focused) 2.dp else 1.dp,
            color = if (focused) focusedBorder else idleBorder,
            shape = shape
        )
        .focusable()
}

data class Channel(
    val name: String,
    val category: String,
    val url: String = "",
    val pageUrl: String = "",
    val userAgent: String = "",
    val referrer: String = "",
    val cookie: String = "",
    val authorization: String = "",
    val customHeaders: Map<String, String> = emptyMap(),
    val drmType: String = "",
    val licenseKey: String = "",
    val channelNumber: Int? = null,
    val tvgId: String = "",
    val tvgName: String = ""
)

data class EpgProgramme(
    val channelId: String,
    val title: String,
    val startMillis: Long,
    val stopMillis: Long
)

data class PlaylistFolder(
    val id: String,
    val name: String
)

data class PlaylistSource(
    val id: String,
    val name: String,
    val url: String,
    val isMain: Boolean = false,
    val folderId: String = "",
    val epgUrl: String = ""
)

private data class BatchExportPayload(
    val fileName: String,
    val content: String
)

private data class StreamProbeResult(
    val statusCode: Int,
    val finalUrl: String,
    val contentType: String,
    val bodyPreview: String,
    val isHtml: Boolean,
    val isJson: Boolean,
    val isNetworkIssue: Boolean = false
)

private data class SubtitleTrackOption(
    val id: String,
    val label: String,
    val group: TrackGroup,
    val trackIndex: Int
)

private data class AudioTrackOption(
    val id: String,
    val label: String,
    val detail: String,
    val group: TrackGroup,
    val trackIndex: Int
)

private fun isNetworkThrowable(throwable: Throwable?): Boolean {
    var current = throwable
    while (current != null) {
        if (
            current is UnknownHostException ||
            current is SocketTimeoutException ||
            current is ConnectException ||
            current is NoRouteToHostException ||
            current is SocketException ||
            current is SSLException
        ) {
            return true
        }
        if (current is HttpDataSource.HttpDataSourceException &&
            current !is HttpDataSource.InvalidResponseCodeException
        ) {
            return true
        }
        if (current is IOException && current !is ParserException) {
            return true
        }
        current = current.cause
    }
    return false
}

private fun isNetworkPlaybackError(error: PlaybackException): Boolean {
    if (
        error.errorCode == PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED ||
        error.errorCode == PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_TIMEOUT ||
        error.errorCode == PlaybackException.ERROR_CODE_IO_UNSPECIFIED
    ) {
        return true
    }
    return isNetworkThrowable(error)
}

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
        pageUrl = "https://tvmalay.my/sukan-rtm/"
    ),
    Channel(
        "TV6", "Nasional",
        pageUrl = "https://rtmklik.rtm.gov.my/"
    ),
    Channel(
        "TV3", "Hiburan",
        pageUrl = "https://tvmalay.my/tv3/"
    ),
    Channel(
        "8TV", "Hiburan",
        pageUrl = "https://tvmalay.my/8tv/"
    ),
    Channel(
        "TV9", "Hiburan",
        pageUrl = "https://tvmalay.my/tv9/"
    ),
    Channel(
        "Bernama TV", "Berita",
        pageUrl = "https://www.youtube.com/watch?v=xhOiKF1eCI0"
    ),
    Channel(
        "Awesome TV", "Hiburan",
        pageUrl = "https://m.youtube.com/watch?v=85pkdboyVpA"
    ),
    Channel(
        "TV AlHijrah", "Nasional",
        pageUrl = "https://tvmalay.my/tv-alhijrah/"
    ),
    Channel(
        "TVS", "Nasional",
        pageUrl = "https://tvmalay.my/tvs/"
    ),
    Channel("Suke TV", "Hiburan")
)

private val webOnlyChannels = setOf(
    "TV3", "TV9", "8TV", "Sukan RTM",
    "TV AlHijrah", "TVS", "Awesome TV"
)

private val adDomains = setOf(
    "doubleclick.net", "googlesyndication.com",
    "googleadservices.com", "adservice.google.com",
    "googleads.g.doubleclick.net", "adform.net",
    "taboola.com", "outbrain.com", "criteo.com",
    "pubmatic.com", "openx.net", "adnxs.com",
    "adsrvr.org", "smartadserver.com", "yieldmo.com",
    "media.net", "popads.net", "propellerads.com",
    "exoclick.com", "trafficjunky.net", "popcash.net",
    "adsterra.com", "juicyads.com"
)

private fun isAdUrl(url: String): Boolean {
    return try {
        val host = Uri.parse(url).host?.lowercase() ?: return false
        adDomains.any { host == it || host.endsWith(".$it") }
    } catch (_: Exception) {
        false
    }
}

private fun blockedAdResponse() = WebResourceResponse(
    "text/plain",
    "UTF-8",
    ByteArrayInputStream(ByteArray(0))
)

private fun cleanChannelName(name: String) =
    name.substringBefore(" [").trim()

private fun parseXmltvTimestampMillis(raw: String?): Long? {
    val clean = raw?.trim().orEmpty()
    if (clean.isEmpty()) return null

    val parts = clean.split(Regex("\\s+"), limit = 2)
    val dateDigits = parts[0].filter { it.isDigit() }
    if (dateDigits.length < 14) return null

    val core = dateDigits.take(14)
    val pattern = "yyyyMMddHHmmss"
    val sdf = SimpleDateFormat(pattern, Locale.US).apply {
        isLenient = false
        val tzToken = parts.getOrNull(1)?.trim().orEmpty()
        timeZone = when {
            tzToken.isBlank() -> TimeZone.getDefault()
            tzToken.equals("GMT", true) || tzToken.equals("UTC", true) -> TimeZone.getTimeZone("UTC")
            tzToken.startsWith("+") || tzToken.startsWith("-") -> TimeZone.getTimeZone("GMT$tzToken")
            else -> TimeZone.getTimeZone(tzToken)
        }
    }

    return try {
        sdf.parse(core)?.time
    } catch (_: Exception) {
        null
    }
}

private fun extractUrlTvgFromM3U(content: String): String {
    val firstLine = content.lineSequence().firstOrNull { it.isNotBlank() }?.trim().orEmpty()
    if (!firstLine.startsWith("#EXTM3U", ignoreCase = true)) return ""
    return Regex("""url-tvg\s*=\s*["']([^"']+)["']""", RegexOption.IGNORE_CASE)
        .find(firstLine)?.groupValues?.getOrNull(1)?.trim()
        ?: Regex("""x-tvg-url\s*=\s*["']([^"']+)["']""", RegexOption.IGNORE_CASE)
            .find(firstLine)?.groupValues?.getOrNull(1)?.trim()
        ?: ""
}

private fun parseXmltvStream(inputStream: InputStream): Map<String, List<EpgProgramme>> {
    val channelTitleById = mutableMapOf<String, String>()
    val rawProgrammes = mutableListOf<EpgProgramme>()

    val parser = Xml.newPullParser().apply {
        setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
        setInput(inputStream, null)
    }

    var eventType = parser.eventType
    var currentChannelId = ""
    var currentChannelDisplayName = ""
    var inChannelTag = false
    var inChannelDisplayName = false

    var progChannelId = ""
    var progStart = 0L
    var progStop = 0L
    var progTitle = ""
    var inProgrammeTag = false
    var inProgrammeTitle = false

    while (eventType != XmlPullParser.END_DOCUMENT) {
        when (eventType) {
            XmlPullParser.START_TAG -> {
                when (parser.name.lowercase()) {
                    "channel" -> {
                        inChannelTag = true
                        currentChannelId = parser.getAttributeValue(null, "id")?.trim().orEmpty()
                        currentChannelDisplayName = ""
                    }
                    "display-name" -> if (inChannelTag) {
                        inChannelDisplayName = true
                    }
                    "programme" -> {
                        inProgrammeTag = true
                        progChannelId = parser.getAttributeValue(null, "channel")?.trim().orEmpty()
                        progStart = parseXmltvTimestampMillis(parser.getAttributeValue(null, "start")) ?: 0L
                        progStop = parseXmltvTimestampMillis(parser.getAttributeValue(null, "stop")) ?: 0L
                        progTitle = ""
                    }
                    "title" -> if (inProgrammeTag && progTitle.isBlank()) {
                        inProgrammeTitle = true
                    }
                }
            }

            XmlPullParser.TEXT -> {
                val text = parser.text?.trim().orEmpty()
                if (text.isNotEmpty()) {
                    if (inChannelDisplayName && currentChannelDisplayName.isBlank()) {
                        currentChannelDisplayName = text
                    } else if (inProgrammeTitle && progTitle.isBlank()) {
                        progTitle = text
                    }
                }
            }

            XmlPullParser.END_TAG -> {
                when (parser.name.lowercase()) {
                    "display-name" -> inChannelDisplayName = false
                    "channel" -> {
                        if (currentChannelId.isNotBlank() && currentChannelDisplayName.isNotBlank()) {
                            channelTitleById[currentChannelId] = cleanChannelName(currentChannelDisplayName)
                        }
                        inChannelTag = false
                        currentChannelId = ""
                        currentChannelDisplayName = ""
                    }
                    "title" -> inProgrammeTitle = false
                    "programme" -> {
                        if (inProgrammeTag && progChannelId.isNotBlank() && progTitle.isNotBlank() && progStart > 0L) {
                            val effectiveStop = if (progStop > progStart) progStop else progStart + 3_600_000L
                            rawProgrammes.add(
                                EpgProgramme(
                                    channelId = progChannelId,
                                    title = progTitle,
                                    startMillis = progStart,
                                    stopMillis = effectiveStop
                                )
                            )
                        }
                        inProgrammeTag = false
                        inProgrammeTitle = false
                    }
                }
            }
        }
        eventType = parser.next()
    }

    val grouped = mutableMapOf<String, MutableList<EpgProgramme>>()
    rawProgrammes.forEach { item ->
        grouped.getOrPut(item.channelId) { mutableListOf() }.add(item)
        val displayName = channelTitleById[item.channelId]
        if (!displayName.isNullOrBlank()) {
            grouped.getOrPut(displayName.lowercase()) { mutableListOf() }.add(item)
        }
    }

    return grouped.mapValues { (_, list) -> list.sortedBy { it.startMillis } }
}

private suspend fun loadEpgMap(epgUrl: String): Map<String, List<EpgProgramme>> {
    val cleanUrl = normalizePlaylistUrl(epgUrl)
    if (!cleanUrl.startsWith("http://", true) && !cleanUrl.startsWith("https://", true)) {
        return emptyMap()
    }

    return withContext(Dispatchers.IO) {
        var connection: HttpURLConnection? = null
        try {
            connection = URL(cleanUrl).openConnection() as HttpURLConnection
            connection.instanceFollowRedirects = true
            connection.connectTimeout = 12000
            connection.readTimeout = 20000
            connection.requestMethod = "GET"
            connection.setRequestProperty("User-Agent", DEFAULT_USER_AGENT)

            if (connection.responseCode !in 200..299) {
                return@withContext emptyMap()
            }

            val isGzip = cleanUrl.substringBefore("?").endsWith(".gz", true) ||
                (connection.contentEncoding?.contains("gzip", true) == true)

            connection.inputStream.use { rawStream ->
                val stream: InputStream = if (isGzip) GZIPInputStream(rawStream) else rawStream
                stream.use { parseXmltvStream(it) }
            }
        } catch (_: Exception) {
            emptyMap()
        } finally {
            connection?.disconnect()
        }
    }
}

private fun findCurrentProgramme(
    channel: Channel,
    epgMap: Map<String, List<EpgProgramme>>,
    nowMillis: Long
): EpgProgramme? {
    if (epgMap.isEmpty()) return null

    val candidateKeys = listOfNotNull(
        channel.tvgId.trim().takeIf { it.isNotEmpty() },
        channel.tvgId.trim().lowercase().takeIf { it.isNotEmpty() },
        channel.tvgName.trim().lowercase().takeIf { it.isNotEmpty() },
        cleanChannelName(channel.name).lowercase().takeIf { it.isNotEmpty() }
    )

    for (key in candidateKeys) {
        val list = epgMap[key] ?: continue
        val current = list.firstOrNull { prog ->
            nowMillis >= prog.startMillis && nowMillis < prog.stopMillis
        }
        if (current != null) return current
    }

    return null
}

private fun resolveChannelDisplayNumber(
    channel: Channel,
    primaryList: List<Channel>,
    fallbackList: List<Channel> = emptyList()
): Int {
    channel.channelNumber?.let { if (it > 0) return it }
    val idxInPrimary = primaryList.indexOfFirst {
        it.name.equals(channel.name, ignoreCase = true) && it.url == channel.url
    }
    if (idxInPrimary >= 0) return idxInPrimary + 1
    val idxInFallback = fallbackList.indexOfFirst {
        it.name.equals(channel.name, ignoreCase = true) && it.url == channel.url
    }
    if (idxInFallback >= 0) return idxInFallback + 1
    return 1
}

private fun extractDigitFromComposeKey(key: Key): Int? = when (key) {
    Key.Zero, Key.NumPad0 -> 0
    Key.One, Key.NumPad1 -> 1
    Key.Two, Key.NumPad2 -> 2
    Key.Three, Key.NumPad3 -> 3
    Key.Four, Key.NumPad4 -> 4
    Key.Five, Key.NumPad5 -> 5
    Key.Six, Key.NumPad6 -> 6
    Key.Seven, Key.NumPad7 -> 7
    Key.Eight, Key.NumPad8 -> 8
    Key.Nine, Key.NumPad9 -> 9
    else -> null
}

private fun extractDigitFromAndroidKeyCode(keyCode: Int): Int? = when (keyCode) {
    android.view.KeyEvent.KEYCODE_0, android.view.KeyEvent.KEYCODE_NUMPAD_0 -> 0
    android.view.KeyEvent.KEYCODE_1, android.view.KeyEvent.KEYCODE_NUMPAD_1 -> 1
    android.view.KeyEvent.KEYCODE_2, android.view.KeyEvent.KEYCODE_NUMPAD_2 -> 2
    android.view.KeyEvent.KEYCODE_3, android.view.KeyEvent.KEYCODE_NUMPAD_3 -> 3
    android.view.KeyEvent.KEYCODE_4, android.view.KeyEvent.KEYCODE_NUMPAD_4 -> 4
    android.view.KeyEvent.KEYCODE_5, android.view.KeyEvent.KEYCODE_NUMPAD_5 -> 5
    android.view.KeyEvent.KEYCODE_6, android.view.KeyEvent.KEYCODE_NUMPAD_6 -> 6
    android.view.KeyEvent.KEYCODE_7, android.view.KeyEvent.KEYCODE_NUMPAD_7 -> 7
    android.view.KeyEvent.KEYCODE_8, android.view.KeyEvent.KEYCODE_NUMPAD_8 -> 8
    android.view.KeyEvent.KEYCODE_9, android.view.KeyEvent.KEYCODE_NUMPAD_9 -> 9
    else -> null
}

private fun detectChannelCategory(
    groupTitle: String,
    channelName: String
): String {
    val source = "$groupTitle $channelName".lowercase()

    return when {
        listOf(
            "movie", "movies", "cinema", "film",
            "hbo", "cinemax", "showtime"
        ).any { source.contains(it) } -> "Movie"

        listOf(
            "news", "berita", "breaking news",
            "bernama", "aljazeera", "cnbc", "cnn", "bbc news"
        ).any { source.contains(it) } -> "Berita"

        listOf(
            "sport", "sports", "sukan", "football",
            "soccer", "bein", "espn"
        ).any { source.contains(it) } -> "Sukan"

        listOf(
            "kids", "kid", "children", "kanak",
            "cartoon", "animasi", "disney junior"
        ).any { source.contains(it) } -> "Kanak-kanak"

        listOf(
            "documentary", "documentaries", "dokumentari",
            "discovery", "history channel", "national geographic"
        ).any { source.contains(it) } -> "Dokumentari"

        listOf(
            "music", "muzik", "mtv", "hits"
        ).any { source.contains(it) } -> "Muzik"

        listOf(
            "entertainment", "hiburan", "drama",
            "variety", "reality"
        ).any { source.contains(it) } -> "Hiburan"

        listOf(
            "national", "nasional", "local",
            "malaysia", "general"
        ).any { source.contains(it) } -> "Nasional"

        groupTitle.isNotBlank() -> groupTitle.trim()

        else -> "Lain-lain"
    }
}

private fun normalizePlaylistUrl(rawUrl: String): String {
    val trimmed = rawUrl.trim()
    if (trimmed.startsWith("local://")) return trimmed

    val driveRegex = Regex(
        """https?://drive\.google\.com/(?:file/d/|open\?id=|uc\?(?:.*&)?id=)([a-zA-Z0-9_-]+)""",
        RegexOption.IGNORE_CASE
    )
    val match = driveRegex.find(trimmed)
    return if (match != null) {
        val fileId = match.groupValues[1]
        "https://drive.google.com/uc?export=download&id=$fileId"
    } else {
        trimmed
    }
}

private fun getFileNameFromUri(context: Context, uri: Uri): String {
    var result: String? = null
    if (uri.scheme == "content") {
        try {
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) result = cursor.getString(idx)
                }
            }
        } catch (_: Exception) {
        }
    }
    if (result == null) {
        result = uri.lastPathSegment?.substringAfterLast('/')
    }
    return result
        ?.substringBeforeLast(".")
        ?.takeIf { it.isNotBlank() }
        ?: "Playlist Tempatan"
}

private fun getRawFileNameFromUri(context: Context, uri: Uri): String {
    if (uri.scheme == "content") {
        try {
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) {
                        val name = cursor.getString(idx)
                        if (!name.isNullOrBlank()) return name
                    }
                }
            }
        } catch (_: Exception) {
        }
    }
    return uri.lastPathSegment?.substringAfterLast('/') ?: ""
}

private fun sanitizeExportFileName(rawName: String): String {
    val cleaned = rawName.trim()
        .replace(Regex("""[^a-zA-Z0-9._-]"""), "_")
        .replace(Regex("""_+"""), "_")
        .trim('_')
        .ifBlank { "MyLiveTV_Playlist" }
    return if (cleaned.endsWith(".m3u", ignoreCase = true)) cleaned else "$cleaned.m3u"
}

private fun buildM3UContent(channels: List<Channel>): String {
    val sb = StringBuilder("#EXTM3U\n")

    channels.forEach { ch ->
        val targetStream = ch.url.ifBlank { ch.pageUrl }.trim()
        if (targetStream.isBlank()) return@forEach

        if (ch.drmType.isNotBlank()) {
            val rawLicenseType = when {
                ch.drmType.contains("clearkey", ignoreCase = true) ->
                    "org.w3.clearkey"
                ch.drmType.contains("widevine", ignoreCase = true) ->
                    "com.widevine.alpha"
                else ->
                    ch.drmType.substringBefore(" (").trim()
            }
            if (rawLicenseType.isNotBlank()) {
                sb.append("#KODIPROP:inputstream.adaptive.license_type=")
                    .append(rawLicenseType)
                    .append("\n")
            }
        }

        if (ch.licenseKey.isNotBlank()) {
            sb.append("#KODIPROP:inputstream.adaptive.license_key=")
                .append(ch.licenseKey.trim())
                .append("\n")
        }

        if (ch.userAgent.isNotBlank()) {
            sb.append("#EXTVLCOPT:http-user-agent=")
                .append(ch.userAgent.trim())
                .append("\n")
        }

        if (ch.referrer.isNotBlank()) {
            sb.append("#EXTVLCOPT:http-referrer=")
                .append(ch.referrer.trim())
                .append("\n")
        }

        if (ch.cookie.isNotBlank()) {
            sb.append("#EXTVLCOPT:http-cookie=")
                .append(ch.cookie.trim())
                .append("\n")
        }

        if (ch.authorization.isNotBlank()) {
            sb.append("#EXTVLCOPT:http-authorization=")
                .append(ch.authorization.trim())
                .append("\n")
        }

        if (ch.customHeaders.isNotEmpty()) {
            val json = JSONObject()
            ch.customHeaders.forEach { (k, v) -> json.put(k, v) }
            sb.append("#EXTHTTP:")
                .append(json.toString())
                .append("\n")
        }

        val safeCategory = ch.category.ifBlank { "Lain-lain" }.replace("\"", "'")
        val safeName = ch.name.trim()
        val chnoAttr = if (ch.channelNumber != null) " tvg-chno=\"${ch.channelNumber}\"" else ""
        val tvgIdAttr = if (ch.tvgId.isNotBlank()) " tvg-id=\"${ch.tvgId.replace("\"", "'")}\"" else ""
        sb.append("#EXTINF:-1")
            .append(tvgIdAttr)
            .append(chnoAttr)
            .append(" group-title=\"")
            .append(safeCategory)
            .append("\",")
            .append(safeName)
            .append("\n")
        sb.append(targetStream).append("\n")
    }

    return sb.toString()
}

private fun decodeParamValue(raw: String): String {
    return try {
        URLDecoder.decode(raw, "UTF-8")
    } catch (_: Exception) {
        raw
    }
}

private fun applyHeaderPair(
    rawKey: String,
    rawVal: String,
    onUserAgent: (String) -> Unit,
    onReferrer: (String) -> Unit,
    onCookie: (String) -> Unit,
    onAuth: (String) -> Unit,
    customMap: MutableMap<String, String>
) {
    val key = rawKey.trim()
    val value = rawVal.trim().trim('"', '\'')
    if (key.isBlank() || value.isBlank()) return

    when (key.lowercase()) {
        "user-agent", "http-user-agent" -> onUserAgent(value)
        "referer", "referrer", "http-referrer" -> onReferrer(value)
        "cookie", "http-cookie" -> onCookie(value)
        "authorization", "http-authorization" -> onAuth(value)
        else -> customMap[key] = value
    }
}

private fun isHlsSegmentOrVariantUri(rawUri: String): Boolean {
    val uriWithoutPipe = rawUri.substringBefore("|").substringBefore("?").substringBefore("#").trim()
    if (uriWithoutPipe.isBlank()) return false
    val lower = uriWithoutPipe.lowercase()
    return lower.endsWith(".ts") ||
        lower.endsWith(".m4s") ||
        lower.endsWith(".m4a") ||
        lower.endsWith(".m4v") ||
        lower.endsWith(".aac") ||
        lower.endsWith(".fmp4") ||
        lower.endsWith(".cmfv") ||
        lower.endsWith(".cmfa") ||
        lower.endsWith(".webvtt") ||
        lower.endsWith(".vtt")
}

private fun isHlsMasterPlaylistContent(content: String): Boolean {
    return content.lineSequence().any { raw ->
        raw.trim().startsWith("#EXT-X-STREAM-INF", ignoreCase = true)
    }
}

private fun parseM3U(content: String): List<Channel> {
    val result = mutableListOf<Channel>()

    var name = ""
    var groupTitle = ""
    var tvgId = ""
    var tvgName = ""
    var parsedChannelNo: Int? = null
    var userAgent = ""
    var referrer = ""
    var cookie = ""
    var authorization = ""
    val customHeaders = mutableMapOf<String, String>()
    var drmType = ""
    var licenseKey = ""
    var expectHlsVariantUri = false

    fun resetEntryState() {
        name = ""
        groupTitle = ""
        tvgId = ""
        tvgName = ""
        parsedChannelNo = null
        userAgent = ""
        referrer = ""
        cookie = ""
        authorization = ""
        customHeaders.clear()
        drmType = ""
        licenseKey = ""
        expectHlsVariantUri = false
    }

    content.lineSequence().forEach { raw ->
        val line = raw.trim()

        when {
            line.isBlank() -> Unit

            line.startsWith("#EXT-X-STREAM-INF", true) -> {
                resetEntryState()
                expectHlsVariantUri = true
            }

            line.startsWith("#EXT-X-", true) -> Unit

            line.startsWith("#KODIPROP:", true) -> {
                val property = line.substringAfter(":").trim()
                val key = property.substringBefore("=")
                    .trim()
                    .lowercase()
                val value = property.substringAfter("=", "")
                    .trim()
                    .trim('"', '\'')

                when {
                    key.endsWith("license_type") -> {
                        drmType = when (value.lowercase()) {
                            "org.w3.clearkey", "clearkey" -> "ClearKey"
                            "com.widevine.alpha", "widevine" -> "Widevine"
                            else -> value.ifBlank { "DRM tidak diketahui" }
                        }
                    }

                    key.endsWith("license_key") -> {
                        licenseKey = value

                        if (drmType.isBlank() && licenseKey.isNotBlank()) {
                            drmType = if (licenseKey.contains(":") &&
                                !licenseKey.startsWith("http", true)
                            ) {
                                "ClearKey"
                            } else {
                                "DRM tidak dikenal pasti"
                            }
                        }
                    }

                    key.endsWith("stream_headers") -> {
                        value.split("&").forEach { pair ->
                            if (pair.contains("=")) {
                                val parts = pair.split("=", limit = 2)
                                applyHeaderPair(
                                    decodeParamValue(parts[0]),
                                    decodeParamValue(parts[1]),
                                    onUserAgent = { userAgent = it },
                                    onReferrer = { referrer = it },
                                    onCookie = { cookie = it },
                                    onAuth = { authorization = it },
                                    customMap = customHeaders
                                )
                            }
                        }
                    }
                }
            }

            line.startsWith("#EXTVLCOPT:", true) -> {
                val option = line.substringAfter(":")
                val key = option.substringBefore("=")
                    .trim().lowercase()
                val value = option.substringAfter("=", "").trim()

                when (key) {
                    "http-user-agent" -> userAgent = value
                    "http-referrer" -> referrer = value
                    "http-cookie" -> cookie = value
                    "http-authorization" -> authorization = value
                    "http-header" -> {
                        if (value.contains(":")) {
                            val parts = value.split(":", limit = 2)
                            applyHeaderPair(
                                parts[0],
                                parts[1],
                                onUserAgent = { userAgent = it },
                                onReferrer = { referrer = it },
                                onCookie = { cookie = it },
                                onAuth = { authorization = it },
                                customMap = customHeaders
                            )
                        }
                    }
                }
            }

            line.startsWith("#EXTHTTP:", true) -> {
                val jsonText = line.substringAfter(":").trim()
                try {
                    val obj = JSONObject(jsonText)
                    val keys = obj.keys()
                    while (keys.hasNext()) {
                        val k = keys.next()
                        val v = obj.optString(k, "")
                        applyHeaderPair(
                            k,
                            v,
                            onUserAgent = { userAgent = it },
                            onReferrer = { referrer = it },
                            onCookie = { cookie = it },
                            onAuth = { authorization = it },
                            customMap = customHeaders
                        )
                    }
                } catch (_: Exception) {
                }
            }

            line.startsWith("#EXTINF", true) -> {
                expectHlsVariantUri = false
                val afterColon = line.substringAfter(":", "")
                val hasComma = afterColon.contains(",")
                val rawTitle = if (hasComma) {
                    cleanChannelName(line.substringAfterLast(",").trim())
                } else {
                    ""
                }
                name = rawTitle

                tvgId = Regex(
                    """tvg-id\s*=\s*["']([^"']*)["']""",
                    RegexOption.IGNORE_CASE
                ).find(line)?.groupValues?.getOrNull(1)?.trim().orEmpty()

                tvgName = Regex(
                    """tvg-name\s*=\s*["']([^"']*)["']""",
                    RegexOption.IGNORE_CASE
                ).find(line)?.groupValues?.getOrNull(1)?.trim().orEmpty()

                val chnoTag = Regex(
                    "(?:tvg-chno|channel-number)\\s*=\\s*\"?(\\d+)\"?",
                    RegexOption.IGNORE_CASE
                ).find(line)?.groupValues?.getOrNull(1)?.toIntOrNull()

                val leadingTitleNum = Regex("""^0*(\d{1,4})[\.\-\:\)]\s+.+""")
                    .find(rawTitle)?.groupValues?.getOrNull(1)?.toIntOrNull()

                parsedChannelNo = chnoTag ?: leadingTitleNum

                groupTitle = Regex(
                    "group-title\\s*=\\s*\"([^\"]*)\"",
                    RegexOption.IGNORE_CASE
                ).find(line)?.groupValues?.getOrNull(1)?.trim()
                    .orEmpty()
            }

            expectHlsVariantUri -> {
                expectHlsVariantUri = false
            }

            !line.startsWith("#") && name.isNotBlank() -> {
                val isHttpUri = line.startsWith("http://", true) ||
                    line.startsWith("https://", true)

                if (!isHttpUri || isHlsSegmentOrVariantUri(line)) {
                    resetEntryState()
                    return@forEach
                }

                val cleanStreamUrl: String
                if (line.contains("|")) {
                    cleanStreamUrl = line.substringBefore("|").trim()
                    val pipePart = line.substringAfter("|").trim()
                    pipePart.split("&").forEach { pair ->
                        if (pair.contains("=")) {
                            val parts = pair.split("=", limit = 2)
                            applyHeaderPair(
                                decodeParamValue(parts[0]),
                                decodeParamValue(parts[1]),
                                onUserAgent = { userAgent = it },
                                onReferrer = { referrer = it },
                                onCookie = { cookie = it },
                                onAuth = { authorization = it },
                                customMap = customHeaders
                            )
                        }
                    }
                } else {
                    cleanStreamUrl = line
                }

                val hasLicenseKey = licenseKey.isNotBlank()

                val finalDrmType = when {
                    drmType.isNotBlank() && hasLicenseKey ->
                        "$drmType (lesen dikesan)"

                    drmType.isNotBlank() ->
                        "$drmType (lesen diperlukan)"

                    hasLicenseKey ->
                        "DRM (lesen dikesan)"

                    else -> ""
                }

                result.add(
                    Channel(
                        name = name,
                        category = detectChannelCategory(
                            groupTitle,
                            name
                        ),
                        url = cleanStreamUrl,
                        userAgent = userAgent,
                        referrer = referrer,
                        cookie = cookie,
                        authorization = authorization,
                        customHeaders = customHeaders.toMap(),
                        drmType = finalDrmType,
                        licenseKey = licenseKey,
                        channelNumber = parsedChannelNo,
                        tvgId = tvgId,
                        tvgName = tvgName
                    )
                )

                resetEntryState()
            }
        }
    }

    return result
}

private fun parsePlaylistContentSafely(
    content: String,
    sourceHint: String = ""
): List<Channel> {
    val cleanContent = content.trimStart('\uFEFF', ' ', '\n', '\r', '\t')
    if (!cleanContent.startsWith("#EXTM3U", ignoreCase = true)) {
        throw Exception("Fail M3U tidak sah atau fail Google Drive masih Private.")
    }

    val channels = parseM3U(cleanContent)
    val hintLower = sourceHint.lowercase()
    val looksLikeHlsMaster = (hintLower.endsWith(".m3u8") || hintLower.contains(".m3u8?")) &&
        isHlsMasterPlaylistContent(cleanContent)

    if (channels.isEmpty() && looksLikeHlsMaster) {
        throw Exception(
            "Fail .m3u8 ini ialah manifest strim HLS (bukan senarai saluran). " +
                "Masukkan pautan .m3u8 sebagai URL saluran di dalam fail .m3u."
        )
    }

    if (channels.isEmpty()) {
        throw Exception("Tiada saluran dijumpai dalam playlist.")
    }

    return channels
}

private data class LoadedPlaylistBundle(
    val channels: List<Channel>,
    val detectedEpgUrl: String
)

private suspend fun loadPlaylistBundle(context: Context, url: String): LoadedPlaylistBundle {
    return withContext(Dispatchers.IO) {
        if (url.startsWith("local://")) {
            val fileName = url.removePrefix("local://")
            val file = File(context.filesDir, fileName)
            if (!file.exists()) {
                throw Exception("Fail playlist tempatan tidak dijumpai.")
            }
            val content = file.readText(Charsets.UTF_8)
            val parsed = parsePlaylistContentSafely(content, fileName)
            return@withContext LoadedPlaylistBundle(parsed, extractUrlTvgFromM3U(content))
        }

        val finalUrl = normalizePlaylistUrl(url)
        val connection =
            URL(finalUrl).openConnection() as HttpURLConnection

        try {
            connection.instanceFollowRedirects = true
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
                .bufferedReader(Charsets.UTF_8)
                .use { it.readText() }

            val resolvedUrl = connection.url?.toString() ?: finalUrl
            val parsed = parsePlaylistContentSafely(content, "$finalUrl $resolvedUrl")
            LoadedPlaylistBundle(parsed, extractUrlTvgFromM3U(content))
        } finally {
            connection.disconnect()
        }
    }
}

private suspend fun loadPlaylist(context: Context, url: String): List<Channel> {
    return loadPlaylistBundle(context, url).channels
}

private fun mergeChannels(playlist: List<Channel>): List<Channel> {
    return defaultChannels.map { default ->
        val isWebOnly = webOnlyChannels.any {
            it.equals(default.name, ignoreCase = true)
        }

        if (isWebOnly) {
            default.copy(
                url = "",
                userAgent = "",
                referrer = "",
                cookie = "",
                authorization = "",
                customHeaders = emptyMap(),
                drmType = "",
                licenseKey = ""
            )
        } else {
            val match = playlist.firstOrNull {
                cleanChannelName(it.name).equals(
                    default.name, ignoreCase = true
                )
            }

            if (match != null && match.url.isNotBlank()) {
                default.copy(
                    category = if (match.category != "Lain-lain")
                        match.category else default.category,
                    url = match.url,
                    userAgent = match.userAgent,
                    referrer = match.referrer,
                    cookie = match.cookie,
                    authorization = match.authorization,
                    customHeaders = match.customHeaders,
                    drmType = match.drmType,
                    licenseKey = match.licenseKey,
                    channelNumber = match.channelNumber ?: default.channelNumber,
                    tvgId = match.tvgId.ifBlank { default.tvgId },
                    tvgName = match.tvgName.ifBlank { default.tvgName }
                )
            } else default
        }
    }
}

private fun hexToBase64Url(hex: String): String? {
    val clean = hex.trim().replace("-", "")
    if (clean.isEmpty() || clean.length % 2 != 0) return null
    return try {
        val bytes = ByteArray(clean.length / 2) { i ->
            clean.substring(i * 2, i * 2 + 2).toInt(16).toByte()
        }
        Base64.encodeToString(
            bytes,
            Base64.URL_SAFE or Base64.NO_PADDING or Base64.NO_WRAP
        )
    } catch (_: Exception) {
        null
    }
}

private fun buildClearKeyJson(rawKey: String): String? {
    val trimmed = rawKey.trim()
    if (trimmed.startsWith("{")) return trimmed

    val pairs = trimmed.split(",")
        .map { it.trim() }
        .filter { it.contains(":") }

    if (pairs.isEmpty()) return null

    val keysArray = JSONArray()
    pairs.forEach { pair ->
        val parts = pair.split(":", limit = 2)
        val kid = hexToBase64Url(parts[0]) ?: return@forEach
        val key = hexToBase64Url(parts[1]) ?: return@forEach

        keysArray.put(
            JSONObject().apply {
                put("kty", "oct")
                put("kid", kid)
                put("k", key)
            }
        )
    }

    if (keysArray.length() == 0) return null

    return JSONObject().apply {
        put("keys", keysArray)
        put("type", "temporary")
    }.toString()
}

private fun buildChannelRequestHeaders(channel: Channel): Map<String, String> {
    val headers = mutableMapOf<String, String>()

    channel.customHeaders.forEach { (k, v) ->
        if (k.isNotBlank() && v.isNotBlank()) {
            headers[k] = v
        }
    }

    if (channel.referrer.isNotBlank()) {
        headers["Referer"] = channel.referrer

        try {
            val uri = Uri.parse(channel.referrer)
            if (!uri.scheme.isNullOrBlank() && !uri.host.isNullOrBlank()) {
                if (!headers.containsKey("Origin")) {
                    headers["Origin"] = "${uri.scheme}://${uri.host}"
                }
            }
        } catch (_: Exception) {
        }
    }

    if (channel.cookie.isNotBlank()) {
        headers["Cookie"] = channel.cookie
    }

    if (channel.authorization.isNotBlank()) {
        headers["Authorization"] = channel.authorization
    }

    return headers
}

private fun resolveSubtitleMimeType(uri: Uri, rawHint: String = ""): String {
    val combined = "${uri.path.orEmpty()} $rawHint".lowercase()
    return when {
        combined.contains(".srt") || combined.contains("subrip") ->
            MimeTypes.APPLICATION_SUBRIP
        combined.contains(".vtt") || combined.contains("webvtt") ->
            MimeTypes.TEXT_VTT
        combined.contains(".ass") || combined.contains(".ssa") ->
            MimeTypes.TEXT_SSA
        else -> MimeTypes.TEXT_VTT
    }
}

private fun formatSubtitleFormatLabel(format: Format, fallbackIndex: Int): String {
    val parts = mutableListOf<String>()
    if (!format.label.isNullOrBlank()) {
        parts.add(format.label!!.trim())
    }
    if (!format.language.isNullOrBlank() && format.language != "und") {
        val locale = Locale.forLanguageTag(format.language!!.replace('_', '-'))
        val displayLang = locale.displayLanguage.takeIf {
            it.isNotBlank() && !it.equals(format.language, ignoreCase = true)
        }
        val langText = if (displayLang != null) {
            "$displayLang (${format.language})"
        } else {
            format.language!!
        }
        if (parts.none { it.equals(langText, ignoreCase = true) }) {
            parts.add(langText)
        }
    }
    if (parts.isEmpty()) {
        parts.add("Bahasa ${fallbackIndex + 1}")
    }
    return parts.joinToString(" • ")
}

private fun formatAudioTrackLabel(format: Format, fallbackIndex: Int): Pair<String, String> {
    val nameParts = mutableListOf<String>()
    if (!format.label.isNullOrBlank()) {
        nameParts.add(format.label!!.trim())
    }
    if (!format.language.isNullOrBlank() && format.language != "und") {
        val locale = Locale.forLanguageTag(format.language!!.replace('_', '-'))
        val displayLang = locale.displayLanguage.takeIf {
            it.isNotBlank() && !it.equals(format.language, ignoreCase = true)
        }
        val langText = if (displayLang != null) {
            "$displayLang (${format.language})"
        } else {
            format.language!!
        }
        if (nameParts.none { it.equals(langText, ignoreCase = true) }) {
            nameParts.add(langText)
        }
    }
    val title = if (nameParts.isNotEmpty()) {
        nameParts.joinToString(" • ")
    } else {
        "Trek Audio ${fallbackIndex + 1}"
    }

    val metaParts = mutableListOf<String>()
    if (format.channelCount != Format.NO_VALUE && format.channelCount > 0) {
        metaParts.add(
            when (format.channelCount) {
                1 -> "Mono"
                2 -> "Stereo"
                6 -> "5.1"
                8 -> "7.1"
                else -> "${format.channelCount}ch"
            }
        )
    }
    if (format.bitrate != Format.NO_VALUE && format.bitrate > 0) {
        metaParts.add("${format.bitrate / 1000} kbps")
    }
    val codecShort = format.codecs?.substringBefore(".")?.uppercase(Locale.US)?.takeIf { it.isNotBlank() }
    if (codecShort != null) {
        metaParts.add(codecShort)
    }

    return title to metaParts.joinToString(" • ")
}

@OptIn(UnstableApi::class)
private fun createChannelMediaSource(
    context: Context,
    channel: Channel,
    subtitleUri: Uri? = null,
    subtitleMimeHint: String = "",
    forcedMimeType: String? = null
): androidx.media3.exoplayer.source.MediaSource {

    val selectedUserAgent =
        channel.userAgent.ifBlank { DEFAULT_USER_AGENT }

    val headers = buildChannelRequestHeaders(channel)

    val httpFactory = DefaultHttpDataSource.Factory()
        .setUserAgent(selectedUserAgent)
        .setAllowCrossProtocolRedirects(true)
        .setDefaultRequestProperties(headers)

    val mediaSourceFactory = DefaultMediaSourceFactory(context)
        .setDataSourceFactory(httpFactory)

    val drmLower = channel.drmType.lowercase()
    val rawKey = channel.licenseKey.trim()
    val isClearKey = drmLower.contains("clearkey")
    val isWidevine = drmLower.contains("widevine")
    val isKeyUrl = rawKey.startsWith("http://", true) ||
        rawKey.startsWith("https://", true)

    if (isClearKey && rawKey.isNotBlank() && !isKeyUrl) {
        val clearKeyJson = buildClearKeyJson(rawKey)
        if (clearKeyJson != null) {
            val drmCallback = LocalMediaDrmCallback(
                clearKeyJson.toByteArray(Charsets.UTF_8)
            )
            val drmSessionManager = DefaultDrmSessionManager.Builder()
                .setUuidAndExoMediaDrmProvider(
                    C.CLEARKEY_UUID,
                    FrameworkMediaDrm.DEFAULT_PROVIDER
                )
                .build(drmCallback)

            mediaSourceFactory.setDrmSessionManagerProvider {
                drmSessionManager
            }
        }
    }

    val mediaItem = MediaItem.Builder()
        .setUri(channel.url)
        .apply {
            val streamUrl = channel.url.substringBefore("?")

            when {
                !forcedMimeType.isNullOrBlank() ->
                    setMimeType(forcedMimeType)

                streamUrl.endsWith(".m3u8", true) ->
                    setMimeType(MimeTypes.APPLICATION_M3U8)

                streamUrl.endsWith(".mpd", true) ->
                    setMimeType(MimeTypes.APPLICATION_MPD)
            }

            if (rawKey.isNotBlank() && isKeyUrl) {
                val drmUuid = when {
                    isClearKey -> C.CLEARKEY_UUID
                    isWidevine -> C.WIDEVINE_UUID
                    else -> C.WIDEVINE_UUID
                }

                val drmConfig = MediaItem.DrmConfiguration.Builder(drmUuid)
                    .setLicenseUri(rawKey)
                    .setLicenseRequestHeaders(headers)
                    .build()

                setDrmConfiguration(drmConfig)
            }

            if (subtitleUri != null) {
                val subtitleMime = resolveSubtitleMimeType(subtitleUri, subtitleMimeHint)
                val label = getFileNameFromUri(context, subtitleUri).ifBlank { "Subtitle" }
                val subtitle = MediaItem.SubtitleConfiguration
                    .Builder(subtitleUri)
                    .setMimeType(subtitleMime)
                    .setLabel(label)
                    .setSelectionFlags(C.SELECTION_FLAG_DEFAULT)
                    .build()

                setSubtitleConfigurations(listOf(subtitle))
            }
        }
        .build()

    return mediaSourceFactory.createMediaSource(mediaItem)
}

private fun isMostlyPrintableText(bytes: ByteArray, length: Int): Boolean {
    if (length <= 0) return false
    var printable = 0
    for (i in 0 until length) {
        val b = bytes[i].toInt() and 0xFF
        if (b in 32..126 || b == 9 || b == 10 || b == 13 || b >= 128) {
            printable++
        }
    }
    return printable.toFloat() / length.toFloat() >= 0.85f
}

private suspend fun probeStreamResponse(channel: Channel): StreamProbeResult? {
    if (channel.url.isBlank()) return null
    return withContext(Dispatchers.IO) {
        var connection: HttpURLConnection? = null
        try {
            connection = URL(channel.url).openConnection() as HttpURLConnection
            connection.instanceFollowRedirects = true
            connection.connectTimeout = 5000
            connection.readTimeout = 5000
            connection.requestMethod = "GET"
            connection.setRequestProperty(
                "User-Agent",
                channel.userAgent.ifBlank { DEFAULT_USER_AGENT }
            )
            buildChannelRequestHeaders(channel).forEach { (k, v) ->
                connection.setRequestProperty(k, v)
            }

            val code = connection.responseCode
            val contentType = connection.contentType ?: "Tidak dinyatakan"
            val finalUrl = connection.url?.toString() ?: channel.url

            val stream = if (code in 200..299) {
                connection.inputStream
            } else {
                connection.errorStream
            }

            val buffer = ByteArray(512)
            var totalRead = 0
            if (stream != null) {
                stream.use { input ->
                    while (totalRead < buffer.size) {
                        val read = input.read(buffer, totalRead, buffer.size - totalRead)
                        if (read <= 0) break
                        totalRead += read
                    }
                }
            }

            val isText = isMostlyPrintableText(buffer, totalRead)
            val rawText = if (isText) {
                String(buffer, 0, totalRead, Charsets.UTF_8)
                    .trimStart('\uFEFF')
                    .replace(Regex("""\s+"""), " ")
                    .trim()
            } else {
                ""
            }

            val ctLower = contentType.lowercase()
            val textLower = rawText.lowercase()
            val isHtml = ctLower.contains("text/html") ||
                textLower.startsWith("<!doctype") ||
                textLower.startsWith("<html") ||
                textLower.startsWith("<head")
            val isJson = ctLower.contains("application/json") ||
                (textLower.startsWith("{") && textLower.endsWith("}")) ||
                (textLower.startsWith("{") &&
                    (textLower.contains("\"error\"") || textLower.contains("\"message\"")))

            val preview = when {
                totalRead == 0 -> "[Tiada kandungan / 0 bait]"
                isText -> rawText.take(240)
                else -> "[Data binari / strim media (${totalRead} bait pertama)]"
            }

            StreamProbeResult(
                statusCode = code,
                finalUrl = finalUrl,
                contentType = contentType,
                bodyPreview = preview,
                isHtml = isHtml,
                isJson = isJson,
                isNetworkIssue = false
            )
        } catch (e: Exception) {
            val networkIssue = isNetworkThrowable(e)
            StreamProbeResult(
                statusCode = -1,
                finalUrl = channel.url,
                contentType = if (networkIssue) "Masalah rangkaian (${e.javaClass.simpleName})" else "Gagal semak (${e.javaClass.simpleName})",
                bodyPreview = e.message ?: "Tiada butiran",
                isHtml = false,
                isJson = false,
                isNetworkIssue = networkIssue
            )
        } finally {
            connection?.disconnect()
        }
    }
}

private suspend fun diagnoseBrokenChannel(channel: Channel): String? {
    val isWebOnly = webOnlyChannels.any { it.equals(channel.name, ignoreCase = true) }

    if (channel.drmType.isNotBlank() && channel.licenseKey.isBlank() && channel.url.isNotBlank()) {
        return "DRM KEY"
    }

    if (channel.url.isBlank()) {
        return if (isWebOnly && channel.pageUrl.isNotBlank()) null else "TIADA URL"
    }

    val probe = probeStreamResponse(channel) ?: return "TIADA URL"
    if (probe.isNetworkIssue) return null

    return when {
        probe.statusCode == -1 -> "OFFLINE"
        probe.statusCode !in 200..299 -> "HTTP ${probe.statusCode}"
        probe.isHtml -> "HTML"
        probe.isJson -> "JSON"
        probe.bodyPreview == "[Tiada kandungan / 0 bait]" -> "KOSONG"
        else -> null
    }
}

private suspend fun scanPlaylistForBrokenChannels(
    channelList: List<Channel>
): Map<String, String> = coroutineScope {
    val semaphore = Semaphore(6)
    channelList
        .distinctBy { channelDeleteKey(it) }
        .map { ch ->
            async {
                semaphore.withPermit {
                    val code = diagnoseBrokenChannel(ch)
                    if (code != null) channelDeleteKey(ch) to code else null
                }
            }
        }
        .awaitAll()
        .filterNotNull()
        .toMap()
}

private fun extractShortErrorCode(error: PlaybackException): String {
    var cause: Throwable? = error
    while (cause != null) {
        when (val current = cause) {
            is HttpDataSource.InvalidResponseCodeException ->
                return "HTTP ${current.responseCode}"
            is UnknownHostException,
            is ConnectException,
            is NoRouteToHostException,
            is SocketException ->
                return "RANGKAIAN"
            is SocketTimeoutException ->
                return "TIMEOUT"
            is ParserException ->
                return "FORMAT"
        }
        cause = cause.cause
    }
    return if (isNetworkPlaybackError(error)) "RANGKAIAN" else "ERR ${error.errorCode}"
}

private fun formatPlaybackError(error: PlaybackException): String {
    var cause: Throwable? = error

    while (cause != null) {
        val current = cause

        when (current) {
            is HttpDataSource.InvalidResponseCodeException -> {
                return when (current.responseCode) {
                    401 -> "HTTP 401: Pelayan memerlukan pengesahan (Cookie/Token)."
                    403 -> "HTTP 403: Akses ditolak oleh pelayan."
                    404 -> "HTTP 404: Pautan siaran tidak dijumpai."
                    408 -> "HTTP 408: Sambungan terlalu lama."
                    429 -> "HTTP 429: Terlalu banyak permintaan."
                    in 500..599 ->
                        "HTTP ${current.responseCode}: Masalah pelayan."
                    else -> "HTTP ${current.responseCode}: Permintaan gagal."
                }
            }
            is UnknownHostException,
            is ConnectException,
            is NoRouteToHostException,
            is SocketException ->
                return "RANGKAIAN: Sambungan internet atau pelayan terputus."
            is SocketTimeoutException ->
                return "TIMEOUT: Sambungan internet perlahan atau pelayan tidak memberi respons."
            is ParserException ->
                return "FORMAT: Format video tidak dapat dibaca."
        }
        cause = current.cause
    }

    if (isNetworkPlaybackError(error)) {
        return "RANGKAIAN: Masalah sambungan internet (${error.message ?: "Tidak diketahui"})"
    }

    return "Ralat ${error.errorCodeName}: " +
        (error.message ?: "Tidak diketahui")
}

private fun buildErrorDiagnosticReport(
    channel: Channel?,
    summaryMessage: String,
    exception: PlaybackException? = null,
    retriedHls: Boolean = false,
    probe: StreamProbeResult? = null
): String {
    val sb = StringBuilder()
    sb.appendLine("=== MY LIVE TV DIAGNOSTIC ===")
    sb.appendLine("Saluran: ${channel?.name ?: "Tidak diketahui"}")
    sb.appendLine("Kategori: ${channel?.category ?: "-"}")
    sb.appendLine("Ralat: $summaryMessage")
    if (exception != null) {
        sb.appendLine("Kod ExoPlayer: ${exception.errorCodeName} (${exception.errorCode})")
        if (!exception.message.isNullOrBlank()) {
            sb.appendLine("Mesej Teknikal: ${exception.message}")
        }
    }
    if (retriedHls) {
        sb.appendLine("Auto-Cuba Semula HLS (.m3u8): Ya (masih gagal)")
    }
    if (channel != null) {
        if (channel.url.isNotBlank()) sb.appendLine("URL Strim: ${channel.url}")
        if (channel.pageUrl.isNotBlank()) sb.appendLine("URL Web: ${channel.pageUrl}")
        if (channel.drmType.isNotBlank()) sb.appendLine("DRM: ${channel.drmType}")
        sb.appendLine("User-Agent: ${channel.userAgent.ifBlank { "Default" }}")
        sb.appendLine("Referer: ${channel.referrer.ifBlank { "Tiada" }}")
        sb.appendLine("Cookie: ${if (channel.cookie.isNotBlank()) "Ditetapkan (${channel.cookie.length} aksara)" else "Tiada"}")
        sb.appendLine("Authorization: ${if (channel.authorization.isNotBlank()) "Ditetapkan" else "Tiada"}")
    }
    if (probe != null) {
        sb.appendLine("--- Semakan Respons Pelayan ---")
        if (probe.statusCode > 0) {
            sb.appendLine("Status HTTP: ${probe.statusCode}")
        }
        if (probe.finalUrl != channel?.url) {
            sb.appendLine("URL Akhir (Redirect): ${probe.finalUrl}")
        }
        sb.appendLine("Content-Type: ${probe.contentType}")
        sb.appendLine("Pratonton Respons: ${probe.bodyPreview}")
    }
    return sb.toString().trim()
}

private fun channelInitial(name: String): String = when (name) {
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

private fun channelLogoUrl(name: String): String {
    val ids = mapOf(
        "8TV" to "12y4GnOPogrRCJjtcaZssNQv6FViGh6aN",
        "Awesome TV" to "1nRRO6iTdj9CVe7Be1PJbAlJbNd23J0gf",
        "Berita RTM" to "1xP4zHQAJQCrX4Vfwovh60LPYky93jGnA",
        "Bernama TV" to "1VDFy4JtMVWO1xJQvdCQjpAsKG-1XTiZY",
        "TV Okey" to "1TBuFm1ibp5IeWQQmv91G9IRFM4KiFuNo",
        "Sukan RTM" to "1CKs8a2ZsFUlRjx8bKNGZ7gKkKwdb28TT",
        "Suke TV" to "1Kp6jvlhq7kO5coBrGp1i4zgSOl9KvCAF",
        "TV1" to "1x4Tyo3s_pzWTUZLfpUT5Vd2H7n_SO_PG",
        "TV2" to "1VcS1UhF9Q_EgGmAvmfAoUnogWl0lMJD1",
        "TV3" to "1dgEuyVJDXgEokC_dZOIvriElXJ5LWhxT",
        "TV9" to "1tHVizVbNoniPwqP3WFPF-8Q4svHLThcz",
        "TV AlHijrah" to "1ttpcUUqzH3BEG89rxjPvV7Q0bXYAPCNc",
        "TVS" to "12WwAgAK8hovuBQGmJJJ5ssbXc1hCJZCY",
        "TV6" to "1yDp-8Y6y3prvjM4ExsTqgJeUYhOwNTqD"
    )

    val id = ids[name] ?: return ""
    return "https://drive.google.com/uc?export=download&id=$id"
}

private fun saveHeaderTabOrder(context: Context, order: List<String>) {
    val array = JSONArray()
    order.forEach { array.put(it) }
    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .edit().putString("header_tab_order", array.toString()).apply()
}

private fun readHeaderTabOrder(context: Context): List<String> {
    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    val result = mutableListOf<String>()
    try {
        val array = JSONArray(prefs.getString("header_tab_order", "[]"))
        for (i in 0 until array.length()) {
            val key = array.optString(i, "")
            if (key.isNotBlank()) result.add(key)
        }
    } catch (_: Exception) {
    }
    return result
}

private fun syncHeaderTabOrder(
    savedOrder: List<String>,
    folders: List<PlaylistFolder>,
    ungroupedPlaylists: List<PlaylistSource>
): List<String> {
    val defaultOrder = buildList {
        add(TAB_KEY_FAVORITES)
        add("$TAB_PREFIX_FOLDER$BROKEN_FOLDER_ID")
        folders.filterNot { it.id == BROKEN_FOLDER_ID }
            .forEach { add("$TAB_PREFIX_FOLDER${it.id}") }
        ungroupedPlaylists.forEach { add("$TAB_PREFIX_PLAYLIST${it.id}") }
    }
    val validSet = defaultOrder.toSet()
    val synced = mutableListOf<String>()
    savedOrder.forEach { key ->
        if (key in validSet && key !in synced) {
            synced.add(key)
        }
    }
    defaultOrder.forEach { key ->
        if (key !in synced) {
            synced.add(key)
        }
    }
    return synced
}

private fun isSameChannel(a: Channel, b: Channel): Boolean {
    return a.name.equals(b.name, ignoreCase = true) &&
        a.url == b.url &&
        a.pageUrl == b.pageUrl
}

private fun channelDeleteKey(channel: Channel): String {
    return "${channel.name.trim().lowercase()}|${channel.url.trim()}|${channel.pageUrl.trim()}"
}

private fun channelListToJsonArray(channels: List<Channel>): JSONArray {
    val array = JSONArray()
    channels.forEach { ch ->
        array.put(
            JSONObject().apply {
                put("name", ch.name)
                put("category", ch.category)
                put("url", ch.url)
                put("pageUrl", ch.pageUrl)
                put("userAgent", ch.userAgent)
                put("referrer", ch.referrer)
                put("cookie", ch.cookie)
                put("authorization", ch.authorization)
                if (ch.customHeaders.isNotEmpty()) {
                    val hObj = JSONObject()
                    ch.customHeaders.forEach { (k, v) -> hObj.put(k, v) }
                    put("customHeaders", hObj)
                }
                put("drmType", ch.drmType)
                put("licenseKey", ch.licenseKey)
                if (ch.channelNumber != null) {
                    put("channelNumber", ch.channelNumber)
                }
                if (ch.tvgId.isNotBlank()) {
                    put("tvgId", ch.tvgId)
                }
                if (ch.tvgName.isNotBlank()) {
                    put("tvgName", ch.tvgName)
                }
            }
        )
    }
    return array
}

private fun jsonArrayToChannelList(array: JSONArray): List<Channel> {
    val result = mutableListOf<Channel>()
    for (i in 0 until array.length()) {
        val obj = array.optJSONObject(i) ?: continue
        val customMap = mutableMapOf<String, String>()
        val headersObj = obj.optJSONObject("customHeaders")
        if (headersObj != null) {
            val keys = headersObj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                customMap[k] = headersObj.optString(k, "")
            }
        }
        val ch = Channel(
            name = obj.optString("name", ""),
            category = obj.optString("category", "Lain-lain"),
            url = obj.optString("url", ""),
            pageUrl = obj.optString("pageUrl", ""),
            userAgent = obj.optString("userAgent", ""),
            referrer = obj.optString("referrer", ""),
            cookie = obj.optString("cookie", ""),
            authorization = obj.optString("authorization", ""),
            customHeaders = customMap,
            drmType = obj.optString("drmType", ""),
            licenseKey = obj.optString("licenseKey", ""),
            channelNumber = if (obj.has("channelNumber")) obj.optInt("channelNumber") else null,
            tvgId = obj.optString("tvgId", ""),
            tvgName = obj.optString("tvgName", "")
        )
        if (ch.name.isNotBlank()) {
            result.add(ch)
        }
    }
    return result
}

private fun readDeletedChannelKeys(context: Context, playlistId: String): Set<String> {
    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    return prefs.getStringSet("deleted_channels_$playlistId", emptySet())
        ?.toSet()
        ?: emptySet()
}

private fun saveDeletedChannel(context: Context, playlistId: String, channel: Channel) {
    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    val current = readDeletedChannelKeys(context, playlistId).toMutableSet()
    current.add(channelDeleteKey(channel))
    prefs.edit().putStringSet("deleted_channels_$playlistId", current).apply()
}

private fun removeDeletedChannelKey(context: Context, playlistId: String, channel: Channel) {
    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    val current = readDeletedChannelKeys(context, playlistId).toMutableSet()
    current.remove(channelDeleteKey(channel))
    prefs.edit().putStringSet("deleted_channels_$playlistId", current).apply()
}

private fun readMainSavedChannels(context: Context): List<Channel> {
    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    return try {
        val array = JSONArray(prefs.getString("main_saved_channels", "[]"))
        jsonArrayToChannelList(array)
    } catch (_: Exception) {
        emptyList()
    }
}

private fun saveMainSavedChannels(context: Context, channels: List<Channel>) {
    val array = channelListToJsonArray(channels)
    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .edit().putString("main_saved_channels", array.toString()).apply()
}

private fun saveDeletedChannelsBatch(context: Context, playlistId: String, targetChannels: List<Channel>) {
    if (targetChannels.isEmpty()) return
    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    val current = readDeletedChannelKeys(context, playlistId).toMutableSet()
    targetChannels.forEach { current.add(channelDeleteKey(it)) }
    prefs.edit().putStringSet("deleted_channels_$playlistId", current).apply()
}

private fun clearDeletedChannelsForPlaylist(context: Context, playlistId: String) {
    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .edit()
        .remove("deleted_channels_$playlistId")
        .apply()
}

private fun readScannedBrokenPlaylistIds(context: Context): Set<String> {
    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    return prefs.getStringSet("scanned_broken_playlists_once", emptySet())
        ?.toSet()
        ?: emptySet()
}

private fun hasScannedBrokenChannelsOnce(context: Context, playlistId: String): Boolean {
    if (playlistId.isBlank()) return false
    return playlistId in readScannedBrokenPlaylistIds(context)
}

private fun markPlaylistBrokenScannedOnce(context: Context, playlistId: String) {
    if (playlistId.isBlank()) return
    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    val updated = readScannedBrokenPlaylistIds(context).toMutableSet().apply {
        add(playlistId)
    }
    prefs.edit().putStringSet("scanned_broken_playlists_once", updated).apply()
}

private fun clearPlaylistBrokenScanMark(context: Context, playlistId: String) {
    if (playlistId.isBlank()) return
    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    val updated = readScannedBrokenPlaylistIds(context).toMutableSet().apply {
        remove(playlistId)
    }
    prefs.edit().putStringSet("scanned_broken_playlists_once", updated).apply()
}

private fun readSavedFolders(context: Context): List<PlaylistFolder> {
    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    val result = mutableListOf<PlaylistFolder>()
    try {
        val array = JSONArray(prefs.getString("folders", "[]"))
        for (i in 0 until array.length()) {
            val item = array.getJSONObject(i)
            val id = item.optString("id", "")
            val name = item.optString("name", "")
            if (id.isNotBlank() && name.isNotBlank()) {
                result.add(PlaylistFolder(id = id, name = name))
            }
        }
    } catch (_: Exception) {
    }
    if (result.none { it.id == BROKEN_FOLDER_ID }) {
        result.add(0, PlaylistFolder(id = BROKEN_FOLDER_ID, name = BROKEN_FOLDER_NAME))
    }
    return result
}

private fun saveFolders(context: Context, folders: List<PlaylistFolder>) {
    val array = JSONArray()
    val ensured = if (folders.none { it.id == BROKEN_FOLDER_ID }) {
        listOf(PlaylistFolder(id = BROKEN_FOLDER_ID, name = BROKEN_FOLDER_NAME)) + folders
    } else {
        folders
    }
    ensured.forEach {
        array.put(
            JSONObject().apply {
                put("id", it.id)
                put("name", it.name)
            }
        )
    }
    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .edit().putString("folders", array.toString()).apply()
}

private fun readFolderChannels(context: Context): Map<String, List<Channel>> {
    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    val result = mutableMapOf<String, List<Channel>>()
    try {
        val rootObj = JSONObject(prefs.getString("folder_channels_map", "{}"))
        val keys = rootObj.keys()
        while (keys.hasNext()) {
            val folderId = keys.next()
            val arr = rootObj.optJSONArray(folderId) ?: continue
            result[folderId] = jsonArrayToChannelList(arr)
        }
    } catch (_: Exception) {
    }
    return result
}

private fun saveFolderChannels(context: Context, map: Map<String, List<Channel>>) {
    val rootObj = JSONObject()
    map.forEach { (folderId, list) ->
        if (list.isNotEmpty()) {
            rootObj.put(folderId, channelListToJsonArray(list))
        }
    }
    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .edit().putString("folder_channels_map", rootObj.toString()).apply()
}

private fun readFavoriteChannels(context: Context): List<Channel> {
    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    return try {
        val array = JSONArray(prefs.getString("favorite_channels", "[]"))
        jsonArrayToChannelList(array)
    } catch (_: Exception) {
        emptyList()
    }
}

private fun saveFavoriteChannels(context: Context, favorites: List<Channel>) {
    val array = channelListToJsonArray(favorites)
    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .edit().putString("favorite_channels", array.toString()).apply()
}

private fun saveShowFavorites(context: Context, show: Boolean) {
    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .edit().putBoolean("show_favorites", show).apply()
}

private fun readShowFavorites(context: Context): Boolean {
    return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .getBoolean("show_favorites", false)
}

private fun saveAutoDeleteBroken(context: Context, enabled: Boolean) {
    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .edit().putBoolean("auto_delete_broken", enabled).apply()
}

private fun readAutoDeleteBroken(context: Context): Boolean {
    return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .getBoolean("auto_delete_broken", false)
}

private fun readSavedPlaylists(
    context: Context
): List<PlaylistSource> {
    val prefs = context.getSharedPreferences(
        PREFS_NAME, Context.MODE_PRIVATE
    )

    val mainFolderId = prefs.getString("main_playlist_folder_id", "") ?: ""
    val mainEpgUrl = prefs.getString("main_playlist_epg_url", "") ?: ""

    val result = mutableListOf(
        PlaylistSource(
            id = "main",
            name = "Main",
            url = PLAYLIST_URL,
            isMain = true,
            folderId = mainFolderId,
            epgUrl = mainEpgUrl
        )
    )

    try {
        val array = JSONArray(prefs.getString("items", "[]"))
        for (i in 0 until array.length()) {
            val item = array.getJSONObject(i)
            result.add(
                PlaylistSource(
                    id = item.getString("id"),
                    name = item.getString("name"),
                    url = item.getString("url"),
                    folderId = item.optString("folderId", ""),
                    epgUrl = item.optString("epgUrl", "")
                )
            )
        }
    } catch (_: Exception) {
    }

    return result
}

private fun savePlaylists(
    context: Context,
    playlists: List<PlaylistSource>
) {
    val array = JSONArray()
    val mainSource = playlists.firstOrNull { it.isMain }
    val mainFolderId = mainSource?.folderId ?: ""
    val mainEpgUrl = mainSource?.epgUrl ?: ""

    playlists.filterNot { it.isMain }.forEach {
        array.put(
            JSONObject().apply {
                put("id", it.id)
                put("name", it.name)
                put("url", it.url)
                put("folderId", it.folderId)
                put("epgUrl", it.epgUrl)
            }
        )
    }

    context.getSharedPreferences(
        PREFS_NAME, Context.MODE_PRIVATE
    ).edit()
        .putString("main_playlist_folder_id", mainFolderId)
        .putString("main_playlist_epg_url", mainEpgUrl)
        .putString("items", array.toString())
        .apply()
}

private fun saveActivePlaylistId(context: Context, id: String) {
    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .edit().putString("active_playlist_id", id).apply()
}

private fun readActivePlaylistId(context: Context): String {
    return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .getString("active_playlist_id", "main") ?: "main"
}

private fun saveLastChannelName(context: Context, name: String) {
    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .edit().putString("last_channel_name", name).apply()
}

private fun readLastChannelName(context: Context): String {
    return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .getString("last_channel_name", "") ?: ""
}

private fun saveLastCategory(context: Context, category: String) {
    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .edit().putString("last_category", category).apply()
}

private fun readLastCategory(context: Context): String {
    return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .getString("last_category", "Semua") ?: "Semua"
}

private fun saveShowPlaylistMenu(context: Context, show: Boolean) {
    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .edit().putBoolean("show_playlist_menu", show).apply()
}

private fun readShowPlaylistMenu(context: Context): Boolean {
    return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .getBoolean("show_playlist_menu", false)
}

class MainActivity : ComponentActivity() {
    private var customView: View? = null
    private var customViewCallback:
        WebChromeClient.CustomViewCallback? = null
    private var originalSystemUiVisibility = 0
    private var originalRequestedOrientation =
        ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED

    var onWebFullscreenChanged: ((Boolean) -> Unit)? = null
    var onForceExitApp: (() -> Unit)? = null

    fun setAppFullscreen(enabled: Boolean) {
        if (enabled) {
            window.decorView.systemUiVisibility =
                View.SYSTEM_UI_FLAG_FULLSCREEN or
                View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
                View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
                View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
            requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        } else {
            window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_VISIBLE
            requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
    }

    fun showWebCustomView(
        view: View,
        callback: WebChromeClient.CustomViewCallback
    ) {
        if (customView != null) {
            callback.onCustomViewHidden()
            return
        }

        customView = view
        customViewCallback = callback
        originalSystemUiVisibility = window.decorView.systemUiVisibility
        originalRequestedOrientation = requestedOrientation

        val decor = window.decorView as ViewGroup
        (view.parent as? ViewGroup)?.removeView(view)

        decor.addView(
            view,
            FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        )

        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_FULLSCREEN or
            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
            View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
            View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
            View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION

        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        onWebFullscreenChanged?.invoke(true)
    }

    fun hideWebCustomView() {
        hideWebCustomViewInternal(true)
    }

    fun hideWebCustomViewFromWeb() {
        hideWebCustomViewInternal(false)
    }

    private fun hideWebCustomViewInternal(notifyPage: Boolean) {
        val view = customView ?: return
        val callback = customViewCallback
        customView = null
        customViewCallback = null

        (view.parent as? ViewGroup)?.removeView(view)
        window.decorView.systemUiVisibility = originalSystemUiVisibility
        requestedOrientation = originalRequestedOrientation
        onWebFullscreenChanged?.invoke(false)

        if (notifyPage) callback?.onCustomViewHidden()
    }

    fun exitAppCompletely() {
        onForceExitApp?.invoke()
        hideWebCustomViewInternal(false)
        finishAffinity()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        setContent { MyLiveTV() }
    }

    override fun onResume() {
        super.onResume()
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }

    override fun onPause() {
        super.onPause()
        window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }

    override fun onStop() {
        super.onStop()
    }

    override fun onDestroy() {
        hideWebCustomViewInternal(false)
        super.onDestroy()
    }
}

@Composable
private fun AnimatedCcButton(
    text: String,
    accentColor: Color = Accent,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    var isFocused by remember { mutableStateOf(false) }

    val scale by animateFloatAsState(
        targetValue = when {
            isPressed -> 0.94f
            isFocused -> 1.04f
            else -> 1f
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "ccButtonScale"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .scale(scale)
            .background(
                color = when {
                    isPressed -> accentColor.copy(alpha = 0.50f)
                    isFocused -> accentColor.copy(alpha = 0.40f)
                    else -> Color(0x4D1E2E47)
                },
                shape = RoundedCornerShape(10.dp)
            )
            .border(
                width = if (isFocused || isPressed) 2.dp else 1.dp,
                color = if (isFocused || isPressed)
                    FocusChannelBorder
                else
                    Color(0x558B9BB3),
                shape = RoundedCornerShape(10.dp)
            )
            .onFocusChanged { isFocused = it.isFocused }
            .focusable()
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 12.dp, vertical = 9.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Text(
            text = text,
            color = Color.White,
            fontSize = 11.sp,
            fontWeight = if (isFocused) FontWeight.ExtraBold else FontWeight.SemiBold
        )
    }
}

@Composable
private fun OverlayIconButton(
    label: String,
    active: Boolean = false,
    accentColor: Color = Accent,
    onClick: () -> Unit
) {
    var focused by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .background(
                color = when {
                    focused -> FocusChannelBg
                    active -> SelectedChannelBg
                    else -> Color(0x990A1220)
                },
                shape = RoundedCornerShape(10.dp)
            )
            .border(
                width = 1.dp,
                color = if (focused || active) accentColor else Color(0x44FFFFFF),
                shape = RoundedCornerShape(10.dp)
            )
            .onFocusChanged { focused = it.isFocused }
            .focusable()
            .clickable { onClick() }
            .padding(horizontal = 9.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (accentColor == DangerRed && !focused) DangerRed else Color.White,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Clip
        )
    }
}

@Composable
private fun HeaderTabMoveButton(
    symbol: String,
    enabled: Boolean,
    accentColor: Color,
    onClick: () -> Unit
) {
    var focused by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .background(
                color = when {
                    !enabled -> Color(0x220A1220)
                    focused -> FocusChannelBg
                    else -> accentColor.copy(alpha = 0.28f)
                },
                shape = RoundedCornerShape(5.dp)
            )
            .border(
                width = 1.dp,
                color = when {
                    !enabled -> Color(0x22FFFFFF)
                    focused -> FocusChannelBorder
                    else -> accentColor
                },
                shape = RoundedCornerShape(5.dp)
            )
            .onFocusChanged { focused = it.isFocused }
            .focusable(enabled = enabled)
            .clickable(enabled = enabled) { onClick() }
            .padding(horizontal = 5.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = symbol,
            color = if (enabled) Color.White else Color(0x558B9BB3),
            fontSize = 9.sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

@Composable
private fun ChannelOpenBadge(
    channelNumber: Int,
    channelName: String,
    visible: Boolean,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + scaleIn(initialScale = 0.9f),
        exit = fadeOut() + scaleOut(targetScale = 0.94f),
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            modifier = Modifier
                .background(Color(0xE608111E), RoundedCornerShape(10.dp))
                .border(1.2.dp, Accent, RoundedCornerShape(10.dp))
                .padding(horizontal = 8.dp, vertical = 5.dp)
        ) {
            Text(
                text = "CH $channelNumber",
                color = Accent,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                softWrap = false
            )
            Text(
                text = channelName,
                color = Color.White,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ChannelLogo(
    channel: Channel,
    size: androidx.compose.ui.unit.Dp = 42.dp
) {
    var bitmap by remember(channel.name) {
        mutableStateOf<Bitmap?>(null)
    }

    val logoUrl = remember(channel.name) {
        channelLogoUrl(channel.name)
    }

    LaunchedEffect(logoUrl) {
        bitmap = null
        if (logoUrl.isNotBlank()) {
            bitmap = withContext(Dispatchers.IO) {
                var connection: HttpURLConnection? = null
                try {
                    connection =
                        URL(logoUrl).openConnection() as HttpURLConnection
                    connection.instanceFollowRedirects = true
                    connection.connectTimeout = 15000
                    connection.readTimeout = 20000
                    connection.setRequestProperty(
                        "User-Agent", DEFAULT_USER_AGENT
                    )
                    val type = connection.contentType?.lowercase() ?: ""
                    if (connection.responseCode in 200..299 &&
                        type.startsWith("image/")
                    ) {
                        connection.inputStream.use {
                            BitmapFactory.decodeStream(it)
                        }
                    } else null
                } catch (_: Exception) {
                    null
                } finally {
                    connection?.disconnect()
                }
            }
        }
    }

    Box(
        Modifier
            .size(size)
            .background(Color(0xFF202D43), RoundedCornerShape(12.dp))
            .border(1.dp, Color(0xFF344862), RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap!!.asImageBitmap(),
                contentDescription = channel.name,
                modifier = Modifier.fillMaxSize().padding(4.dp),
                contentScale = ContentScale.Fit
            )
        } else {
            Text(
                channelInitial(channel.name),
                color = Color.White,
                fontSize = if (channelInitial(channel.name).length > 6)
                    8.sp else 13.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

@Composable
private fun WebChannelView(
    url: String,
    blockFocus: Boolean = false,
    onOpenDrawer: () -> Unit = {},
    onUserInteraction: () -> Unit = {},
    onNumberKeyPressed: (Int) -> Unit = {},
    modifier: Modifier = Modifier,
    onWebViewCreated: (WebView) -> Unit,
    onStreamUrlDetected: (String) -> Unit,
    onShowCustomView: (View, WebChromeClient.CustomViewCallback) -> Unit,
    onHideCustomView: () -> Unit
) {
    val context = LocalContext.current
    val latestBlockFocus by rememberUpdatedState(blockFocus)
    val latestOnOpenDrawer by rememberUpdatedState(onOpenDrawer)
    val latestOnUserInteraction by rememberUpdatedState(onUserInteraction)
    val latestOnNumberKeyPressed by rememberUpdatedState(onNumberKeyPressed)

    AndroidView(
        modifier = modifier,
        factory = { viewContext ->
            WebView(viewContext).apply {
                keepScreenOn = true
                onWebViewCreated(this)

                setOnKeyListener { _, keyCode, event ->
                    if (event.action == android.view.KeyEvent.ACTION_DOWN && !latestBlockFocus) {
                        val digit = extractDigitFromAndroidKeyCode(keyCode)
                        if (digit != null) {
                            latestOnNumberKeyPressed(digit)
                            return@setOnKeyListener true
                        }
                        when (keyCode) {
                            android.view.KeyEvent.KEYCODE_DPAD_LEFT,
                            android.view.KeyEvent.KEYCODE_MENU -> {
                                latestOnOpenDrawer()
                                true
                            }
                            android.view.KeyEvent.KEYCODE_DPAD_CENTER,
                            android.view.KeyEvent.KEYCODE_ENTER -> {
                                latestOnUserInteraction()
                                false
                            }
                            else -> false
                        }
                    } else {
                        false
                    }
                }

                settings.apply {
                    javaScriptEnabled = true
                    domStorageEnabled = true
                    databaseEnabled = true
                    mediaPlaybackRequiresUserGesture = false
                    loadsImagesAutomatically = true
                    javaScriptCanOpenWindowsAutomatically = false
                    setSupportMultipleWindows(false)
                    mixedContentMode =
                        WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                    cacheMode = WebSettings.LOAD_DEFAULT
                    builtInZoomControls = false
                    displayZoomControls = false
                }

                CookieManager.getInstance().setAcceptCookie(true)
                CookieManager.getInstance()
                    .setAcceptThirdPartyCookies(this, true)

                webChromeClient = object : WebChromeClient() {
                    override fun onShowCustomView(
                        view: View?,
                        callback: CustomViewCallback?
                    ) {
                        if (view != null && callback != null) {
                            onShowCustomView(view, callback)
                        } else callback?.onCustomViewHidden()
                    }

                    override fun onHideCustomView() {
                        onHideCustomView()
                    }
                }

                webViewClient = object : WebViewClient() {
                    override fun shouldInterceptRequest(
                        view: WebView?,
                        request: WebResourceRequest?
                    ): WebResourceResponse? {
                        val target = request?.url?.toString() ?: ""
                        if (isAdUrl(target)) return blockedAdResponse()

                        val path = Uri.parse(target).path?.lowercase() ?: ""
                        if (path.endsWith(".m3u8") || path.endsWith(".mpd")) {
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

                        if (isAdUrl(target)) return true

                        return if (target.startsWith("http://") ||
                            target.startsWith("https://")
                        ) false else {
                            try {
                                context.startActivity(
                                    Intent(Intent.ACTION_VIEW, Uri.parse(target))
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
            view.keepScreenOn = true
            onWebViewCreated(view)

            if (blockFocus) {
                view.clearFocus()
                view.isFocusable = false
                view.isFocusableInTouchMode = false
                view.descendantFocusability = ViewGroup.FOCUS_BLOCK_DESCENDANTS
            } else {
                view.isFocusable = true
                view.isFocusableInTouchMode = true
                view.descendantFocusability = ViewGroup.FOCUS_AFTER_DESCENDANTS
            }

            if (view.tag != url) {
                view.tag = url
                view.loadUrl(url)
            }
        }
    )
}

@OptIn(UnstableApi::class)
@Composable
fun MyLiveTV() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val mainActivity = context as? MainActivity
    val keyboardController = LocalSoftwareKeyboardController.current

    val exoPlayer = remember {
        ExoPlayer.Builder(context)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(C.USAGE_MEDIA)
                    .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE)
                    .build(),
                true
            )
            .setHandleAudioBecomingNoisy(true)
            .build()
    }

    var folders by remember {
        mutableStateOf(readSavedFolders(context))
    }
    var folderChannels by remember {
        mutableStateOf(readFolderChannels(context))
    }
    var expandedFolderIds by remember {
        mutableStateOf(emptySet<String>())
    }
    var activeFolderId by remember {
        mutableStateOf<String?>(null)
    }
    var playlists by remember {
        mutableStateOf(readSavedPlaylists(context))
    }
    var activePlaylist by remember {
        val savedId = readActivePlaylistId(context)
        val initial = playlists.firstOrNull { it.id == savedId }
            ?: playlists.first()
        mutableStateOf(initial)
    }
    var mainSavedChannels by remember {
        mutableStateOf(readMainSavedChannels(context))
    }
    var channels by remember {
        mutableStateOf(defaultChannels)
    }
    var epgByChannel by remember {
        mutableStateOf(emptyMap<String, List<EpgProgramme>>())
    }
    var isLoadingEpg by remember { mutableStateOf(false) }
    var activeEpgChannelCount by remember { mutableIntStateOf(0) }
    var nowMillis by remember {
        mutableLongStateOf(System.currentTimeMillis())
    }
    LaunchedEffect(Unit) {
        while (true) {
            delay(60_000L)
            nowMillis = System.currentTimeMillis()
        }
    }
    var favoriteChannels by remember {
        mutableStateOf(readFavoriteChannels(context))
    }
    var showFavorites by remember {
        mutableStateOf(readShowFavorites(context))
    }

    var headerTabOrder by remember {
        mutableStateOf(readHeaderTabOrder(context))
    }
    var isReorderMode by remember { mutableStateOf(false) }

    var currentChannel by remember { mutableStateOf<Channel?>(null) }
    var channelOpenTrigger by remember { mutableStateOf(0) }
    var showChannelNumberOnOpen by remember { mutableStateOf(false) }
    var hasRetriedHls by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var isScanningBroken by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var errorDiagnosticDetail by remember { mutableStateOf("") }
    var toastMessage by remember { mutableStateOf("") }
    var webFullscreen by remember { mutableStateOf(false) }
    var isFullscreen by remember { mutableStateOf(false) }
    var webPageUrl by remember { mutableStateOf("") }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var detectedStreamUrl by remember { mutableStateOf("") }

    var channelErrors by remember {
        mutableStateOf(emptyMap<String, String>())
    }
    var autoDeleteBroken by remember {
        mutableStateOf(readAutoDeleteBroken(context))
    }

    var showBrokenFolderOptionsDialog by remember { mutableStateOf(false) }

    // STATE SUBTITLE / CAPTIONS
    var showSubtitleDialog by remember { mutableStateOf(false) }
    var newSubtitleUrl by remember { mutableStateOf("") }
    var activeSubtitleUri by remember { mutableStateOf<Uri?>(null) }
    var activeSubtitleMimeHint by remember { mutableStateOf("") }
    var subtitleMessage by remember { mutableStateOf("") }
    var availableSubtitleTracks by remember { mutableStateOf(emptyList<SubtitleTrackOption>()) }
    var selectedSubtitleTrackId by remember { mutableStateOf("") }
    var subtitleDisabled by remember { mutableStateOf(false) }

    // STATE AUDIO OPTION
    var showAudioDialog by remember { mutableStateOf(false) }
    var audioMessage by remember { mutableStateOf("") }
    var availableAudioTracks by remember { mutableStateOf(emptyList<AudioTrackOption>()) }
    var selectedAudioTrackId by remember { mutableStateOf("") }

    fun refreshSubtitleTracks(tracks: Tracks) {
        val options = mutableListOf<SubtitleTrackOption>()
        var currentSelectedId = ""
        val disabled = exoPlayer.trackSelectionParameters.disabledTrackTypes.contains(C.TRACK_TYPE_TEXT)
        subtitleDisabled = disabled

        tracks.groups.forEachIndexed { groupIdx, group ->
            if (group.type == C.TRACK_TYPE_TEXT) {
                for (trackIdx in 0 until group.length) {
                    val format = group.getTrackFormat(trackIdx)
                    val trackId = "text_${groupIdx}_${trackIdx}_${format.id.orEmpty()}"
                    val label = formatSubtitleFormatLabel(format, options.size)
                    options.add(
                        SubtitleTrackOption(
                            id = trackId,
                            label = label,
                            group = group.mediaTrackGroup,
                            trackIndex = trackIdx
                        )
                    )
                    if (!disabled && group.isTrackSelected(trackIdx)) {
                        currentSelectedId = trackId
                    }
                }
            }
        }

        availableSubtitleTracks = options
        selectedSubtitleTrackId = if (disabled) "" else currentSelectedId
    }

    fun refreshAudioTracks(tracks: Tracks) {
        val options = mutableListOf<AudioTrackOption>()
        var currentSelectedId = ""

        tracks.groups.forEachIndexed { groupIdx, group ->
            if (group.type == C.TRACK_TYPE_AUDIO) {
                for (trackIdx in 0 until group.length) {
                    val format = group.getTrackFormat(trackIdx)
                    val trackId = "audio_${groupIdx}_${trackIdx}_${format.id.orEmpty()}"
                    val (label, detail) = formatAudioTrackLabel(format, options.size)
                    options.add(
                        AudioTrackOption(
                            id = trackId,
                            label = label,
                            detail = detail,
                            group = group.mediaTrackGroup,
                            trackIndex = trackIdx
                        )
                    )
                    if (group.isTrackSelected(trackIdx) && currentSelectedId.isBlank()) {
                        currentSelectedId = trackId
                    }
                }
            }
        }

        availableAudioTracks = options
        selectedAudioTrackId = currentSelectedId
    }

    var showPlaylistMenu by remember {
        mutableStateOf(readShowPlaylistMenu(context))
    }
    var selectedCategory by remember {
        mutableStateOf(readLastCategory(context))
    }
    var showDrawer by remember { mutableStateOf(true) }
    var showOverlayControls by remember { mutableStateOf(true) }
    var searchQuery by remember { mutableStateOf("") }
    var isSearchTypingMode by remember { mutableStateOf(false) }

    var showExitDialog by remember { mutableStateOf(false) }
    var showDeleteAllBrokenDialog by remember { mutableStateOf(false) }

    var numberDialBuffer by remember { mutableStateOf("") }
    var pendingNumberNavChannel by remember { mutableStateOf<Channel?>(null) }

    var channelToAddTo by remember { mutableStateOf<Channel?>(null) }
    var quickFolderInput by remember { mutableStateOf("") }
    var showQuickFolderField by remember { mutableStateOf(false) }

    var showCreateFolderDialog by remember { mutableStateOf(false) }
    var newFolderName by remember { mutableStateOf("") }
    var folderMessage by remember { mutableStateOf("") }

    var editingFolder by remember { mutableStateOf<PlaylistFolder?>(null) }
    var editFolderName by remember { mutableStateOf("") }
    var editFolderMessage by remember { mutableStateOf("") }

    var showAddDialog by remember { mutableStateOf(false) }
    var newPlaylistName by remember { mutableStateOf("") }
    var newPlaylistUrl by remember { mutableStateOf("") }
    var newPlaylistEpgUrl by remember { mutableStateOf("") }
    var newPlaylistFolderId by remember { mutableStateOf("") }
    var playlistMessage by remember { mutableStateOf("") }

    var editingPlaylist by remember { mutableStateOf<PlaylistSource?>(null) }
    var editPlaylistName by remember { mutableStateOf("") }
    var editPlaylistUrl by remember { mutableStateOf("") }
    var editPlaylistEpgUrl by remember { mutableStateOf("") }
    var editPlaylistFolderId by remember { mutableStateOf("") }
    var editPlaylistMessage by remember { mutableStateOf("") }
    var isLocalEditing by remember { mutableStateOf(false) }

    var channelToDelete by remember { mutableStateOf<Channel?>(null) }
    var channelToDeleteIndex by remember { mutableIntStateOf(-1) }
    var pendingPostDeleteFocusIndex by remember { mutableStateOf<Int?>(null) }

    var showExportDialog by remember { mutableStateOf(false) }
    var exportingPlaylist by remember { mutableStateOf(false) }
    var pendingExportContent by remember { mutableStateOf("") }
    var pendingExportFileName by remember { mutableStateOf("MyLiveTV_Playlist.m3u") }
    var selectedExportKeys by remember { mutableStateOf(emptySet<String>()) }
    var pendingBatchPayloads by remember { mutableStateOf(emptyList<BatchExportPayload>()) }

    fun closeWebPlayer() {
        if (webFullscreen) mainActivity?.hideWebCustomView()
        webViewRef?.stopLoading()
        webViewRef?.destroy()
        webViewRef = null
        webPageUrl = ""
        webFullscreen = false
    }

    fun closePlayer() {
        closeWebPlayer()
        exoPlayer.pause()
        exoPlayer.clearMediaItems()
        currentChannel = null
        showChannelNumberOnOpen = false
        hasRetriedHls = false
        detectedStreamUrl = ""
        activeSubtitleUri = null
        activeSubtitleMimeHint = ""
        newSubtitleUrl = ""
        subtitleMessage = ""
        availableSubtitleTracks = emptyList()
        selectedSubtitleTrackId = ""
        subtitleDisabled = false
        audioMessage = ""
        availableAudioTracks = emptyList()
        selectedAudioTrackId = ""
        showAudioDialog = false
    }

    DisposableEffect(exoPlayer) {
        onDispose { exoPlayer.release() }
    }

    DisposableEffect(mainActivity) {
        mainActivity?.onForceExitApp = {
            closePlayer()
            exoPlayer.stop()
            exoPlayer.release()
        }
        onDispose { mainActivity?.onForceExitApp = null }
    }

    fun setPlayerError(
        channel: Channel?,
        shortCode: String,
        message: String,
        exception: PlaybackException? = null,
        retriedHls: Boolean = false
    ) {
        errorMessage = message
        errorDiagnosticDetail = buildErrorDiagnosticReport(
            channel = channel,
            summaryMessage = message,
            exception = exception,
            retriedHls = retriedHls
        )
    }

    fun playChannel(
        channel: Channel,
        closeDrawerAfter: Boolean = false
    ) {
        hasRetriedHls = false
        errorMessage = ""
        errorDiagnosticDetail = ""
        detectedStreamUrl = ""
        activeSubtitleUri = null
        activeSubtitleMimeHint = ""
        newSubtitleUrl = ""
        subtitleMessage = ""
        availableSubtitleTracks = emptyList()
        selectedSubtitleTrackId = ""
        subtitleDisabled = false
        audioMessage = ""
        availableAudioTracks = emptyList()
        selectedAudioTrackId = ""
        showAudioDialog = false
        channelOpenTrigger += 1
        nowMillis = System.currentTimeMillis()

        saveLastChannelName(context, channel.name)
        if (closeDrawerAfter) {
            showDrawer = false
            showOverlayControls = true
        }

        if (channel.drmType.isNotBlank() &&
            channel.licenseKey.isBlank() &&
            channel.url.isNotBlank()
        ) {
            closeWebPlayer()
            exoPlayer.pause()
            exoPlayer.clearMediaItems()
            currentChannel = channel
            webPageUrl = ""
            setPlayerError(
                channel = channel,
                shortCode = "DRM KEY",
                message = "${channel.name}: ${channel.drmType}. Kunci lesen tidak dijumpai."
            )
            return
        }

        val useWebView = webOnlyChannels.any {
            it.equals(channel.name, ignoreCase = true)
        }

        if (useWebView && channel.pageUrl.isNotBlank()) {
            closeWebPlayer()
            exoPlayer.pause()
            exoPlayer.clearMediaItems()
            currentChannel = channel
            webPageUrl = channel.pageUrl
        } else if (channel.url.isNotBlank()) {
            try {
                closeWebPlayer()
                exoPlayer.pause()
                exoPlayer.clearMediaItems()
                val source = createChannelMediaSource(context, channel)
                exoPlayer.setMediaSource(source)
                exoPlayer.prepare()
                exoPlayer.play()
                currentChannel = channel
            } catch (e: Exception) {
                currentChannel = channel
                setPlayerError(
                    channel = channel,
                    shortCode = if (isNetworkThrowable(e)) "RANGKAIAN" else "PLAYER",
                    message = "${channel.name}: Ralat pemain (${e.message ?: "Tidak diketahui"})"
                )
            }
        } else if (channel.pageUrl.isNotBlank()) {
            closeWebPlayer()
            exoPlayer.pause()
            exoPlayer.clearMediaItems()
            currentChannel = channel
            webPageUrl = channel.pageUrl
        } else {
            currentChannel = channel
            setPlayerError(
                channel = channel,
                shortCode = "TIADA URL",
                message = "${channel.name}: Sumber siaran belum tersedia."
            )
        }
    }

    fun syncBrokenFolderWithList(
        brokenList: List<Channel>,
        errorMap: Map<String, String> = channelErrors
    ) {
        val uniqueBroken = brokenList.distinctBy { channelDeleteKey(it) }
        val updatedMap = if (uniqueBroken.isEmpty()) {
            folderChannels - BROKEN_FOLDER_ID
        } else {
            folderChannels + (BROKEN_FOLDER_ID to uniqueBroken)
        }
        folderChannels = updatedMap
        saveFolderChannels(context, updatedMap)

        val brokenKeys = uniqueBroken.map { channelDeleteKey(it) }.toSet()
        channelErrors = errorMap.filterKeys { it in brokenKeys }
    }

    fun autoDeleteChannelsBatch(targetChannels: List<Channel>, playlistId: String = activePlaylist.id) {
        if (targetChannels.isEmpty()) return
        val distinctTargets = targetChannels.distinctBy { channelDeleteKey(it) }
        val targetKeys = distinctTargets.map { channelDeleteKey(it) }.toSet()

        val currentIdx = currentChannel?.let { active ->
            channels.indexOfFirst { isSameChannel(it, active) }
        } ?: -1
        val isCurrentDeleted = currentChannel != null && channelDeleteKey(currentChannel!!) in targetKeys
        val fallbackChannel = if (isCurrentDeleted && currentIdx >= 0) {
            channels.drop(currentIdx + 1).firstOrNull { channelDeleteKey(it) !in targetKeys }
                ?: channels.take(currentIdx).lastOrNull { channelDeleteKey(it) !in targetKeys }
        } else {
            null
        }

        channels = channels.filterNot { channelDeleteKey(it) in targetKeys }
        saveDeletedChannelsBatch(context, playlistId, distinctTargets)

        val remainingBroken = folderChannels[BROKEN_FOLDER_ID].orEmpty()
            .filterNot { channelDeleteKey(it) in targetKeys }
        syncBrokenFolderWithList(remainingBroken, channelErrors - targetKeys)

        if (isCurrentDeleted) {
            if (fallbackChannel != null) {
                toastMessage = "🗑 ${distinctTargets.size} saluran Faulty auto-dihapus • Beralih ke ${fallbackChannel.name}"
                playChannel(fallbackChannel, closeDrawerAfter = false)
            } else {
                closePlayer()
                toastMessage = "🗑 ${distinctTargets.size} saluran Faulty auto-dihapus."
            }
        } else {
            toastMessage = "🗑 ${distinctTargets.size} saluran Faulty auto-dihapus."
        }
    }

    fun toggleAutoDeleteBroken() {
        val nextState = !autoDeleteBroken
        autoDeleteBroken = nextState
        saveAutoDeleteBroken(context, nextState)
        if (nextState) {
            val existingBroken = folderChannels[BROKEN_FOLDER_ID].orEmpty()
            if (existingBroken.isNotEmpty()) {
                autoDeleteChannelsBatch(existingBroken, activePlaylist.id)
            } else {
                toastMessage = "🗑 Auto-padam saluran Faulty: ON"
            }
        } else {
            toastMessage = "Auto-padam saluran Faulty: OFF"
        }
    }

    fun recordBrokenChannel(channel: Channel, shortCode: String) {
        if (autoDeleteBroken) {
            autoDeleteChannelsBatch(listOf(channel), activePlaylist.id)
            return
        }

        val key = channelDeleteKey(channel)
        val nextErrors = channelErrors + (key to shortCode)
        channelErrors = nextErrors

        val currentBroken = folderChannels[BROKEN_FOLDER_ID].orEmpty()
        if (currentBroken.none { channelDeleteKey(it) == key }) {
            syncBrokenFolderWithList(currentBroken + channel, nextErrors)
        }
    }

    fun triggerAutoScanBrokenChannels(
        sourceChannels: List<Channel>,
        notifyUser: Boolean = true,
        playlistId: String = activePlaylist.id,
        autoOnly: Boolean = false
    ) {
        if (autoOnly && hasScannedBrokenChannelsOnce(context, playlistId)) {
            return
        }
        if (sourceChannels.isEmpty()) {
            syncBrokenFolderWithList(emptyList(), emptyMap())
            if (autoOnly) {
                markPlaylistBrokenScannedOnce(context, playlistId)
            }
            return
        }
        scope.launch {
            isScanningBroken = true
            try {
                val detectedMap = scanPlaylistForBrokenChannels(sourceChannels)
                val brokenList = sourceChannels.filter { channelDeleteKey(it) in detectedMap }
                    .distinctBy { channelDeleteKey(it) }
                if (autoOnly) {
                    markPlaylistBrokenScannedOnce(context, playlistId)
                }
                if (autoDeleteBroken && brokenList.isNotEmpty()) {
                    autoDeleteChannelsBatch(brokenList, playlistId)
                } else {
                    syncBrokenFolderWithList(brokenList, detectedMap)
                    if (notifyUser && brokenList.isNotEmpty()) {
                        toastMessage = "⚠ ${brokenList.size} saluran bermasalah dikumpulkan ke $BROKEN_FOLDER_NAME"
                    } else if (notifyUser && brokenList.isEmpty()) {
                        toastMessage = "✓ Imbasan selesai: Tiada saluran Faulty ditemui"
                    }
                }
            } finally {
                isScanningBroken = false
            }
        }
    }

    val activeChannelList = when {
        showFavorites -> favoriteChannels
        activeFolderId != null -> folderChannels[activeFolderId].orEmpty()
        else -> channels
    }

    val currentOpenedChannelNumber = remember(currentChannel, activeChannelList, channels) {
        val ch = currentChannel ?: return@remember null
        resolveChannelDisplayNumber(
            channel = ch,
            primaryList = activeChannelList,
            fallbackList = channels
        )
    }

    val currentPlayingProgramme = remember(currentChannel, epgByChannel, nowMillis) {
        val ch = currentChannel ?: return@remember null
        findCurrentProgramme(ch, epgByChannel, nowMillis)
    }

    LaunchedEffect(currentChannel, channelOpenTrigger) {
        if (currentChannel != null && channelOpenTrigger > 0) {
            showChannelNumberOnOpen = true
            delay(30_000L)
            showChannelNumberOnOpen = false
        } else {
            showChannelNumberOnOpen = false
        }
    }

    val hasModalOpen = showExitDialog || showDeleteAllBrokenDialog || showBrokenFolderOptionsDialog ||
        channelToAddTo != null || showCreateFolderDialog || editingFolder != null ||
        showExportDialog || channelToDelete != null ||
        showAddDialog || editingPlaylist != null ||
        showSubtitleDialog || showAudioDialog

    LaunchedEffect(showDrawer, hasModalOpen) {
        if (!showDrawer || hasModalOpen) {
            if (isSearchTypingMode) {
                isSearchTypingMode = false
                keyboardController?.hide()
            }
        }
    }

    val validFolderIds = remember(folders) { folders.map { it.id }.toSet() }
    val ungroupedPlaylists = remember(playlists, validFolderIds) {
        playlists.filter { it.folderId.isBlank() || it.folderId !in validFolderIds }
    }
    val syncedHeaderTabs = remember(headerTabOrder, folders, ungroupedPlaylists) {
        syncHeaderTabOrder(headerTabOrder, folders, ungroupedPlaylists)
    }

    fun moveHeaderTab(fromIndex: Int, toIndex: Int) {
        if (fromIndex !in syncedHeaderTabs.indices ||
            toIndex !in syncedHeaderTabs.indices ||
            fromIndex == toIndex
        ) return

        val mutable = syncedHeaderTabs.toMutableList()
        val moved = mutable.removeAt(fromIndex)
        mutable.add(toIndex, moved)
        headerTabOrder = mutable
        saveHeaderTabOrder(context, mutable)
    }

    fun syncEpgForPlaylist(source: PlaylistSource, fallbackEpgUrl: String) {
        val targetEpgUrl = source.epgUrl.trim().ifBlank { fallbackEpgUrl.trim() }
        if (targetEpgUrl.isBlank()) {
            epgByChannel = emptyMap()
            activeEpgChannelCount = 0
            if (source.url.isBlank()) {
                toastMessage = "⚠ Tiada URL EPG ditetapkan pada ${source.name}."
            }
            return
        }
        scope.launch {
            isLoadingEpg = true
            try {
                nowMillis = System.currentTimeMillis()
                val loadedEpg = loadEpgMap(targetEpgUrl)
                if (activePlaylist.id == source.id) {
                    epgByChannel = loadedEpg
                    activeEpgChannelCount = loadedEpg.size
                    if (loadedEpg.isEmpty()) {
                        toastMessage = "⚠ EPG kosong atau gagal dibaca daripada URL."
                    } else {
                        toastMessage = "✓ EPG dimuatkan (${loadedEpg.size} id/nama saluran)"
                    }
                }
            } finally {
                isLoadingEpg = false
            }
        }
    }

    LaunchedEffect(editingPlaylist) {
        if (editingPlaylist != null) {
            isLocalEditing = editingPlaylist!!.url.startsWith("local://")
        }
    }

    LaunchedEffect(activePlaylist.folderId) {
        if (activePlaylist.folderId.isNotBlank()) {
            expandedFolderIds = expandedFolderIds + activePlaylist.folderId
        }
    }

    fun reportPlaybackFailure(
        channel: Channel?,
        shortCode: String,
        message: String,
        exception: PlaybackException? = null,
        retriedHls: Boolean = false,
        countAsBrokenChannel: Boolean = true
    ) {
        setPlayerError(
            channel = channel,
            shortCode = shortCode,
            message = message,
            exception = exception,
            retriedHls = retriedHls
        )
        if (channel != null && countAsBrokenChannel) {
            recordBrokenChannel(channel, shortCode)
        }

        if (channel != null && channel.url.isNotBlank() && !autoDeleteBroken) {
            scope.launch {
                val probe = probeStreamResponse(channel) ?: return@launch
                if (probe.isNetworkIssue) return@launch

                if (currentChannel?.let { isSameChannel(it, channel) } == true &&
                    errorMessage.isNotBlank()
                ) {
                    val refinedMsg = when {
                        probe.isHtml -> {
                            val codeLabel = if (probe.statusCode > 0) "HTTP ${probe.statusCode}" else "HTML"
                            "${channel.name}: Pelayan menghantar halaman HTML ($codeLabel), bukan strim video."
                        }
                        probe.isJson -> {
                            val codeLabel = if (probe.statusCode > 0) "HTTP ${probe.statusCode}" else "JSON"
                            "${channel.name}: Pelayan menghantar respons JSON ($codeLabel) — pautan luput/disekat."
                        }
                        else -> errorMessage
                    }
                    errorMessage = refinedMsg
                    errorDiagnosticDetail = buildErrorDiagnosticReport(
                        channel = channel,
                        summaryMessage = refinedMsg,
                        exception = exception,
                        retriedHls = retriedHls,
                        probe = probe
                    )
                }
            }
        }
    }

    fun copyErrorToClipboard() {
        val textToCopy = errorDiagnosticDetail.ifBlank { errorMessage }
        if (textToCopy.isBlank()) return
        try {
            val clipboard =
                context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val clip = ClipData.newPlainText("MY LIVE TV Error", textToCopy)
            clipboard.setPrimaryClip(clip)
            toastMessage = "✓ Kod ralat disalin ke papan klip"
        } catch (_: Exception) {
            toastMessage = "Gagal menyalin kod ralat."
        }
    }

    fun toggleFullscreen(enable: Boolean = !isFullscreen) {
        isFullscreen = enable
        if (enable) showDrawer = false
        mainActivity?.setAppFullscreen(enable)
    }

    fun toggleFavorite(channel: Channel) {
        val exists = favoriteChannels.any { isSameChannel(it, channel) }
        val updated = if (exists) {
            favoriteChannels.filterNot { isSameChannel(it, channel) }
        } else {
            favoriteChannels + channel
        }
        favoriteChannels = updated
        saveFavoriteChannels(context, updated)
        toastMessage = if (exists) {
            "☆ ${channel.name} dibuang dari Fav"
        } else {
            "★ ${channel.name} disimpan ke Fav"
        }
    }

    fun toggleChannelInMain(channel: Channel) {
        val exists = mainSavedChannels.any { isSameChannel(it, channel) }
        val updatedMain = if (exists) {
            mainSavedChannels.filterNot { isSameChannel(it, channel) }
        } else {
            mainSavedChannels + channel
        }
        mainSavedChannels = updatedMain
        saveMainSavedChannels(context, updatedMain)

        if (activePlaylist.isMain && !showFavorites && activeFolderId == null) {
            if (exists) {
                channels = channels.filterNot { isSameChannel(it, channel) }
                saveDeletedChannel(context, activePlaylist.id, channel)
            } else {
                removeDeletedChannelKey(context, activePlaylist.id, channel)
                if (channels.none { isSameChannel(it, channel) }) {
                    channels = channels + channel
                }
            }
        }

        toastMessage = if (exists) {
            "☷ ${channel.name} dibuang dari Main"
        } else {
            "✓ ${channel.name} ditambah ke Main"
        }
    }

    fun toggleChannelInBrokenFolder(channel: Channel) {
        val brokenList = folderChannels[BROKEN_FOLDER_ID].orEmpty()
        val key = channelDeleteKey(channel)
        val exists = brokenList.any { isSameChannel(it, channel) }
        if (exists) {
            val updatedBroken = brokenList.filterNot { isSameChannel(it, channel) }
            syncBrokenFolderWithList(updatedBroken, channelErrors - key)
            toastMessage = "⚠ ${channel.name} dibuang dari Faulty"
        } else {
            val nextErrors = channelErrors + (key to (channelErrors[key] ?: "MANUAL"))
            syncBrokenFolderWithList(brokenList + channel, nextErrors)
            toastMessage = "⚠ ${channel.name} ditambah ke Faulty"
        }
    }

    fun getAddedDestinationsForChannel(channel: Channel): List<String> {
        val destinations = mutableListOf<String>()
        val inMain = mainSavedChannels.any { isSameChannel(it, channel) } ||
            (activePlaylist.isMain && channels.any { isSameChannel(it, channel) })
        if (inMain) {
            destinations.add("Main")
        }
        if (favoriteChannels.any { isSameChannel(it, channel) }) {
            destinations.add("Fav")
        }
        if (folderChannels[BROKEN_FOLDER_ID].orEmpty().any { isSameChannel(it, channel) }) {
            destinations.add("Faulty")
        }
        folders.filterNot { it.id == BROKEN_FOLDER_ID }.forEach { folder ->
            if (folderChannels[folder.id].orEmpty().any { isSameChannel(it, channel) }) {
                destinations.add(folder.name)
            }
        }
        return destinations
    }

    fun toggleChannelInFolder(folder: PlaylistFolder, channel: Channel) {
        if (folder.id == BROKEN_FOLDER_ID) {
            toggleChannelInBrokenFolder(channel)
            return
        }
        val currentList = folderChannels[folder.id].orEmpty()
        val exists = currentList.any { isSameChannel(it, channel) }
        val updatedList = if (exists) {
            currentList.filterNot { isSameChannel(it, channel) }
        } else {
            currentList + channel
        }
        val updatedMap = if (updatedList.isEmpty()) {
            folderChannels - folder.id
        } else {
            folderChannels + (folder.id to updatedList)
        }
        folderChannels = updatedMap
        saveFolderChannels(context, updatedMap)
        toastMessage = if (exists) {
            "📁 ${channel.name} dikeluarkan dari folder ${folder.name}"
        } else {
            "✓ ${channel.name} ditambah ke folder ${folder.name}"
        }
    }

    LaunchedEffect(toastMessage) {
        if (toastMessage.isNotBlank()) {
            delay(3000)
            toastMessage = ""
        }
    }

    LaunchedEffect(showOverlayControls, showDrawer, currentChannel) {
        if (showOverlayControls && !showDrawer && currentChannel != null) {
            delay(4000)
            showOverlayControls = false
        }
    }

    DisposableEffect(mainActivity) {
        mainActivity?.onWebFullscreenChanged = { webFullscreen = it }
        onDispose { mainActivity?.onWebFullscreenChanged = null }
    }

    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onTracksChanged(tracks: Tracks) {
                refreshSubtitleTracks(tracks)
                refreshAudioTracks(tracks)
            }

            override fun onPlayerError(error: PlaybackException) {
                val ch = currentChannel

                if (error.errorCode == PlaybackException.ERROR_CODE_PARSING_CONTAINER_UNSUPPORTED &&
                    !hasRetriedHls &&
                    ch != null &&
                    ch.url.isNotBlank() &&
                    webPageUrl.isBlank()
                ) {
                    val cleanUrl = ch.url.substringBefore("?")
                    val alreadyExplicit = cleanUrl.endsWith(".m3u8", true) ||
                        cleanUrl.endsWith(".mpd", true)

                    if (!alreadyExplicit) {
                        hasRetriedHls = true
                        try {
                            val hlsSource = createChannelMediaSource(
                                context = context,
                                channel = ch,
                                subtitleUri = activeSubtitleUri,
                                subtitleMimeHint = activeSubtitleMimeHint,
                                forcedMimeType = MimeTypes.APPLICATION_M3U8
                            )
                            exoPlayer.stop()
                            exoPlayer.clearMediaItems()
                            exoPlayer.setMediaSource(hlsSource)
                            exoPlayer.prepare()
                            exoPlayer.play()
                            return
                        } catch (_: Exception) {
                        }
                    }
                }

                val networkError = isNetworkPlaybackError(error)
                val fullMsg = "${ch?.name ?: "Siaran"}: ${formatPlaybackError(error)}"
                reportPlaybackFailure(
                    channel = ch,
                    shortCode = "ERR",
                    message = fullMsg,
                    exception = error,
                    retriedHls = hasRetriedHls,
                    countAsBrokenChannel = !networkError
                )
            }

            override fun onPlaybackStateChanged(state: Int) {
                if (state == Player.STATE_BUFFERING ||
                    state == Player.STATE_READY
                ) {
                    errorMessage = ""
                    errorDiagnosticDetail = ""
                }
                if (state == Player.STATE_READY) {
                    refreshSubtitleTracks(exoPlayer.currentTracks)
                    refreshAudioTracks(exoPlayer.currentTracks)
                    currentChannel?.let { ch ->
                        val key = channelDeleteKey(ch)
                        if (channelErrors.containsKey(key)) {
                            val nextErrors = channelErrors - key
                            val nextBroken = folderChannels[BROKEN_FOLDER_ID]
                                .orEmpty()
                                .filterNot { channelDeleteKey(it) == key }
                            syncBrokenFolderWithList(nextBroken, nextErrors)
                        }
                    }
                }
            }
        }
        exoPlayer.addListener(listener)
        onDispose { exoPlayer.removeListener(listener) }
    }

    fun exitApplication() {
        showExitDialog = false
        mainActivity?.exitAppCompletely()
    }

    fun saveExportDirectToStorage(fileName: String, contentToWrite: String) {
        scope.launch {
            try {
                val savedPath = withContext(Dispatchers.IO) {
                    val publicDownloads = Environment.getExternalStoragePublicDirectory(
                        Environment.DIRECTORY_DOWNLOADS
                    )
                    val targetDir = if (
                        publicDownloads != null &&
                        (publicDownloads.exists() || publicDownloads.mkdirs())
                    ) {
                        publicDownloads
                    } else {
                        context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
                            ?: context.filesDir
                    }
                    if (!targetDir.exists()) targetDir.mkdirs()
                    val outFile = File(targetDir, fileName)
                    outFile.writeText(contentToWrite, Charsets.UTF_8)
                    outFile.absolutePath
                }
                pendingExportContent = ""
                toastMessage = "✓ Disimpan ke $savedPath"
            } catch (e: Exception) {
                errorMessage = "Gagal export fail: ${e.message}"
                errorDiagnosticDetail = buildErrorDiagnosticReport(null, errorMessage)
            }
        }
    }

    fun saveBatchExportsDirectToStorage(payloads: List<BatchExportPayload>) {
        if (payloads.isEmpty()) return
        exportingPlaylist = true
        scope.launch {
            try {
                val savedInfo = withContext(Dispatchers.IO) {
                    val publicDownloads = Environment.getExternalStoragePublicDirectory(
                        Environment.DIRECTORY_DOWNLOADS
                    )
                    val targetDir = if (
                        publicDownloads != null &&
                        (publicDownloads.exists() || publicDownloads.mkdirs())
                    ) {
                        publicDownloads
                    } else {
                        context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
                            ?: context.filesDir
                    }
                    if (!targetDir.exists()) targetDir.mkdirs()

                    var writtenCount = 0
                    payloads.forEach { item ->
                        val outFile = File(targetDir, item.fileName)
                        outFile.writeText(item.content, Charsets.UTF_8)
                        writtenCount++
                    }
                    writtenCount to targetDir.absolutePath
                }
                pendingBatchPayloads = emptyList()
                selectedExportKeys = emptySet()
                toastMessage = "✓ Berjaya export ${savedInfo.first} fail ke ${savedInfo.second}"
            } catch (e: Exception) {
                errorMessage = "Gagal export banyak fail: ${e.message}"
                errorDiagnosticDetail = buildErrorDiagnosticReport(null, errorMessage)
            } finally {
                exportingPlaylist = false
            }
        }
    }

    val batchExportFolderLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { treeUri: Uri? ->
        val payloads = pendingBatchPayloads
        pendingBatchPayloads = emptyList()
        if (payloads.isEmpty()) return@rememberLauncherForActivityResult

        if (treeUri == null) {
            saveBatchExportsDirectToStorage(payloads)
            return@rememberLauncherForActivityResult
        }

        exportingPlaylist = true
        scope.launch {
            try {
                val successCount = withContext(Dispatchers.IO) {
                    val parentDocId = DocumentsContract.getTreeDocumentId(treeUri)
                    val dirUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, parentDocId)
                    var count = 0
                    payloads.forEach { item ->
                        val baseTitle = item.fileName.removeSuffix(".m3u").removeSuffix(".M3U")
                        val createdDocUri = DocumentsContract.createDocument(
                            context.contentResolver,
                            dirUri,
                            "audio/x-mpegurl",
                            baseTitle
                        )
                        if (createdDocUri != null) {
                            context.contentResolver.openOutputStream(createdDocUri)?.use { out ->
                                out.write(item.content.toByteArray(Charsets.UTF_8))
                                out.flush()
                            }
                            count++
                        }
                    }
                    count
                }
                selectedExportKeys = emptySet()
                toastMessage = "✓ Berjaya export $successCount fail .m3u ke folder dipilih"
            } catch (_: Exception) {
                saveBatchExportsDirectToStorage(payloads)
            } finally {
                exportingPlaylist = false
            }
        }
    }

    val exportFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/x-mpegurl")
    ) { uri: Uri? ->
        val contentToWrite = pendingExportContent
        val fileName = pendingExportFileName
        pendingExportContent = ""

        if (uri == null || contentToWrite.isBlank()) return@rememberLauncherForActivityResult

        scope.launch {
            try {
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(contentToWrite.toByteArray(Charsets.UTF_8))
                        out.flush()
                    } ?: throw Exception("Tidak dapat membuka storan sasaran.")
                }
                toastMessage = "✓ Berjaya export $fileName"
            } catch (_: ActivityNotFoundException) {
                saveExportDirectToStorage(fileName, contentToWrite)
            } catch (e: Exception) {
                errorMessage = "Gagal export playlist: ${e.message}"
                errorDiagnosticDetail = buildErrorDiagnosticReport(null, errorMessage)
            }
        }
    }

    fun launchM3UExport(exportName: String, channelList: List<Channel>) {
        if (channelList.isEmpty()) {
            errorMessage = "Tiada saluran untuk dieksport dalam $exportName."
            errorDiagnosticDetail = buildErrorDiagnosticReport(null, errorMessage)
            return
        }

        val m3uText = buildM3UContent(channelList)
        val fileName = sanitizeExportFileName(exportName)
        pendingExportContent = m3uText
        pendingExportFileName = fileName
        showExportDialog = false
        selectedExportKeys = emptySet()

        try {
            exportFileLauncher.launch(fileName)
        } catch (_: ActivityNotFoundException) {
            saveExportDirectToStorage(fileName, m3uText)
        } catch (_: Exception) {
            saveExportDirectToStorage(fileName, m3uText)
        }
    }

    fun exportFavoritePlaylist() {
        launchM3UExport("MyLiveTV_Fav", favoriteChannels)
    }

    fun exportFolderChannels(folder: PlaylistFolder) {
        val list = folderChannels[folder.id].orEmpty()
        launchM3UExport("Folder_${folder.name}", list)
    }

    fun exportPlaylistSource(source: PlaylistSource) {
        if (exportingPlaylist) return

        if (source.id == activePlaylist.id && channels.isNotEmpty()) {
            launchM3UExport(source.name, channels)
            return
        }

        exportingPlaylist = true
        scope.launch {
            try {
                val loaded = loadPlaylist(context, source.url)
                val deletedKeys = readDeletedChannelKeys(context, source.id)
                val merged = if (source.isMain) mergeChannels(loaded) else loaded
                val filtered = merged.filterNot { channelDeleteKey(it) in deletedKeys }
                launchM3UExport(source.name, filtered)
            } catch (e: Exception) {
                errorMessage = "Gagal export ${source.name}: ${e.message}"
                errorDiagnosticDetail = buildErrorDiagnosticReport(null, errorMessage)
            } finally {
                exportingPlaylist = false
            }
        }
    }

    suspend fun resolveChannelsForExportKey(key: String): Pair<String, List<Channel>>? {
        return when {
            key == "fav" -> "MyLiveTV_Fav" to favoriteChannels
            key.startsWith("folder_") -> {
                val folderId = key.removePrefix("folder_")
                val folder = folders.firstOrNull { it.id == folderId } ?: return null
                "Folder_${folder.name}" to folderChannels[folder.id].orEmpty()
            }
            key.startsWith("playlist_") -> {
                val playlistId = key.removePrefix("playlist_")
                val source = playlists.firstOrNull { it.id == playlistId } ?: return null
                val list = if (source.id == activePlaylist.id && channels.isNotEmpty()) {
                    channels
                } else {
                    val loaded = loadPlaylist(context, source.url)
                    val deletedKeys = readDeletedChannelKeys(context, source.id)
                    val merged = if (source.isMain) mergeChannels(loaded) else loaded
                    merged.filterNot { channelDeleteKey(it) in deletedKeys }
                }
                source.name to list
            }
            else -> null
        }
    }

    fun exportSelectedItemsBatch(keys: Set<String>) {
        if (keys.isEmpty() || exportingPlaylist) return
        if (keys.size == 1) {
            val singleKey = keys.first()
            if (singleKey == "fav") {
                exportFavoritePlaylist()
                return
            }
            if (singleKey.startsWith("folder_")) {
                val folderId = singleKey.removePrefix("folder_")
                folders.firstOrNull { it.id == folderId }?.let {
                    exportFolderChannels(it)
                    return
                }
            }
            if (singleKey.startsWith("playlist_")) {
                val playlistId = singleKey.removePrefix("playlist_")
                playlists.firstOrNull { it.id == playlistId }?.let {
                    exportPlaylistSource(it)
                    return
                }
            }
        }

        exportingPlaylist = true
        showExportDialog = false
        scope.launch {
            try {
                val payloads = mutableListOf<BatchExportPayload>()
                val usedFileNames = mutableSetOf<String>()
                var skippedEmpty = 0

                keys.forEach { key ->
                    val resolved = try {
                        resolveChannelsForExportKey(key)
                    } catch (_: Exception) {
                        null
                    }
                    if (resolved == null || resolved.second.isEmpty()) {
                        skippedEmpty++
                    } else {
                        val baseFileName = sanitizeExportFileName(resolved.first)
                        val stem = baseFileName.removeSuffix(".m3u")
                        var candidate = baseFileName
                        var counter = 2
                        while (candidate.lowercase() in usedFileNames) {
                            candidate = "${stem}_$counter.m3u"
                            counter++
                        }
                        usedFileNames.add(candidate.lowercase())
                        payloads.add(
                            BatchExportPayload(
                                fileName = candidate,
                                content = buildM3UContent(resolved.second)
                            )
                        )
                    }
                }

                if (payloads.isEmpty()) {
                    errorMessage = "Tiada saluran untuk dieksport pada item yang dipilih."
                    errorDiagnosticDetail = buildErrorDiagnosticReport(null, errorMessage)
                    selectedExportKeys = emptySet()
                    return@launch
                }

                if (skippedEmpty > 0) {
                    toastMessage = "ℹ $skippedEmpty item kosong dilangkau"
                }

                pendingBatchPayloads = payloads
                try {
                    batchExportFolderLauncher.launch(null)
                } catch (_: Exception) {
                    saveBatchExportsDirectToStorage(payloads)
                }
            } finally {
                exportingPlaylist = false
            }
        }
    }

    val categories = remember(activeChannelList) {
        listOf("Semua") + activeChannelList
            .map { it.category.ifBlank { "Lain-lain" } }
            .distinct()
            .sorted()
    }

    val filteredChannels = remember(activeChannelList, selectedCategory, searchQuery) {
        activeChannelList.filter { ch ->
            val matchCategory = selectedCategory == "Semua" ||
                !categories.contains(selectedCategory) ||
                ch.category.ifBlank { "Lain-lain" } == selectedCategory

            val matchSearch = searchQuery.isBlank() ||
                ch.name.contains(searchQuery.trim(), ignoreCase = true)

            matchCategory && matchSearch
        }
    }

    fun cancelDeleteChannel() {
        if (channelToDeleteIndex >= 0 && filteredChannels.isNotEmpty()) {
            pendingPostDeleteFocusIndex = channelToDeleteIndex.coerceIn(0, filteredChannels.lastIndex)
        }
        channelToDelete = null
        channelToDeleteIndex = -1
    }

    fun confirmDeleteChannel() {
        val target = channelToDelete ?: return
        val deletedIdx = channelToDeleteIndex
        val remainingCount = (filteredChannels.size - 1).coerceAtLeast(0)
        val targetKey = channelDeleteKey(target)

        val currentFolderId = activeFolderId

        if (showFavorites) {
            val updatedFavs = favoriteChannels.filterNot { isSameChannel(it, target) }
            favoriteChannels = updatedFavs
            saveFavoriteChannels(context, updatedFavs)
            toastMessage = "✓ ${target.name} dipadam dari Fav."
        } else if (currentFolderId == BROKEN_FOLDER_ID) {
            val updatedBroken = folderChannels[BROKEN_FOLDER_ID].orEmpty()
                .filterNot { channelDeleteKey(it) == targetKey }
            syncBrokenFolderWithList(updatedBroken, channelErrors - targetKey)
            channels = channels.filterNot { channelDeleteKey(it) == targetKey }
            saveDeletedChannel(context, activePlaylist.id, target)
            toastMessage = "✓ ${target.name} dipadam daripada senarai & Faulty."
        } else if (currentFolderId != null) {
            val folderName = folders.firstOrNull { it.id == currentFolderId }?.name ?: "Folder"
            val updatedList = folderChannels[currentFolderId].orEmpty().filterNot { isSameChannel(it, target) }
            val updatedMap = if (updatedList.isEmpty()) {
                folderChannels - currentFolderId
            } else {
                folderChannels + (currentFolderId to updatedList)
            }
            folderChannels = updatedMap
            saveFolderChannels(context, updatedMap)
            toastMessage = "✓ ${target.name} dipadam dari $folderName."
        } else {
            channels = channels.filterNot { channelDeleteKey(it) == targetKey }
            saveDeletedChannel(context, activePlaylist.id, target)
            if (activePlaylist.isMain) {
                val updatedMain = mainSavedChannels.filterNot { isSameChannel(it, target) }
                mainSavedChannels = updatedMain
                saveMainSavedChannels(context, updatedMain)
            }
            val updatedBroken = folderChannels[BROKEN_FOLDER_ID].orEmpty()
                .filterNot { channelDeleteKey(it) == targetKey }
            syncBrokenFolderWithList(updatedBroken, channelErrors - targetKey)
            toastMessage = "✓ ${target.name} dipadam dari ${activePlaylist.name}."
        }

        if (currentChannel != null && isSameChannel(currentChannel!!, target)) {
            closePlayer()
        }

        pendingPostDeleteFocusIndex = if (remainingCount > 0 && deletedIdx >= 0) {
            (deletedIdx - 1).coerceIn(0, remainingCount - 1)
        } else {
            null
        }
        channelToDelete = null
        channelToDeleteIndex = -1
    }

    fun confirmDeleteAllBrokenChannels() {
        val brokenList = folderChannels[BROKEN_FOLDER_ID].orEmpty()
        if (brokenList.isEmpty()) {
            showDeleteAllBrokenDialog = false
            return
        }

        val brokenKeys = brokenList.map { channelDeleteKey(it) }.toSet()
        channels = channels.filterNot { channelDeleteKey(it) in brokenKeys }
        saveDeletedChannelsBatch(context, activePlaylist.id, brokenList)
        syncBrokenFolderWithList(emptyList(), emptyMap())

        if (currentChannel != null && channelDeleteKey(currentChannel!!) in brokenKeys) {
            closePlayer()
        }

        pendingPostDeleteFocusIndex = null
        showDeleteAllBrokenDialog = false
        toastMessage = "✓ ${brokenList.size} saluran Faulty dipadam sekaligus."
    }

    fun resolveChannelByNumber(targetNum: Int): Channel? {
        if (targetNum <= 0) return null

        val explicitMatch = filteredChannels.firstOrNull { it.channelNumber == targetNum }
            ?: activeChannelList.firstOrNull { it.channelNumber == targetNum }
        if (explicitMatch != null) return explicitMatch

        if (targetNum in 1..filteredChannels.size) {
            return filteredChannels[targetNum - 1]
        }
        if (targetNum in 1..activeChannelList.size) {
            return activeChannelList[targetNum - 1]
        }

        return filteredChannels.firstOrNull {
            Regex("""\b0*$targetNum$""").containsMatchIn(it.name.trim())
        } ?: activeChannelList.firstOrNull {
            Regex("""\b0*$targetNum$""").containsMatchIn(it.name.trim())
        }
    }

    fun navigateToChannelByNumber(targetNum: Int): Boolean {
        val matched = resolveChannelByNumber(targetNum) ?: return false

        val matchesCurrentFilter = filteredChannels.any { isSameChannel(it, matched) }
        if (!matchesCurrentFilter) {
            if (selectedCategory != "Semua") {
                selectedCategory = "Semua"
                saveLastCategory(context, "Semua")
            }
            if (searchQuery.isNotBlank() &&
                !matched.name.contains(searchQuery.trim(), ignoreCase = true)
            ) {
                searchQuery = ""
            }
        }

        if (showPlaylistMenu) {
            showPlaylistMenu = false
            saveShowPlaylistMenu(context, false)
        }

        val keepDrawerOpen = showDrawer
        playChannel(matched, closeDrawerAfter = !keepDrawerOpen)
        pendingNumberNavChannel = matched
        toastMessage = "📺 Saluran $targetNum: ${matched.name}"
        return true
    }

    fun handleRemoteDigitPress(digit: Int) {
        if (hasModalOpen || isSearchTypingMode) return
        if (numberDialBuffer.length >= 4) {
            numberDialBuffer = digit.toString()
        } else {
            val next = numberDialBuffer + digit.toString()
            numberDialBuffer = if (next == "0") "" else next
        }
    }

    fun executeNumberDial() {
        val raw = numberDialBuffer
        numberDialBuffer = ""
        val targetNum = raw.toIntOrNull() ?: return
        if (!navigateToChannelByNumber(targetNum)) {
            toastMessage = "Saluran nombor $targetNum tidak ditemui."
        }
    }

    LaunchedEffect(numberDialBuffer) {
        if (numberDialBuffer.isNotBlank()) {
            delay(1500)
            executeNumberDial()
        }
    }

    fun refreshPlaylist(
        source: PlaylistSource = activePlaylist,
        restoreLastChannel: Boolean = false
    ) {
        if (loading) return

        if (source.url.isBlank()) {
            syncEpgForPlaylist(source, "")
            return
        }

        loading = true
        errorMessage = ""
        errorDiagnosticDetail = ""
        playlistMessage = ""

        scope.launch {
            try {
                val bundle = loadPlaylistBundle(context, source.url)
                val loadedChannels = bundle.channels
                val deletedKeys = readDeletedChannelKeys(context, source.id)

                val merged = if (source.isMain) {
                    val baseMerged = mergeChannels(loadedChannels)
                    val extraManual = mainSavedChannels.filter { saved ->
                        baseMerged.none { isSameChannel(it, saved) }
                    }
                    baseMerged + extraManual
                } else {
                    loadedChannels
                }

                val filtered = merged.filterNot { channelDeleteKey(it) in deletedKeys }
                channels = filtered
                syncEpgForPlaylist(source, bundle.detectedEpgUrl)

                closePlayer()
                exoPlayer.stop()
                if (!showFavorites && activeFolderId == null) {
                    toastMessage = "✓ ${channels.size} saluran dimuatkan • ${source.name}"
                }

                triggerAutoScanBrokenChannels(
                    sourceChannels = filtered,
                    notifyUser = true,
                    playlistId = source.id,
                    autoOnly = true
                )

                if (restoreLastChannel && !showPlaylistMenu) {
                    val lastName = readLastChannelName(context)
                    if (lastName.isNotBlank()) {
                        val allFolderSaved = folderChannels.values.flatten()
                        val searchPool = if (showFavorites) {
                            favoriteChannels + channels + allFolderSaved
                        } else {
                            channels + favoriteChannels + allFolderSaved
                        }
                        val lastChannel = searchPool.firstOrNull {
                            it.name.equals(lastName, ignoreCase = true)
                        }
                        if (lastChannel != null) {
                            playChannel(lastChannel, closeDrawerAfter = false)
                        }
                    }
                }
            } catch (e: Exception) {
                errorMessage = if (isNetworkThrowable(e)) {
                    "RANGKAIAN: Gagal memuat playlist — semak sambungan internet."
                } else {
                    "Gagal memuat playlist: ${e.message}"
                }
                errorDiagnosticDetail = buildErrorDiagnosticReport(null, errorMessage)
            } finally {
                loading = false
            }
        }
    }

    fun selectPlaylist(source: PlaylistSource) {
        if (loading) return

        showFavorites = false
        saveShowFavorites(context, false)
        activeFolderId = null
        activePlaylist = source
        saveActivePlaylistId(context, source.id)
        if (source.folderId.isNotBlank()) {
            expandedFolderIds = expandedFolderIds + source.folderId
        }
        showPlaylistMenu = false
        saveShowPlaylistMenu(context, false)
        selectedCategory = "Semua"
        saveLastCategory(context, "Semua")
        searchQuery = ""
        isSearchTypingMode = false

        if (source.url.isBlank()) {
            syncEpgForPlaylist(source, "")
            return
        }

        refreshPlaylist(source, restoreLastChannel = false)
    }

    fun openFolderChannels(folder: PlaylistFolder) {
        showFavorites = false
        saveShowFavorites(context, false)
        activeFolderId = folder.id
        if (folder.id != BROKEN_FOLDER_ID) {
            expandedFolderIds = expandedFolderIds + folder.id
        }
        showPlaylistMenu = false
        saveShowPlaylistMenu(context, false)
        selectedCategory = "Semua"
        saveLastCategory(context, "Semua")
    }

    fun createFolder() {
        val name = newFolderName.trim()
        if (name.isBlank()) {
            folderMessage = "Sila masukkan nama folder."
            return
        }
        if (folders.any { it.name.equals(name, ignoreCase = true) }) {
            folderMessage = "Nama folder ini sudah wujud."
            return
        }
        val created = PlaylistFolder(
            id = "folder_${System.currentTimeMillis()}",
            name = name
        )
        folders = folders + created
        expandedFolderIds = expandedFolderIds + created.id
        saveFolders(context, folders)

        val updatedTabs = syncedHeaderTabs + "$TAB_PREFIX_FOLDER${created.id}"
        headerTabOrder = updatedTabs
        saveHeaderTabOrder(context, updatedTabs)

        newFolderName = ""
        folderMessage = ""
        showCreateFolderDialog = false
        toastMessage = "✓ Folder \"${created.name}\" dicipta."
    }

    fun saveEditedFolder() {
        val target = editingFolder ?: return
        if (target.id == BROKEN_FOLDER_ID) return
        val name = editFolderName.trim()
        if (name.isBlank()) {
            editFolderMessage = "Sila masukkan nama folder."
            return
        }
        if (folders.any { it.id != target.id && it.name.equals(name, ignoreCase = true) }) {
            editFolderMessage = "Nama folder ini sudah digunakan."
            return
        }
        folders = folders.map { if (it.id == target.id) it.copy(name = name) else it }
        saveFolders(context, folders)
        editingFolder = null
        editFolderMessage = ""
        toastMessage = "✓ Nama folder dikemas kini."
    }

    fun deleteFolder(folder: PlaylistFolder) {
        if (folder.id == BROKEN_FOLDER_ID) {
            showDeleteAllBrokenDialog = true
            return
        }
        folders = folders.filterNot { it.id == folder.id }
        saveFolders(context, folders)
        expandedFolderIds = expandedFolderIds - folder.id

        val updatedTabs = syncedHeaderTabs.filterNot { it == "$TAB_PREFIX_FOLDER${folder.id}" }
        headerTabOrder = updatedTabs
        saveHeaderTabOrder(context, updatedTabs)

        if (folderChannels.containsKey(folder.id)) {
            val updatedFolderCh = folderChannels - folder.id
            folderChannels = updatedFolderCh
            saveFolderChannels(context, updatedFolderCh)
        }

        if (activeFolderId == folder.id) {
            activeFolderId = null
        }

        val updatedPlaylists = playlists.map {
            if (it.folderId == folder.id) it.copy(folderId = "") else it
        }
        playlists = updatedPlaylists
        savePlaylists(context, updatedPlaylists)
        if (activePlaylist.folderId == folder.id) {
            activePlaylist = activePlaylist.copy(folderId = "")
        }
        toastMessage = "✓ Folder \"${folder.name}\" dipadam."
    }

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris: List<Uri> ->
        if (uris.isEmpty()) return@rememberLauncherForActivityResult
        scope.launch {
            val addedItems = mutableListOf<PlaylistSource>()
            val existingNames = playlists.map { it.name.lowercase() }.toMutableSet()
            var baseTimestamp = System.currentTimeMillis()
            val errors = mutableListOf<String>()

            for (uri in uris) {
                try {
                    val rawName = getRawFileNameFromUri(context, uri)
                    val rawContent = withContext(Dispatchers.IO) {
                        context.contentResolver.openInputStream(uri)
                            ?.bufferedReader(Charsets.UTF_8)
                            ?.use { it.readText() }
                            .orEmpty()
                    }

                    parsePlaylistContentSafely(
                        content = rawContent,
                        sourceHint = "$rawName $uri"
                    )

                    val newId = (baseTimestamp++).toString()
                    val localFileName = "local_$newId.m3u"
                    withContext(Dispatchers.IO) {
                        File(context.filesDir, localFileName).writeText(rawContent, Charsets.UTF_8)
                    }

                    val baseName = getFileNameFromUri(context, uri)
                    var finalName = baseName
                    var suffix = playlists.size + addedItems.size + 1
                    while (finalName.lowercase() in existingNames) {
                        finalName = "$baseName ($suffix)"
                        suffix++
                    }
                    existingNames.add(finalName.lowercase())

                    addedItems.add(
                        PlaylistSource(
                            id = newId,
                            name = finalName,
                            url = "local://$localFileName",
                            epgUrl = extractUrlTvgFromM3U(rawContent)
                        )
                    )
                } catch (e: Exception) {
                    val fileLabel = getFileNameFromUri(context, uri)
                    errors.add("$fileLabel: ${e.message ?: "Gagal dibaca"}")
                }
            }

            if (addedItems.isNotEmpty()) {
                playlists = playlists + addedItems
                savePlaylists(context, playlists)

                val updatedTabs = syncedHeaderTabs + addedItems.map { "$TAB_PREFIX_PLAYLIST${it.id}" }
                headerTabOrder = updatedTabs
                saveHeaderTabOrder(context, updatedTabs)

                if (addedItems.size == 1) {
                    selectPlaylist(addedItems.first())
                } else {
                    toastMessage = "✓ ${addedItems.size} fail M3U berjaya dimuat naik"
                }
            }

            if (errors.isNotEmpty()) {
                val summary = errors.joinToString(" | ")
                errorMessage = if (addedItems.isEmpty()) {
                    "Gagal muat naik fail: $summary"
                } else {
                    "Sebahagian fail gagal dimuat naik: $summary"
                }
                errorDiagnosticDetail = buildErrorDiagnosticReport(null, errorMessage)
            }
        }
    }

    fun applySubtitleUri(uri: Uri, mimeHint: String = "", closeDialogOnSuccess: Boolean = false) {
        val channel = currentChannel
        if (channel == null || channel.url.isBlank()) {
            subtitleMessage = "Sari kata hanya untuk saluran ExoPlayer."
            return
        }

        val combinedHint = "${uri.path.orEmpty()} ${getRawFileNameFromUri(context, uri)} $mimeHint".lowercase()
        val isSupportedExtension = combinedHint.contains(".srt") ||
            combinedHint.contains(".vtt") ||
            combinedHint.contains(".ass") ||
            combinedHint.contains(".ssa") ||
            uri.scheme == "content" ||
            uri.scheme == "file"

        if (!isSupportedExtension) {
            subtitleMessage = "Gunakan pautan atau fail .srt / .vtt."
            return
        }

        try {
            val source = createChannelMediaSource(
                context = context,
                channel = channel,
                subtitleUri = uri,
                subtitleMimeHint = combinedHint
            )
            exoPlayer.trackSelectionParameters =
                exoPlayer.trackSelectionParameters
                    .buildUpon()
                    .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, false)
                    .clearOverridesOfType(C.TRACK_TYPE_TEXT)
                    .build()
            exoPlayer.pause()
            exoPlayer.setMediaSource(source)
            exoPlayer.prepare()
            exoPlayer.play()
            activeSubtitleUri = uri
            activeSubtitleMimeHint = combinedHint
            subtitleDisabled = false
            subtitleMessage = ""
            toastMessage = "✓ Sari kata dimuatkan."
            if (closeDialogOnSuccess) {
                showSubtitleDialog = false
            }
        } catch (e: Exception) {
            subtitleMessage = "Gagal memuatkan sari kata: ${e.message}"
        }
    }

    val subtitleFilePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        try {
            context.contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        } catch (_: Exception) {
        }
        val rawName = getRawFileNameFromUri(context, uri)
        applySubtitleUri(uri = uri, mimeHint = rawName, closeDialogOnSuccess = true)
    }

    fun addPlaylist() {
        val name = newPlaylistName.trim()
        val rawUrl = newPlaylistUrl.trim()
        val url = if (rawUrl.isBlank()) "" else normalizePlaylistUrl(rawUrl)
        val epgUrl = normalizePlaylistUrl(newPlaylistEpgUrl)

        if (name.isBlank()) {
            playlistMessage = "Sila isi nama playlist atau sumber EPG."
            return
        }

        if (url.isBlank() && epgUrl.isBlank()) {
            playlistMessage = "Sila isi URL playlist M3U atau URL XMLTV EPG."
            return
        }

        if (url.isNotBlank() && !url.startsWith("http://") && !url.startsWith("https://")) {
            playlistMessage = "URL M3U mesti bermula dengan http:// atau https://"
            return
        }

        if (epgUrl.isNotBlank() && !epgUrl.startsWith("http://") && !epgUrl.startsWith("https://")) {
            playlistMessage = "URL EPG mesti bermula dengan http:// atau https://"
            return
        }

        if (url.isNotBlank() && playlists.any { it.url.equals(url, true) }) {
            playlistMessage = "Playlist ini sudah ditambah."
            return
        }

        val validFolderId = if (folders.any { it.id == newPlaylistFolderId }) newPlaylistFolderId else ""

        val item = PlaylistSource(
            id = System.currentTimeMillis().toString(),
            name = name,
            url = url,
            folderId = validFolderId,
            epgUrl = epgUrl
        )

        playlists = playlists + item
        savePlaylists(context, playlists)

        val updatedTabs = syncedHeaderTabs + "$TAB_PREFIX_PLAYLIST${item.id}"
        headerTabOrder = updatedTabs
        saveHeaderTabOrder(context, updatedTabs)

        if (validFolderId.isNotBlank()) {
            expandedFolderIds = expandedFolderIds + validFolderId
        }
        newPlaylistName = ""
        newPlaylistUrl = ""
        newPlaylistEpgUrl = ""
        newPlaylistFolderId = ""
        playlistMessage = ""
        showAddDialog = false

        if (url.isBlank() && epgUrl.isNotBlank()) {
            activePlaylist = activePlaylist.copy(epgUrl = epgUrl)
            playlists = playlists.map { if (it.id == activePlaylist.id) activePlaylist else it }
            savePlaylists(context, playlists)
            syncEpgForPlaylist(activePlaylist, epgUrl)
        } else {
            toastMessage = "✓ Playlist berjaya disimpan."
        }
    }

    fun saveEditedPlaylist() {
        val target = editingPlaylist ?: return
        val name = if (target.isMain) target.name else editPlaylistName.trim()
        val isLocal = target.url.startsWith("local://")
        val rawUrl = editPlaylistUrl.trim()
        val url = when {
            target.isMain || isLocal -> target.url
            rawUrl.isBlank() -> ""
            else -> normalizePlaylistUrl(rawUrl)
        }
        val epgUrl = normalizePlaylistUrl(editPlaylistEpgUrl)

        if (name.isBlank()) {
            editPlaylistMessage = "Sila isi nama playlist."
            return
        }

        if (url.isBlank() && epgUrl.isBlank()) {
            editPlaylistMessage = "Sila isi URL playlist M3U atau URL XMLTV EPG."
            return
        }

        if (!target.isMain && !isLocal && url.isNotBlank() &&
            !url.startsWith("http://") && !url.startsWith("https://")
        ) {
            editPlaylistMessage = "URL mesti bermula dengan http:// atau https://"
            return
        }

        if (epgUrl.isNotBlank() && !epgUrl.startsWith("http://") && !epgUrl.startsWith("https://")) {
            editPlaylistMessage = "URL EPG mesti bermula dengan http:// atau https://"
            return
        }

        if (!target.isMain && !isLocal && url.isNotBlank() &&
            playlists.any { it.id != target.id && it.url.equals(url, true) }
        ) {
            editPlaylistMessage = "URL ini sudah digunakan oleh playlist lain."
            return
        }

        val validFolderId = if (folders.any { it.id == editPlaylistFolderId }) editPlaylistFolderId else ""
        val updated = target.copy(name = name, url = url, folderId = validFolderId, epgUrl = epgUrl)
        playlists = playlists.map { if (it.id == target.id) updated else it }
        savePlaylists(context, playlists)

        if (target.url != updated.url) {
            clearPlaylistBrokenScanMark(context, updated.id)
        }

        if (validFolderId.isNotBlank()) {
            expandedFolderIds = expandedFolderIds + validFolderId
        }

        editingPlaylist = null
        editPlaylistMessage = ""

        if (activePlaylist.id == updated.id) {
            activePlaylist = updated
            if (target.url != updated.url && updated.url.isNotBlank()) {
                refreshPlaylist(updated, restoreLastChannel = false)
            } else {
                syncEpgForPlaylist(updated, "")
            }
        } else {
            toastMessage = "✓ Playlist dikemas kini."
        }
    }

    fun deletePlaylist(source: PlaylistSource) {
        if (source.isMain) return

        if (source.url.startsWith("local://")) {
            val file = File(context.filesDir, source.url.removePrefix("local://"))
            if (file.exists()) file.delete()
        }

        clearDeletedChannelsForPlaylist(context, source.id)
        clearPlaylistBrokenScanMark(context, source.id)
        playlists = playlists.filterNot { it.id == source.id }
        savePlaylists(context, playlists)

        val updatedTabs = syncedHeaderTabs.filterNot { it == "$TAB_PREFIX_PLAYLIST${source.id}" }
        headerTabOrder = updatedTabs
        saveHeaderTabOrder(context, updatedTabs)

        if (activePlaylist.id == source.id) {
            selectPlaylist(playlists.first())
        } else {
            toastMessage = "Playlist dipadam."
        }
    }

    LaunchedEffect(Unit) {
        refreshPlaylist(activePlaylist, restoreLastChannel = true)
    }

    fun subtitleOff() {
        exoPlayer.trackSelectionParameters =
            exoPlayer.trackSelectionParameters
                .buildUpon()
                .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true)
                .build()
        subtitleDisabled = true
        selectedSubtitleTrackId = ""
        toastMessage = "Sari kata dimatikan."
        showSubtitleDialog = false
    }

    fun subtitleAuto() {
        exoPlayer.trackSelectionParameters =
            exoPlayer.trackSelectionParameters
                .buildUpon()
                .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, false)
                .clearOverridesOfType(C.TRACK_TYPE_TEXT)
                .build()
        subtitleDisabled = false
        toastMessage = "Sari kata automatik diaktifkan."
        showSubtitleDialog = false
    }

    fun selectSubtitleTrack(option: SubtitleTrackOption) {
        exoPlayer.trackSelectionParameters =
            exoPlayer.trackSelectionParameters
                .buildUpon()
                .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, false)
                .setOverrideForType(
                    TrackSelectionOverride(option.group, listOf(option.trackIndex))
                )
                .build()
        subtitleDisabled = false
        selectedSubtitleTrackId = option.id
        toastMessage = "✓ Sari kata: ${option.label}"
        showSubtitleDialog = false
    }

    fun audioAuto() {
        exoPlayer.trackSelectionParameters =
            exoPlayer.trackSelectionParameters
                .buildUpon()
                .setTrackTypeDisabled(C.TRACK_TYPE_AUDIO, false)
                .clearOverridesOfType(C.TRACK_TYPE_AUDIO)
                .build()
        refreshAudioTracks(exoPlayer.currentTracks)
        toastMessage = "🔊 Audio automatik / lalai strim diaktifkan."
        showAudioDialog = false
    }

    fun selectAudioTrack(option: AudioTrackOption) {
        exoPlayer.trackSelectionParameters =
            exoPlayer.trackSelectionParameters
                .buildUpon()
                .setTrackTypeDisabled(C.TRACK_TYPE_AUDIO, false)
                .setOverrideForType(
                    TrackSelectionOverride(option.group, listOf(option.trackIndex))
                )
                .build()
        selectedAudioTrackId = option.id
        toastMessage = "🔊 Audio: ${option.label}"
        showAudioDialog = false
    }

    fun openAudioOptionDialog() {
        refreshAudioTracks(exoPlayer.currentTracks)
        audioMessage = when {
            webPageUrl.isNotBlank() ->
                "Audio saluran WebView dikawal terus oleh laman web."
            availableAudioTracks.size <= 1 ->
                "Hanya 1 trek audio atau tiada bahasa audio tambahan dikesan pada strim ini."
            else -> ""
        }
        showAudioDialog = true
    }

    fun applyExternalSubtitle() {
        val url = newSubtitleUrl.trim()
        if (!url.startsWith("https://", true) && !url.startsWith("http://", true)) {
            subtitleMessage = "URL sari kata tidak sah."
            return
        }
        val extension = url.substringBefore("?").lowercase()
        if (!extension.endsWith(".srt") && !extension.endsWith(".vtt")) {
            subtitleMessage = "Gunakan pautan fail .srt atau .vtt."
            return
        }
        applySubtitleUri(
            uri = Uri.parse(url),
            mimeHint = extension,
            closeDialogOnSuccess = true
        )
    }

    @Composable
    fun VideoPlayerSurface(
        modifier: Modifier,
        blockPlayerFocus: Boolean = false
    ) {
        val latestBlockPlayerFocus by rememberUpdatedState(blockPlayerFocus)

        Box(
            modifier = modifier
                .background(Color.Black)
                .pointerInput(blockPlayerFocus) {
                    awaitEachGesture {
                        awaitFirstDown(
                            requireUnconsumed = false,
                            pass = PointerEventPass.Initial
                        )
                        if (!blockPlayerFocus) {
                            showOverlayControls = true
                        }
                    }
                }
                .onPreviewKeyEvent { event ->
                    if (event.type == KeyEventType.KeyDown && !showDrawer && !blockPlayerFocus) {
                        when (event.key) {
                            Key.DirectionLeft, Key.Menu -> {
                                showDrawer = true
                                showOverlayControls = true
                                true
                            }
                            Key.DirectionCenter, Key.Enter -> {
                                showOverlayControls = true
                                false
                            }
                            else -> false
                        }
                    } else false
                },
            contentAlignment = Alignment.Center
        ) {
            if (currentChannel != null) {
                if (webPageUrl.isNotBlank()) {
                    WebChannelView(
                        url = webPageUrl,
                        blockFocus = blockPlayerFocus,
                        onOpenDrawer = {
                            showDrawer = true
                            showOverlayControls = true
                        },
                        onUserInteraction = {
                            showOverlayControls = true
                        },
                        onNumberKeyPressed = { digit ->
                            handleRemoteDigitPress(digit)
                        },
                        modifier = Modifier.fillMaxSize(),
                        onWebViewCreated = { webViewRef = it },
                        onStreamUrlDetected = { detectedStreamUrl = it },
                        onShowCustomView = { view, callback ->
                            mainActivity?.showWebCustomView(view, callback)
                        },
                        onHideCustomView = {
                            mainActivity?.hideWebCustomViewFromWeb()
                        }
                    )
                } else {
                    AndroidView(
                        modifier = Modifier.fillMaxSize(),
                        factory = {
                            PlayerView(it).apply {
                                keepScreenOn = true
                                player = exoPlayer
                                resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                                useController = !blockPlayerFocus

                                setOnKeyListener { _, keyCode, event ->
                                    if (event.action == android.view.KeyEvent.ACTION_DOWN &&
                                        !latestBlockPlayerFocus
                                    ) {
                                        val digit = extractDigitFromAndroidKeyCode(keyCode)
                                        if (digit != null) {
                                            handleRemoteDigitPress(digit)
                                            return@setOnKeyListener true
                                        }
                                        when (keyCode) {
                                            android.view.KeyEvent.KEYCODE_DPAD_LEFT,
                                            android.view.KeyEvent.KEYCODE_MENU -> {
                                                showDrawer = true
                                                showOverlayControls = true
                                                true
                                            }
                                            android.view.KeyEvent.KEYCODE_DPAD_CENTER,
                                            android.view.KeyEvent.KEYCODE_ENTER -> {
                                                showOverlayControls = true
                                                false
                                            }
                                            else -> false
                                        }
                                    } else {
                                        false
                                    }
                                }
                            }
                        },
                        update = { view ->
                            view.keepScreenOn = true
                            view.player = exoPlayer
                            view.resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT

                            view.useController = !blockPlayerFocus
                            if (blockPlayerFocus) {
                                view.hideController()
                                view.clearFocus()
                                view.isFocusable = false
                                view.isFocusableInTouchMode = false
                                view.descendantFocusability = ViewGroup.FOCUS_BLOCK_DESCENDANTS
                            } else {
                                view.isFocusable = true
                                view.isFocusableInTouchMode = false
                                view.descendantFocusability = ViewGroup.FOCUS_AFTER_DESCENDANTS
                            }
                        }
                    )
                }
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("▶", color = Accent, fontSize = 44.sp)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "MY LIVE TV",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        "Pilih saluran untuk mula menonton",
                        color = Color(0xFF8B9BB3),
                        fontSize = 12.sp
                    )
                }
            }

            if (loading || exportingPlaylist) {
                CircularProgressIndicator(
                    modifier = Modifier.size(32.dp),
                    color = Accent,
                    strokeWidth = 3.dp
                )
            }

            if (errorMessage.isNotBlank()) {
                var copyFocused by remember { mutableStateOf(false) }
                var closeErrFocused by remember { mutableStateOf(false) }

                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(12.dp)
                        .background(Color(0xE03B1219), RoundedCornerShape(12.dp))
                        .border(1.dp, DangerRed, RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = errorMessage,
                        color = Color(0xFFFFB4B4),
                        fontSize = 11.sp,
                        modifier = Modifier.weight(1f, fill = false)
                    )

                    Box(
                        modifier = Modifier
                            .background(
                                color = if (copyFocused) Accent.copy(alpha = 0.35f) else Color(0xFF1E2E47),
                                shape = RoundedCornerShape(8.dp)
                            )
                            .border(
                                width = 1.dp,
                                color = if (copyFocused) FocusChannelBorder else Accent,
                                shape = RoundedCornerShape(8.dp)
                            )
                            .onFocusChanged { copyFocused = it.isFocused }
                            .focusable()
                            .clickable { copyErrorToClipboard() }
                            .padding(horizontal = 9.dp, vertical = 5.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "📋 COPY",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Box(
                        modifier = Modifier
                            .background(
                                color = if (closeErrFocused) Color(0x66FF8585) else Color(0x33000000),
                                shape = RoundedCornerShape(8.dp)
                            )
                            .border(
                                width = 1.dp,
                                color = if (closeErrFocused) FocusChannelBorder else DangerRed.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(8.dp)
                            )
                            .onFocusChanged { closeErrFocused = it.isFocused }
                            .focusable()
                            .clickable {
                                errorMessage = ""
                                errorDiagnosticDetail = ""
                            }
                            .padding(horizontal = 7.dp, vertical = 5.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "✕",
                            color = DangerRed,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }

    @Composable
    fun PlaylistManageCard(
        source: PlaylistSource,
        scrollState: ScrollState,
        insideFolder: Boolean = false
    ) {
        val active = !showFavorites && activeFolderId == null && activePlaylist.id == source.id
        val isLocal = source.url.startsWith("local://")
        var refreshMiniFocused by remember(source.id) { mutableStateOf(false) }
        var exportMiniFocused by remember(source.id) { mutableStateOf(false) }
        var editMiniFocused by remember(source.id) { mutableStateOf(false) }
        var delMiniFocused by remember(source.id) { mutableStateOf(false) }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = if (insideFolder) 12.dp else 0.dp)
                .settingNavHighlight(
                    scrollState = scrollState,
                    coroutineScope = scope,
                    idleBg = if (active) SelectedChannelBg else CardBg,
                    idleBorder = if (active) Accent else Color(0x22FFFFFF),
                    shape = RoundedCornerShape(12.dp)
                )
                .clickable { selectPlaylist(source) }
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    source.name,
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    when {
                        source.isMain -> "Playlist asal"
                        isLocal -> "Fail M3U dimuat naik"
                        source.url.isBlank() && source.epgUrl.isNotBlank() -> "Sumber XMLTV EPG sahaja"
                        source.url.contains("drive.google.com") -> "Google Drive M3U"
                        else -> "URL M3U tambahan"
                    },
                    color = Color(0xFF91A4C0),
                    fontSize = 9.sp
                )
            }

            if (active) {
                Text("✓", color = Color(0xFF65E6A5), fontSize = 14.sp)
            }

            if (source.url.isNotBlank()) {
                Spacer(Modifier.width(6.dp))

                Box(
                    modifier = Modifier
                        .background(
                            if (refreshMiniFocused) FocusChannelBg else Color(0xFF142B47),
                            RoundedCornerShape(6.dp)
                        )
                        .border(
                            if (refreshMiniFocused) 1.5.dp else 1.dp,
                            if (refreshMiniFocused) FocusChannelBorder else Accent.copy(alpha = 0.6f),
                            RoundedCornerShape(6.dp)
                        )
                        .onFocusChanged { refreshMiniFocused = it.isFocused }
                        .focusable()
                        .clickable {
                            if (activePlaylist.id != source.id) {
                                selectPlaylist(source)
                            } else {
                                refreshPlaylist(source, restoreLastChannel = false)
                            }
                        }
                        .padding(horizontal = 7.dp, vertical = 4.dp)
                ) {
                    Text("↻", color = Accent, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                }
            }

            Spacer(Modifier.width(6.dp))

            Box(
                modifier = Modifier
                    .background(
                        if (exportMiniFocused) FocusChannelBg else Color(0xFF0E3D36),
                        RoundedCornerShape(6.dp)
                    )
                    .border(
                        if (exportMiniFocused) 1.5.dp else 1.dp,
                        if (exportMiniFocused) FocusChannelBorder else Color(0x4465E6A5),
                        RoundedCornerShape(6.dp)
                    )
                    .onFocusChanged { exportMiniFocused = it.isFocused }
                    .focusable()
                    .clickable { exportPlaylistSource(source) }
                    .padding(horizontal = 7.dp, vertical = 4.dp)
            ) {
                Text("⇩", color = Color(0xFF65E6A5), fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(Modifier.width(6.dp))

            Box(
                modifier = Modifier
                    .background(
                        if (editMiniFocused) FocusChannelBg else Color(0xFF1E2E47),
                        RoundedCornerShape(6.dp)
                    )
                    .border(
                        if (editMiniFocused) 1.5.dp else 1.dp,
                        if (editMiniFocused) FocusChannelBorder else Color(0x4419C8F5),
                        RoundedCornerShape(6.dp)
                    )
                    .onFocusChanged { editMiniFocused = it.isFocused }
                    .focusable()
                    .clickable {
                        editPlaylistName = source.name
                        editPlaylistUrl = if (isLocal || source.isMain) "" else source.url
                        editPlaylistEpgUrl = source.epgUrl
                        editPlaylistFolderId = source.folderId
                        editPlaylistMessage = ""
                        editingPlaylist = source
                    }
                    .padding(horizontal = 7.dp, vertical = 4.dp)
            ) {
                Text("✎", color = Accent, fontSize = 12.sp)
            }

            if (!source.isMain) {
                Spacer(Modifier.width(6.dp))

                Box(
                    modifier = Modifier
                        .background(
                            if (delMiniFocused) Color(0x66FF8585) else Color(0xFF331820),
                            RoundedCornerShape(6.dp)
                        )
                        .border(
                            if (delMiniFocused) 1.5.dp else 1.dp,
                            if (delMiniFocused) FocusChannelBorder else Color(0x44FF8585),
                            RoundedCornerShape(6.dp)
                        )
                        .onFocusChanged { delMiniFocused = it.isFocused }
                        .focusable()
                        .clickable { deletePlaylist(source) }
                        .padding(horizontal = 7.dp, vertical = 4.dp)
                ) {
                    Text("✕", color = DangerRed, fontSize = 12.sp)
                }
            }
        }
    }

    @Composable
    fun ChannelAndPlaylistPanel(
        isOverlayDrawer: Boolean,
        modifier: Modifier
    ) {
        var tvFocused by remember { mutableStateOf(false) }
        var reorderFocused by remember { mutableStateOf(false) }
        var searchBtnFocused by remember { mutableStateOf(false) }
        var searchInputFocused by remember { mutableStateOf(false) }
        var clearSearchFocused by remember { mutableStateOf(false) }
        var doneTypingFocused by remember { mutableStateOf(false) }
        var settingFocused by remember { mutableStateOf(false) }
        var closeDrawerFocused by remember { mutableStateOf(false) }

        val channelListState = rememberLazyListState()
        val settingsScrollState = rememberScrollState()
        val tvTabFocusRequester = remember { FocusRequester() }
        val activeChannelFocusRequester = remember { FocusRequester() }
        val postDeleteFocusRequester = remember { FocusRequester() }
        val searchButtonFocusRequester = remember { FocusRequester() }
        val searchInputFocusRequester = remember { FocusRequester() }
        var wasSearchTypingMode by remember { mutableStateOf(false) }

        fun openSearchKeyboard() {
            if (showPlaylistMenu) {
                showPlaylistMenu = false
                saveShowPlaylistMenu(context, false)
            }
            if (!isSearchTypingMode) {
                isSearchTypingMode = true
            }
            scope.launch {
                delay(60)
                runCatching { searchInputFocusRequester.requestFocus() }
                keyboardController?.show()
            }
        }

        fun closeSearchKeyboard(focusSearchButton: Boolean = true) {
            isSearchTypingMode = false
            keyboardController?.hide()
            if (focusSearchButton) {
                scope.launch {
                    delay(60)
                    runCatching { searchButtonFocusRequester.requestFocus() }
                }
            }
        }

        LaunchedEffect(isSearchTypingMode) {
            if (isSearchTypingMode) {
                wasSearchTypingMode = true
                delay(70)
                runCatching { searchInputFocusRequester.requestFocus() }
                keyboardController?.show()
            } else if (wasSearchTypingMode) {
                wasSearchTypingMode = false
                keyboardController?.hide()
                delay(60)
                runCatching { searchButtonFocusRequester.requestFocus() }
            }
        }

        val activeChannelIndex = remember(filteredChannels, currentChannel) {
            val cur = currentChannel ?: return@remember -1
            filteredChannels.indexOfFirst { isSameChannel(it, cur) }
        }
        val targetFocusIndex = if (activeChannelIndex >= 0) activeChannelIndex else 0

        LaunchedEffect(pendingNumberNavChannel, filteredChannels, showPlaylistMenu, hasModalOpen) {
            val navTarget = pendingNumberNavChannel ?: return@LaunchedEffect
            if (hasModalOpen || showPlaylistMenu) return@LaunchedEffect
            val idx = filteredChannels.indexOfFirst { isSameChannel(it, navTarget) }
            if (idx >= 0) {
                runCatching { channelListState.animateScrollToItem(idx) }
                if (isOverlayDrawer && showDrawer) {
                    delay(80)
                    runCatching { activeChannelFocusRequester.requestFocus() }
                }
                pendingNumberNavChannel = null
            }
        }

        LaunchedEffect(pendingPostDeleteFocusIndex, hasModalOpen, showPlaylistMenu) {
            val targetIdx = pendingPostDeleteFocusIndex
            if (targetIdx != null && !hasModalOpen && !showPlaylistMenu) {
                if (filteredChannels.isNotEmpty()) {
                    val safeIdx = targetIdx.coerceIn(0, filteredChannels.lastIndex)
                    val isAlreadyVisible = channelListState.layoutInfo.visibleItemsInfo.any {
                        it.index == safeIdx
                    }
                    if (!isAlreadyVisible) {
                        runCatching { channelListState.scrollToItem(safeIdx) }
                    }
                    delay(70)
                    val focused = runCatching {
                        postDeleteFocusRequester.requestFocus()
                        true
                    }.getOrDefault(false)
                    if (!focused) {
                        runCatching { tvTabFocusRequester.requestFocus() }
                    }
                } else {
                    delay(70)
                    runCatching { tvTabFocusRequester.requestFocus() }
                }
                pendingPostDeleteFocusIndex = null
            }
        }

        LaunchedEffect(showDrawer, isOverlayDrawer, hasModalOpen) {
            if (isOverlayDrawer && showDrawer && !hasModalOpen && pendingPostDeleteFocusIndex == null) {
                if (!showPlaylistMenu && filteredChannels.isNotEmpty()) {
                    runCatching {
                        channelListState.scrollToItem(targetFocusIndex)
                    }
                    delay(80)
                    val focusedChannel = runCatching {
                        activeChannelFocusRequester.requestFocus()
                        true
                    }.getOrDefault(false)
                    if (!focusedChannel) {
                        runCatching { tvTabFocusRequester.requestFocus() }
                    }
                } else {
                    delay(80)
                    runCatching { tvTabFocusRequester.requestFocus() }
                }
            }
        }

        Column(
            modifier = modifier
                .pointerInput(Unit) {
                    awaitEachGesture {
                        awaitFirstDown(requireUnconsumed = false)
                    }
                }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Box(
                    modifier = Modifier
                        .height(34.dp)
                        .background(
                            color = when {
                                tvFocused -> FocusChannelBg
                                !showPlaylistMenu -> SelectedChannelBg
                                else -> Color(0x990A1220)
                            },
                            shape = RoundedCornerShape(10.dp)
                        )
                        .border(
                            width = if (tvFocused) 1.5.dp else 1.dp,
                            color = if (tvFocused) FocusChannelBorder else if (!showPlaylistMenu) Accent else Color(0x44FFFFFF),
                            shape = RoundedCornerShape(10.dp)
                        )
                        .focusRequester(tvTabFocusRequester)
                        .onFocusChanged { tvFocused = it.isFocused }
                        .focusable()
                        .clickable {
                            closeSearchKeyboard(focusSearchButton = false)
                            showPlaylistMenu = false
                            saveShowPlaylistMenu(context, false)
                        }
                        .padding(horizontal = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "📺 TV",
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }

                Box(
                    modifier = Modifier
                        .height(34.dp)
                        .background(
                            color = when {
                                reorderFocused -> FocusChannelBg
                                isReorderMode -> Color(0xFF42310E)
                                else -> Color(0x990A1220)
                            },
                            shape = RoundedCornerShape(10.dp)
                        )
                        .border(
                            width = if (reorderFocused) 1.5.dp else 1.dp,
                            color = when {
                                reorderFocused -> FocusChannelBorder
                                isReorderMode -> FavoriteGold
                                else -> Color(0x44FFFFFF)
                            },
                            shape = RoundedCornerShape(10.dp)
                        )
                        .onFocusChanged { reorderFocused = it.isFocused }
                        .focusable()
                        .clickable {
                            closeSearchKeyboard(focusSearchButton = false)
                            if (showPlaylistMenu) {
                                showPlaylistMenu = false
                                saveShowPlaylistMenu(context, false)
                            }
                            isReorderMode = !isReorderMode
                            toastMessage = if (isReorderMode) {
                                "⇄ Susun Tab Header: Tekan ◀ (kiri) atau ▶ (kanan)"
                            } else {
                                "✓ Susunan tab header disimpan"
                            }
                        }
                        .padding(horizontal = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isReorderMode) "✓ SUSUN" else "⇄",
                        color = if (isReorderMode) FavoriteGold else Color.White,
                        fontSize = if (isReorderMode) 9.sp else 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1
                    )
                }

                if (!isSearchTypingMode) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .height(34.dp)
                            .background(
                                color = when {
                                    searchBtnFocused -> FocusChannelBg
                                    searchQuery.isNotBlank() -> SelectedChannelBg
                                    else -> Color(0xCC0A1220)
                                },
                                shape = RoundedCornerShape(10.dp)
                            )
                            .border(
                                width = if (searchBtnFocused) 1.5.dp else 1.dp,
                                color = when {
                                    searchBtnFocused -> FocusChannelBorder
                                    searchQuery.isNotBlank() -> Accent
                                    else -> Color(0x44FFFFFF)
                                },
                                shape = RoundedCornerShape(10.dp)
                            )
                            .focusRequester(searchButtonFocusRequester)
                            .onFocusChanged { searchBtnFocused = it.isFocused }
                            .onPreviewKeyEvent { keyEvent ->
                                if (keyEvent.type == KeyEventType.KeyDown &&
                                    (keyEvent.key == Key.DirectionCenter || keyEvent.key == Key.Enter)
                                ) {
                                    openSearchKeyboard()
                                    true
                                } else {
                                    false
                                }
                            }
                            .focusable()
                            .clickable {
                                openSearchKeyboard()
                            }
                            .padding(horizontal = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "🔍",
                            fontSize = 10.sp,
                            modifier = Modifier.padding(end = 4.dp)
                        )
                        Text(
                            text = searchQuery.ifEmpty { "Cari..." },
                            color = if (searchQuery.isEmpty()) Color(0xFF8B9BB3) else Color.White,
                            fontSize = 10.sp,
                            fontWeight = if (searchQuery.isEmpty()) FontWeight.Normal else FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    if (searchQuery.isNotBlank()) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .background(
                                    color = if (clearSearchFocused) Color(0x66FF8585) else Color(0x990A1220),
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (clearSearchFocused) FocusChannelBorder else Color(0x55FF8585),
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .onFocusChanged { clearSearchFocused = it.isFocused }
                                .focusable()
                                .clickable { searchQuery = "" },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "✕",
                                color = if (clearSearchFocused) Color.White else DangerRed,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .height(34.dp)
                            .background(Color(0xFF10243B), RoundedCornerShape(10.dp))
                            .border(
                                width = 1.5.dp,
                                color = if (searchInputFocused) FocusChannelBorder else Accent,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .padding(horizontal = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "⌨",
                            color = Accent,
                            fontSize = 10.sp,
                            modifier = Modifier.padding(end = 4.dp)
                        )

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) {
                                    searchInputFocusRequester.requestFocus()
                                    keyboardController?.show()
                                },
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (searchQuery.isEmpty()) {
                                Text(
                                    text = "Taip saluran...",
                                    color = Color(0xFF8B9BB3),
                                    fontSize = 10.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            BasicTextField(
                                value = searchQuery,
                                onValueChange = {
                                    searchQuery = it
                                    if (showPlaylistMenu && it.isNotBlank()) {
                                        showPlaylistMenu = false
                                        saveShowPlaylistMenu(context, false)
                                    }
                                },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(
                                    imeAction = ImeAction.Search
                                ),
                                keyboardActions = KeyboardActions(
                                    onSearch = {
                                        isSearchTypingMode = false
                                        keyboardController?.hide()
                                    },
                                    onDone = {
                                        isSearchTypingMode = false
                                        keyboardController?.hide()
                                    }
                                ),
                                textStyle = TextStyle(
                                    color = Color.White,
                                    fontSize = 11.sp
                                ),
                                cursorBrush = SolidColor(Accent),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .focusRequester(searchInputFocusRequester)
                                    .onFocusChanged { state ->
                                        searchInputFocused = state.isFocused
                                        if (state.isFocused && isSearchTypingMode) {
                                            keyboardController?.show()
                                        }
                                    }
                                    .onPreviewKeyEvent { keyEvent ->
                                        if (keyEvent.type == KeyEventType.KeyDown) {
                                            when (keyEvent.key) {
                                                Key.DirectionCenter, Key.Enter -> {
                                                    searchInputFocusRequester.requestFocus()
                                                    keyboardController?.show()
                                                    false
                                                }
                                                Key.Escape, Key.Back -> {
                                                    closeSearchKeyboard(focusSearchButton = true)
                                                    true
                                                }
                                                else -> false
                                            }
                                        } else {
                                            false
                                        }
                                    }
                            )
                        }

                        Box(
                            modifier = Modifier
                                .background(
                                    color = if (doneTypingFocused) Color(0xFF196E58) else Color(0xFF0E4D3E),
                                    shape = RoundedCornerShape(6.dp)
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (doneTypingFocused) FocusChannelBorder else Color(0xFF65E6A5),
                                    shape = RoundedCornerShape(6.dp)
                                )
                                .onFocusChanged { doneTypingFocused = it.isFocused }
                                .focusable()
                                .clickable {
                                    closeSearchKeyboard(focusSearchButton = true)
                                }
                                .padding(horizontal = 5.dp, vertical = 2.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "✓",
                                color = Color(0xFF65E6A5),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }

                val menuStatusLabel = remember(currentChannel, currentOpenedChannelNumber) {
                    val ch = currentChannel ?: return@remember "Tiada siaran"
                    val chNum = currentOpenedChannelNumber
                    if (chNum != null) "CH $chNum ${ch.name}" else ch.name
                }

                Row(
                    modifier = Modifier
                        .widthIn(min = 74.dp, max = 132.dp)
                        .height(34.dp)
                        .background(
                            color = when {
                                errorMessage.isNotBlank() -> Color(0xCC3B1219)
                                currentChannel != null -> Color(0xCC0D283A)
                                else -> Color(0x990A1220)
                            },
                            shape = RoundedCornerShape(10.dp)
                        )
                        .border(
                            width = 1.dp,
                            color = when {
                                errorMessage.isNotBlank() -> DangerRed.copy(alpha = 0.7f)
                                currentChannel != null -> Accent.copy(alpha = 0.65f)
                                else -> Color(0x33FFFFFF)
                            },
                            shape = RoundedCornerShape(10.dp)
                        )
                        .padding(horizontal = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = when {
                            errorMessage.isNotBlank() -> "⚠"
                            currentChannel != null -> "▶"
                            else -> "■"
                        },
                        color = when {
                            errorMessage.isNotBlank() -> DangerRed
                            currentChannel != null -> Color(0xFF65E6A5)
                            else -> Color(0xFF8B9BB3)
                        },
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = menuStatusLabel,
                        color = when {
                            errorMessage.isNotBlank() -> Color(0xFFFFB4B4)
                            currentChannel != null -> Color.White
                            else -> Color(0xFF8B9BB3)
                        },
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .background(
                            color = when {
                                settingFocused -> FocusChannelBg
                                showPlaylistMenu -> SelectedChannelBg
                                else -> Color(0x990A1220)
                            },
                            shape = RoundedCornerShape(10.dp)
                        )
                        .border(
                            width = if (settingFocused) 1.5.dp else 1.dp,
                            color = if (settingFocused) FocusChannelBorder else if (showPlaylistMenu) Accent else Color(0x44FFFFFF),
                            shape = RoundedCornerShape(10.dp)
                        )
                        .onFocusChanged { settingFocused = it.isFocused }
                        .focusable()
                        .clickable {
                            closeSearchKeyboard(focusSearchButton = false)
                            val nextMenu = !showPlaylistMenu
                            showPlaylistMenu = nextMenu
                            saveShowPlaylistMenu(context, nextMenu)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "Urus Folder, Playlist & Tetapan",
                        tint = if (showPlaylistMenu || settingFocused) Accent else Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }

                if (isOverlayDrawer) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .background(
                                color = if (closeDrawerFocused) Color(0x66FF8585) else Color(0x990A1220),
                                shape = RoundedCornerShape(10.dp)
                            )
                            .border(
                                width = 1.dp,
                                color = if (closeDrawerFocused) FocusChannelBorder else Color(0x55FF8585),
                                shape = RoundedCornerShape(10.dp)
                            )
                            .onFocusChanged { closeDrawerFocused = it.isFocused }
                            .focusable()
                            .clickable {
                                closeSearchKeyboard(focusSearchButton = false)
                                showDrawer = false
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "✕",
                            color = if (closeDrawerFocused) Color.White else DangerRed,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }

            if (!showPlaylistMenu) {
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp, bottom = 6.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    syncedHeaderTabs.forEachIndexed { tabIndex, tabKey ->
                        val canMoveLeft = tabIndex > 0
                        val canMoveRight = tabIndex < syncedHeaderTabs.lastIndex

                        when {
                            tabKey == TAB_KEY_FAVORITES -> {
                                item(key = TAB_KEY_FAVORITES) {
                                    val active = showFavorites
                                    var focused by remember { mutableStateOf(false) }

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                                        modifier = Modifier
                                            .background(
                                                color = when {
                                                    focused -> FocusChannelBg
                                                    active -> Color(0xFF42310E)
                                                    else -> Color(0xFF111B2E)
                                                },
                                                shape = RoundedCornerShape(8.dp)
                                            )
                                            .border(
                                                width = if (focused || isReorderMode || active) 1.5.dp else 1.dp,
                                                color = when {
                                                    focused -> FocusChannelBorder
                                                    isReorderMode -> FavoriteGold
                                                    active -> FavoriteGold
                                                    else -> Color(0x33FFFFFF)
                                                },
                                                shape = RoundedCornerShape(8.dp)
                                            )
                                            .onFocusChanged { focused = it.isFocused }
                                            .focusable()
                                            .clickable {
                                                showFavorites = true
                                                saveShowFavorites(context, true)
                                                activeFolderId = null
                                                selectedCategory = "Semua"
                                                saveLastCategory(context, "Semua")
                                            }
                                            .padding(horizontal = 9.dp, vertical = 5.dp)
                                    ) {
                                        if (isReorderMode) {
                                            HeaderTabMoveButton(
                                                symbol = "◀",
                                                enabled = canMoveLeft,
                                                accentColor = FavoriteGold,
                                                onClick = { moveHeaderTab(tabIndex, tabIndex - 1) }
                                            )
                                        }

                                        Text(
                                            text = "★ Fav (${favoriteChannels.size})",
                                            color = if (active) FavoriteGold else Color(0xFFD0DCEB),
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        )

                                        if (isReorderMode) {
                                            HeaderTabMoveButton(
                                                symbol = "▶",
                                                enabled = canMoveRight,
                                                accentColor = FavoriteGold,
                                                onClick = { moveHeaderTab(tabIndex, tabIndex + 1) }
                                            )
                                        }
                                    }
                                }
                            }

                            tabKey.startsWith(TAB_PREFIX_FOLDER) -> {
                                val folderId = tabKey.removePrefix(TAB_PREFIX_FOLDER)
                                val folder = folders.firstOrNull { it.id == folderId }
                                if (folder != null) {
                                    val isBrokenFolder = folder.id == BROKEN_FOLDER_ID
                                    val folderPlaylists = playlists.filter { it.folderId == folder.id }
                                    val savedChCount = folderChannels[folder.id]?.size ?: 0
                                    val isFolderSelected = !showFavorites && activeFolderId == folder.id
                                    val isExpanded = folder.id in expandedFolderIds
                                    val hasActiveChild = !showFavorites &&
                                        activeFolderId == null &&
                                        activePlaylist.folderId == folder.id

                                    item(key = tabKey) {
                                        var focused by remember(folder.id) { mutableStateOf(false) }

                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                                            modifier = Modifier
                                                .background(
                                                    color = when {
                                                        focused -> FocusChannelBg
                                                        isBrokenFolder && isFolderSelected -> Color(0xFF4D1922)
                                                        isBrokenFolder && savedChCount > 0 -> Color(0xFF2D141B)
                                                        isFolderSelected -> Color(0xFF392363)
                                                        hasActiveChild -> Color(0xFF2B1E4A)
                                                        isExpanded -> Color(0xFF1D1A36)
                                                        else -> Color(0xFF111B2E)
                                                    },
                                                    shape = RoundedCornerShape(8.dp)
                                                )
                                                .border(
                                                    width = if (focused || isReorderMode || isFolderSelected) 1.5.dp else 1.dp,
                                                    color = when {
                                                        focused -> FocusChannelBorder
                                                        isReorderMode -> FolderPurple
                                                        isBrokenFolder -> if (isFolderSelected || savedChCount > 0) DangerRed else DangerRed.copy(alpha = 0.45f)
                                                        isFolderSelected || hasActiveChild || isExpanded -> FolderPurple
                                                        else -> Color(0x33FFFFFF)
                                                    },
                                                    shape = RoundedCornerShape(8.dp)
                                                )
                                                .onFocusChanged { focused = it.isFocused }
                                                .focusable()
                                                .clickable {
                                                    if (isFolderSelected) {
                                                        expandedFolderIds = if (isExpanded) {
                                                            expandedFolderIds - folder.id
                                                        } else {
                                                            expandedFolderIds + folder.id
                                                        }
                                                    } else {
                                                        openFolderChannels(folder)
                                                    }
                                                }
                                                .padding(horizontal = 9.dp, vertical = 5.dp)
                                        ) {
                                            if (isReorderMode) {
                                                HeaderTabMoveButton(
                                                    symbol = "◀",
                                                    enabled = canMoveLeft,
                                                    accentColor = FolderPurple,
                                                    onClick = { moveHeaderTab(tabIndex, tabIndex - 1) }
                                                )
                                            }

                                            val displayFolderName = if (isBrokenFolder) "Faulty" else folder.name
                                            val countLabel = if (!isBrokenFolder && folderPlaylists.isNotEmpty()) {
                                                " ($savedChCount • ${folderPlaylists.size}P)"
                                            } else {
                                                " ($savedChCount)"
                                            }
                                            val tabText = if (isBrokenFolder) {
                                                "⚠ $displayFolderName$countLabel"
                                            } else {
                                                "${if (isFolderSelected || isExpanded) "📂" else "📁"} $displayFolderName$countLabel"
                                            }
                                            Text(
                                                text = tabText,
                                                color = when {
                                                    isBrokenFolder -> DangerRed
                                                    isFolderSelected || hasActiveChild || isExpanded -> FolderPurple
                                                    else -> Color(0xFFD0DCEB)
                                                },
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold
                                            )

                                            if (isReorderMode) {
                                                HeaderTabMoveButton(
                                                    symbol = "▶",
                                                    enabled = canMoveRight,
                                                    accentColor = FolderPurple,
                                                    onClick = { moveHeaderTab(tabIndex, tabIndex + 1) }
                                                )
                                            }
                                        }
                                    }

                                    if (isExpanded && folderPlaylists.isNotEmpty()) {
                                        items(folderPlaylists, key = { "folder_pl_${it.id}" }) { source ->
                                            val active = !showFavorites &&
                                                activeFolderId == null &&
                                                activePlaylist.id == source.id
                                            val compactPlaylistName = if (source.isMain) "Main" else source.name
                                            var focused by remember(source.id) { mutableStateOf(false) }

                                            Box(
                                                modifier = Modifier
                                                    .background(
                                                        color = when {
                                                            focused -> FocusChannelBg
                                                            active -> Color(0xFF0E4D3E)
                                                            else -> Color(0xFF191D33)
                                                        },
                                                        shape = RoundedCornerShape(8.dp)
                                                    )
                                                    .border(
                                                        width = if (focused) 1.5.dp else 1.dp,
                                                        color = when {
                                                            focused -> FocusChannelBorder
                                                            active -> Color(0xFF65E6A5)
                                                            else -> FolderPurple.copy(alpha = 0.45f)
                                                        },
                                                        shape = RoundedCornerShape(8.dp)
                                                    )
                                                    .onFocusChanged { focused = it.isFocused }
                                                    .focusable()
                                                    .clickable {
                                                        if (!active) {
                                                            selectPlaylist(source)
                                                        }
                                                    }
                                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                                            ) {
                                                Text(
                                                    text = "↳ $compactPlaylistName",
                                                    color = if (active) Color(0xFF65E6A5) else Color(0xFFD0DCEB),
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            tabKey.startsWith(TAB_PREFIX_PLAYLIST) -> {
                                val playlistId = tabKey.removePrefix(TAB_PREFIX_PLAYLIST)
                                val source = ungroupedPlaylists.firstOrNull { it.id == playlistId }
                                if (source != null) {
                                    item(key = tabKey) {
                                        val active = !showFavorites &&
                                            activeFolderId == null &&
                                            activePlaylist.id == source.id
                                        val compactPlaylistName = if (source.isMain) "Main" else source.name
                                        var focused by remember(source.id) { mutableStateOf(false) }

                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                                            modifier = Modifier
                                                .background(
                                                    color = when {
                                                        focused -> FocusChannelBg
                                                        active -> Color(0xFF0E4D3E)
                                                        else -> Color(0xFF111B2E)
                                                    },
                                                    shape = RoundedCornerShape(8.dp)
                                                )
                                                .border(
                                                    width = if (focused || isReorderMode || active) 1.5.dp else 1.dp,
                                                    color = when {
                                                        focused -> FocusChannelBorder
                                                        isReorderMode -> Color(0xFF65E6A5)
                                                        active -> Color(0xFF65E6A5)
                                                        else -> Color(0x33FFFFFF)
                                                    },
                                                    shape = RoundedCornerShape(8.dp)
                                                )
                                                .onFocusChanged { focused = it.isFocused }
                                                .focusable()
                                                .clickable {
                                                    if (showFavorites || activeFolderId != null) {
                                                        showFavorites = false
                                                        saveShowFavorites(context, false)
                                                        activeFolderId = null
                                                        selectedCategory = "Semua"
                                                        saveLastCategory(context, "Semua")
                                                        if (activePlaylist.id != source.id) {
                                                            selectPlaylist(source)
                                                        }
                                                    } else if (!active) {
                                                        selectPlaylist(source)
                                                    }
                                                }
                                                .padding(horizontal = 9.dp, vertical = 5.dp)
                                        ) {
                                            if (isReorderMode) {
                                                HeaderTabMoveButton(
                                                    symbol = "◀",
                                                    enabled = canMoveLeft,
                                                    accentColor = Color(0xFF65E6A5),
                                                    onClick = { moveHeaderTab(tabIndex, tabIndex - 1) }
                                                )
                                            }

                                            Text(
                                                text = "☷ $compactPlaylistName",
                                                color = if (active) Color(0xFF65E6A5) else Color(0xFFD0DCEB),
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold
                                            )

                                            if (isReorderMode) {
                                                HeaderTabMoveButton(
                                                    symbol = "▶",
                                                    enabled = canMoveRight,
                                                    accentColor = Color(0xFF65E6A5),
                                                    onClick = { moveHeaderTab(tabIndex, tabIndex + 1) }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (isLoadingEpg || activeEpgChannelCount > 0) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 2.dp)
                            .background(Color(0xFF0F2238), RoundedCornerShape(8.dp))
                            .border(1.dp, Accent.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (isLoadingEpg) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(11.dp),
                                color = Accent,
                                strokeWidth = 2.dp
                            )
                            Text(
                                text = "Memuatkan panduan EPG...",
                                color = Accent,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        } else {
                            Text(
                                text = "📅 EPG Aktif: $activeEpgChannelCount entri saluran XMLTV",
                                color = Color(0xFF65E6A5),
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                if (isScanningBroken) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 3.dp)
                            .background(Color(0xFF12233B), RoundedCornerShape(8.dp))
                            .border(1.dp, Accent.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(12.dp),
                            color = Accent,
                            strokeWidth = 2.dp
                        )
                        Text(
                            text = "Mengimbas saluran Faulty...",
                            color = Accent,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                if (activeFolderId == BROKEN_FOLDER_ID) {
                    val brokenCount = folderChannels[BROKEN_FOLDER_ID]?.size ?: 0
                    var scanBtnFocused by remember { mutableStateOf(false) }
                    var autoDelFocused by remember { mutableStateOf(false) }
                    var deleteAllFocused by remember { mutableStateOf(false) }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                            .background(Color(0xFF2B131A), RoundedCornerShape(10.dp))
                            .border(1.dp, DangerRed.copy(alpha = 0.65f), RoundedCornerShape(10.dp))
                            .padding(horizontal = 9.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "$BROKEN_FOLDER_NAME ($brokenCount)",
                                color = DangerRed,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (autoDeleteBroken) {
                                    "Auto-padam Faulty aktif"
                                } else {
                                    "Imbas, padam 1 (✕) atau padam semua"
                                },
                                color = Color(0xFFD0DCEB),
                                fontSize = 8.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Box(
                            modifier = Modifier
                                .background(
                                    color = if (scanBtnFocused) FocusChannelBg else Color(0xFF6B1D2B),
                                    shape = RoundedCornerShape(7.dp)
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (scanBtnFocused) FocusChannelBorder else DangerRed,
                                    shape = RoundedCornerShape(7.dp)
                                )
                                .onFocusChanged { scanBtnFocused = it.isFocused }
                                .focusable()
                                .clickable {
                                    triggerAutoScanBrokenChannels(
                                        sourceChannels = channels,
                                        notifyUser = true,
                                        playlistId = activePlaylist.id,
                                        autoOnly = false
                                    )
                                }
                                .padding(horizontal = 7.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "⚠ IMBAS",
                                color = Color.White,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }

                        Box(
                            modifier = Modifier
                                .background(
                                    color = when {
                                        autoDelFocused -> FocusChannelBg
                                        autoDeleteBroken -> Color(0xFF7A1C24)
                                        else -> Color(0xFF152942)
                                    },
                                    shape = RoundedCornerShape(7.dp)
                                )
                                .border(
                                    width = 1.dp,
                                    color = when {
                                        autoDelFocused -> FocusChannelBorder
                                        autoDeleteBroken -> DangerRed
                                        else -> Color(0x55FFFFFF)
                                    },
                                    shape = RoundedCornerShape(7.dp)
                                )
                                .onFocusChanged { autoDelFocused = it.isFocused }
                                .focusable()
                                .clickable { toggleAutoDeleteBroken() }
                                .padding(horizontal = 7.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = if (autoDeleteBroken) "AUTO DEL: ON" else "AUTO DEL: OFF",
                                color = if (autoDeleteBroken || autoDelFocused) Color.White else Color(0xFFD0DCEB),
                                fontSize = 8.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }

                        if (brokenCount > 0) {
                            Box(
                                modifier = Modifier
                                    .background(
                                        color = if (deleteAllFocused) Color(0xFF8C1D2A) else Color(0xFF59141E),
                                        shape = RoundedCornerShape(7.dp)
                                    )
                                    .border(
                                        width = 1.dp,
                                        color = if (deleteAllFocused) FocusChannelBorder else DangerRed,
                                        shape = RoundedCornerShape(7.dp)
                                    )
                                    .onFocusChanged { deleteAllFocused = it.isFocused }
                                    .focusable()
                                    .clickable {
                                        showDeleteAllBrokenDialog = true
                                    }
                                    .padding(horizontal = 6.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "🗑 ALL",
                                    color = Color.White,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                }

                if (isReorderMode) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                            .background(Color(0xFF2B210B), RoundedCornerShape(10.dp))
                            .border(1.dp, FavoriteGold.copy(alpha = 0.65f), RoundedCornerShape(10.dp))
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "⇄ Susun Tab Header: Tekan ◀ (kiri) atau ▶ (kanan)",
                            color = FavoriteGold,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "✓ Selesai",
                            color = Color(0xFF65E6A5),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier
                                .clickable {
                                    isReorderMode = false
                                    toastMessage = "✓ Susunan tab header disimpan"
                                }
                                .padding(start = 8.dp)
                        )
                    }
                }

                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(categories) { cat ->
                        val active = selectedCategory == cat
                        var focused by remember(cat) { mutableStateOf(false) }

                        Box(
                            modifier = Modifier
                                .background(
                                    color = when {
                                        focused -> FocusChannelBg
                                        active -> SelectedChannelBg
                                        else -> CardBg
                                    },
                                    shape = RoundedCornerShape(20.dp)
                                )
                                .border(
                                    width = if (focused) 1.5.dp else 1.dp,
                                    color = if (focused) FocusChannelBorder else if (active) Accent else Color(0x33FFFFFF),
                                    shape = RoundedCornerShape(20.dp)
                                )
                                .onFocusChanged { focused = it.isFocused }
                                .focusable()
                                .clickable {
                                    selectedCategory = cat
                                    saveLastCategory(context, cat)
                                }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = cat,
                                color = if (active) Accent else Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))

                LazyColumn(
                    state = channelListState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .focusGroup()
                        .pointerInput(channelListState) {
                            awaitPointerEventScope {
                                while (true) {
                                    val event = awaitPointerEvent(PointerEventPass.Final)
                                    if (event.type == PointerEventType.Scroll) {
                                        val change = event.changes.firstOrNull()
                                        if (change != null && !change.isConsumed) {
                                            val deltaY = change.scrollDelta.y
                                            if (deltaY != 0f) {
                                                channelListState.dispatchRawDelta(deltaY * 72f)
                                                change.consume()
                                            }
                                        }
                                    }
                                }
                            }
                        },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    if (filteredChannels.isEmpty()) {
                        item(key = "empty_channels") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 28.dp, horizontal = 16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = when {
                                        showFavorites && favoriteChannels.isEmpty() ->
                                            "Tiada saluran dalam Fav lagi.\nTekan butang + Add to pada mana-mana saluran untuk simpan."
                                        activeFolderId == BROKEN_FOLDER_ID ->
                                            "Tiada saluran Faulty dikesan buat masa ini.\nTekan butang IMBAS di atas atau saluran yang gagal akan masuk ke sini."
                                        activeFolderId != null && activeChannelList.isEmpty() ->
                                            "Folder ini belum mempunyai saluran.\nTekan butang + Add to pada mana-mana saluran untuk masukkan ke folder ini."
                                        else ->
                                            "Tiada saluran ditemui."
                                    },
                                    color = Color(0xFF8B9BB3),
                                    fontSize = 11.sp,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }

                    itemsIndexed(
                        items = filteredChannels,
                        key = { idx, ch ->
                            val baseKey = channelDeleteKey(ch)
                            val dupCount = filteredChannels.take(idx).count {
                                channelDeleteKey(it) == baseKey
                            }
                            "$baseKey#$dupCount"
                        }
                    ) { idx, channel ->
                        val selected = currentChannel?.name == channel.name
                        val displayNumber = if (channel.channelNumber != null && channel.channelNumber > 0) {
                            channel.channelNumber
                        } else {
                            idx + 1
                        }
                        val addedDestinations = remember(
                            channel,
                            mainSavedChannels,
                            favoriteChannels,
                            folderChannels,
                            folders,
                            channels,
                            activePlaylist
                        ) {
                            getAddedDestinationsForChannel(channel)
                        }
                        val sideStatusText = addedDestinations.joinToString(", ")
                        val hasAddedDestinations = addedDestinations.isNotEmpty()
                        val channelError = channelErrors[channelDeleteKey(channel)]
                            ?: if (activeFolderId == BROKEN_FOLDER_ID) "FAULTY" else null
                        val currentProg = remember(channel, epgByChannel, nowMillis) {
                            findCurrentProgramme(channel, epgByChannel, nowMillis)
                        }
                        var focused by remember(channel.name, channel.url) {
                            mutableStateOf(false)
                        }
                        var addToFocused by remember(channel.name, channel.url) {
                            mutableStateOf(false)
                        }
                        var delFocused by remember(channel.name, channel.url) {
                            mutableStateOf(false)
                        }

                        val rowFocusModifier = Modifier
                            .then(
                                if (idx == targetFocusIndex) {
                                    Modifier.focusRequester(activeChannelFocusRequester)
                                } else {
                                    Modifier
                                }
                            )
                            .then(
                                if (idx == pendingPostDeleteFocusIndex) {
                                    Modifier.focusRequester(postDeleteFocusRequester)
                                } else {
                                    Modifier
                                }
                            )

                        val actionButtonDpadScrollModifier = Modifier.onPreviewKeyEvent { keyEvent ->
                            if (keyEvent.type == KeyEventType.KeyDown) {
                                when (keyEvent.key) {
                                    Key.DirectionDown -> {
                                        if (idx < filteredChannels.lastIndex) {
                                            val lastVisible = channelListState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: idx
                                            if (idx + 1 >= lastVisible) {
                                                scope.launch {
                                                    channelListState.scrollToItem((idx + 1).coerceAtMost(filteredChannels.lastIndex))
                                                }
                                            }
                                        }
                                        false
                                    }
                                    Key.DirectionUp -> {
                                        if (idx > 0) {
                                            val firstVisible = channelListState.firstVisibleItemIndex
                                            if (idx - 1 <= firstVisible) {
                                                scope.launch {
                                                    channelListState.scrollToItem((idx - 1).coerceAtLeast(0))
                                                }
                                            }
                                        }
                                        false
                                    }
                                    else -> false
                                }
                            } else {
                                false
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    when {
                                        focused -> FocusChannelBg
                                        selected -> SelectedChannelBg
                                        channelError != null -> Color(0xAA24141C)
                                        else -> Color(0xAA151F32)
                                    },
                                    RoundedCornerShape(12.dp)
                                )
                                .border(
                                    width = if (focused || selected) 1.5.dp else 0.5.dp,
                                    color = when {
                                        focused -> FocusChannelBorder
                                        selected -> SelectedChannelBorder
                                        channelError != null -> DangerRed.copy(alpha = 0.5f)
                                        else -> Color(0x22FFFFFF)
                                    },
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .padding(horizontal = 7.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = rowFocusModifier
                                    .weight(1f)
                                    .onFocusChanged { focused = it.isFocused }
                                    .focusable()
                                    .clickable {
                                        playChannel(channel, closeDrawerAfter = false)
                                    }
                                    .padding(vertical = 2.dp, horizontal = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .widthIn(min = 24.dp)
                                        .background(
                                            color = if (selected || focused) Accent.copy(alpha = 0.25f) else Color(0xFF0E1726),
                                            shape = RoundedCornerShape(6.dp)
                                        )
                                        .border(
                                            width = 0.8.dp,
                                            color = if (selected || focused) Accent else Color(0x33FFFFFF),
                                            shape = RoundedCornerShape(6.dp)
                                        )
                                        .padding(horizontal = 4.dp, vertical = 3.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = displayNumber.toString(),
                                        color = if (selected || focused) Accent else Color(0xFFD0DCEB),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1
                                    )
                                }

                                Spacer(Modifier.width(7.dp))

                                ChannelLogo(channel, 36.dp)

                                Spacer(Modifier.width(8.dp))

                                Column(Modifier.weight(1f)) {
                                    Text(
                                        channel.name,
                                        color = Color.White,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (currentProg != null) {
                                        Text(
                                            text = "EPG: ${currentProg.title}",
                                            color = Accent.copy(alpha = 0.92f),
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Medium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Text(
                                        text = when {
                                            channelError != null -> "● ERROR ($channelError)"
                                            channel.drmType.isNotBlank() -> "● DRM"
                                            channel.url.isNotBlank() -> "● LIVE"
                                            else -> "● WEB"
                                        },
                                        color = when {
                                            channelError != null -> DangerRed
                                            channel.drmType.isNotBlank() -> FavoriteGold
                                            channel.url.isNotBlank() -> Color(0xFF65E6A5)
                                            else -> Color(0xFF91A4C0)
                                        },
                                        fontSize = 9.sp,
                                        fontWeight = if (channelError != null) FontWeight.Bold else FontWeight.Normal
                                    )
                                }

                                if (selected) {
                                    Text("▶", color = Accent, fontSize = 11.sp)
                                    Spacer(Modifier.width(4.dp))
                                }
                            }

                            Spacer(Modifier.width(4.dp))

                            if (hasAddedDestinations) {
                                Text(
                                    text = sideStatusText,
                                    color = Color(0xFF65E6A5),
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier
                                        .widthIn(max = 68.dp)
                                        .padding(end = 4.dp)
                                )
                            }

                            Box(
                                modifier = actionButtonDpadScrollModifier
                                    .widthIn(max = 76.dp)
                                    .background(
                                        color = when {
                                            addToFocused -> FocusChannelBg
                                            hasAddedDestinations -> SelectedChannelBg
                                            else -> Color(0x441E2E47)
                                        },
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .border(
                                        width = if (addToFocused) 1.5.dp else 1.dp,
                                        color = when {
                                            addToFocused -> FocusChannelBorder
                                            hasAddedDestinations -> Color(0xFF65E6A5).copy(alpha = 0.75f)
                                            else -> Accent.copy(alpha = 0.45f)
                                        },
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .onFocusChanged { addToFocused = it.isFocused }
                                    .focusable()
                                    .clickable {
                                        showQuickFolderField = false
                                        quickFolderInput = ""
                                        channelToAddTo = channel
                                    }
                                    .padding(horizontal = 7.dp, vertical = 5.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "+ Add to",
                                    color = if (addToFocused) Color.White else Accent,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Spacer(Modifier.width(5.dp))

                            Box(
                                modifier = actionButtonDpadScrollModifier
                                    .background(
                                        color = if (delFocused)
                                            Color(0x66FF8585)
                                        else
                                            Color(0xFF331820),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .border(
                                        width = 1.dp,
                                        color = if (delFocused)
                                            FocusChannelBorder
                                        else
                                            Color(0x44FF8585),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .onFocusChanged { delFocused = it.isFocused }
                                    .focusable()
                                    .clickable {
                                        channelToDeleteIndex = idx
                                        channelToDelete = channel
                                    }
                                    .padding(horizontal = 7.dp, vertical = 5.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "✕",
                                    color = DangerRed,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp)
                        .pointerInput(settingsScrollState) {
                            awaitPointerEventScope {
                                while (true) {
                                    val event = awaitPointerEvent(PointerEventPass.Final)
                                    if (event.type == PointerEventType.Scroll) {
                                        val change = event.changes.firstOrNull()
                                        if (change != null && !change.isConsumed) {
                                            val deltaY = change.scrollDelta.y
                                            if (deltaY != 0f) {
                                                settingsScrollState.dispatchRawDelta(deltaY * 72f)
                                                change.consume()
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        .verticalScroll(settingsScrollState),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val userFolders = folders.filterNot { it.id == BROKEN_FOLDER_ID }
                    if (userFolders.isNotEmpty()) {
                        Text(
                            "FOLDER (${userFolders.size})",
                            color = FolderPurple,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(top = 2.dp)
                        )

                        userFolders.forEach { folder ->
                            val folderPlaylists = playlists.filter { it.folderId == folder.id }
                            val savedChCount = folderChannels[folder.id]?.size ?: 0
                            val isExpanded = folder.id in expandedFolderIds
                            var fExportFocused by remember(folder.id) { mutableStateOf(false) }
                            var fEditFocused by remember(folder.id) { mutableStateOf(false) }
                            var fDelFocused by remember(folder.id) { mutableStateOf(false) }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .settingNavHighlight(
                                        scrollState = settingsScrollState,
                                        coroutineScope = scope,
                                        idleBg = Color(0xFF1B1836),
                                        idleBorder = FolderPurple.copy(alpha = 0.5f),
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .clickable {
                                        expandedFolderIds = if (isExpanded) {
                                            expandedFolderIds - folder.id
                                        } else {
                                            expandedFolderIds + folder.id
                                        }
                                    }
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (isExpanded) "📂" else "📁",
                                    fontSize = 15.sp,
                                    modifier = Modifier.padding(end = 8.dp)
                                )

                                Column(Modifier.weight(1f)) {
                                    Text(
                                        folder.name,
                                        color = Color.White,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        "$savedChCount saluran • ${folderPlaylists.size} playlist",
                                        color = FolderPurple,
                                        fontSize = 9.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .background(
                                            if (fExportFocused) FocusChannelBg else Color(0x33B794F6),
                                            RoundedCornerShape(6.dp)
                                        )
                                        .border(
                                            if (fExportFocused) 1.5.dp else 1.dp,
                                            if (fExportFocused) FocusChannelBorder else FolderPurple.copy(alpha = 0.5f),
                                            RoundedCornerShape(6.dp)
                                        )
                                        .onFocusChanged { fExportFocused = it.isFocused }
                                        .focusable()
                                        .clickable { exportFolderChannels(folder) }
                                        .padding(horizontal = 7.dp, vertical = 4.dp)
                                ) {
                                    Text("⇩", color = FolderPurple, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }

                                Spacer(Modifier.width(6.dp))

                                Box(
                                    modifier = Modifier
                                        .background(
                                            if (fEditFocused) FocusChannelBg else Color(0xFF1E2E47),
                                            RoundedCornerShape(6.dp)
                                        )
                                        .border(
                                            if (fEditFocused) 1.5.dp else 1.dp,
                                            if (fEditFocused) FocusChannelBorder else Color(0x4419C8F5),
                                            RoundedCornerShape(6.dp)
                                        )
                                        .onFocusChanged { fEditFocused = it.isFocused }
                                        .focusable()
                                        .clickable {
                                            editFolderName = folder.name
                                            editFolderMessage = ""
                                            editingFolder = folder
                                        }
                                        .padding(horizontal = 7.dp, vertical = 4.dp)
                                ) {
                                    Text("✎", color = Accent, fontSize = 12.sp)
                                }

                                Spacer(Modifier.width(6.dp))

                                Box(
                                    modifier = Modifier
                                        .background(
                                            if (fDelFocused) Color(0x66FF8585) else Color(0xFF331820),
                                            RoundedCornerShape(6.dp)
                                        )
                                        .border(
                                            if (fDelFocused) 1.5.dp else 1.dp,
                                            if (fDelFocused) FocusChannelBorder else Color(0x44FF8585),
                                            RoundedCornerShape(6.dp)
                                        )
                                        .onFocusChanged { fDelFocused = it.isFocused }
                                        .focusable()
                                        .clickable { deleteFolder(folder) }
                                        .padding(horizontal = 7.dp, vertical = 4.dp)
                                ) {
                                    Text("✕", color = DangerRed, fontSize = 12.sp)
                                }
                            }

                            if (isExpanded) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 12.dp)
                                        .settingNavHighlight(
                                            scrollState = settingsScrollState,
                                            coroutineScope = scope,
                                            idleBg = Color(0xFF281F4D),
                                            idleBorder = FolderPurple.copy(alpha = 0.6f),
                                            shape = RoundedCornerShape(10.dp)
                                        )
                                        .clickable { openFolderChannels(folder) }
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        "📺 Buka Saluran Folder ($savedChCount)",
                                        color = FolderPurple,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        "→",
                                        color = FolderPurple,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                if (folderPlaylists.isNotEmpty()) {
                                    folderPlaylists.forEach { source ->
                                        PlaylistManageCard(
                                            source = source,
                                            scrollState = settingsScrollState,
                                            insideFolder = true
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (ungroupedPlaylists.isNotEmpty()) {
                        if (userFolders.isNotEmpty()) {
                            Text(
                                "PLAYLIST UMUM (${ungroupedPlaylists.size})",
                                color = Color(0xFF91A4C0),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }

                        ungroupedPlaylists.forEach { source ->
                            PlaylistManageCard(
                                source = source,
                                scrollState = settingsScrollState,
                                insideFolder = false
                            )
                        }
                    }

                    Spacer(Modifier.height(4.dp))

                    val actionButtons = listOf(
                        Triple("📁 + BUAT FOLDER BARU", Color(0xFF4A3285)) {
                            folderMessage = ""
                            newFolderName = ""
                            showCreateFolderDialog = true
                        },
                        Triple("+ TAMBAH URL / DRIVE M3U", Color(0xFF087B59)) {
                            playlistMessage = ""
                            newPlaylistName = ""
                            newPlaylistUrl = ""
                            newPlaylistEpgUrl = ""
                            newPlaylistFolderId = ""
                            showAddDialog = true
                        },
                        Triple("↑ UPLOAD FAIL M3U", Color(0xFF17617D)) {
                            filePickerLauncher.launch(arrayOf("*/*"))
                        },
                        Triple("↓ EXPORT PLAYLIST / FAV", Color(0xFF2B4C7E)) {
                            selectedExportKeys = emptySet()
                            showExportDialog = true
                        },
                        Triple("⏻ KELUAR APLIKASI (EXIT)", Color(0xFF7A1C24)) {
                            showExitDialog = true
                        }
                    )

                    actionButtons.forEach { (btnLabel, btnColor, btnAction) ->
                        var btnFocused by remember(btnLabel) { mutableStateOf(false) }
                        var btnY by remember(btnLabel) { mutableFloatStateOf(0f) }

                        Button(
                            onClick = btnAction,
                            modifier = Modifier
                                .fillMaxWidth()
                                .onGloballyPositioned { coords ->
                                    btnY = coords.positionInParent().y
                                }
                                .onFocusChanged { state ->
                                    btnFocused = state.isFocused
                                    if (state.isFocused) {
                                        scope.launch {
                                            settingsScrollState.animateScrollTo(
                                                (btnY - 90f).toInt().coerceAtLeast(0)
                                            )
                                        }
                                    }
                                }
                                .border(
                                    width = if (btnFocused) 2.dp else 0.dp,
                                    color = if (btnFocused) FocusChannelBorder else Color.Transparent,
                                    shape = RoundedCornerShape(10.dp)
                                ),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (btnFocused) FocusChannelBg else btnColor
                            ),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = btnLabel,
                                fontSize = 11.sp,
                                fontWeight = if (btnFocused) FontWeight.ExtraBold else FontWeight.Bold
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                }
            }
        }
    }

    MaterialTheme {
        val fieldColors = darkInputColors()

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(DarkBg)
                .onPreviewKeyEvent { event ->
                    if (event.type == KeyEventType.KeyDown && !hasModalOpen && !isSearchTypingMode) {
                        val digit = extractDigitFromComposeKey(event.key)
                        if (digit != null) {
                            handleRemoteDigitPress(digit)
                            return@onPreviewKeyEvent true
                        }
                        if (numberDialBuffer.isNotBlank() &&
                            (event.key == Key.Enter || event.key == Key.DirectionCenter)
                        ) {
                            executeNumberDial()
                            return@onPreviewKeyEvent true
                        }
                    }
                    false
                }
        ) {
            val isPortrait = maxHeight > maxWidth

            LaunchedEffect(isPortrait) {
                if (!isPortrait) {
                    showOverlayControls = true
                }
            }

            BackHandler(enabled = true) {
                when {
                    isSearchTypingMode -> {
                        isSearchTypingMode = false
                        keyboardController?.hide()
                    }
                    showBrokenFolderOptionsDialog -> showBrokenFolderOptionsDialog = false
                    showDeleteAllBrokenDialog -> showDeleteAllBrokenDialog = false
                    showExitDialog -> showExitDialog = false
                    isReorderMode -> isReorderMode = false
                    channelToAddTo != null -> channelToAddTo = null
                    showCreateFolderDialog -> showCreateFolderDialog = false
                    editingFolder != null -> editingFolder = null
                    showExportDialog -> {
                        selectedExportKeys = emptySet()
                        showExportDialog = false
                    }
                    channelToDelete != null -> cancelDeleteChannel()
                    showAddDialog -> showAddDialog = false
                    editingPlaylist != null -> editingPlaylist = null
                    showSubtitleDialog -> showSubtitleDialog = false
                    showAudioDialog -> showAudioDialog = false
                    webFullscreen -> mainActivity?.hideWebCustomView()
                    isFullscreen -> toggleFullscreen(false)
                    !isPortrait && showDrawer -> showDrawer = false
                    isPortrait && showPlaylistMenu -> {
                        showPlaylistMenu = false
                        saveShowPlaylistMenu(context, false)
                    }
                    webPageUrl.isNotBlank() && webViewRef?.canGoBack() == true ->
                        webViewRef?.goBack()
                    else -> showExitDialog = true
                }
            }

            if (isPortrait && !isFullscreen) {
                Column(
                    Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                    ) {
                        VideoPlayerSurface(
                            modifier = Modifier.fillMaxSize(),
                            blockPlayerFocus = hasModalOpen
                        )

                        if (currentChannel != null && currentOpenedChannelNumber != null) {
                            ChannelOpenBadge(
                                channelNumber = currentOpenedChannelNumber,
                                channelName = currentChannel?.name.orEmpty(),
                                visible = showChannelNumberOnOpen,
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(10.dp)
                            )
                        }

                        Row(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (currentChannel != null) {
                                OverlayIconButton("CC") {
                                    refreshSubtitleTracks(exoPlayer.currentTracks)
                                    subtitleMessage = if (webPageUrl.isNotBlank())
                                        "Sari kata WebView dikawal laman web." else ""
                                    showSubtitleDialog = true
                                }
                                OverlayIconButton(
                                    label = "🔊",
                                    active = availableAudioTracks.size > 1
                                ) {
                                    openAudioOptionDialog()
                                }
                                OverlayIconButton("⛶") {
                                    toggleFullscreen(true)
                                }
                            }
                            OverlayIconButton("⏻ EXIT", accentColor = DangerRed) {
                                showExitDialog = true
                            }
                        }
                    }

                    ChannelAndPlaylistPanel(
                        isOverlayDrawer = false,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    )
                }
            } else {
                val drawerWidth = 345.dp
                val videoStartInset = if (showDrawer) drawerWidth else 0.dp

                Box(Modifier.fillMaxSize()) {
                    VideoPlayerSurface(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(start = videoStartInset),
                        blockPlayerFocus = showDrawer || hasModalOpen
                    )

                    if (currentChannel != null && currentOpenedChannelNumber != null) {
                        ChannelOpenBadge(
                            channelNumber = currentOpenedChannelNumber,
                            channelName = currentChannel?.name.orEmpty(),
                            visible = showChannelNumberOnOpen,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(start = videoStartInset)
                                .statusBarsPadding()
                                .padding(12.dp)
                        )
                    }

                    AnimatedVisibility(
                        visible = showOverlayControls || showDrawer || currentChannel == null || showChannelNumberOnOpen,
                        enter = fadeIn(),
                        exit = fadeOut(),
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .fillMaxWidth()
                            .padding(start = videoStartInset)
                            .statusBarsPadding()
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (!showDrawer) {
                                    OverlayIconButton("☰ SALURAN") {
                                        showDrawer = true
                                    }
                                }

                                if (currentChannel != null && !showDrawer && !showChannelNumberOnOpen) {
                                    Column(
                                        modifier = Modifier
                                            .background(Color(0x990A1220), RoundedCornerShape(10.dp))
                                            .border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(10.dp))
                                            .padding(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Text(
                                            currentChannel!!.name,
                                            color = Color.White,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        if (currentPlayingProgramme != null) {
                                            Text(
                                                "EPG: ${currentPlayingProgramme.title}",
                                                color = Accent.copy(alpha = 0.92f),
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Medium,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Text(
                                            currentChannel!!.category,
                                            color = Accent,
                                            fontSize = 10.sp
                                        )
                                    }
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (currentChannel != null) {
                                    OverlayIconButton("CC") {
                                        refreshSubtitleTracks(exoPlayer.currentTracks)
                                        subtitleMessage = if (webPageUrl.isNotBlank())
                                            "Sari kata WebView dikawal laman web." else ""
                                        showSubtitleDialog = true
                                    }
                                    OverlayIconButton(
                                        label = "🔊",
                                        active = availableAudioTracks.size > 1
                                    ) {
                                        openAudioOptionDialog()
                                    }
                                }
                                if (isFullscreen) {
                                    OverlayIconButton("⛶ KELUAR") {
                                        toggleFullscreen(false)
                                    }
                                } else {
                                    OverlayIconButton("⛶") {
                                        toggleFullscreen(true)
                                    }
                                }
                                OverlayIconButton("⏻ EXIT", accentColor = DangerRed) {
                                    showExitDialog = true
                                }
                            }
                        }
                    }

                    AnimatedVisibility(
                        visible = showDrawer && !isFullscreen,
                        enter = slideInHorizontally { -it },
                        exit = slideOutHorizontally { -it },
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .width(drawerWidth)
                            .fillMaxHeight()
                            .statusBarsPadding()
                            .navigationBarsPadding()
                    ) {
                        ChannelAndPlaylistPanel(
                            isOverlayDrawer = true,
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color(0xF50B1221))
                                .border(
                                    width = 1.dp,
                                    color = Color(0x33FFFFFF),
                                    shape = RoundedCornerShape(topEnd = 16.dp, bottomEnd = 16.dp)
                                )
                        )
                    }
                }
            }

            if (numberDialBuffer.isNotBlank()) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .statusBarsPadding()
                        .padding(top = 18.dp)
                        .background(Color(0xEE0B182C), RoundedCornerShape(14.dp))
                        .border(1.5.dp, Accent, RoundedCornerShape(14.dp))
                        .padding(horizontal = 18.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "CH $numberDialBuffer",
                        color = Accent,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            if (toastMessage.isNotBlank()) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(bottom = 14.dp)
                        .background(Color(0xDD101C30), RoundedCornerShape(10.dp))
                        .border(1.dp, Accent.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 14.dp, vertical = 7.dp)
                ) {
                    Text(toastMessage, color = Color.White, fontSize = 11.sp)
                }
            }

            if (showExitDialog) {
                var exitYesFocused by remember { mutableStateOf(false) }
                var exitNoFocused by remember { mutableStateOf(false) }

                AlertDialog(
                    onDismissRequest = { showExitDialog = false },
                    containerColor = Color(0xFF101A2E),
                    titleContentColor = Color.White,
                    textContentColor = Color(0xFFD0DCEB),
                    title = {
                        Text(
                            text = "Keluar Aplikasi",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    text = {
                        Text(
                            text = "Adakah anda pasti mahu keluar dari MY LIVE TV?",
                            fontSize = 12.sp
                        )
                    },
                    confirmButton = {
                        Button(
                            onClick = { exitApplication() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (exitYesFocused) FocusChannelBg else Color(0xFF8C1D2A)
                            ),
                            modifier = Modifier
                                .onFocusChanged { exitYesFocused = it.isFocused }
                                .border(
                                    width = if (exitYesFocused) 2.dp else 0.dp,
                                    color = if (exitYesFocused) FocusChannelBorder else Color.Transparent,
                                    shape = RoundedCornerShape(20.dp)
                                )
                        ) {
                            Text("Ya, Keluar", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    },
                    dismissButton = {
                        TextButton(
                            onClick = { showExitDialog = false },
                            modifier = Modifier
                                .onFocusChanged { exitNoFocused = it.isFocused }
                                .background(
                                    color = if (exitNoFocused) FocusChannelBg else Color.Transparent,
                                    shape = RoundedCornerShape(20.dp)
                                )
                                .border(
                                    width = if (exitNoFocused) 1.5.dp else 0.dp,
                                    color = if (exitNoFocused) FocusChannelBorder else Color.Transparent,
                                    shape = RoundedCornerShape(20.dp)
                                )
                        ) {
                            Text("Batal", color = Accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                )
            }

            if (showDeleteAllBrokenDialog) {
                val brokenCount = folderChannels[BROKEN_FOLDER_ID]?.size ?: 0
                var delAllYesFocused by remember { mutableStateOf(false) }
                var delAllNoFocused by remember { mutableStateOf(false) }

                AlertDialog(
                    onDismissRequest = { showDeleteAllBrokenDialog = false },
                    containerColor = Color(0xFF101A2E),
                    titleContentColor = Color.White,
                    textContentColor = Color(0xFFD0DCEB),
                    title = {
                        Text(
                            text = "Padam Semua Saluran Faulty",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    text = {
                        Text(
                            text = "Padam kesemua $brokenCount saluran Faulty daripada senarai saluran aktif dan folder Faulty?",
                            fontSize = 12.sp
                        )
                    },
                    confirmButton = {
                        Button(
                            onClick = { confirmDeleteAllBrokenChannels() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (delAllYesFocused) FocusChannelBg else Color(0xFF8C1D2A)
                            ),
                            modifier = Modifier
                                .onFocusChanged { delAllYesFocused = it.isFocused }
                                .border(
                                    width = if (delAllYesFocused) 2.dp else 0.dp,
                                    color = if (delAllYesFocused) FocusChannelBorder else Color.Transparent,
                                    shape = RoundedCornerShape(20.dp)
                                )
                        ) {
                            Text("Ya, Padam Semua", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    },
                    dismissButton = {
                        TextButton(
                            onClick = { showDeleteAllBrokenDialog = false },
                            modifier = Modifier
                                .onFocusChanged { delAllNoFocused = it.isFocused }
                                .background(
                                    color = if (delAllNoFocused) FocusChannelBg else Color.Transparent,
                                    shape = RoundedCornerShape(20.dp)
                                )
                                .border(
                                    width = if (delAllNoFocused) 1.5.dp else 0.dp,
                                    color = if (delAllNoFocused) FocusChannelBorder else Color.Transparent,
                                    shape = RoundedCornerShape(20.dp)
                                )
                        ) {
                            Text("Batal", color = Accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                )
            }

            if (channelToAddTo != null) {
                val targetChannel = channelToAddTo!!
                val userFolders = folders.filterNot { it.id == BROKEN_FOLDER_ID }
                val isFav = favoriteChannels.any { isSameChannel(it, targetChannel) }
                val isInMain = mainSavedChannels.any { isSameChannel(it, targetChannel) } ||
                    (activePlaylist.isMain && channels.any { isSameChannel(it, targetChannel) })
                val isInBroken = folderChannels[BROKEN_FOLDER_ID].orEmpty().any { isSameChannel(it, targetChannel) }
                val addDialogScrollState = rememberScrollState()
                var mainOptFocused by remember { mutableStateOf(false) }
                var favOptFocused by remember { mutableStateOf(false) }
                var brokenOptFocused by remember { mutableStateOf(false) }
                var quickFolderBtnFocused by remember { mutableStateOf(false) }
                var quickSaveFocused by remember { mutableStateOf(false) }
                var closeAddDlgFocused by remember { mutableStateOf(false) }

                AlertDialog(
                    onDismissRequest = {
                        showQuickFolderField = false
                        quickFolderInput = ""
                        channelToAddTo = null
                    },
                    containerColor = Color(0xFF101A2E),
                    titleContentColor = Color.White,
                    textContentColor = Color(0xFFD0DCEB),
                    title = {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Simpan Saluran",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = targetChannel.name,
                                color = Accent,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    },
                    text = {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .verticalScroll(addDialogScrollState),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        color = when {
                                            mainOptFocused -> FocusChannelBg
                                            isInMain -> Color(0xFF0E3D36)
                                            else -> CardBg
                                        },
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .border(
                                        width = if (mainOptFocused) 1.5.dp else 1.dp,
                                        color = when {
                                            mainOptFocused -> FocusChannelBorder
                                            isInMain -> Color(0xFF65E6A5)
                                            else -> Color(0x33FFFFFF)
                                        },
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .onFocusChanged { mainOptFocused = it.isFocused }
                                    .focusable()
                                    .clickable { toggleChannelInMain(targetChannel) }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "☷ Main",
                                    color = if (isInMain) Color(0xFF65E6A5) else Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (isInMain) "✓ Tersimpan" else "+ Tambah",
                                    color = if (isInMain) Color(0xFF65E6A5) else Accent,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        color = when {
                                            favOptFocused -> FocusChannelBg
                                            isFav -> Color(0xFF42310E)
                                            else -> CardBg
                                        },
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .border(
                                        width = if (favOptFocused) 1.5.dp else 1.dp,
                                        color = when {
                                            favOptFocused -> FocusChannelBorder
                                            isFav -> FavoriteGold
                                            else -> Color(0x33FFFFFF)
                                        },
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .onFocusChanged { favOptFocused = it.isFocused }
                                    .focusable()
                                    .clickable { toggleFavorite(targetChannel) }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "★ Fav",
                                    color = if (isFav) FavoriteGold else Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (isFav) "✓ Tersimpan" else "+ Tambah",
                                    color = if (isFav) FavoriteGold else Accent,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        color = when {
                                            brokenOptFocused -> FocusChannelBg
                                            isInBroken -> Color(0xFF4A1922)
                                            else -> CardBg
                                        },
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .border(
                                        width = if (brokenOptFocused) 1.5.dp else 1.dp,
                                        color = when {
                                            brokenOptFocused -> FocusChannelBorder
                                            isInBroken -> DangerRed
                                            else -> Color(0x33FFFFFF)
                                        },
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .onFocusChanged { brokenOptFocused = it.isFocused }
                                    .focusable()
                                    .clickable { toggleChannelInBrokenFolder(targetChannel) }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "⚠ Faulty",
                                    color = if (isInBroken) DangerRed else Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (isInBroken) "✓ Tersimpan" else "+ Tambah",
                                    color = if (isInBroken) DangerRed else Accent,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            userFolders.forEach { folder ->
                                val isInFolder = folderChannels[folder.id].orEmpty().any { isSameChannel(it, targetChannel) }
                                var folderOptFocused by remember(folder.id) { mutableStateOf(false) }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(
                                            color = when {
                                                folderOptFocused -> FocusChannelBg
                                                isInFolder -> Color(0xFF392363)
                                                else -> CardBg
                                            },
                                            shape = RoundedCornerShape(10.dp)
                                        )
                                        .border(
                                            width = if (folderOptFocused) 1.5.dp else 1.dp,
                                            color = when {
                                                folderOptFocused -> FocusChannelBorder
                                                isInFolder -> FolderPurple
                                                else -> Color(0x33FFFFFF)
                                            },
                                            shape = RoundedCornerShape(10.dp)
                                        )
                                        .onFocusChanged { folderOptFocused = it.isFocused }
                                        .focusable()
                                        .clickable { toggleChannelInFolder(folder, targetChannel) }
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "📁 ${folder.name}",
                                        color = if (isInFolder) FolderPurple else Color.White,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = if (isInFolder) "✓ Tersimpan" else "+ Tambah",
                                        color = if (isInFolder) FolderPurple else Accent,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            OutlinedButton(
                                onClick = { showQuickFolderField = !showQuickFolderField },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .onFocusChanged { quickFolderBtnFocused = it.isFocused }
                                    .background(
                                        color = if (quickFolderBtnFocused) FocusChannelBg else Color.Transparent,
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .border(
                                        width = if (quickFolderBtnFocused) 1.5.dp else 1.dp,
                                        color = if (quickFolderBtnFocused) FocusChannelBorder else FolderPurple.copy(alpha = 0.7f),
                                        shape = RoundedCornerShape(10.dp)
                                    ),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    text = if (showQuickFolderField) "✕ Tutup Folder Baru" else "📁 + Folder Baru & Simpan",
                                    color = if (quickFolderBtnFocused) Color.White else FolderPurple,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            if (showQuickFolderField) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(CardBg, RoundedCornerShape(10.dp))
                                        .border(1.dp, FolderPurple.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                                        .padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedTextField(
                                        value = quickFolderInput,
                                        onValueChange = { quickFolderInput = it },
                                        label = { Text("Nama Folder Baru", fontSize = 11.sp) },
                                        singleLine = true,
                                        colors = fieldColors,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Button(
                                        onClick = {
                                            val cleanFolderName = quickFolderInput.trim()
                                            if (cleanFolderName.isBlank()) {
                                                toastMessage = "Sila masukkan nama folder."
                                                return@Button
                                            }
                                            val existingFolder = folders.firstOrNull {
                                                it.id != BROKEN_FOLDER_ID &&
                                                    it.name.equals(cleanFolderName, ignoreCase = true)
                                            }
                                            val targetFolder = if (existingFolder != null) {
                                                existingFolder
                                            } else {
                                                val created = PlaylistFolder(
                                                    id = "folder_${System.currentTimeMillis()}",
                                                    name = cleanFolderName
                                                )
                                                folders = folders + created
                                                saveFolders(context, folders)
                                                val updatedTabs = syncedHeaderTabs + "$TAB_PREFIX_FOLDER${created.id}"
                                                headerTabOrder = updatedTabs
                                                saveHeaderTabOrder(context, updatedTabs)
                                                created
                                            }
                                            expandedFolderIds = expandedFolderIds + targetFolder.id
                                            val currentList = folderChannels[targetFolder.id].orEmpty()
                                            if (currentList.none { isSameChannel(it, targetChannel) }) {
                                                val updatedMap = folderChannels + (targetFolder.id to (currentList + targetChannel))
                                                folderChannels = updatedMap
                                                saveFolderChannels(context, updatedMap)
                                            }
                                            quickFolderInput = ""
                                            showQuickFolderField = false
                                            toastMessage = "✓ ${targetChannel.name} disimpan ke folder ${targetFolder.name}"
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (quickSaveFocused) FocusChannelBg else Color(0xFF4A3285)
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .onFocusChanged { quickSaveFocused = it.isFocused }
                                            .border(
                                                width = if (quickSaveFocused) 1.5.dp else 0.dp,
                                                color = if (quickSaveFocused) FocusChannelBorder else Color.Transparent,
                                                shape = RoundedCornerShape(8.dp)
                                            ),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text("Simpan ke Folder", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                showQuickFolderField = false
                                quickFolderInput = ""
                                channelToAddTo = null
                            },
                            modifier = Modifier
                                .onFocusChanged { closeAddDlgFocused = it.isFocused }
                                .background(
                                    color = if (closeAddDlgFocused) FocusChannelBg else Color.Transparent,
                                    shape = RoundedCornerShape(20.dp)
                                )
                                .border(
                                    width = if (closeAddDlgFocused) 1.5.dp else 0.dp,
                                    color = if (closeAddDlgFocused) FocusChannelBorder else Color.Transparent,
                                    shape = RoundedCornerShape(20.dp)
                                )
                        ) {
                            Text("Selesai", color = Accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                )
            }

            if (showCreateFolderDialog) {
                var createFolderConfirmFocused by remember { mutableStateOf(false) }
                var createFolderCancelFocused by remember { mutableStateOf(false) }

                AlertDialog(
                    onDismissRequest = { showCreateFolderDialog = false },
                    containerColor = Color(0xFF101A2E),
                    titleContentColor = Color.White,
                    textContentColor = Color(0xFFD0DCEB),
                    title = {
                        Text(
                            text = "Cipta Folder Baru",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = newFolderName,
                                onValueChange = {
                                    newFolderName = it
                                    folderMessage = ""
                                },
                                label = { Text("Nama Folder", fontSize = 11.sp) },
                                singleLine = true,
                                colors = fieldColors,
                                modifier = Modifier.fillMaxWidth()
                            )
                            if (folderMessage.isNotBlank()) {
                                Text(folderMessage, color = DangerRed, fontSize = 11.sp)
                            }
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = { createFolder() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (createFolderConfirmFocused) FocusChannelBg else Color(0xFF4A3285)
                            ),
                            modifier = Modifier
                                .onFocusChanged { createFolderConfirmFocused = it.isFocused }
                                .border(
                                    width = if (createFolderConfirmFocused) 2.dp else 0.dp,
                                    color = if (createFolderConfirmFocused) FocusChannelBorder else Color.Transparent,
                                    shape = RoundedCornerShape(20.dp)
                                )
                        ) {
                            Text("Cipta", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    },
                    dismissButton = {
                        TextButton(
                            onClick = { showCreateFolderDialog = false },
                            modifier = Modifier
                                .onFocusChanged { createFolderCancelFocused = it.isFocused }
                                .background(
                                    color = if (createFolderCancelFocused) FocusChannelBg else Color.Transparent,
                                    shape = RoundedCornerShape(20.dp)
                                )
                                .border(
                                    width = if (createFolderCancelFocused) 1.5.dp else 0.dp,
                                    color = if (createFolderCancelFocused) FocusChannelBorder else Color.Transparent,
                                    shape = RoundedCornerShape(20.dp)
                                )
                        ) {
                            Text("Batal", color = Accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                )
            }

            if (editingFolder != null) {
                var editFolderConfirmFocused by remember { mutableStateOf(false) }
                var editFolderCancelFocused by remember { mutableStateOf(false) }

                AlertDialog(
                    onDismissRequest = { editingFolder = null },
                    containerColor = Color(0xFF101A2E),
                    titleContentColor = Color.White,
                    textContentColor = Color(0xFFD0DCEB),
                    title = {
                        Text(
                            text = "Edit Nama Folder",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = editFolderName,
                                onValueChange = {
                                    editFolderName = it
                                    editFolderMessage = ""
                                },
                                label = { Text("Nama Folder", fontSize = 11.sp) },
                                singleLine = true,
                                colors = fieldColors,
                                modifier = Modifier.fillMaxWidth()
                            )
                            if (editFolderMessage.isNotBlank()) {
                                Text(editFolderMessage, color = DangerRed, fontSize = 11.sp)
                            }
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = { saveEditedFolder() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (editFolderConfirmFocused) FocusChannelBg else Color(0xFF4A3285)
                            ),
                            modifier = Modifier
                                .onFocusChanged { editFolderConfirmFocused = it.isFocused }
                                .border(
                                    width = if (editFolderConfirmFocused) 2.dp else 0.dp,
                                    color = if (editFolderConfirmFocused) FocusChannelBorder else Color.Transparent,
                                    shape = RoundedCornerShape(20.dp)
                                )
                        ) {
                            Text("Simpan", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    },
                    dismissButton = {
                        TextButton(
                            onClick = { editingFolder = null },
                            modifier = Modifier
                                .onFocusChanged { editFolderCancelFocused = it.isFocused }
                                .background(
                                    color = if (editFolderCancelFocused) FocusChannelBg else Color.Transparent,
                                    shape = RoundedCornerShape(20.dp)
                                )
                                .border(
                                    width = if (editFolderCancelFocused) 1.5.dp else 0.dp,
                                    color = if (editFolderCancelFocused) FocusChannelBorder else Color.Transparent,
                                    shape = RoundedCornerShape(20.dp)
                                )
                        ) {
                            Text("Batal", color = Accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                )
            }

            if (showExportDialog) {
                val exportScrollState = rememberScrollState()
                val userFolders = folders.filterNot { it.id == BROKEN_FOLDER_ID }
                var selectAllFocused by remember { mutableStateOf(false) }
                var favExportRowFocused by remember { mutableStateOf(false) }
                var exportActionFocused by remember { mutableStateOf(false) }
                var exportCancelFocused by remember { mutableStateOf(false) }

                val allExportableKeys = remember(userFolders, playlists) {
                    buildList {
                        add("fav")
                        userFolders.forEach { add("folder_${it.id}") }
                        playlists.forEach { add("playlist_${it.id}") }
                    }.toSet()
                }
                val isAllSelected = allExportableKeys.isNotEmpty() &&
                    selectedExportKeys.containsAll(allExportableKeys)

                fun toggleExportKey(key: String) {
                    selectedExportKeys = if (key in selectedExportKeys) {
                        selectedExportKeys - key
                    } else {
                        selectedExportKeys + key
                    }
                }

                AlertDialog(
                    onDismissRequest = {
                        selectedExportKeys = emptySet()
                        showExportDialog = false
                    },
                    containerColor = Color(0xFF101A2E),
                    titleContentColor = Color.White,
                    textContentColor = Color(0xFFD0DCEB),
                    title = {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Export Playlist / Folder (.m3u)",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "${selectedExportKeys.size} dipilih",
                                color = Accent,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    },
                    text = {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .verticalScroll(exportScrollState),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        color = when {
                                            selectAllFocused -> FocusChannelBg
                                            isAllSelected -> SelectedChannelBg
                                            else -> Color(0xFF18263D)
                                        },
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .border(
                                        width = if (selectAllFocused || isAllSelected) 1.5.dp else 1.dp,
                                        color = if (selectAllFocused) FocusChannelBorder else Accent.copy(alpha = 0.65f),
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .onFocusChanged { selectAllFocused = it.isFocused }
                                    .focusable()
                                    .clickable {
                                        selectedExportKeys = if (isAllSelected) {
                                            emptySet()
                                        } else {
                                            allExportableKeys
                                        }
                                    }
                                    .padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = if (isAllSelected) "☑ Nyahpilih Semua" else "☐ Pilih Semua Item",
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${allExportableKeys.size} item",
                                    color = Accent,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            val favKey = "fav"
                            val favSelected = favKey in selectedExportKeys
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        color = when {
                                            favExportRowFocused -> FocusChannelBg
                                            favSelected -> Color(0xFF42310E)
                                            else -> CardBg
                                        },
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .border(
                                        width = if (favExportRowFocused || favSelected) 1.5.dp else 1.dp,
                                        color = if (favExportRowFocused) FocusChannelBorder else FavoriteGold.copy(alpha = 0.6f),
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .onFocusChanged { favExportRowFocused = it.isFocused }
                                    .focusable()
                                    .clickable { toggleExportKey(favKey) }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        text = "${if (favSelected) "☑" else "☐"} ★ Saluran Kegemaran (Fav)",
                                        color = FavoriteGold,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${favoriteChannels.size} saluran",
                                        color = Color(0xFF91A4C0),
                                        fontSize = 9.sp
                                    )
                                }
                                Text(
                                    text = if (favSelected) "DIPILIH" else "PILIH",
                                    color = if (favSelected) FavoriteGold else Accent,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            if (userFolders.isNotEmpty()) {
                                Text(
                                    text = "FOLDER",
                                    color = FolderPurple,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                userFolders.forEach { folder ->
                                    val fKey = "folder_${folder.id}"
                                    val fSelected = fKey in selectedExportKeys
                                    val count = folderChannels[folder.id]?.size ?: 0
                                    var rowFocused by remember(fKey) { mutableStateOf(false) }

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(
                                                color = when {
                                                    rowFocused -> FocusChannelBg
                                                    fSelected -> Color(0xFF392363)
                                                    else -> CardBg
                                                },
                                                shape = RoundedCornerShape(10.dp)
                                            )
                                            .border(
                                                width = if (rowFocused || fSelected) 1.5.dp else 1.dp,
                                                color = if (rowFocused) FocusChannelBorder else FolderPurple.copy(alpha = 0.55f),
                                                shape = RoundedCornerShape(10.dp)
                                            )
                                            .onFocusChanged { rowFocused = it.isFocused }
                                            .focusable()
                                            .clickable { toggleExportKey(fKey) }
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(Modifier.weight(1f)) {
                                            Text(
                                                text = "${if (fSelected) "☑" else "☐"} 📁 ${folder.name}",
                                                color = Color.White,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "$count saluran disimpan",
                                                color = FolderPurple,
                                                fontSize = 9.sp
                                            )
                                        }
                                        Text(
                                            text = if (fSelected) "DIPILIH" else "PILIH",
                                            color = if (fSelected) FolderPurple else Accent,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }

                            Text(
                                text = "PLAYLIST",
                                color = Color(0xFF91A4C0),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            playlists.forEach { source ->
                                val pKey = "playlist_${source.id}"
                                val pSelected = pKey in selectedExportKeys
                                val isCurrent = source.id == activePlaylist.id
                                var rowFocused by remember(pKey) { mutableStateOf(false) }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(
                                            color = when {
                                                rowFocused -> FocusChannelBg
                                                pSelected -> Color(0xFF0E3D36)
                                                isCurrent -> SelectedChannelBg
                                                else -> CardBg
                                            },
                                            shape = RoundedCornerShape(10.dp)
                                        )
                                        .border(
                                            width = if (rowFocused || pSelected) 1.5.dp else 1.dp,
                                            color = if (rowFocused) FocusChannelBorder else if (isCurrent) Accent else Color(0x33FFFFFF),
                                            shape = RoundedCornerShape(10.dp)
                                        )
                                        .onFocusChanged { rowFocused = it.isFocused }
                                        .focusable()
                                        .clickable { toggleExportKey(pKey) }
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(Modifier.weight(1f)) {
                                        Text(
                                            text = "${if (pSelected) "☑" else "☐"} ☷ ${source.name}",
                                            color = Color.White,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = if (isCurrent && channels.isNotEmpty()) {
                                                "${channels.size} saluran aktif"
                                            } else if (source.url.startsWith("local://")) {
                                                "Fail M3U tempatan"
                                            } else {
                                                "Sumber M3U"
                                            },
                                            color = Color(0xFF91A4C0),
                                            fontSize = 9.sp
                                        )
                                    }
                                    Text(
                                        text = if (pSelected) "DIPILIH" else "PILIH",
                                        color = if (pSelected) Color(0xFF65E6A5) else Accent,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = { exportSelectedItemsBatch(selectedExportKeys) },
                            enabled = selectedExportKeys.isNotEmpty() && !exportingPlaylist,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (exportActionFocused) FocusChannelBg else Color(0xFF087B59)
                            ),
                            modifier = Modifier
                                .onFocusChanged { exportActionFocused = it.isFocused }
                                .border(
                                    width = if (exportActionFocused) 2.dp else 0.dp,
                                    color = if (exportActionFocused) FocusChannelBorder else Color.Transparent,
                                    shape = RoundedCornerShape(20.dp)
                                )
                        ) {
                            Text(
                                text = if (selectedExportKeys.size > 1) {
                                    "Export (${selectedExportKeys.size})"
                                } else {
                                    "Export M3U"
                                },
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    },
                    dismissButton = {
                        TextButton(
                            onClick = {
                                selectedExportKeys = emptySet()
                                showExportDialog = false
                            },
                            modifier = Modifier
                                .onFocusChanged { exportCancelFocused = it.isFocused }
                                .background(
                                    color = if (exportCancelFocused) FocusChannelBg else Color.Transparent,
                                    shape = RoundedCornerShape(20.dp)
                                )
                                .border(
                                    width = if (exportCancelFocused) 1.5.dp else 0.dp,
                                    color = if (exportCancelFocused) FocusChannelBorder else Color.Transparent,
                                    shape = RoundedCornerShape(20.dp)
                                )
                        ) {
                            Text("Batal", color = Accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                )
            }

            if (channelToDelete != null) {
                val target = channelToDelete!!
                var delConfirmFocused by remember { mutableStateOf(false) }
                var delCancelFocused by remember { mutableStateOf(false) }

                val deleteTitle = when {
                    showFavorites -> "Padam dari Fav"
                    activeFolderId == BROKEN_FOLDER_ID -> "Padam Saluran Faulty"
                    activeFolderId != null -> "Keluarkan dari Folder"
                    else -> "Padam Saluran"
                }
                val deleteMessage = when {
                    showFavorites ->
                        "Buang \"${target.name}\" dari senarai Fav?"
                    activeFolderId == BROKEN_FOLDER_ID ->
                        "Padam \"${target.name}\" daripada senarai saluran aktif dan folder Faulty?"
                    activeFolderId != null -> {
                        val folderName = folders.firstOrNull { it.id == activeFolderId }?.name ?: "folder"
                        "Keluarkan \"${target.name}\" dari folder \"$folderName\"?"
                    }
                    else ->
                        "Adakah anda pasti mahu memadam saluran \"${target.name}\" dari ${activePlaylist.name}?"
                }
                val deleteConfirmLabel = if (activeFolderId != null && activeFolderId != BROKEN_FOLDER_ID) {
                    "Keluarkan"
                } else {
                    "Padam"
                }

                AlertDialog(
                    onDismissRequest = { cancelDeleteChannel() },
                    containerColor = Color(0xFF101A2E),
                    titleContentColor = Color.White,
                    textContentColor = Color(0xFFD0DCEB),
                    title = {
                        Text(
                            text = deleteTitle,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    text = {
                        Text(
                            text = deleteMessage,
                            fontSize = 12.sp
                        )
                    },
                    confirmButton = {
                        Button(
                            onClick = { confirmDeleteChannel() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (delConfirmFocused) FocusChannelBg else Color(0xFF8C1D2A)
                            ),
                            modifier = Modifier
                                .onFocusChanged { delConfirmFocused = it.isFocused }
                                .border(
                                    width = if (delConfirmFocused) 2.dp else 0.dp,
                                    color = if (delConfirmFocused) FocusChannelBorder else Color.Transparent,
                                    shape = RoundedCornerShape(20.dp)
                                )
                        ) {
                            Text(deleteConfirmLabel, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    },
                    dismissButton = {
                        TextButton(
                            onClick = { cancelDeleteChannel() },
                            modifier = Modifier
                                .onFocusChanged { delCancelFocused = it.isFocused }
                                .background(
                                    color = if (delCancelFocused) FocusChannelBg else Color.Transparent,
                                    shape = RoundedCornerShape(20.dp)
                                )
                                .border(
                                    width = if (delCancelFocused) 1.5.dp else 0.dp,
                                    color = if (delCancelFocused) FocusChannelBorder else Color.Transparent,
                                    shape = RoundedCornerShape(20.dp)
                                )
                        ) {
                            Text("Batal", color = Accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                )
            }

            if (showAddDialog) {
                val userFolders = folders.filterNot { it.id == BROKEN_FOLDER_ID }
                val addPlaylistScrollState = rememberScrollState()
                var noFolderAddFocused by remember { mutableStateOf(false) }
                var saveAddFocused by remember { mutableStateOf(false) }
                var cancelAddFocused by remember { mutableStateOf(false) }

                AlertDialog(
                    onDismissRequest = { showAddDialog = false },
                    containerColor = Color(0xFF101A2E),
                    titleContentColor = Color.White,
                    textContentColor = Color(0xFFD0DCEB),
                    title = {
                        Text(
                            "Tambah Playlist M3U / EPG",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    text = {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .verticalScroll(addPlaylistScrollState),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = newPlaylistName,
                                onValueChange = { newPlaylistName = it },
                                label = { Text("Nama Playlist / EPG", fontSize = 11.sp) },
                                singleLine = true,
                                colors = fieldColors,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = newPlaylistUrl,
                                onValueChange = { newPlaylistUrl = it },
                                label = { Text("URL M3U / Google Drive (Pilihan jika ada EPG)", fontSize = 11.sp) },
                                singleLine = true,
                                colors = fieldColors,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = newPlaylistEpgUrl,
                                onValueChange = { newPlaylistEpgUrl = it },
                                label = { Text("URL XMLTV EPG (.xml / .xml.gz)", fontSize = 11.sp) },
                                singleLine = true,
                                colors = fieldColors,
                                modifier = Modifier.fillMaxWidth()
                            )

                            if (userFolders.isNotEmpty()) {
                                Text(
                                    "Pilih Folder (Pilihan)",
                                    color = FolderPurple,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    item {
                                        val selected = newPlaylistFolderId.isBlank()
                                        Box(
                                            modifier = Modifier
                                                .background(
                                                    color = when {
                                                        noFolderAddFocused -> FocusChannelBg
                                                        selected -> SelectedChannelBg
                                                        else -> CardBg
                                                    },
                                                    shape = RoundedCornerShape(8.dp)
                                                )
                                                .border(
                                                    width = if (noFolderAddFocused || selected) 1.5.dp else 1.dp,
                                                    color = if (noFolderAddFocused) FocusChannelBorder else if (selected) Accent else Color(0x33FFFFFF),
                                                    shape = RoundedCornerShape(8.dp)
                                                )
                                                .onFocusChanged { noFolderAddFocused = it.isFocused }
                                                .focusable()
                                                .clickable { newPlaylistFolderId = "" }
                                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                        ) {
                                            Text(
                                                "Tiada Folder",
                                                color = Color.White,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                    items(userFolders, key = { it.id }) { folder ->
                                        val selected = newPlaylistFolderId == folder.id
                                        var chipFocused by remember(folder.id) { mutableStateOf(false) }

                                        Box(
                                            modifier = Modifier
                                                .background(
                                                    color = when {
                                                        chipFocused -> FocusChannelBg
                                                        selected -> Color(0xFF392363)
                                                        else -> CardBg
                                                    },
                                                    shape = RoundedCornerShape(8.dp)
                                                )
                                                .border(
                                                    width = if (chipFocused || selected) 1.5.dp else 1.dp,
                                                    color = if (chipFocused) FocusChannelBorder else if (selected) FolderPurple else Color(0x33FFFFFF),
                                                    shape = RoundedCornerShape(8.dp)
                                                )
                                                .onFocusChanged { chipFocused = it.isFocused }
                                                .focusable()
                                                .clickable { newPlaylistFolderId = folder.id }
                                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                        ) {
                                            Text(
                                                "📁 ${folder.name}",
                                                color = if (selected) FolderPurple else Color.White,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }

                            if (playlistMessage.isNotBlank()) {
                                Text(playlistMessage, color = DangerRed, fontSize = 11.sp)
                            }
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = { addPlaylist() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (saveAddFocused) FocusChannelBg else Color(0xFF087B59)
                            ),
                            modifier = Modifier
                                .onFocusChanged { saveAddFocused = it.isFocused }
                                .border(
                                    width = if (saveAddFocused) 2.dp else 0.dp,
                                    color = if (saveAddFocused) FocusChannelBorder else Color.Transparent,
                                    shape = RoundedCornerShape(20.dp)
                                )
                        ) {
                            Text("Simpan", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    },
                    dismissButton = {
                        TextButton(
                            onClick = { showAddDialog = false },
                            modifier = Modifier
                                .onFocusChanged { cancelAddFocused = it.isFocused }
                                .background(
                                    color = if (cancelAddFocused) FocusChannelBg else Color.Transparent,
                                    shape = RoundedCornerShape(20.dp)
                                )
                                .border(
                                    width = if (cancelAddFocused) 1.5.dp else 0.dp,
                                    color = if (cancelAddFocused) FocusChannelBorder else Color.Transparent,
                                    shape = RoundedCornerShape(20.dp)
                                )
                        ) {
                            Text("Batal", color = Accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                )
            }

            if (editingPlaylist != null) {
                val target = editingPlaylist!!
                val userFolders = folders.filterNot { it.id == BROKEN_FOLDER_ID }
                val editPlaylistScrollState = rememberScrollState()
                var noFolderEditFocused by remember { mutableStateOf(false) }
                var saveEditFocused by remember { mutableStateOf(false) }
                var cancelEditFocused by remember { mutableStateOf(false) }

                AlertDialog(
                    onDismissRequest = { editingPlaylist = null },
                    containerColor = Color(0xFF101A2E),
                    titleContentColor = Color.White,
                    textContentColor = Color(0xFFD0DCEB),
                    title = {
                        Text(
                            if (target.isMain) "Tetapan Playlist Main" else "Edit Playlist",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    text = {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .verticalScroll(editPlaylistScrollState),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (!target.isMain) {
                                OutlinedTextField(
                                    value = editPlaylistName,
                                    onValueChange = { editPlaylistName = it },
                                    label = { Text("Nama Playlist", fontSize = 11.sp) },
                                    singleLine = true,
                                    colors = fieldColors,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            } else {
                                Text(
                                    "Playlist: ${target.name} (URL utama diurus oleh aplikasi)",
                                    color = Color(0xFF91A4C0),
                                    fontSize = 11.sp
                                )
                            }

                            if (!target.isMain && !isLocalEditing) {
                                OutlinedTextField(
                                    value = editPlaylistUrl,
                                    onValueChange = { editPlaylistUrl = it },
                                    label = { Text("URL M3U / Google Drive (Pilihan jika ada EPG)", fontSize = 11.sp) },
                                    singleLine = true,
                                    colors = fieldColors,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            } else if (isLocalEditing) {
                                Text(
                                    "Sumber fail M3U tempatan dimuat naik.",
                                    color = Color(0xFF91A4C0),
                                    fontSize = 11.sp
                                )
                            }

                            OutlinedTextField(
                                value = editPlaylistEpgUrl,
                                onValueChange = { editPlaylistEpgUrl = it },
                                label = { Text("URL XMLTV EPG (.xml / .xml.gz)", fontSize = 11.sp) },
                                singleLine = true,
                                colors = fieldColors,
                                modifier = Modifier.fillMaxWidth()
                            )

                            if (userFolders.isNotEmpty()) {
                                Text(
                                    "Folder Playlist",
                                    color = FolderPurple,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    item {
                                        val selected = editPlaylistFolderId.isBlank()
                                        Box(
                                            modifier = Modifier
                                                .background(
                                                    color = when {
                                                        noFolderEditFocused -> FocusChannelBg
                                                        selected -> SelectedChannelBg
                                                        else -> CardBg
                                                    },
                                                    shape = RoundedCornerShape(8.dp)
                                                )
                                                .border(
                                                    width = if (noFolderEditFocused || selected) 1.5.dp else 1.dp,
                                                    color = if (noFolderEditFocused) FocusChannelBorder else if (selected) Accent else Color(0x33FFFFFF),
                                                    shape = RoundedCornerShape(8.dp)
                                                )
                                                .onFocusChanged { noFolderEditFocused = it.isFocused }
                                                .focusable()
                                                .clickable { editPlaylistFolderId = "" }
                                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                        ) {
                                            Text(
                                                "Tiada Folder",
                                                color = Color.White,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                    items(userFolders, key = { it.id }) { folder ->
                                        val selected = editPlaylistFolderId == folder.id
                                        var chipFocused by remember(folder.id) { mutableStateOf(false) }

                                        Box(
                                            modifier = Modifier
                                                .background(
                                                    color = when {
                                                        chipFocused -> FocusChannelBg
                                                        selected -> Color(0xFF392363)
                                                        else -> CardBg
                                                    },
                                                    shape = RoundedCornerShape(8.dp)
                                                )
                                                .border(
                                                    width = if (chipFocused || selected) 1.5.dp else 1.dp,
                                                    color = if (chipFocused) FocusChannelBorder else if (selected) FolderPurple else Color(0x33FFFFFF),
                                                    shape = RoundedCornerShape(8.dp)
                                                )
                                                .onFocusChanged { chipFocused = it.isFocused }
                                                .focusable()
                                                .clickable { editPlaylistFolderId = folder.id }
                                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                        ) {
                                            Text(
                                                "📁 ${folder.name}",
                                                color = if (selected) FolderPurple else Color.White,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }

                            if (editPlaylistMessage.isNotBlank()) {
                                Text(editPlaylistMessage, color = DangerRed, fontSize = 11.sp)
                            }
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = { saveEditedPlaylist() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (saveEditFocused) FocusChannelBg else Color(0xFF087B59)
                            ),
                            modifier = Modifier
                                .onFocusChanged { saveEditFocused = it.isFocused }
                                .border(
                                    width = if (saveEditFocused) 2.dp else 0.dp,
                                    color = if (saveEditFocused) FocusChannelBorder else Color.Transparent,
                                    shape = RoundedCornerShape(20.dp)
                                )
                        ) {
                            Text("Simpan", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    },
                    dismissButton = {
                        TextButton(
                            onClick = { editingPlaylist = null },
                            modifier = Modifier
                                .onFocusChanged { cancelEditFocused = it.isFocused }
                                .background(
                                    color = if (cancelEditFocused) FocusChannelBg else Color.Transparent,
                                    shape = RoundedCornerShape(20.dp)
                                )
                                .border(
                                    width = if (cancelEditFocused) 1.5.dp else 0.dp,
                                    color = if (cancelEditFocused) FocusChannelBorder else Color.Transparent,
                                    shape = RoundedCornerShape(20.dp)
                                )
                        ) {
                            Text("Batal", color = Accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                )
            }

            if (showSubtitleDialog) {
                val subtitleScrollState = rememberScrollState()
                var subOffFocused by remember { mutableStateOf(false) }
                var subAutoFocused by remember { mutableStateOf(false) }
                var subPickerFocused by remember { mutableStateOf(false) }
                var subApplyFocused by remember { mutableStateOf(false) }
                var subCloseFocused by remember { mutableStateOf(false) }

                AlertDialog(
                    onDismissRequest = { showSubtitleDialog = false },
                    containerColor = Color(0xFF101A2E),
                    titleContentColor = Color.White,
                    textContentColor = Color(0xFFD0DCEB),
                    title = {
                        Text(
                            text = "Tetapan Sari Kata (CC)",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    text = {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .verticalScroll(subtitleScrollState),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { subtitleOff() },
                                    modifier = Modifier
                                        .weight(1f)
                                        .onFocusChanged { subOffFocused = it.isFocused }
                                        .background(
                                            color = when {
                                                subOffFocused -> FocusChannelBg
                                                subtitleDisabled -> SelectedChannelBg
                                                else -> Color.Transparent
                                            },
                                            shape = RoundedCornerShape(10.dp)
                                        )
                                        .border(
                                            width = if (subOffFocused || subtitleDisabled) 1.5.dp else 1.dp,
                                            color = if (subOffFocused) FocusChannelBorder else if (subtitleDisabled) Accent else Color(0x55FFFFFF),
                                            shape = RoundedCornerShape(10.dp)
                                        ),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text(
                                        text = if (subtitleDisabled) "✓ Off" else "Off",
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                OutlinedButton(
                                    onClick = { subtitleAuto() },
                                    modifier = Modifier
                                        .weight(1f)
                                        .onFocusChanged { subAutoFocused = it.isFocused }
                                        .background(
                                            color = when {
                                                subAutoFocused -> FocusChannelBg
                                                !subtitleDisabled && selectedSubtitleTrackId.isBlank() -> SelectedChannelBg
                                                else -> Color.Transparent
                                            },
                                            shape = RoundedCornerShape(10.dp)
                                        )
                                        .border(
                                            width = if (subAutoFocused) 1.5.dp else 1.dp,
                                            color = if (subAutoFocused) FocusChannelBorder else Accent.copy(alpha = 0.7f),
                                            shape = RoundedCornerShape(10.dp)
                                        ),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text(
                                        text = "Auto",
                                        color = if (subAutoFocused) Color.White else Accent,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            if (availableSubtitleTracks.isNotEmpty()) {
                                Text(
                                    text = "Trek Sari Kata Tersedia (${availableSubtitleTracks.size})",
                                    color = Accent,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                availableSubtitleTracks.forEach { option ->
                                    val isSelected = !subtitleDisabled && option.id == selectedSubtitleTrackId
                                    var trackFocused by remember(option.id) { mutableStateOf(false) }

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(
                                                color = when {
                                                    trackFocused -> FocusChannelBg
                                                    isSelected -> SelectedChannelBg
                                                    else -> CardBg
                                                },
                                                shape = RoundedCornerShape(10.dp)
                                            )
                                            .border(
                                                width = if (trackFocused || isSelected) 1.5.dp else 1.dp,
                                                color = if (trackFocused) FocusChannelBorder else if (isSelected) Accent else Color(0x33FFFFFF),
                                                shape = RoundedCornerShape(10.dp)
                                            )
                                            .onFocusChanged { trackFocused = it.isFocused }
                                            .focusable()
                                            .clickable { selectSubtitleTrack(option) }
                                            .padding(horizontal = 12.dp, vertical = 9.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = option.label,
                                            color = Color.White,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.weight(1f)
                                        )
                                        if (isSelected) {
                                            Text(
                                                text = "✓",
                                                color = Color(0xFF65E6A5),
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        }
                                    }
                                }
                            }

                            OutlinedButton(
                                onClick = {
                                    subtitleFilePickerLauncher.launch(
                                        arrayOf(
                                            "application/x-subrip",
                                            "text/vtt",
                                            "text/plain",
                                            "application/octet-stream",
                                            "*/*"
                                        )
                                    )
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .onFocusChanged { subPickerFocused = it.isFocused }
                                    .background(
                                        color = if (subPickerFocused) FocusChannelBg else Color.Transparent,
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .border(
                                        width = if (subPickerFocused) 1.5.dp else 1.dp,
                                        color = if (subPickerFocused) FocusChannelBorder else Accent.copy(alpha = 0.7f),
                                        shape = RoundedCornerShape(10.dp)
                                    ),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    text = "📁 Pilih Fail Sari Kata (.srt / .vtt)",
                                    color = if (subPickerFocused) Color.White else Accent,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            OutlinedTextField(
                                value = newSubtitleUrl,
                                onValueChange = {
                                    newSubtitleUrl = it
                                    subtitleMessage = ""
                                },
                                label = { Text("URL Sari Kata (.srt / .vtt)", fontSize = 11.sp) },
                                singleLine = true,
                                colors = fieldColors,
                                modifier = Modifier.fillMaxWidth()
                            )

                            if (subtitleMessage.isNotBlank()) {
                                Text(subtitleMessage, color = DangerRed, fontSize = 11.sp)
                            }
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = { applyExternalSubtitle() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (subApplyFocused) FocusChannelBg else Color(0xFF087B59)
                            ),
                            modifier = Modifier
                                .onFocusChanged { subApplyFocused = it.isFocused }
                                .border(
                                    width = if (subApplyFocused) 2.dp else 0.dp,
                                    color = if (subApplyFocused) FocusChannelBorder else Color.Transparent,
                                    shape = RoundedCornerShape(20.dp)
                                )
                        ) {
                            Text("Muat URL", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    },
                    dismissButton = {
                        TextButton(
                            onClick = { showSubtitleDialog = false },
                            modifier = Modifier
                                .onFocusChanged { subCloseFocused = it.isFocused }
                                .background(
                                    color = if (subCloseFocused) FocusChannelBg else Color.Transparent,
                                    shape = RoundedCornerShape(20.dp)
                                )
                                .border(
                                    width = if (subCloseFocused) 1.5.dp else 0.dp,
                                    color = if (subCloseFocused) FocusChannelBorder else Color.Transparent,
                                    shape = RoundedCornerShape(20.dp)
                                )
                        ) {
                            Text("Tutup", color = Accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                )
            }

            if (showAudioDialog) {
                val audioScrollState = rememberScrollState()
                var audioAutoFocused by remember { mutableStateOf(false) }
                var audioCloseFocused by remember { mutableStateOf(false) }

                AlertDialog(
                    onDismissRequest = { showAudioDialog = false },
                    containerColor = Color(0xFF101A2E),
                    titleContentColor = Color.White,
                    textContentColor = Color(0xFFD0DCEB),
                    title = {
                        Text(
                            text = "Pilihan Audio Strim",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    text = {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .verticalScroll(audioScrollState),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { audioAuto() },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .onFocusChanged { audioAutoFocused = it.isFocused }
                                    .background(
                                        color = if (audioAutoFocused) FocusChannelBg else Color.Transparent,
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .border(
                                        width = if (audioAutoFocused) 1.5.dp else 1.dp,
                                        color = if (audioAutoFocused) FocusChannelBorder else Accent.copy(alpha = 0.7f),
                                        shape = RoundedCornerShape(10.dp)
                                    ),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    text = "🔊 Auto / Lalai Strim",
                                    color = if (audioAutoFocused) Color.White else Accent,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            if (availableAudioTracks.isNotEmpty()) {
                                Text(
                                    text = "Trek Audio Dikesan (${availableAudioTracks.size})",
                                    color = Accent,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                availableAudioTracks.forEach { option ->
                                    val isSelected = option.id == selectedAudioTrackId
                                    var trackFocused by remember(option.id) { mutableStateOf(false) }

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(
                                                color = when {
                                                    trackFocused -> FocusChannelBg
                                                    isSelected -> SelectedChannelBg
                                                    else -> CardBg
                                                },
                                                shape = RoundedCornerShape(10.dp)
                                            )
                                            .border(
                                                width = if (trackFocused || isSelected) 1.5.dp else 1.dp,
                                                color = if (trackFocused) FocusChannelBorder else if (isSelected) Accent else Color(0x33FFFFFF),
                                                shape = RoundedCornerShape(10.dp)
                                            )
                                            .onFocusChanged { trackFocused = it.isFocused }
                                            .focusable()
                                            .clickable { selectAudioTrack(option) }
                                            .padding(horizontal = 12.dp, vertical = 9.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(Modifier.weight(1f)) {
                                            Text(
                                                text = option.label,
                                                color = Color.White,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            if (option.detail.isNotBlank()) {
                                                Text(
                                                    text = option.detail,
                                                    color = Color(0xFF91A4C0),
                                                    fontSize = 9.5.sp
                                                )
                                            }
                                        }
                                        if (isSelected) {
                                            Text(
                                                text = "✓",
                                                color = Color(0xFF65E6A5),
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        }
                                    }
                                }
                            }

                            if (audioMessage.isNotBlank()) {
                                Text(audioMessage, color = Color(0xFFB8C7DC), fontSize = 11.sp)
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(
                            onClick = { showAudioDialog = false },
                            modifier = Modifier
                                .onFocusChanged { audioCloseFocused = it.isFocused }
                                .background(
                                    color = if (audioCloseFocused) FocusChannelBg else Color.Transparent,
                                    shape = RoundedCornerShape(20.dp)
                                )
                                .border(
                                    width = if (audioCloseFocused) 1.5.dp else 0.dp,
                                    color = if (audioCloseFocused) FocusChannelBorder else Color.Transparent,
                                    shape = RoundedCornerShape(20.dp)
                                )
                        ) {
                            Text("Tutup", color = Accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                )
            }
        }
    }
}
