package com.mylivetv.malaysia

import android.content.Intent
import android.content.pm.ActivityInfo
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Base64
import android.view.View
import android.view.ViewGroup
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
import androidx.activity.compose.setContent
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.ParserException
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.datasource.HttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.drm.DefaultDrmSessionManager
import androidx.media3.exoplayer.drm.FrameworkMediaDrm
import androidx.media3.exoplayer.drm.LocalMediaDrmCallback
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.ui.PlayerView
import androidx.media3.ui.TrackSelectionDialogBuilder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayInputStream
import java.net.HttpURLConnection
import java.net.SocketTimeoutException
import java.net.URL

private const val PLAYLIST_URL =
    "https://raw.githubusercontent.com/ntuser88/my-live-tv/main/playlist.m3u"

private const val DEFAULT_USER_AGENT =
    "Mozilla/5.0 (Linux; Android 15) AppleWebKit/537.36 " +
    "(KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36"

private const val PREFS_NAME = "my_live_tv_playlists"

private val DarkBg = Color(0xFF070B16)
private val CardBg = Color(0xFF151F32)
private val Accent = Color(0xFF19C8F5)
private val SelectedChannelBg = Color(0xFF123B55)
private val SelectedChannelBorder = Color(0xFF19C8F5)
private val FocusChannelBg = Color(0xFF17617D)
private val FocusChannelBorder = Color(0xFF8BE8FF)

data class Channel(
    val name: String,
    val category: String,
    val url: String = "",
    val pageUrl: String = "",
    val userAgent: String = "",
    val referrer: String = "",
    val drmType: String = "",
    val licenseKey: String = ""
)

data class PlaylistSource(
    val id: String,
    val name: String,
    val url: String,
    val isMain: Boolean = false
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
        pageUrl = "https://tvmalay.my/sukan-rtm/"),
    Channel("TV6", "Nasional",
        pageUrl = "https://rtmklik.rtm.gov.my/"),
    Channel("TV3", "Hiburan",
        pageUrl = "https://tvmalay.my/tv3/"),
    Channel("8TV", "Hiburan",
        pageUrl = "https://tvmalay.my/8tv/"),
    Channel("TV9", "Hiburan",
        pageUrl = "https://tvmalay.my/tv9/"),
    Channel("Bernama TV", "Berita",
        pageUrl = "https://www.youtube.com/watch?v=xhOiKF1eCI0"),
    Channel("Awesome TV", "Hiburan",
        pageUrl = "https://m.youtube.com/watch?v=85pkdboyVpA"),
    Channel("TV AlHijrah", "Nasional",
        pageUrl = "https://tvmalay.my/tv-alhijrah/"),
    Channel("TVS", "Nasional",
        pageUrl = "https://tvmalay.my/tvs/"),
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

// PARSER M3U + SOKONGAN DRM (WIDEVINE & CLEARKEY)
private fun parseM3U(content: String): List<Channel> {
    val result = mutableListOf<Channel>()

    var name = ""
    var groupTitle = ""
    var userAgent = ""
    var referrer = ""
    var drmType = ""
    var licenseKey = ""

    content.lineSequence().forEach { raw ->
        val line = raw.trim()

        when {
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
                }
            }

            line.startsWith("#EXTINF", true) -> {
                name = cleanChannelName(
                    line.substringAfterLast(",").trim()
                )

                groupTitle = Regex(
                    "group-title\\s*=\\s*\"([^\"]*)\"",
                    RegexOption.IGNORE_CASE
                ).find(line)?.groupValues?.getOrNull(1)?.trim()
                    .orEmpty()
            }

            (line.startsWith("http://", true) ||
             line.startsWith("https://", true)) &&
                name.isNotBlank() -> {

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
                        url = line,
                        userAgent = userAgent,
                        referrer = referrer,
                        drmType = finalDrmType,
                        licenseKey = licenseKey
                    )
                )

                name = ""
                groupTitle = ""
                userAgent = ""
                referrer = ""
                drmType = ""
                licenseKey = ""
            }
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

            val channels = parseM3U(content)
            if (channels.isEmpty()) {
                throw Exception("Tiada saluran dijumpai dalam playlist.")
            }
            channels
        } finally {
            connection.disconnect()
        }
    }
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
                    drmType = match.drmType,
                    licenseKey = match.licenseKey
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

@OptIn(UnstableApi::class)
private fun createChannelMediaSource(
    context: android.content.Context,
    channel: Channel,
    subtitleUrl: String = ""
): androidx.media3.exoplayer.source.MediaSource {

    val selectedUserAgent =
        channel.userAgent.ifBlank { DEFAULT_USER_AGENT }

    val headers = mutableMapOf<String, String>()

    if (channel.referrer.isNotBlank()) {
        headers["Referer"] = channel.referrer

        try {
            val uri = Uri.parse(channel.referrer)
            if (!uri.scheme.isNullOrBlank() && !uri.host.isNullOrBlank()) {
                headers["Origin"] = "${uri.scheme}://${uri.host}"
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

    val drmLower = channel.drmType.lowercase()
    val rawKey = channel.licenseKey.trim()
    val isClearKey = drmLower.contains("clearkey")
    val isWidevine = drmLower.contains("widevine")
    val isKeyUrl = rawKey.startsWith("http://", true) ||
        rawKey.startsWith("https://", true)

    // ClearKey berbentuk kid:key atau JSON (local DRM callback)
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
                streamUrl.endsWith(".m3u8", true) ->
                    setMimeType(MimeTypes.APPLICATION_M3U8)

                streamUrl.endsWith(".mpd", true) ->
                    setMimeType(MimeTypes.APPLICATION_MPD)
            }

            // Widevine atau ClearKey berbentuk URL lesen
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

            if (subtitleUrl.isNotBlank()) {
                val cleanUrl = subtitleUrl.substringBefore("?")
                    .lowercase()

                val subtitleMime = when {
                    cleanUrl.endsWith(".srt") ->
                        MimeTypes.APPLICATION_SUBRIP

                    cleanUrl.endsWith(".vtt") ->
                        MimeTypes.TEXT_VTT

                    else -> MimeTypes.TEXT_VTT
                }

                val subtitle = MediaItem.SubtitleConfiguration
                    .Builder(Uri.parse(subtitleUrl))
                    .setMimeType(subtitleMime)
                    .setLanguage("ms")
                    .setLabel("Subtitle")
                    .setSelectionFlags(C.SELECTION_FLAG_DEFAULT)
                    .build()

                setSubtitleConfigurations(listOf(subtitle))
            }
        }
        .build()

    return mediaSourceFactory.createMediaSource(mediaItem)
}

private fun formatPlaybackError(error: PlaybackException): String {
    var cause: Throwable? = error

    while (cause != null) {
        val current = cause

        when (current) {
            is HttpDataSource.InvalidResponseCodeException -> {
                return when (current.responseCode) {
                    401 -> "HTTP 401: Pelayan memerlukan pengesahan."
                    403 -> "HTTP 403: Akses ditolak oleh pelayan."
                    404 -> "HTTP 404: Pautan siaran tidak dijumpai."
                    408 -> "HTTP 408: Sambungan terlalu lama."
                    429 -> "HTTP 429: Terlalu banyak permintaan."
                    in 500..599 ->
                        "HTTP ${current.responseCode}: Masalah pelayan."
                    else -> "HTTP ${current.responseCode}: Permintaan gagal."
                }
            }
            is SocketTimeoutException ->
                return "TIMEOUT: Pelayan tidak memberi respons."
            is ParserException ->
                return "FORMAT: Format video tidak dapat dibaca."
        }
        cause = current.cause
    }

    return "Ralat ${error.errorCodeName}: " +
        (error.message ?: "Tidak diketahui")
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

private fun channelColor(name: String): Color = when (name) {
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

// SIMPAN & BACA PLAYLIST + TETAPAN TERAKHIR
private fun readSavedPlaylists(
    context: android.content.Context
): List<PlaylistSource> {
    val prefs = context.getSharedPreferences(
        PREFS_NAME, android.content.Context.MODE_PRIVATE
    )

    val result = mutableListOf(
        PlaylistSource(
            id = "main",
            name = "Playlist Utama",
            url = PLAYLIST_URL,
            isMain = true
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
                    url = item.getString("url")
                )
            )
        }
    } catch (_: Exception) {
    }

    return result
}

private fun savePlaylists(
    context: android.content.Context,
    playlists: List<PlaylistSource>
) {
    val array = JSONArray()

    playlists.filterNot { it.isMain }.forEach {
        array.put(
            JSONObject().apply {
                put("id", it.id)
                put("name", it.name)
                put("url", it.url)
            }
        )
    }

    context.getSharedPreferences(
        PREFS_NAME, android.content.Context.MODE_PRIVATE
    ).edit().putString("items", array.toString()).apply()
}

private fun saveActivePlaylistId(
    context: android.content.Context,
    playlistId: String
) {
    context.getSharedPreferences(
        PREFS_NAME, android.content.Context.MODE_PRIVATE
    ).edit().putString("active_playlist_id", playlistId).apply()
}

private fun readActivePlaylistId(
    context: android.content.Context
): String {
    return context.getSharedPreferences(
        PREFS_NAME, android.content.Context.MODE_PRIVATE
    ).getString("active_playlist_id", "main") ?: "main"
}

private fun saveLastChannelName(
    context: android.content.Context,
    channelName: String
) {
    context.getSharedPreferences(
        PREFS_NAME, android.content.Context.MODE_PRIVATE
    ).edit().putString("last_channel_name", channelName).apply()
}

private fun readLastChannelName(
    context: android.content.Context
): String {
    return context.getSharedPreferences(
        PREFS_NAME, android.content.Context.MODE_PRIVATE
    ).getString("last_channel_name", "") ?: ""
}

private fun saveLastCategory(
    context: android.content.Context,
    category: String
) {
    context.getSharedPreferences(
        PREFS_NAME, android.content.Context.MODE_PRIVATE
    ).edit().putString("last_category", category).apply()
}

private fun readLastCategory(
    context: android.content.Context
): String {
    return context.getSharedPreferences(
        PREFS_NAME, android.content.Context.MODE_PRIVATE
    ).getString("last_category", "") ?: ""
}

private fun saveNavState(
    context: android.content.Context,
    showPlaylistMenu: Boolean,
    menuMinimized: Boolean
) {
    context.getSharedPreferences(
        PREFS_NAME, android.content.Context.MODE_PRIVATE
    ).edit()
        .putBoolean("show_playlist_menu", showPlaylistMenu)
        .putBoolean("menu_minimized", menuMinimized)
        .apply()
}

private fun readShowPlaylistMenu(
    context: android.content.Context
): Boolean {
    return context.getSharedPreferences(
        PREFS_NAME, android.content.Context.MODE_PRIVATE
    ).getBoolean("show_playlist_menu", false)
}

private fun readMenuMinimized(
    context: android.content.Context
): Boolean {
    return context.getSharedPreferences(
        PREFS_NAME, android.content.Context.MODE_PRIVATE
    ).getBoolean("menu_minimized", false)
}

class MainActivity : ComponentActivity() {
    private var customView: View? = null
    private var customViewCallback:
        WebChromeClient.CustomViewCallback? = null
    private var originalSystemUiVisibility = 0
    private var originalRequestedOrientation =
        ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED

    var onWebFullscreenChanged: ((Boolean) -> Unit)? = null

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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MyLiveTV() }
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
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    var isFocused by remember { mutableStateOf(false) }

    val scale by animateFloatAsState(
        targetValue = when {
            isPressed -> 0.94f
            isFocused -> 1.03f
            else -> 1f
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "ccButtonScale"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .background(
                color = if (isFocused || isPressed)
                    accentColor.copy(alpha = 0.25f)
                else
                    Color(0x4D1E2E47),
                shape = RoundedCornerShape(10.dp)
            )
            .border(
                width = if (isFocused) 1.5.dp else 1.dp,
                color = if (isFocused || isPressed)
                    accentColor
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
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun ChannelLogo(
    channel: Channel,
    size: androidx.compose.ui.unit.Dp = 52.dp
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
            .background(Color(0xFF202D43), RoundedCornerShape(14.dp))
            .border(1.dp, Color(0xFF344862), RoundedCornerShape(14.dp)),
        contentAlignment = Alignment.Center
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap!!.asImageBitmap(),
                contentDescription = channel.name,
                modifier = Modifier.fillMaxSize().padding(5.dp),
                contentScale = ContentScale.Fit
            )
        } else {
            Text(
                channelInitial(channel.name),
                color = Color.White,
                fontSize = if (channelInitial(channel.name).length > 6)
                    8.sp else 15.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

@Composable
private fun WebChannelView(
    url: String,
    modifier: Modifier = Modifier,
    onWebViewCreated: (WebView) -> Unit,
    onStreamUrlDetected: (String) -> Unit,
    onShowCustomView: (View, WebChromeClient.CustomViewCallback) -> Unit,
    onHideCustomView: () -> Unit
) {
    val context = LocalContext.current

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
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val mainActivity = context as? MainActivity

    val exoPlayer = remember { ExoPlayer.Builder(context).build() }

    DisposableEffect(exoPlayer) {
        onDispose { exoPlayer.release() }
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
    var channels by remember {
        mutableStateOf(defaultChannels)
    }

    var currentChannel by remember { mutableStateOf<Channel?>(null) }
    var loading by remember { mutableStateOf(false) }
    var loaded by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var fullscreen by remember { mutableStateOf(false) }
    var webFullscreen by remember { mutableStateOf(false) }
    var webPageUrl by remember { mutableStateOf("") }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var detectedStreamUrl by remember { mutableStateOf("") }

    // STATE SUBTITLE / CAPTIONS
    var showSubtitleDialog by remember { mutableStateOf(false) }
    var newSubtitleUrl by remember { mutableStateOf("") }
    var subtitleUrl by remember { mutableStateOf("") }
    var subtitleMessage by remember { mutableStateOf("") }

    // STATE NAVIGASI TERAKHIR
    var showPlaylistMenu by remember {
        mutableStateOf(readShowPlaylistMenu(context))
    }
    var menuMinimized by remember {
        mutableStateOf(readMenuMinimized(context))
    }

    var showAddDialog by remember { mutableStateOf(false) }
    var newPlaylistName by remember { mutableStateOf("") }
    var newPlaylistUrl by remember { mutableStateOf("") }
    var playlistMessage by remember { mutableStateOf("") }

    val expandedCategories = remember {
        mutableStateMapOf<String, Boolean>().apply {
            val savedCategory = readLastCategory(context)
            if (savedCategory.isNotBlank()) {
                this[savedCategory] = true
            }
        }
    }

    DisposableEffect(mainActivity) {
        mainActivity?.onWebFullscreenChanged = { webFullscreen = it }
        onDispose { mainActivity?.onWebFullscreenChanged = null }
    }

    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onPlayerError(error: PlaybackException) {
                errorMessage =
                    "${currentChannel?.name ?: "Siaran"}: ${formatPlaybackError(error)}"
            }

            override fun onPlaybackStateChanged(state: Int) {
                if (state == Player.STATE_BUFFERING ||
                    state == Player.STATE_READY
                ) errorMessage = ""
            }
        }
        exoPlayer.addListener(listener)
        onDispose { exoPlayer.removeListener(listener) }
    }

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
        fullscreen = false
        detectedStreamUrl = ""
        subtitleUrl = ""
        newSubtitleUrl = ""
        subtitleMessage = ""
    }

    // MAIN PLAY CHANNEL + SOKONGAN DRM + SIMPAN SALURAN TERAKHIR
    fun playChannel(channel: Channel) {
        errorMessage = ""
        detectedStreamUrl = ""
        subtitleUrl = ""
        newSubtitleUrl = ""
        subtitleMessage = ""

        val cat = channel.category.ifBlank { "Lain-lain" }
        saveLastChannelName(context, channel.name)
        saveLastCategory(context, cat)
        expandedCategories[cat] = true

        // Sekat hanya jika DRM dikesan tetapi tiada licenseKey dalam playlist
        if (channel.drmType.isNotBlank() &&
            channel.licenseKey.isBlank() &&
            channel.url.isNotBlank()
        ) {
            closeWebPlayer()
            exoPlayer.pause()
            exoPlayer.clearMediaItems()

            currentChannel = channel
            webPageUrl = ""
            fullscreen = false

            errorMessage =
                "${channel.name}: ${channel.drmType}. " +
                "Kunci lesen (license_key) tidak dijumpai dalam playlist."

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
            fullscreen = false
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
                fullscreen = false
            } catch (e: Exception) {
                errorMessage = "Ralat pemain: ${e.message}"
            }
        } else if (channel.pageUrl.isNotBlank()) {
            closeWebPlayer()
            exoPlayer.pause()
            exoPlayer.clearMediaItems()
            currentChannel = channel
            webPageUrl = channel.pageUrl
            fullscreen = false
        } else {
            errorMessage = "${channel.name}: Sumber siaran belum tersedia."
        }
    }

    fun refreshPlaylist(
        source: PlaylistSource = activePlaylist,
        restoreLastChannel: Boolean = false
    ) {
        if (loading) return

        loading = true
        errorMessage = ""
        playlistMessage = ""

        scope.launch {
            try {
                val loadedChannels = loadPlaylist(source.url)

                channels = if (source.isMain) {
                    mergeChannels(loadedChannels)
                } else {
                    loadedChannels
                }

                expandedCategories.clear()
                val savedCategory = readLastCategory(context)
                if (savedCategory.isNotBlank()) {
                    expandedCategories[savedCategory] = true
                }

                loaded = true
                closePlayer()
                exoPlayer.stop()

                playlistMessage =
                    "${channels.size} saluran berjaya dimuatkan."

                // Mainkan semula saluran terakhir jika aplikasi baru dibuka
                if (restoreLastChannel && !showPlaylistMenu) {
                    val lastName = readLastChannelName(context)
                    if (lastName.isNotBlank()) {
                        val lastChannel = channels.firstOrNull {
                            it.name.equals(lastName, ignoreCase = true)
                        }
                        if (lastChannel != null) {
                            playChannel(lastChannel)
                        }
                    }
                }

            } catch (e: Exception) {
                loaded = false
                errorMessage =
                    "Gagal memuat playlist: ${e.message}"
            } finally {
                loading = false
            }
        }
    }

    fun selectPlaylist(source: PlaylistSource) {
        if (loading) return

        activePlaylist = source
        saveActivePlaylistId(context, source.id)
        showPlaylistMenu = false
        saveNavState(context, false, menuMinimized)
        loaded = false
        expandedCategories.clear()

        refreshPlaylist(source, restoreLastChannel = false)
    }

    fun addPlaylist() {
        val name = newPlaylistName.trim()
        val url = newPlaylistUrl.trim()

        if (name.isBlank() || url.isBlank()) {
            playlistMessage = "Sila isi nama dan URL playlist."
            return
        }

        if (!url.startsWith("http://") &&
            !url.startsWith("https://")
        ) {
            playlistMessage = "URL mesti bermula dengan http:// atau https://"
            return
        }

        if (playlists.any { it.url.equals(url, true) }) {
            playlistMessage = "Playlist ini sudah ditambah."
            return
        }

        val item = PlaylistSource(
            id = System.currentTimeMillis().toString(),
            name = name,
            url = url
        )

        playlists = playlists + item
        savePlaylists(context, playlists)
        newPlaylistName = ""
        newPlaylistUrl = ""
        showAddDialog = false
        playlistMessage = "Playlist berjaya disimpan. Pilih playlist untuk memuatkannya."
    }

    fun deletePlaylist(source: PlaylistSource) {
        if (source.isMain) return

        playlists = playlists.filterNot { it.id == source.id }
        savePlaylists(context, playlists)

        if (activePlaylist.id == source.id) {
            selectPlaylist(playlists.first())
        }
    }

    LaunchedEffect(Unit) {
        refreshPlaylist(activePlaylist, restoreLastChannel = true)
    }

    BackHandler(
        enabled = showAddDialog || showPlaylistMenu ||
            showSubtitleDialog || webFullscreen ||
            fullscreen || currentChannel != null
    ) {
        when {
            showAddDialog -> showAddDialog = false
            showSubtitleDialog -> showSubtitleDialog = false
            showPlaylistMenu -> {
                showPlaylistMenu = false
                saveNavState(context, false, menuMinimized)
            }
            webFullscreen -> mainActivity?.hideWebCustomView()
            fullscreen -> fullscreen = false
            webPageUrl.isNotBlank() -> {
                val browser = webViewRef
                if (browser != null && browser.canGoBack()) {
                    browser.goBack()
                } else closePlayer()
            }
            else -> closePlayer()
        }
    }

    // KAWALAN SUBTITLE
    fun subtitleOff() {
        exoPlayer.trackSelectionParameters =
            exoPlayer.trackSelectionParameters
                .buildUpon()
                .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true)
                .build()

        subtitleMessage = "Sari kata dimatikan."
        showSubtitleDialog = false
    }

    fun subtitleAuto() {
        exoPlayer.trackSelectionParameters =
            exoPlayer.trackSelectionParameters
                .buildUpon()
                .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, false)
                .build()

        subtitleMessage = "Sari kata automatik diaktifkan."
        showSubtitleDialog = false
    }

    fun chooseSubtitleTrack() {
        try {
            TrackSelectionDialogBuilder(
                context,
                "Pilih Sari Kata",
                exoPlayer,
                C.TRACK_TYPE_TEXT
            )
                .setShowDisableOption(true)
                .build()
                .show()
        } catch (e: Exception) {
            subtitleMessage = "Tiada trek sari kata tersedia."
        }
    }

    fun applyExternalSubtitle() {
        val url = newSubtitleUrl.trim()
        val channel = currentChannel

        if (channel == null || channel.url.isBlank()) {
            subtitleMessage =
                "Sari kata URL hanya tersedia untuk saluran ExoPlayer."
            return
        }

        if (!url.startsWith("https://", true) &&
            !url.startsWith("http://", true)
        ) {
            subtitleMessage = "URL sari kata tidak sah."
            return
        }

        val extension = url.substringBefore("?").lowercase()
        if (!extension.endsWith(".srt") &&
            !extension.endsWith(".vtt")
        ) {
            subtitleMessage = "Gunakan pautan fail .srt atau .vtt."
            return
        }

        try {
            val source = createChannelMediaSource(
                context,
                channel,
                url
            )

            exoPlayer.pause()
            exoPlayer.setMediaSource(source)
            exoPlayer.prepare()
            exoPlayer.play()

            subtitleUrl = url
            subtitleMessage = "Sari kata dimuatkan. Sila tunggu siaran dimainkan."
            showSubtitleDialog = false

        } catch (e: Exception) {
            subtitleMessage =
                "Gagal memuatkan sari kata: ${e.message}"
        }
    }

    MaterialTheme {
        Box(Modifier.fillMaxSize()) {
            if (showAddDialog) {
                AlertDialog(
                    onDismissRequest = { showAddDialog = false },
                    title = { Text("Tambah Playlist M3U") },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = newPlaylistName,
                                onValueChange = { newPlaylistName = it },
                                label = { Text("Nama playlist") },
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = newPlaylistUrl,
                                onValueChange = { newPlaylistUrl = it },
                                label = { Text("URL M3U") },
                                placeholder = {
                                    Text("https://contoh.com/playlist.m3u")
                                },
                                minLines = 2
                            )
                            if (playlistMessage.isNotBlank()) {
                                Text(
                                    playlistMessage,
                                    color = Color(0xFFFF8585),
                                    fontSize = 12.sp
                                )
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = { addPlaylist() }) {
                            Text("SIMPAN")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showAddDialog = false }) {
                            Text("BATAL")
                        }
                    }
                )
            }

            if (fullscreen && currentChannel != null) {
                Box(Modifier.fillMaxSize().background(Color.Black)) {
                    if (webPageUrl.isNotBlank()) {
                        WebChannelView(
                            url = webPageUrl,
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
                                    player = exoPlayer
                                    useController = true
                                }
                            },
                            update = { it.player = exoPlayer }
                        )
                    }

                    IconButton(
                        onClick = { fullscreen = false },
                        modifier = Modifier.align(Alignment.TopEnd).padding(12.dp)
                            .size(38.dp)
                            .background(Color(0x99000000), RoundedCornerShape(50))
                    ) {
                        Text("✕", color = Color.White, fontSize = 21.sp)
                    }

                    Text(
                        currentChannel?.name ?: "",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.align(Alignment.BottomStart)
                            .padding(20.dp)
                            .background(Color(0x99000000), RoundedCornerShape(8.dp))
                            .padding(10.dp)
                    )
                }
            } else {

                Row(
                    Modifier.fillMaxSize().background(DarkBg)
                ) {
                    // PANEL KIRI: MENU DAN SENARAI PLAYLIST/SALURAN
                    Column(
                        Modifier.width(210.dp).fillMaxHeight()
                            .background(Color(0xFF0D1729)).padding(12.dp)
                    ) {
                        // HEADER MENU: BOLEH MINIMIZE
                        Row(
                            Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            if (!menuMinimized) {
                                Column {
                                    Text(
                                        "MY LIVE TV",
                                        color = Accent,
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Text(
                                        "MALAYSIA • LIVE STREAM",
                                        color = Color(0xFF8B9BB3),
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            IconButton(
                                onClick = {
                                    menuMinimized = !menuMinimized
                                    saveNavState(context, showPlaylistMenu, menuMinimized)
                                }
                            ) {
                                Text(
                                    if (menuMinimized) "☰" else "‹",
                                    color = Accent,
                                    fontSize = 25.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        if (!menuMinimized) {
                            Spacer(Modifier.height(18.dp))

                            Text(
                                "MENU UTAMA",
                                color = Color(0xFF8B9BB3),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(Modifier.height(8.dp))

                            Button(
                                onClick = {
                                    showPlaylistMenu = false
                                    saveNavState(context, false, menuMinimized)
                                },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (!showPlaylistMenu)
                                        Color(0xFF123B55) else CardBg
                                ),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("▣  LIVE TV", fontSize = 11.sp)
                            }

                            Button(
                                onClick = {
                                    showPlaylistMenu = true
                                    saveNavState(context, true, menuMinimized)
                                    playlistMessage = ""
                                },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (showPlaylistMenu)
                                        Color(0xFF123B55) else CardBg
                                ),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("☷  PLAYLIST SAYA", fontSize = 11.sp)
                            }
                        }

                        Spacer(Modifier.height(14.dp))

                        if (!showPlaylistMenu) {
                            Text(
                                activePlaylist.name.uppercase(),
                                color = Accent,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(Modifier.height(8.dp))

                            val groupedChannels = channels
                                .groupBy {
                                    it.category.ifBlank { "Lain-lain" }
                                }
                                .toSortedMap()

                            LazyColumn(
                                modifier = Modifier.weight(1f).focusGroup()
                            ) {
                                groupedChannels.forEach { (category, categoryChannels) ->

                                    item(key = "category-$category") {
                                        Row(
                                            Modifier.fillMaxWidth()
                                                .padding(bottom = 7.dp, top = 5.dp)
                                                .background(
                                                    Color(0xFF1B2B42),
                                                    RoundedCornerShape(10.dp)
                                                )
                                                .clickable {
                                                    val newState = !(expandedCategories[category] ?: false)
                                                    expandedCategories[category] = newState
                                                    if (newState) {
                                                        saveLastCategory(context, category)
                                                    }
                                                }
                                                .padding(
                                                    horizontal = 12.dp,
                                                    vertical = 11.dp
                                                ),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                when (category) {
                                                    "Movie" -> "🎬"
                                                    "Berita" -> "📰"
                                                    "Sukan" -> "⚽"
                                                    "Kanak-kanak" -> "🧸"
                                                    "Dokumentari" -> "🌍"
                                                    "Muzik" -> "🎵"
                                                    "Hiburan" -> "📺"
                                                    "Nasional" -> "🇲🇾"
                                                    else -> "📂"
                                                },
                                                fontSize = 15.sp
                                            )

                                            Spacer(Modifier.width(9.dp))

                                            Text(
                                                category,
                                                color = Color.White,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.weight(1f)
                                            )

                                            Text(
                                                "${categoryChannels.size}",
                                                color = Accent,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold
                                            )

                                            Spacer(Modifier.width(8.dp))

                                            Text(
                                                if (expandedCategories[category] == true)
                                                    "▼" else "▶",
                                                color = Accent,
                                                fontSize = 11.sp
                                            )
                                        }
                                    }

                                    if (expandedCategories[category] == true) {
                                        categoryChannels.forEachIndexed { index, channel ->

                                            item(
                                                key = "channel-$category-$index-${channel.name}"
                                            ) {
                                                val selected =
                                                    currentChannel?.name == channel.name

                                                var focused by remember(channel.name) {
                                                    mutableStateOf(false)
                                                }

                                                Row(
                                                    Modifier.fillMaxWidth()
                                                        .padding(
                                                            start = 8.dp,
                                                            bottom = 8.dp
                                                        )
                                                        .background(
                                                            when {
                                                                focused -> FocusChannelBg
                                                                selected -> SelectedChannelBg
                                                                else -> CardBg
                                                            },
                                                            RoundedCornerShape(14.dp)
                                                        )
                                                        .then(
                                                            if (focused || selected) Modifier.border(
                                                                1.5.dp,
                                                                if (focused) FocusChannelBorder
                                                                else SelectedChannelBorder,
                                                                RoundedCornerShape(14.dp)
                                                            ) else Modifier
                                                        )
                                                        .onFocusChanged {
                                                            focused = it.isFocused
                                                        }
                                                        .focusable()
                                                        .clickable {
                                                            playChannel(channel)
                                                        }
                                                        .padding(9.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    ChannelLogo(channel, 42.dp)

                                                    Spacer(Modifier.width(9.dp))

                                                    Column(Modifier.weight(1f)) {
                                                        Text(
                                                            channel.name,
                                                            color = Color.White,
                                                            fontSize = 12.sp,
                                                            fontWeight = FontWeight.Bold
                                                        )

                                                        Text(
                                                            if (channel.drmType.isNotBlank())
                                                                "● DRM"
                                                            else if (channel.url.isNotBlank())
                                                                "● M3U STREAM"
                                                            else "● WEB PLAYER",
                                                            color = when {
                                                                channel.drmType.isNotBlank() ->
                                                                    Color(0xFFFFC266)
                                                                channel.url.isNotBlank() ->
                                                                    Color(0xFF65E6A5)
                                                                else ->
                                                                    Color(0xFF91A4C0)
                                                            },
                                                            fontSize = 8.sp
                                                        )
                                                    }

                                                    if (selected) {
                                                        Text("✓", color = Accent)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            Button(
                                onClick = { refreshPlaylist() },
                                enabled = !loading,
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF123B55)
                                )
                            ) {
                                Text(
                                    if (loading) "MEMUAT..."
                                    else "↻ REFRESH PLAYLIST",
                                    fontSize = 10.sp
                                )
                            }

                            Text(
                                "${channels.size} SALURAN",
                                color = Color(0xFF8B9BB3),
                                fontSize = 10.sp,
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                                    .padding(top = 8.dp)
                            )
                        } else {
                            Column(
                                Modifier.weight(1f).verticalScroll(
                                    rememberScrollState()
                                )
                            ) {
                                Text(
                                    "SENARAI PLAYLIST",
                                    color = Color(0xFF8B9BB3),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                Spacer(Modifier.height(10.dp))

                                playlists.forEach { source ->
                                    val active =
                                        activePlaylist.id == source.id

                                    Column(
                                        Modifier.fillMaxWidth()
                                            .padding(bottom = 9.dp)
                                            .background(
                                                if (active) SelectedChannelBg
                                                else CardBg,
                                                RoundedCornerShape(12.dp)
                                            )
                                            .border(
                                                if (active) 1.dp else 0.dp,
                                                if (active) Accent else CardBg,
                                                RoundedCornerShape(12.dp)
                                            )
                                            .clickable {
                                                selectPlaylist(source)
                                            }
                                            .padding(10.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                "☷",
                                                color = Accent,
                                                fontSize = 18.sp
                                            )

                                            Spacer(Modifier.width(8.dp))

                                            Text(
                                                source.name,
                                                color = Color.White,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.weight(1f)
                                            )

                                            if (active) {
                                                Text(
                                                    "✓",
                                                    color = Color(0xFF65E6A5)
                                                )
                                            }
                                        }

                                        Text(
                                            if (source.isMain)
                                                "Playlist asal MY LIVE TV"
                                            else "Playlist M3U tambahan",
                                            color = Color(0xFF91A4C0),
                                            fontSize = 9.sp,
                                            modifier = Modifier.padding(
                                                start = 26.dp,
                                                top = 4.dp
                                            )
                                        )

                                        if (!source.isMain) {
                                            TextButton(
                                                onClick = {
                                                    deletePlaylist(source)
                                                },
                                                contentPadding = PaddingValues(0.dp)
                                            ) {
                                                Text(
                                                    "PADAM PLAYLIST",
                                                    color = Color(0xFFFF8585),
                                                    fontSize = 9.sp
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            Button(
                                onClick = {
                                    playlistMessage = ""
                                    newPlaylistName = ""
                                    newPlaylistUrl = ""
                                    showAddDialog = true
                                },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF087B59)
                                )
                            ) {
                                Text("+ TAMBAH PLAYLIST", fontSize = 10.sp)
                            }

                            Spacer(Modifier.height(6.dp))

                            Text(
                                "${playlists.size} playlist disimpan",
                                color = Color(0xFF8B9BB3),
                                fontSize = 10.sp,
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            )
                        }
                    }

                    // PANEL KANAN: PAPARAN VIDEO
                    Column(
                        Modifier.weight(1f).fillMaxHeight()
                            .background(DarkBg).padding(18.dp)
                    ) {
                        Row(
                            Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    if (showPlaylistMenu)
                                        "PENGURUSAN PLAYLIST"
                                    else "MY LIVE TV",
                                    color = Color.White,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )

                                Text(
                                    if (showPlaylistMenu)
                                        "Tambah dan urus senarai M3U anda"
                                    else currentChannel?.name
                                        ?: activePlaylist.name,
                                    color = Color(0xFF8B9BB3),
                                    fontSize = 12.sp
                                )
                            }

                            if (!showPlaylistMenu) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        Modifier.background(
                                            Color(0xFF38202B),
                                            RoundedCornerShape(20.dp)
                                        ).padding(
                                            horizontal = 12.dp,
                                            vertical = 7.dp
                                        )
                                    ) {
                                        Text(
                                            "● LIVE TV",
                                            color = Color.White,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    if (currentChannel != null) {
                                        Spacer(Modifier.width(10.dp))

                                        // BUTANG CC
                                        Button(
                                            onClick = {
                                                if (webPageUrl.isNotBlank()) {
                                                    subtitleMessage =
                                                        "Sari kata WebView dikawal oleh laman web."
                                                    showSubtitleDialog = true
                                                } else {
                                                    subtitleMessage = ""
                                                    showSubtitleDialog = true
                                                }
                                            },
                                            contentPadding = PaddingValues(
                                                horizontal = 12.dp,
                                                vertical = 8.dp
                                            ),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = Color(0xFF17617D)
                                            )
                                        ) {
                                            Text("CC", fontSize = 12.sp)
                                        }

                                        Spacer(Modifier.width(8.dp))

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
                                            Text("⛶ PENUH", fontSize = 11.sp)
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(16.dp))

                        if (showPlaylistMenu) {
                            Column(
                                Modifier.fillMaxSize().background(
                                    Color(0xFF0D1729),
                                    RoundedCornerShape(18.dp)
                                ).padding(24.dp),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("☷", color = Accent, fontSize = 52.sp)

                                Spacer(Modifier.height(12.dp))

                                Text(
                                    "PLAYLIST SAYA",
                                    color = Color.White,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )

                                Spacer(Modifier.height(8.dp))

                                Text(
                                    "Pilih playlist di sebelah kiri untuk memuatkan salurannya.",
                                    color = Color(0xFF8B9BB3),
                                    fontSize = 13.sp
                                )

                                Spacer(Modifier.height(18.dp))

                                Button(
                                    onClick = {
                                        newPlaylistName = ""
                                        newPlaylistUrl = ""
                                        playlistMessage = ""
                                        showAddDialog = true
                                    }
                                ) {
                                    Text("+ TAMBAH PLAYLIST M3U")
                                }

                                if (playlistMessage.isNotBlank()) {
                                    Spacer(Modifier.height(12.dp))

                                    Text(
                                        playlistMessage,
                                        color = Color(0xFF65E6A5),
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        } else {
                            Box(
                                Modifier.fillMaxWidth().weight(1f)
                                    .background(
                                        Color(0xFF02050B),
                                        RoundedCornerShape(18.dp)
                                    )
                                    .border(
                                        1.dp,
                                        Color(0xFF24364D),
                                        RoundedCornerShape(18.dp)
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
                                            },
                                            onShowCustomView = { view, callback ->
                                                mainActivity?.showWebCustomView(
                                                    view,
                                                    callback
                                                )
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
                                            "▶",
                                            color = Accent,
                                            fontSize = 54.sp
                                        )

                                        Spacer(Modifier.height(16.dp))

                                        Text(
                                            "MY LIVE TV",
                                            color = Color.White,
                                            fontSize = 28.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        )

                                        Spacer(Modifier.height(8.dp))

                                        Text(
                                            "Pilih saluran untuk mula menonton",
                                            color = Color(0xFF8B9BB3),
                                            fontSize = 13.sp
                                        )

                                        Spacer(Modifier.height(16.dp))

                                        Text(
                                            "${channels.size} SALURAN • ${activePlaylist.name.uppercase()}",
                                            color = Accent,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }

                            Spacer(Modifier.height(12.dp))

                            if (detectedStreamUrl.isNotBlank()) {
                                Text(
                                    "PAUTAN VIDEO DIKESAN:",
                                    color = Color(0xFF65E6A5),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )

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
                                        Modifier.size(18.dp),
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
                                    "✓ ${channels.size} saluran dimuatkan • ${activePlaylist.name}",
                                    color = Color(0xFF65E6A5),
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
            }

            // PANEL CC / SUBTITLE TERAPUNG (TRANSPARENT + ANIMASI)
            if (showSubtitleDialog) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0x44000000))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            showSubtitleDialog = false
                        }
                )
            }

            AnimatedVisibility(
                visible = showSubtitleDialog,
                enter = fadeIn() + slideInHorizontally(initialOffsetX = { it / 2 }),
                exit = fadeOut() + slideOutHorizontally(targetOffsetX = { it / 2 }),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 68.dp, end = 18.dp)
            ) {
                Column(
                    modifier = Modifier
                        .width(260.dp)
                        .background(
                            color = Color(0xCC0A1220),
                            shape = RoundedCornerShape(16.dp)
                        )
                        .border(
                            width = 1.dp,
                            color = Color(0x6619C8F5),
                            shape = RoundedCornerShape(16.dp)
                        )
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "SARI KATA (CC)",
                            color = Accent,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            "✕",
                            color = Color(0xFF91A4C0),
                            fontSize = 16.sp,
                            modifier = Modifier
                                .clickable { showSubtitleDialog = false }
                                .padding(horizontal = 4.dp)
                        )
                    }

                    AnimatedCcButton("● AUTO (Terbina dalam)") {
                        subtitleAuto()
                    }

                    AnimatedCcButton("☰ PILIH TRACK SARI KATA") {
                        chooseSubtitleTrack()
                    }

                    AnimatedCcButton(
                        text = "○ OFF (Tutup sari kata)",
                        accentColor = Color(0xFFFF8585)
                    ) {
                        subtitleOff()
                    }

                    HorizontalDivider(color = Color(0x33FFFFFF))

                    OutlinedTextField(
                        value = newSubtitleUrl,
                        onValueChange = { newSubtitleUrl = it },
                        placeholder = {
                            Text(
                                "URL .srt / .vtt",
                                fontSize = 10.sp,
                                color = Color(0xFF8B9BB3)
                            )
                        },
                        singleLine = true,
                        textStyle = LocalTextStyle.current.copy(
                            color = Color.White,
                            fontSize = 11.sp
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    AnimatedCcButton(
                        text = "✓ GUNA URL SARI KATA",
                        accentColor = Color(0xFF65E6A5)
                    ) {
                        applyExternalSubtitle()
                    }

                    if (subtitleMessage.isNotBlank()) {
                        Text(
                            subtitleMessage,
                            color = Color(0xFFFFC266),
                            fontSize = 10.sp
                        )
                    }
                }
            }
        }
    }
}
