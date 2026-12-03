package dev.local.still.domain

enum class ThemeId(val id: String, val title: String) {
    DEFAULT("default", "Default"),
    JAPANESE("japanese", "Japanese"),
    TECHNO("techno", "Techno"),
    HACKER("hacker", "Hacker");

    companion object {
        fun from(id: String?): ThemeId = entries.firstOrNull { it.id == id } ?: DEFAULT
    }
}
