package com.example.data.bible

data class StudyTopicPassage(
    val shortRef: String,
    val bookName: String,
    val chapter: Int,
    val verseStart: Int,
    val text: String
)

data class StudyTopicGroup(
    val topicTitle: String,
    val keywords: List<String>,
    val reportedCount: Int,
    val passages: List<StudyTopicPassage>,
    val category: String = "Christian Living",
    val summary: String = ""
)

data class CrossRefItem(
    val referenceLabel: String,
    val bookName: String,
    val chapter: Int,
    val verseStart: Int,
    val previewText: String
)

data class PassageCommentary(
    val sectionTitle: String,
    val noteBody: String
)

object BibleStudyData {

    fun abbreviateBook(bookName: String): String = when (bookName) {
        "Genesis" -> "Gen"
        "Exodus" -> "Exo"
        "Leviticus" -> "Lev"
        "Numbers" -> "Num"
        "Deuteronomy" -> "Deu"
        "Joshua" -> "Jos"
        "Judges" -> "Jdg"
        "Ruth" -> "Rut"
        "1 Samuel" -> "1Sa"
        "2 Samuel" -> "2Sa"
        "1 Kings" -> "1Ki"
        "2 Kings" -> "2Ki"
        "1 Chronicles" -> "1Ch"
        "2 Chronicles" -> "2Ch"
        "Ezra" -> "Ezr"
        "Nehemiah" -> "Neh"
        "Esther" -> "Est"
        "Job" -> "Job"
        "Psalms" -> "Psa"
        "Proverbs" -> "Pro"
        "Ecclesiastes" -> "Ecc"
        "Song of Solomon" -> "Sng"
        "Isaiah" -> "Isa"
        "Jeremiah" -> "Jer"
        "Lamentations" -> "Lam"
        "Ezekiel" -> "Ezk"
        "Daniel" -> "Dan"
        "Hosea" -> "Hos"
        "Joel" -> "Joe"
        "Amos" -> "Amo"
        "Obadiah" -> "Oba"
        "Jonah" -> "Jon"
        "Micah" -> "Mic"
        "Nahum" -> "Nah"
        "Habakkuk" -> "Hab"
        "Zephaniah" -> "Zep"
        "Haggai" -> "Hag"
        "Zechariah" -> "Zec"
        "Malachi" -> "Mal"
        "Matthew" -> "Mat"
        "Mark" -> "Mar"
        "Luke" -> "Luk"
        "John" -> "Joh"
        "Acts" -> "Act"
        "Romans" -> "Rom"
        "1 Corinthians" -> "1Co"
        "2 Corinthians" -> "2Co"
        "Galatians" -> "Gal"
        "Ephesians" -> "Eph"
        "Philippians" -> "Php"
        "Colossians" -> "Col"
        "1 Thessalonians" -> "1Th"
        "2 Thessalonians" -> "2Th"
        "1 Timothy" -> "1Ti"
        "2 Timothy" -> "2Ti"
        "Titus" -> "Tit"
        "Philemon" -> "Phm"
        "Hebrews" -> "Heb"
        "James" -> "Jas"
        "1 Peter" -> "1Pe"
        "2 Peter" -> "2Pe"
        "1 John" -> "1Jn"
        "2 John" -> "2Jn"
        "3 John" -> "3Jn"
        "Jude" -> "Jud"
        "Revelation" -> "Rev"
        else -> bookName.take(3)
    }

    val kjvStarterVerses: List<BibleVerseItem> = listOf(
        // Featured Home & Settings Verses
        BibleVerseItem("Jeremiah", 29, 11, "For I know the thoughts that I think toward you, saith the Lord, thoughts of peace, and not of evil, to give you an expected end.", "kjv", "King James Version"),
        BibleVerseItem("Psalms", 119, 105, "Thy word is a lamp unto my feet, and a light unto my path.", "kjv", "King James Version"),
        BibleVerseItem("John", 3, 16, "For God so loved the world, that he gave his only begotten Son, that whosoever believeth in him should not perish, but have everlasting life.", "kjv", "King James Version"),
        BibleVerseItem("Psalms", 23, 1, "The Lord is my shepherd; I shall not want.", "kjv", "King James Version"),
        BibleVerseItem("Psalms", 23, 2, "He maketh me to lie down in green pastures: he leadeth me beside the still waters.", "kjv", "King James Version"),
        BibleVerseItem("Psalms", 23, 3, "He restoreth my soul: he leadeth me in the paths of righteousness for his name's sake.", "kjv", "King James Version"),
        BibleVerseItem("Proverbs", 3, 5, "Trust in the Lord with all thine heart; and lean not unto thine own understanding.", "kjv", "King James Version"),
        BibleVerseItem("Proverbs", 3, 6, "In all thy ways acknowledge him, and he shall direct thy paths.", "kjv", "King James Version"),
        BibleVerseItem("Isaiah", 41, 10, "Fear thou not; for I am with thee: be not dismayed; for I am thy God: I will strengthen thee; yea, I will help thee; yea, I will uphold thee with the right hand of my righteousness.", "kjv", "King James Version"),
        BibleVerseItem("Romans", 8, 28, "And we know that all things work together for good to them that love God, to them who are the called according to his purpose.", "kjv", "King James Version"),
        BibleVerseItem("Matthew", 11, 28, "Come unto me, all ye that labour and are heavy laden, and I will give you rest.", "kjv", "King James Version"),
        BibleVerseItem("Joshua", 1, 9, "Have not I commanded thee? Be strong and of a good courage; be not afraid, neither be thou dismayed: for the Lord thy God is with thee whithersoever thou goest.", "kjv", "King James Version"),

        // 2 Chronicles 24 (KJV) - Full Complete Chapter for offline/online reading fidelity
        BibleVerseItem("2 Chronicles", 24, 1, "Joash was seven years old when he began to reign, and he reigned forty years in Jerusalem. His mother's name also was Zibiah of Beersheba.", "kjv", "King James Version"),
        BibleVerseItem("2 Chronicles", 24, 2, "And Joash did that which was right in the sight of the Lord all the days of Jehoiada the priest.", "kjv", "King James Version"),
        BibleVerseItem("2 Chronicles", 24, 3, "And Jehoiada took for him two wives; and he begat sons and daughters.", "kjv", "King James Version"),
        BibleVerseItem("2 Chronicles", 24, 4, "And it came to pass after this, that Joash was minded to repair the house of the Lord.", "kjv", "King James Version"),
        BibleVerseItem("2 Chronicles", 24, 5, "And he gathered together the priests and the Levites, and said to them, Go out unto the cities of Judah, and gather of all Israel money to repair the house of your God from year to year, and see that ye hasten the matter. Howbeit the Levites hastened it not.", "kjv", "King James Version"),
        BibleVerseItem("2 Chronicles", 24, 6, "And the king called for Jehoiada the chief, and said unto him, Why hast thou not required of the Levites to bring in out of Judah and out of Jerusalem the collection, according to the commandment of Moses the servant of the Lord, and of the congregation of Israel, for the tabernacle of witness?", "kjv", "King James Version"),
        BibleVerseItem("2 Chronicles", 24, 7, "For the sons of Athaliah, that wicked woman, had broken up the house of God; and also all the dedicated things of the house of the Lord did they bestow upon Baalim.", "kjv", "King James Version"),
        BibleVerseItem("2 Chronicles", 24, 8, "And at the king's commandment they made a chest, and set it without at the gate of the house of the Lord.", "kjv", "King James Version"),
        BibleVerseItem("2 Chronicles", 24, 9, "And they made a proclamation through Judah and Jerusalem, to bring in to the Lord the collection that Moses the servant of God laid upon Israel in the wilderness.", "kjv", "King James Version"),
        BibleVerseItem("2 Chronicles", 24, 10, "And all the princes and all the people rejoiced, and brought in, and cast into the chest, until they had made an end.", "kjv", "King James Version"),
        BibleVerseItem("2 Chronicles", 24, 11, "Now it came to pass, that at what time the chest was brought unto the king's office by the hand of the Levites, and when they saw that there was much money, the king's scribe and the high priest's officer came and emptied the chest, and took it, and carried it to his place again. Thus they did day by day, and gathered money in abundance.", "kjv", "King James Version"),
        BibleVerseItem("2 Chronicles", 24, 12, "And the king and Jehoiada gave it to such as did the work of the service of the house of the Lord, and hired masons and carpenters to repair the house of the Lord, and also such as wrought iron and brass to mend the house of the Lord.", "kjv", "King James Version"),
        BibleVerseItem("2 Chronicles", 24, 13, "So the workmen wrought, and the work was perfected by them, and they set the house of God in his state, and strengthened it.", "kjv", "King James Version"),
        BibleVerseItem("2 Chronicles", 24, 14, "And when they had finished it, they brought the rest of the money before the king and Jehoiada, whereof were made vessels for the house of the Lord, even vessels to minister, and to offer withal, and spoons, and vessels of gold and silver. And they offered burnt offerings in the house of the Lord continually all the days of Jehoiada.", "kjv", "King James Version"),
        BibleVerseItem("2 Chronicles", 24, 15, "But Jehoiada waxed old, and was full of days when he died; an hundred and thirty years old was he when he died.", "kjv", "King James Version"),
        BibleVerseItem("2 Chronicles", 24, 16, "And they buried him in the city of David among the kings, because he had done good in Israel, both toward God, and toward his house.", "kjv", "King James Version"),
        BibleVerseItem("2 Chronicles", 24, 17, "Now after the death of Jehoiada came the princes of Judah, and made obeisance to the king. Then the king hearkened unto them.", "kjv", "King James Version"),
        BibleVerseItem("2 Chronicles", 24, 18, "And they left the house of the Lord God of their fathers, and served groves and idols: and wrath came upon Judah and Jerusalem for this their trespass.", "kjv", "King James Version"),
        BibleVerseItem("2 Chronicles", 24, 19, "Yet he sent prophets to them, to bring them again unto the Lord; and they testified against them: but they would not give ear.", "kjv", "King James Version"),
        BibleVerseItem("2 Chronicles", 24, 20, "And the Spirit of God came upon Zechariah the son of Jehoiada the priest, which stood above the people, and said unto them, Thus saith God, Why transgress ye the commandments of the Lord, that ye cannot prosper? because ye have forsaken the Lord, he hath also forsaken you.", "kjv", "King James Version"),
        BibleVerseItem("2 Chronicles", 24, 21, "And they conspired against him, and stoned him with stones at the commandment of the king in the court of the house of the Lord.", "kjv", "King James Version"),
        BibleVerseItem("2 Chronicles", 24, 22, "Thus Joash the king remembered not the kindness which Jehoiada his father had done to him, but slew his son. And when he died, he said, The Lord look upon it, and require it.", "kjv", "King James Version"),
        BibleVerseItem("2 Chronicles", 24, 23, "And it came to pass at the end of the year, that the host of Syria came up against him: and they came to Judah and Jerusalem, and destroyed all the princes of the people from among the people, and sent all the spoil of them unto the king of Damascus.", "kjv", "King James Version"),
        BibleVerseItem("2 Chronicles", 24, 24, "For the army of the Syrians came with a small company of men, and the Lord delivered a very great host into their hand, because they had forsaken the Lord God of their fathers. So they executed judgment against Joash.", "kjv", "King James Version"),
        BibleVerseItem("2 Chronicles", 24, 25, "And when they were departed from him, (for they left him in great diseases,) his own servants conspired against him for the blood of the sons of Jehoiada the priest, and slew him on his bed, and he died: and they buried him in the city of David, but they buried him not in the sepulchres of the kings.", "kjv", "King James Version"),
        BibleVerseItem("2 Chronicles", 24, 26, "And these are they that conspired against him; Zabad the son of Shimeath an Ammonitess, and Jehozabad the son of Shimrith a Moabitess.", "kjv", "King James Version"),
        BibleVerseItem("2 Chronicles", 24, 27, "Now concerning his sons, and the greatness of the burdens laid upon him, and the repairing of the house of God, behold, they are written in the story of the book of the kings. And Amaziah his son reigned in his stead.", "kjv", "King James Version"),

        // Peace & Genesis verses for Search screenshot fidelity
        BibleVerseItem("Genesis", 15, 15, "And thou shalt go to thy fathers in peace; thou shalt be buried in a good old age.", "kjv", "King James Version"),
        BibleVerseItem("Genesis", 24, 21, "And the man wondering at her held his peace, to wit whether the Lord had made his journey prosperous or not.", "kjv", "King James Version"),
        BibleVerseItem("Genesis", 26, 29, "That thou wilt do us no hurt, as we have not touched thee, and as we have done unto thee nothing but good, and have sent thee away in peace: thou art now the blessed of the Lord.", "kjv", "King James Version"),
        BibleVerseItem("Genesis", 26, 31, "And they rose up betimes in the morning, and sware one to another: and Isaac sent them away, and they departed from him in peace.", "kjv", "King James Version"),
        BibleVerseItem("Genesis", 28, 21, "So that I come again to my father's house in peace; then shall the Lord be my God:", "kjv", "King James Version"),
        BibleVerseItem("Genesis", 37, 4, "And when his brethren saw that their father loved him more than all his brethren, they hated him, and could not speak peaceably unto him.", "kjv", "King James Version"),
        BibleVerseItem("Genesis", 41, 16, "And Joseph answered Pharaoh, saying, It is not in me: God shall give Pharaoh an answer of peace.", "kjv", "King James Version"),
        BibleVerseItem("Genesis", 43, 23, "And he said, Peace be to you, fear not: your God, and the God of your father, hath given you treasure in your sacks: I had your money.", "kjv", "King James Version"),
        BibleVerseItem("Numbers", 6, 26, "The Lord lift up his countenance upon thee, and give thee peace.", "kjv", "King James Version"),

        // Holy Spirit & Anxiety & Cross-ref verses (KJV)
        BibleVerseItem("John", 14, 26, "But the Comforter, which is the Holy Ghost, whom the Father will send in my name, he shall teach you all things, and bring all things to your remembrance, whatsoever I have said unto you.", "kjv", "King James Version"),
        BibleVerseItem("John", 14, 27, "Peace I leave with you, my peace I give unto you: not as the world giveth, give I unto you. Let not your heart be troubled, neither let it be afraid.", "kjv", "King James Version"),
        BibleVerseItem("Romans", 8, 26, "Likewise the Spirit also helpeth our infirmities: for we know not what we should pray for as we ought: but the Spirit itself maketh intercession for us with groanings which cannot be uttered.", "kjv", "King James Version"),
        BibleVerseItem("Galatians", 5, 22, "But the fruit of the Spirit is love, joy, peace, longsuffering, gentleness, goodness, faith,", "kjv", "King James Version"),
        BibleVerseItem("Galatians", 5, 23, "Meekness, temperance: against such there is no law.", "kjv", "King James Version"),
        BibleVerseItem("Acts", 2, 38, "Then Peter said unto them, Repent, and be baptized every one of you in the name of Jesus Christ for the remission of sins, and ye shall receive the gift of the Holy Ghost.", "kjv", "King James Version"),
        BibleVerseItem("1 Corinthians", 6, 19, "What? know ye not that your body is the temple of the Holy Ghost which is in you, which ye have of God, and ye are not your own?", "kjv", "King James Version"),
        BibleVerseItem("Philippians", 4, 6, "Be careful for nothing; but in every thing by prayer and supplication with thanksgiving let your requests be made known unto God.", "kjv", "King James Version"),
        BibleVerseItem("Philippians", 4, 7, "And the peace of God, which passeth all understanding, shall keep your hearts and minds through Christ Jesus.", "kjv", "King James Version"),
        BibleVerseItem("1 Peter", 5, 7, "Casting all your care upon him; for he careth for you.", "kjv", "King James Version"),
        BibleVerseItem("2 Timothy", 1, 7, "For God hath not given us the spirit of fear; but of power, and of love, and of a sound mind.", "kjv", "King James Version"),
        BibleVerseItem("Psalms", 55, 22, "Cast thy burden upon the Lord, and he shall sustain thee: he shall never suffer the righteous to be moved.", "kjv", "King James Version"),
        BibleVerseItem("2 Kings", 17, 13, "Yet the Lord testified against Israel, and against Judah, by all the prophets, and by all the seers, saying, Turn ye from your evil ways, and keep my commandments and my statutes.", "kjv", "King James Version"),
        BibleVerseItem("2 Chronicles", 36, 15, "And the Lord God of their fathers sent to them by his messengers, rising up betimes, and sending; because he had compassion on his people, and on his dwelling place:", "kjv", "King James Version"),
        BibleVerseItem("Nehemiah", 9, 26, "Nevertheless they were disobedient, and rebelled against thee, and cast thy law behind their backs, and slew thy prophets which testified against them.", "kjv", "King James Version"),
        BibleVerseItem("Psalms", 95, 7, "For he is our God; and we are the people of his pasture, and the sheep of his hand. To day if ye will hear his voice,", "kjv", "King James Version"),
        BibleVerseItem("Isaiah", 28, 23, "Give ye ear, and hear my voice; hearken, and hear my speech.", "kjv", "King James Version"),
        BibleVerseItem("Ephesians", 4, 30, "And grieve not the holy Spirit of God, whereby ye are sealed unto the day of redemption.", "kjv", "King James Version"),
        BibleVerseItem("Ephesians", 4, 32, "And be ye kind one to another, tenderhearted, forgiving one another, even as God for Christ's sake hath forgiven you.", "kjv", "King James Version"),
        BibleVerseItem("Romans", 15, 13, "Now the God of hope fill you with all joy and peace in believing, that ye may abound in hope, through the power of the Holy Ghost.", "kjv", "King James Version"),
        BibleVerseItem("Hebrews", 11, 1, "Now faith is the substance of things hoped for, the evidence of things not seen.", "kjv", "King James Version"),
        BibleVerseItem("Matthew", 6, 33, "But seek ye first the kingdom of God, and his righteousness; and all these things shall be added unto you.", "kjv", "King James Version"),
        BibleVerseItem("Matthew", 6, 34, "Take therefore no thought for the morrow: for the morrow shall take thought for the things of itself.", "kjv", "King James Version")
    )

    val topics: List<StudyTopicGroup> =
        BibleEschatologyAndDoctrineTopics.topics +
            BibleHeartAndMindTopics.topics +
            BibleChristianWalkTopics.topics

    val topicCategories: List<String> = listOf(
        "All",
        "End Times & Prophecy",
        "Eternity",
        "Core Doctrine",
        "Heart & Peace",
        "Comfort & Strength",
        "Christian Walk",
        "Character & Worship",
        "Relationships"
    )

    val topicKjvStarterVerses: List<BibleVerseItem> by lazy {
        val existingKeys = kjvStarterVerses.mapTo(HashSet()) {
            "${it.bookName.lowercase()}_${it.chapter}_${it.verse}"
        }
        val extra = mutableListOf<BibleVerseItem>()
        for (topic in topics) {
            for (p in topic.passages) {
                val key = "${p.bookName.lowercase()}_${p.chapter}_${p.verseStart}"
                if (existingKeys.add(key)) {
                    extra.add(
                        BibleVerseItem(
                            bookName = p.bookName,
                            chapter = p.chapter,
                            verse = p.verseStart,
                            text = p.text,
                            translationId = "kjv",
                            translationName = "King James Version"
                        )
                    )
                }
            }
        }
        extra
    }

    fun findMatchingTopics(query: String): List<StudyTopicGroup> {
        val q = query.trim().lowercase()
        if (q.isBlank()) return emptyList()
        return topics.mapNotNull { topic ->
            val title = topic.topicTitle.lowercase()
            val score = when {
                title == q -> 100
                topic.keywords.any { it.lowercase() == q } -> 90
                title.startsWith(q) -> 80
                title.contains(q) -> 70
                topic.keywords.any { kw -> q.contains(kw.lowercase()) } -> 60
                q.length >= 3 && topic.keywords.any { kw -> kw.lowercase().contains(q) } -> 50
                q.length >= 4 && topic.summary.lowercase().contains(q) -> 30
                else -> 0
            }
            if (score > 0) topic to score else null
        }
            .sortedByDescending { it.second }
            .map { it.first }
    }

    fun findTopicForQuery(query: String): StudyTopicGroup? {
        return findMatchingTopics(query).firstOrNull()
    }

    fun getCommentary(bookName: String, chapter: Int, verse: Int): PassageCommentary {
        if (bookName.equals("2 Chronicles", ignoreCase = true) && chapter == 24) {
            return when (verse) {
                in 4..14 -> PassageCommentary(
                    sectionTitle = "PASSAGE NOTE",
                    noteBody = "24:4-8 There is no indication regarding when Joash first attempted to refurbish the Temple. However, after the first failure to raise funds, Joash summoned Jehoiada a second time, in the twenty-third year of his reign (2 Kgs 12:6). The inaction of the priests might have resulted from a disagreement over who should fund the restoration work.\n\n24:9-14 The king instituted a chest at the gate of the Temple and proclaimed the tax Moses prescribed for the tabernacle (Exod 30:11-16). The leaders and people responded joyfully, providing abundant resources to restore the house of the Lord."
                )
                in 15..22 -> PassageCommentary(
                    sectionTitle = "PASSAGE NOTE",
                    noteBody = "24:17-22 After Jehoiada's death at 130, Joash yielded to the flattering counsel of Judah's nobles and turned away from the Lord's house. Yet God compassionately sent prophets—and filled Jehoiada's son Zechariah with the Spirit—to call the nation back to covenant faithfulness before judgment arrived."
                )
                else -> PassageCommentary(
                    sectionTitle = "PASSAGE NOTE",
                    noteBody = "24:1-3 Joash was hidden as an infant during Athaliah's usurpation and crowned at age seven through the courageous leadership of Jehoiada the priest. While Jehoiada lived, the young king followed the Lord's ways and sought the renewal of Temple worship."
                )
            }
        }

        if (bookName.equals("Jeremiah", ignoreCase = true) && chapter == 29 && verse == 11) {
            return PassageCommentary(
                sectionTitle = "PASSAGE NOTE",
                noteBody = "29:10-14 Spoken through Jeremiah to the exiles in Babylon, this promise assured Judah that seventy years of exile were not abandonment. God's overarching plan remained shalom—wholeness, peace, and a hopeful future anchored in seeking Him with a whole heart."
            )
        }

        if (bookName.equals("Psalms", ignoreCase = true) && chapter == 119 && verse == 105) {
            return PassageCommentary(
                sectionTitle = "PASSAGE NOTE",
                noteBody = "119:105 In ancient Israel, an oil lamp illuminated only the next step or two along a dark path. Scripture serves the believer not as a distant spotlight revealing every future decade, but as steady daily light guiding the immediate step in faithfulness."
            )
        }

        val bookInfo = BibleCatalog.findBook(bookName)
        val categoryLabel = bookInfo?.category ?: "Holy Scripture"
        val testamentLabel = bookInfo?.testament?.label ?: "Canon"
        return PassageCommentary(
            sectionTitle = "PASSAGE NOTE",
            noteBody = "$chapter:$verse ($bookName · $categoryLabel, $testamentLabel) invites attentive reading within its surrounding chapter context. Compare how the passage reveals God's covenant faithfulness, calls the listener toward humble obedience, and points forward to the redeeming grace fulfilled in Christ."
        )
    }

    fun getCrossReferences(bookName: String, chapter: Int, verse: Int): Pair<Int, List<CrossRefItem>> {
        if (bookName.equals("2 Chronicles", ignoreCase = true) && chapter == 24 && verse == 19) {
            return 17 to listOf(
                CrossRefItem("2 Kings 17:13-15", "2 Kings", 17, 13, "Yet the Lord testified against Israel and Judah by every prophet..."),
                CrossRefItem("2 Chronicles 36:15-16", "2 Chronicles", 36, 15, "And the Lord God of their fathers sent to them by his messengers..."),
                CrossRefItem("Nehemiah 9:26", "Nehemiah", 9, 26, "Nevertheless they were disobedient, and rebelled against thee..."),
                CrossRefItem("Psalms 95:7-8", "Psalms", 95, 7, "For he is our God; and we are the people of his pasture..."),
                CrossRefItem("Isaiah 28:23", "Isaiah", 28, 23, "Give ye ear, and hear my voice; hearken, and hear my speech."),
                CrossRefItem("Jeremiah 7:25-26", "Jeremiah", 7, 25, "Since the day that your fathers came forth out of the land of Egypt..."),
                CrossRefItem("Zechariah 7:11-12", "Zechariah", 7, 11, "But they refused to hearken, and pulled away the shoulder...")
            )
        }

        if (bookName.equals("2 Chronicles", ignoreCase = true) && chapter == 24) {
            return 9 to listOf(
                CrossRefItem("2 Kings 12:4-12", "2 Kings", 12, 4, "And Jehoash said to the priests, All the money of the dedicated things..."),
                CrossRefItem("Exodus 30:12-16", "Exodus", 30, 12, "When thou takest the sum of the children of Israel after their number..."),
                CrossRefItem("2 Chronicles 24:19", "2 Chronicles", 24, 19, "Yet he sent prophets to them, to bring them again unto the Lord..."),
                CrossRefItem("Nehemiah 10:32-33", "Nehemiah", 10, 32, "Also we made ordinances for us, to charge ourselves yearly...")
            )
        }

        if (bookName.equals("Jeremiah", ignoreCase = true) && chapter == 29) {
            return 8 to listOf(
                CrossRefItem("Romans 8:28", "Romans", 8, 28, "And we know that all things work together for good to them that love God..."),
                CrossRefItem("Proverbs 3:5-6", "Proverbs", 3, 5, "Trust in the Lord with all thine heart; and lean not unto thine own..."),
                CrossRefItem("Isaiah 55:8-9", "Isaiah", 55, 8, "For my thoughts are not your thoughts, neither are your ways my ways..."),
                CrossRefItem("Psalms 33:11", "Psalms", 33, 11, "The counsel of the Lord standeth for ever, the thoughts of his heart...")
            )
        }

        if (bookName.equals("Psalms", ignoreCase = true) && chapter == 119) {
            return 6 to listOf(
                CrossRefItem("Proverbs 6:23", "Proverbs", 6, 23, "For the commandment is a lamp; and the law is light..."),
                CrossRefItem("John 8:12", "John", 8, 12, "I am the light of the world: he that followeth me shall not walk in darkness..."),
                CrossRefItem("2 Peter 1:19", "2 Peter", 1, 19, "We have also a more sure word of prophecy; whereunto ye do well...")
            )
        }

        return 5 to listOf(
            CrossRefItem("Psalms 119:105", "Psalms", 119, 105, "Thy word is a lamp unto my feet, and a light unto my path."),
            CrossRefItem("John 14:27", "John", 14, 27, "Peace I leave with you, my peace I give unto you..."),
            CrossRefItem("Romans 8:28", "Romans", 8, 28, "And we know that all things work together for good..."),
            CrossRefItem("Proverbs 3:5-6", "Proverbs", 3, 5, "Trust in the Lord with all thine heart; and lean not...")
        )
    }

    val randomDailyVerses: List<DailyVerseSeed> = listOf(
        DailyVerseSeed("Jeremiah 29:11", "Jeremiah", 29, 11),
        DailyVerseSeed("Psalm 119:105", "Psalms", 119, 105),
        DailyVerseSeed("John 3:16", "John", 3, 16),
        DailyVerseSeed("Philippians 4:6-7", "Philippians", 4, 6),
        DailyVerseSeed("Romans 8:28", "Romans", 8, 28),
        DailyVerseSeed("Psalm 23:1-3", "Psalms", 23, 1),
        DailyVerseSeed("Proverbs 3:5-6", "Proverbs", 3, 5),
        DailyVerseSeed("Isaiah 41:10", "Isaiah", 41, 10),
        DailyVerseSeed("John 14:27", "John", 14, 27),
        DailyVerseSeed("1 Peter 5:7", "1 Peter", 5, 7),
        DailyVerseSeed("2 Timothy 1:7", "2 Timothy", 1, 7),
        DailyVerseSeed("Joshua 1:9", "Joshua", 1, 9),
        DailyVerseSeed("Matthew 11:28", "Matthew", 11, 28),
        DailyVerseSeed("Galatians 5:22-23", "Galatians", 5, 22)
    )
}
