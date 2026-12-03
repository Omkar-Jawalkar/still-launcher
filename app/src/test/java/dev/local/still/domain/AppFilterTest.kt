package dev.local.still.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class AppFilterTest {
    private val apps = listOf(
        AppEntry("maps", "com.maps"),
        AppEntry("Camera", "com.cam"),
        AppEntry("Instagram", "com.insta"),
        AppEntry("Calendar", "com.cal"),
        AppEntry("Phone", "com.phone"),
    )

    @Test fun blankQuery_sortsCaseInsensitive_andDropsHidden() {
        val out = AppFilter.filter(apps, "  ", hidden = setOf("com.insta"))
        assertEquals(listOf("Calendar", "Camera", "maps", "Phone"), out.map { it.label })
    }

    @Test fun query_matchesCaseInsensitive_prefixFirst() {
        val out = AppFilter.filter(apps, "A", hidden = emptySet())
        // prefix matches ("A..." none) then contains; all contain "a"
        assertEquals(listOf("Calendar", "Camera", "Instagram", "maps"), out.map { it.label })
        val out2 = AppFilter.filter(apps, "ca", hidden = emptySet())
        assertEquals(listOf("Calendar", "Camera"), out2.map { it.label })
        val out3 = AppFilter.filter(apps, "am", hidden = emptySet())
        assertEquals(listOf("Camera", "Instagram"), out3.map { it.label })
    }

    @Test fun query_findsHiddenApps() {
        val out = AppFilter.filter(apps, "insta", hidden = setOf("com.insta"))
        assertEquals(listOf("Instagram"), out.map { it.label })
    }

    @Test fun prefixMatchesComeBeforeContainsMatches() {
        val list = listOf(AppEntry("Bmap", "b"), AppEntry("Maps", "m"))
        assertEquals(listOf("Maps", "Bmap"), AppFilter.filter(list, "map", emptySet()).map { it.label })
    }
}
