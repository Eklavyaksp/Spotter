package dev.yashksp.riff.data

/** Artist card model used by the Home screen's featured carousel. */
data class TopArtist(
    val id: String,
    val name: String,
    val listeners: String,
    val imageUrl: String,
)
