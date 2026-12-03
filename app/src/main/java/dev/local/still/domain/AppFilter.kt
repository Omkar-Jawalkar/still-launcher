package dev.local.still.domain

data class AppEntry(val label: String, val packageName: String)

object AppFilter {
    /** Blank query: visible apps A→Z. Otherwise: label matches (hidden included), prefix matches first. */
    fun filter(apps: List<AppEntry>, query: String, hidden: Set<String>): List<AppEntry> {
        val q = query.trim().lowercase()
        val byLabel = compareBy<AppEntry> { it.label.lowercase() }
        if (q.isEmpty()) return apps.filterNot { it.packageName in hidden }.sortedWith(byLabel)
        val matches = apps.filter { it.label.lowercase().contains(q) }
        val (prefix, rest) = matches.partition { it.label.lowercase().startsWith(q) }
        return prefix.sortedWith(byLabel) + rest.sortedWith(byLabel)
    }
}
