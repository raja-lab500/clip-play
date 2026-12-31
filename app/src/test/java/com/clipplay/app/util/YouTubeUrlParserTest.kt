package com.clipplay.app.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class YouTubeUrlParserTest {

    @Test
    fun parsesRawVideoId() {
        val parsed = YouTubeUrlParser.parse("aqz-KE-bpKQ")
        assertNotNull(parsed)
        assertEquals("aqz-KE-bpKQ", parsed?.id)
        assertEquals("Raw Video ID", parsed?.format)
        assertEquals(0f, parsed?.startSeconds)
    }

    @Test
    fun parsesStandardWatchUrlWithTimestamp() {
        val parsed = YouTubeUrlParser.parse("https://www.youtube.com/watch?v=aqz-KE-bpKQ&t=1m30s")
        assertNotNull(parsed)
        assertEquals("aqz-KE-bpKQ", parsed?.id)
        assertEquals("Watch URL", parsed?.format)
        assertEquals(90f, parsed?.startSeconds)
    }

    @Test
    fun parsesWatchUrlWithoutSchemeAndTrailingSlash() {
        val parsed = YouTubeUrlParser.parse("youtube.com/watch/?v=eRsGyueVLvQ&start=45")
        assertNotNull(parsed)
        assertEquals("eRsGyueVLvQ", parsed?.id)
        assertEquals(45f, parsed?.startSeconds)
    }

    @Test
    fun parsesShortLinkWithFragmentTimestamp() {
        val parsed = YouTubeUrlParser.parse("https://youtu.be/R6MlUcmOul8#t=2m15")
        assertNotNull(parsed)
        assertEquals("R6MlUcmOul8", parsed?.id)
        assertEquals("Short Link (youtu.be)", parsed?.format)
        assertEquals(135f, parsed?.startSeconds)
    }

    @Test
    fun parsesSharedSnippetPreservingFormatAndTimestamp() {
        val parsed = YouTubeUrlParser.parse("Check out this video! https://youtu.be/aqz-KE-bpKQ?t=1h2m3s!")
        assertNotNull(parsed)
        assertEquals("aqz-KE-bpKQ", parsed?.id)
        assertEquals("Short Link (youtu.be)", parsed?.format)
        assertEquals(3723f, parsed?.startSeconds)
    }

    @Test
    fun parsesShortsLiveEmbedMusicAndLegacyV() {
        assertEquals("YouTube Shorts", YouTubeUrlParser.parse("https://youtube.com/shorts/aqz-KE-bpKQ")?.format)
        assertEquals("Live Stream", YouTubeUrlParser.parse("https://www.youtube.com/live/aqz-KE-bpKQ?feature=share")?.format)
        assertEquals("Embed URL", YouTubeUrlParser.parse("https://www.youtube-nocookie.com/embed/aqz-KE-bpKQ")?.format)
        assertEquals("YouTube Music", YouTubeUrlParser.parse("https://music.youtube.com/watch?v=aqz-KE-bpKQ")?.format)
        assertEquals("Legacy Embed", YouTubeUrlParser.parse("https://www.youtube.com/v/aqz-KE-bpKQ")?.format)
    }

    @Test
    fun rejectsInvalidOrTooLongVideoIdsAndFakeQueryParams() {
        assertNull(YouTubeUrlParser.parse("https://www.youtube.com/watch?v=aqz-KE-bpKQEXTRA"))
        assertNull(YouTubeUrlParser.parse("https://www.youtube.com/watch?prev=aqz-KE-bpKQ"))
        assertNull(YouTubeUrlParser.parse("not a link at all"))
        assertNull(YouTubeUrlParser.parse("   "))
    }

    @Test
    fun handlesEdgeCaseTimestampsAndDurations() {
        assertEquals(0f, YouTubeUrlParser.parseTimestamp("NaN"))
        assertEquals(0f, YouTubeUrlParser.parseTimestamp("Infinity"))
        assertEquals(0f, YouTubeUrlParser.parseTimestamp("-12"))
        assertEquals(93f, YouTubeUrlParser.parseTimestamp("1m33s"))
        assertEquals(93f, YouTubeUrlParser.parseTimestamp("1m33"))
        assertEquals("0:00", YouTubeUrlParser.formatDuration(Float.NaN))
        assertEquals("0:00", YouTubeUrlParser.formatDuration(-5f))
        assertEquals("1:30", YouTubeUrlParser.formatDuration(90.8f))
        assertEquals("1:02:03", YouTubeUrlParser.formatDuration(3723f))
    }
}
