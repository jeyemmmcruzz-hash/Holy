package com.example.data.bible

import java.time.LocalDate

enum class Testament(val label: String) {
    OLD("Old Testament"),
    NEW("New Testament")
}

data class BibleBook(
    val number: Int,
    val name: String,
    val testament: Testament,
    val chapters: Int,
    val category: String
)

data class BibleTranslation(
    val id: String,
    val shortName: String,
    val fullName: String,
    val license: String,
    val language: String = "English"
)

data class DailyVerseSeed(
    val reference: String,
    val bookName: String,
    val chapter: Int,
    val verseStart: Int
)

data class DailyGospelSeed(
    val gospelAuthor: String,
    val reference: String,
    val chapter: Int,
    val title: String
)

object BibleCatalog {

    val translations: List<BibleTranslation> = listOf(
        BibleTranslation(
            id = "web",
            shortName = "WEB",
            fullName = "World English Bible",
            license = "Public Domain"
        ),
        BibleTranslation(
            id = "kjv",
            shortName = "KJV",
            fullName = "King James Version",
            license = "Public Domain"
        ),
        BibleTranslation(
            id = "asv",
            shortName = "ASV",
            fullName = "American Standard Version (1901)",
            license = "Public Domain"
        ),
        BibleTranslation(
            id = "bbe",
            shortName = "BBE",
            fullName = "Bible in Basic English",
            license = "Public Domain"
        ),
        BibleTranslation(
            id = "oeb-us",
            shortName = "OEB",
            fullName = "Open English Bible (US)",
            license = "CC0 Public Domain"
        )
    )

    fun translationById(id: String): BibleTranslation =
        translations.firstOrNull { it.id == id } ?: translations.first()

    val allBooks: List<BibleBook> = listOf(
        // OLD TESTAMENT (39 Books)
        BibleBook(1, "Genesis", Testament.OLD, 50, "Pentateuch"),
        BibleBook(2, "Exodus", Testament.OLD, 40, "Pentateuch"),
        BibleBook(3, "Leviticus", Testament.OLD, 27, "Pentateuch"),
        BibleBook(4, "Numbers", Testament.OLD, 36, "Pentateuch"),
        BibleBook(5, "Deuteronomy", Testament.OLD, 34, "Pentateuch"),
        BibleBook(6, "Joshua", Testament.OLD, 24, "Historical"),
        BibleBook(7, "Judges", Testament.OLD, 21, "Historical"),
        BibleBook(8, "Ruth", Testament.OLD, 4, "Historical"),
        BibleBook(9, "1 Samuel", Testament.OLD, 31, "Historical"),
        BibleBook(10, "2 Samuel", Testament.OLD, 24, "Historical"),
        BibleBook(11, "1 Kings", Testament.OLD, 22, "Historical"),
        BibleBook(12, "2 Kings", Testament.OLD, 25, "Historical"),
        BibleBook(13, "1 Chronicles", Testament.OLD, 29, "Historical"),
        BibleBook(14, "2 Chronicles", Testament.OLD, 36, "Historical"),
        BibleBook(15, "Ezra", Testament.OLD, 10, "Historical"),
        BibleBook(16, "Nehemiah", Testament.OLD, 13, "Historical"),
        BibleBook(17, "Esther", Testament.OLD, 10, "Historical"),
        BibleBook(18, "Job", Testament.OLD, 42, "Wisdom & Poetry"),
        BibleBook(19, "Psalms", Testament.OLD, 150, "Wisdom & Poetry"),
        BibleBook(20, "Proverbs", Testament.OLD, 31, "Wisdom & Poetry"),
        BibleBook(21, "Ecclesiastes", Testament.OLD, 12, "Wisdom & Poetry"),
        BibleBook(22, "Song of Solomon", Testament.OLD, 8, "Wisdom & Poetry"),
        BibleBook(23, "Isaiah", Testament.OLD, 66, "Major Prophets"),
        BibleBook(24, "Jeremiah", Testament.OLD, 52, "Major Prophets"),
        BibleBook(25, "Lamentations", Testament.OLD, 5, "Major Prophets"),
        BibleBook(26, "Ezekiel", Testament.OLD, 48, "Major Prophets"),
        BibleBook(27, "Daniel", Testament.OLD, 12, "Major Prophets"),
        BibleBook(28, "Hosea", Testament.OLD, 14, "Minor Prophets"),
        BibleBook(29, "Joel", Testament.OLD, 3, "Minor Prophets"),
        BibleBook(30, "Amos", Testament.OLD, 9, "Minor Prophets"),
        BibleBook(31, "Obadiah", Testament.OLD, 1, "Minor Prophets"),
        BibleBook(32, "Jonah", Testament.OLD, 4, "Minor Prophets"),
        BibleBook(33, "Micah", Testament.OLD, 7, "Minor Prophets"),
        BibleBook(34, "Nahum", Testament.OLD, 3, "Minor Prophets"),
        BibleBook(35, "Habakkuk", Testament.OLD, 3, "Minor Prophets"),
        BibleBook(36, "Zephaniah", Testament.OLD, 3, "Minor Prophets"),
        BibleBook(37, "Haggai", Testament.OLD, 2, "Minor Prophets"),
        BibleBook(38, "Zechariah", Testament.OLD, 14, "Minor Prophets"),
        BibleBook(39, "Malachi", Testament.OLD, 4, "Minor Prophets"),

        // NEW TESTAMENT (27 Books)
        BibleBook(40, "Matthew", Testament.NEW, 28, "Gospels"),
        BibleBook(41, "Mark", Testament.NEW, 16, "Gospels"),
        BibleBook(42, "Luke", Testament.NEW, 24, "Gospels"),
        BibleBook(43, "John", Testament.NEW, 21, "Gospels"),
        BibleBook(44, "Acts", Testament.NEW, 28, "History"),
        BibleBook(45, "Romans", Testament.NEW, 16, "Pauline Epistles"),
        BibleBook(46, "1 Corinthians", Testament.NEW, 16, "Pauline Epistles"),
        BibleBook(47, "2 Corinthians", Testament.NEW, 13, "Pauline Epistles"),
        BibleBook(48, "Galatians", Testament.NEW, 6, "Pauline Epistles"),
        BibleBook(49, "Ephesians", Testament.NEW, 6, "Pauline Epistles"),
        BibleBook(50, "Philippians", Testament.NEW, 4, "Pauline Epistles"),
        BibleBook(51, "Colossians", Testament.NEW, 4, "Pauline Epistles"),
        BibleBook(52, "1 Thessalonians", Testament.NEW, 5, "Pauline Epistles"),
        BibleBook(53, "2 Thessalonians", Testament.NEW, 3, "Pauline Epistles"),
        BibleBook(54, "1 Timothy", Testament.NEW, 6, "Pauline Epistles"),
        BibleBook(55, "2 Timothy", Testament.NEW, 4, "Pauline Epistles"),
        BibleBook(56, "Titus", Testament.NEW, 3, "Pauline Epistles"),
        BibleBook(57, "Philemon", Testament.NEW, 1, "Pauline Epistles"),
        BibleBook(58, "Hebrews", Testament.NEW, 13, "General Epistles"),
        BibleBook(59, "James", Testament.NEW, 5, "General Epistles"),
        BibleBook(60, "1 Peter", Testament.NEW, 5, "General Epistles"),
        BibleBook(61, "2 Peter", Testament.NEW, 3, "General Epistles"),
        BibleBook(62, "1 John", Testament.NEW, 5, "General Epistles"),
        BibleBook(63, "2 John", Testament.NEW, 1, "General Epistles"),
        BibleBook(64, "3 John", Testament.NEW, 1, "General Epistles"),
        BibleBook(65, "Jude", Testament.NEW, 1, "General Epistles"),
        BibleBook(66, "Revelation", Testament.NEW, 22, "Prophecy")
    )

    val oldTestamentBooks: List<BibleBook> = allBooks.filter { it.testament == Testament.OLD }
    val newTestamentBooks: List<BibleBook> = allBooks.filter { it.testament == Testament.NEW }

    fun findBook(name: String): BibleBook? =
        allBooks.firstOrNull { it.name.equals(name.trim(), ignoreCase = true) }

    private val dailyVerseSeeds: List<DailyVerseSeed> = listOf(
        DailyVerseSeed("John 3:16", "John", 3, 16),
        DailyVerseSeed("Psalm 23:1-3", "Psalms", 23, 1),
        DailyVerseSeed("Proverbs 3:5-6", "Proverbs", 3, 5),
        DailyVerseSeed("Philippians 4:6-7", "Philippians", 4, 6),
        DailyVerseSeed("Romans 8:28", "Romans", 8, 28),
        DailyVerseSeed("Isaiah 41:10", "Isaiah", 41, 10),
        DailyVerseSeed("Matthew 11:28", "Matthew", 11, 28),
        DailyVerseSeed("Joshua 1:9", "Joshua", 1, 9),
        DailyVerseSeed("Psalm 46:1", "Psalms", 46, 1),
        DailyVerseSeed("Jeremiah 29:11", "Jeremiah", 29, 11),
        DailyVerseSeed("Romans 12:2", "Romans", 12, 2),
        DailyVerseSeed("Galatians 5:22-23", "Galatians", 5, 22),
        DailyVerseSeed("Psalm 119:105", "Psalms", 119, 105),
        DailyVerseSeed("2 Timothy 1:7", "2 Timothy", 1, 7),
        DailyVerseSeed("John 14:27", "John", 14, 27),
        DailyVerseSeed("Ephesians 2:8-9", "Ephesians", 2, 8),
        DailyVerseSeed("Hebrews 11:1", "Hebrews", 11, 1),
        DailyVerseSeed("Psalm 27:1", "Psalms", 27, 1),
        DailyVerseSeed("Matthew 6:33", "Matthew", 6, 33),
        DailyVerseSeed("Isaiah 40:31", "Isaiah", 40, 31),
        DailyVerseSeed("Romans 15:13", "Romans", 15, 13),
        DailyVerseSeed("Colossians 3:23", "Colossians", 3, 23),
        DailyVerseSeed("1 John 4:19", "1 John", 4, 19),
        DailyVerseSeed("Psalm 91:1-2", "Psalms", 91, 1),
        DailyVerseSeed("James 1:5", "James", 1, 5),
        DailyVerseSeed("2 Corinthians 5:7", "2 Corinthians", 5, 7),
        DailyVerseSeed("John 8:12", "John", 8, 12),
        DailyVerseSeed("Psalm 34:8", "Psalms", 34, 8),
        DailyVerseSeed("Philippians 4:13", "Philippians", 4, 13),
        DailyVerseSeed("1 Corinthians 16:14", "1 Corinthians", 16, 14),
        DailyVerseSeed("Micah 6:8", "Micah", 6, 8),
        DailyVerseSeed("Psalm 121:1-2", "Psalms", 121, 1),
        DailyVerseSeed("Matthew 5:16", "Matthew", 5, 16),
        DailyVerseSeed("John 15:5", "John", 15, 5),
        DailyVerseSeed("Lamentations 3:22-23", "Lamentations", 3, 22),
        DailyVerseSeed("1 Peter 5:7", "1 Peter", 5, 7)
    )

    private val dailyGospelSeeds: List<DailyGospelSeed> = listOf(
        DailyGospelSeed("Matthew", "Matthew 5:1-12", 5, "The Beatitudes"),
        DailyGospelSeed("Mark", "Mark 4:35-41", 4, "Jesus Calms the Storm"),
        DailyGospelSeed("Luke", "Luke 15:1-10", 15, "The Lost Sheep and Coin"),
        DailyGospelSeed("John", "John 14:1-7", 14, "The Way, the Truth, and the Life"),
        DailyGospelSeed("Matthew", "Matthew 6:25-34", 6, "Do Not Worry"),
        DailyGospelSeed("Mark", "Mark 10:42-45", 10, "Servant Leadership"),
        DailyGospelSeed("Luke", "Luke 6:27-36", 6, "Love Your Enemies"),
        DailyGospelSeed("John", "John 10:11-18", 10, "The Good Shepherd"),
        DailyGospelSeed("Matthew", "Matthew 11:25-30", 11, "Rest for the Weary"),
        DailyGospelSeed("Mark", "Mark 1:35-39", 1, "Jesus Prays in a Solitary Place"),
        DailyGospelSeed("Luke", "Luke 10:25-37", 10, "The Good Samaritan"),
        DailyGospelSeed("John", "John 15:1-12", 15, "The True Vine"),
        DailyGospelSeed("Matthew", "Matthew 7:7-12", 7, "Ask, Seek, Knock"),
        DailyGospelSeed("Mark", "Mark 12:28-34", 12, "The Greatest Commandment"),
        DailyGospelSeed("Luke", "Luke 19:1-10", 19, "Jesus and Zacchaeus"),
        DailyGospelSeed("John", "John 1:1-14", 1, "The Word Became Flesh"),
        DailyGospelSeed("Matthew", "Matthew 14:22-33", 14, "Jesus Walks on Water"),
        DailyGospelSeed("Mark", "Mark 2:1-12", 2, "Faith and Healing"),
        DailyGospelSeed("Luke", "Luke 7:36-50", 7, "Forgiven Much, Loving Much"),
        DailyGospelSeed("John", "John 6:35-40", 6, "The Bread of Life"),
        DailyGospelSeed("Matthew", "Matthew 22:34-40", 22, "Love God and Neighbor"),
        DailyGospelSeed("Mark", "Mark 9:2-8", 9, "The Transfiguration"),
        DailyGospelSeed("Luke", "Luke 24:13-35", 24, "On the Road to Emmaus"),
        DailyGospelSeed("John", "John 3:14-21", 3, "Light Into the World")
    )

    fun getDailyVerseSeed(date: LocalDate = LocalDate.now()): DailyVerseSeed {
        val index = ((date.year * 366 + date.dayOfYear) % dailyVerseSeeds.size + dailyVerseSeeds.size) % dailyVerseSeeds.size
        return dailyVerseSeeds[index]
    }

    fun getDailyGospelSeed(date: LocalDate = LocalDate.now(), offset: Int = 0): DailyGospelSeed {
        val base = date.year * 366 + date.dayOfYear + offset
        val index = ((base % dailyGospelSeeds.size) + dailyGospelSeeds.size) % dailyGospelSeeds.size
        return dailyGospelSeeds[index]
    }
}
