package dev.local.still.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class ThemeIdTest {
    @Test fun parsesKnownIds() {
        assertEquals(ThemeId.JAPANESE, ThemeId.from("japanese"))
        assertEquals(ThemeId.TECHNO, ThemeId.from("techno"))
        assertEquals(ThemeId.HACKER, ThemeId.from("hacker"))
        assertEquals(ThemeId.DEFAULT, ThemeId.from("default"))
    }

    @Test fun unknownOrMissing_fallsBackToDefault() {
        assertEquals(ThemeId.DEFAULT, ThemeId.from(null))
        assertEquals(ThemeId.DEFAULT, ThemeId.from("vaporwave"))
    }

    @Test fun roundTrips() = ThemeId.entries.forEach { assertEquals(it, ThemeId.from(it.id)) }
}
