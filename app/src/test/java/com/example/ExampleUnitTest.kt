package com.example

import com.example.data.bible.BibleCatalog
import com.example.data.bible.BibleStudyData
import com.example.data.offline.OfflineBibleKnowledge
import com.example.data.preferences.UserPreferences
import com.example.notifications.DailyVerseNotificationHelper
import com.example.ui.theme.ReaderThemeVariant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun kjvStarterVerses_includeFull2Chronicles24() {
        val chronVerses = BibleStudyData.kjvStarterVerses.filter {
            it.bookName == "2 Chronicles" && it.chapter == 24
        }
        assertEquals(27, chronVerses.size)
        assertTrue(chronVerses.any { it.verse == 4 && it.text.contains("Joash") })
        assertTrue(chronVerses.any { it.verse == 19 && it.text.contains("prophets") })
    }

    @Test
    fun commentaryAndCrossRefs_existFor2Chronicles24() {
        val comment9 = BibleStudyData.getCommentary("2 Chronicles", 24, 9)
        assertTrue(comment9.noteBody.contains("Joash"))

        val (count, refs19) = BibleStudyData.getCrossReferences("2 Chronicles", 24, 19)
        assertEquals(17, count)
        assertTrue(refs19.isNotEmpty())
        assertEquals("2 Kings 17:13-15", refs19.first().referenceLabel)
    }

    @Test
    fun topicSearch_matchesHolySpiritAndAnxietyAndPeace() {
        val holySpirit = BibleStudyData.findTopicForQuery("Holy spirit")
        assertNotNull(holySpirit)
        assertEquals(16, holySpirit!!.reportedCount)
        assertTrue(holySpirit.passages.any { it.shortRef == "Joh 14:26" })

        val anxiety = BibleStudyData.findTopicForQuery("Anxiety")
        assertNotNull(anxiety)
        assertEquals(20, anxiety!!.reportedCount)
        assertTrue(anxiety.passages.any { it.shortRef == "Php 4:6-7" })

        val peaceVerses = OfflineBibleKnowledge.starterScriptureVerses.filter {
            it.translationId == "kjv" && it.text.contains("peace", ignoreCase = true)
        }
        assertTrue(peaceVerses.size >= 5)
    }

    @Test
    fun catalogAndThemes_areConsistent() {
        assertEquals(66, BibleCatalog.allBooks.size)
        assertEquals("KJV", BibleCatalog.translationById("kjv").shortName)
        assertEquals(4, ReaderThemeVariant.entries.size)
    }

    @Test
    fun dailyVerseNotificationPayload_prioritizesAdminPinnedVerse() {
        val defaultPrefs = UserPreferences()
        assertFalse(defaultPrefs.isNameLocked)
        assertTrue(defaultPrefs.notificationsEnabled)

        val automatic = DailyVerseNotificationHelper.resolveActiveVerse(defaultPrefs)
        assertTrue(automatic.reference.isNotBlank())
        assertTrue(automatic.text.isNotBlank())

        val adminPinned = defaultPrefs.copy(
            adminDailyVerseRef = "John 3:16",
            adminDailyVerseBook = "John",
            adminDailyVerseChapter = 3,
            adminDailyVerseNumber = 16,
            adminDailyVerseText = "For God so loved the world, that he gave his only begotten Son."
        )
        val resolved = DailyVerseNotificationHelper.resolveActiveVerse(adminPinned)
        assertEquals("John 3:16", resolved.reference)
        assertEquals("John", resolved.bookName)
        assertEquals(3, resolved.chapter)
        assertEquals(16, resolved.verseNumber)
    }

    @Test
    fun comprehensiveBibleTopics_includeRaptureAndFinalJudgmentDayAndAreComplete() {
        assertTrue(BibleStudyData.topics.size >= 30)

        for (topic in BibleStudyData.topics) {
            assertTrue("Topic ${topic.topicTitle} should have >= 8 passages", topic.passages.size >= 8)
            assertEquals("Topic ${topic.topicTitle} reportedCount must match passages.size", topic.passages.size, topic.reportedCount)
            assertTrue("Topic ${topic.topicTitle} should have summary", topic.summary.isNotBlank())
            assertTrue("Topic ${topic.topicTitle} should have category", topic.category.isNotBlank())
            for (passage in topic.passages) {
                assertNotNull(
                    "Invalid canonical book name ${passage.bookName} in ${topic.topicTitle}",
                    BibleCatalog.findBook(passage.bookName)
                )
                assertTrue(passage.text.isNotBlank())
            }
        }

        val rapture = BibleStudyData.findTopicForQuery("Rapture")
        assertNotNull(rapture)
        assertEquals("Rapture", rapture!!.topicTitle)
        assertTrue(rapture.passages.any { it.shortRef == "1Th 4:16-17" })
        assertEquals("Rapture", BibleStudyData.findTopicForQuery("pagdagit")?.topicTitle)

        val judgment = BibleStudyData.findTopicForQuery("final judgement")
        assertNotNull(judgment)
        assertEquals("Final Judgment Day", judgment!!.topicTitle)
        assertTrue(judgment.passages.any { it.shortRef == "Rev 20:11-12" })
        assertEquals("Final Judgment Day", BibleStudyData.findTopicForQuery("paghuhukom")?.topicTitle)

        assertTrue(
            OfflineBibleKnowledge.starterScriptureVerses.any {
                it.bookName == "Revelation" && it.chapter == 20 && it.verse == 11
            }
        )
    }
}
