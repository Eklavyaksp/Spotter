package dev.lelonio.square.data.util

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.URI

sealed class SpotifyLink(val rawId: String) {
    abstract val uri: String

    data class Track(val id: String) : SpotifyLink(id) {
        override val uri: String get() = "spotify:track:$id"
    }
    data class Album(val id: String) : SpotifyLink(id) {
        override val uri: String get() = "spotify:album:$id"
    }
    data class Playlist(val id: String) : SpotifyLink(id) {
        override val uri: String get() = "spotify:playlist:$id"
    }
    data class Artist(val id: String) : SpotifyLink(id) {
        override val uri: String get() = "spotify:artist:$id"
    }
}

object SpotifyLinkParser {
    private val shortLinkHosts = setOf("spotify.link", "spoti.fi")
    private val redirectClient = OkHttpClient.Builder().followRedirects(true).build()
    private val HTTP_REGEX = Regex(
        """https?://(?:open\.)?spotify\.com/(?:intl-[a-zA-Z]+/)?(track|album|playlist|artist)/([a-zA-Z0-9]+)""",
        RegexOption.IGNORE_CASE,
    )
    private val URI_REGEX = Regex(
        """spotify:(track|album|playlist|artist):([a-zA-Z0-9]+)""",
        RegexOption.IGNORE_CASE,
    )

    fun parse(input: String): SpotifyLink? {
        val trimmed = input.trim()
        val httpMatch = HTTP_REGEX.find(trimmed)
        if (httpMatch != null) {
            val type = httpMatch.groupValues[1].lowercase()
            val id = httpMatch.groupValues[2]
            return create(type, id)
        }
        val uriMatch = URI_REGEX.find(trimmed)
        if (uriMatch != null) {
            val type = uriMatch.groupValues[1].lowercase()
            val id = uriMatch.groupValues[2]
            return create(type, id)
        }
        return null
    }

    fun isShortLink(input: String): Boolean = runCatching {
        val uri = URI(input.trim())
        uri.scheme.equals("https", ignoreCase = true) &&
            uri.host?.lowercase() in shortLinkHosts
    }.getOrDefault(false)

    /** Spotify's mobile share sheet often copies a short URL instead of the playlist URL. */
    suspend fun resolve(input: String): SpotifyLink? {
        parse(input)?.let { return it }
        if (!isShortLink(input)) return null
        return withContext(Dispatchers.IO) {
            val request = Request.Builder().url(input.trim()).get().build()
            redirectClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@withContext null
                parse(response.request.url.toString())
            }
        }
    }

    private fun create(type: String, id: String): SpotifyLink? {
        return when (type) {
            "track" -> SpotifyLink.Track(id)
            "album" -> SpotifyLink.Album(id)
            "playlist" -> SpotifyLink.Playlist(id)
            "artist" -> SpotifyLink.Artist(id)
            else -> null
        }
    }
}
