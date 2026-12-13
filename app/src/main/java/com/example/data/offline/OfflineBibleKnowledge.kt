package com.example.data.offline

import com.example.data.ai.DailyGospelReflection
import com.example.data.bible.BibleStudyData
import com.example.data.bible.BibleVerseItem

data class OfflineKnowledgeEntry(
    val id: String,
    val category: String,
    val title: String,
    val keywords: List<String>,
    val reference: String,
    val scriptureText: String,
    val explanation: String,
    val prayer: String
)

data class OfflinePrayerItem(
    val id: String,
    val title: String,
    val occasion: String,
    val relatedReference: String,
    val prayerText: String
)

data class OfflineGospelStudyPack(
    val reference: String,
    val gospelAuthor: String,
    val title: String,
    val chapter: Int,
    val scriptureText: String,
    val reflection: DailyGospelReflection
)

object OfflineBibleKnowledge {

    /**
     * Verified World English Bible (WEB - Public Domain) starter passages
     * so offline search, Daily Verse, and key devotional chapters are immediately
     * available even on first launch without mobile data.
     */
    val starterScriptureVerses: List<BibleVerseItem> =
        BibleStudyData.kjvStarterVerses + BibleStudyData.topicKjvStarterVerses + listOf(
        BibleVerseItem("John", 3, 16, "For God so loved the world, that he gave his one and only Son, that whoever believes in him should not perish, but have eternal life.", "web", "World English Bible"),
        BibleVerseItem("John", 3, 17, "For God didn’t send his Son into the world to judge the world, but that the world should be saved through him.", "web", "World English Bible"),
        BibleVerseItem("John", 14, 1, "“Don’t let your heart be troubled. Believe in God. Believe also in me.”", "web", "World English Bible"),
        BibleVerseItem("John", 14, 6, "Jesus said to him, “I am the way, the truth, and the life. No one comes to the Father, except through me.”", "web", "World English Bible"),
        BibleVerseItem("John", 14, 27, "Peace I leave with you. My peace I give to you; not as the world gives, give I to you. Don’t let your heart be troubled, neither let it be fearful.", "web", "World English Bible"),
        BibleVerseItem("John", 15, 5, "I am the vine. You are the branches. He who remains in me and I in him bears much fruit, for apart from me you can do nothing.", "web", "World English Bible"),
        BibleVerseItem("John", 8, 12, "Again, therefore, Jesus spoke to them, saying, “I am the light of the world. He who follows me will not walk in the darkness, but will have the light of life.”", "web", "World English Bible"),
        BibleVerseItem("John", 10, 11, "I am the good shepherd. The good shepherd lays down his life for the sheep.", "web", "World English Bible"),
        BibleVerseItem("Matthew", 5, 3, "Blessed are the poor in spirit, for theirs is the Kingdom of Heaven.", "web", "World English Bible"),
        BibleVerseItem("Matthew", 5, 4, "Blessed are those who mourn, for they shall be comforted.", "web", "World English Bible"),
        BibleVerseItem("Matthew", 5, 5, "Blessed are the gentle, for they shall inherit the earth.", "web", "World English Bible"),
        BibleVerseItem("Matthew", 5, 6, "Blessed are those who hunger and thirst for righteousness, for they shall be filled.", "web", "World English Bible"),
        BibleVerseItem("Matthew", 5, 7, "Blessed are the merciful, for they shall obtain mercy.", "web", "World English Bible"),
        BibleVerseItem("Matthew", 5, 8, "Blessed are the pure in heart, for they shall see God.", "web", "World English Bible"),
        BibleVerseItem("Matthew", 5, 9, "Blessed are the peacemakers, for they shall be called children of God.", "web", "World English Bible"),
        BibleVerseItem("Matthew", 5, 16, "Even so, let your light shine before men, that they may see your good works and glorify your Father who is in heaven.", "web", "World English Bible"),
        BibleVerseItem("Matthew", 6, 33, "But seek first God’s Kingdom and his righteousness; and all these things will be given to you as well.", "web", "World English Bible"),
        BibleVerseItem("Matthew", 11, 28, "“Come to me, all you who labor and are heavily burdened, and I will give you rest.", "web", "World English Bible"),
        BibleVerseItem("Matthew", 11, 29, "Take my yoke upon you and learn from me, for I am gentle and humble in heart; and you will find rest for your souls.", "web", "World English Bible"),
        BibleVerseItem("Matthew", 11, 30, "For my yoke is easy, and my burden is light.”", "web", "World English Bible"),
        BibleVerseItem("Mark", 4, 39, "He awoke and rebuked the wind, and said to the sea, “Peace! Be still!” The wind ceased and there was a great calm.", "web", "World English Bible"),
        BibleVerseItem("Mark", 4, 40, "He said to them, “Why are you so afraid? How is it that you have no faith?”", "web", "World English Bible"),
        BibleVerseItem("Mark", 10, 45, "For the Son of Man also came not to be served, but to serve, and to give his life as a ransom for many.”", "web", "World English Bible"),
        BibleVerseItem("Luke", 6, 31, "“As you would like people to do to you, do exactly so to them.", "web", "World English Bible"),
        BibleVerseItem("Luke", 15, 7, "I tell you that even so there will be more joy in heaven over one sinner who repents, than over ninety-nine righteous people who need no repentance.", "web", "World English Bible"),
        BibleVerseItem("Psalms", 23, 1, "Yahweh is my shepherd; I shall lack nothing.", "web", "World English Bible"),
        BibleVerseItem("Psalms", 23, 2, "He makes me lie down in green pastures. He leads me beside still waters.", "web", "World English Bible"),
        BibleVerseItem("Psalms", 23, 3, "He restores my soul. He guides me in the paths of righteousness for his name’s sake.", "web", "World English Bible"),
        BibleVerseItem("Psalms", 27, 1, "Yahweh is my light and my salvation. Whom shall I fear? Yahweh is the strength of my life. Of whom shall I be afraid?", "web", "World English Bible"),
        BibleVerseItem("Psalms", 34, 8, "Oh taste and see that Yahweh is good. Blessed is the man who takes refuge in him.", "web", "World English Bible"),
        BibleVerseItem("Psalms", 46, 1, "God is our refuge and strength, a very present help in trouble.", "web", "World English Bible"),
        BibleVerseItem("Psalms", 91, 1, "He who dwells in the secret place of the Most High will rest in the shadow of the Almighty.", "web", "World English Bible"),
        BibleVerseItem("Psalms", 119, 105, "Your word is a lamp to my feet, and a light for my path.", "web", "World English Bible"),
        BibleVerseItem("Psalms", 121, 1, "I will lift up my eyes to the hills. Where does my help come from?", "web", "World English Bible"),
        BibleVerseItem("Psalms", 121, 2, "My help comes from Yahweh, who made heaven and earth.", "web", "World English Bible"),
        BibleVerseItem("Proverbs", 3, 5, "Trust in Yahweh with all your heart, and don’t lean on your own understanding.", "web", "World English Bible"),
        BibleVerseItem("Proverbs", 3, 6, "In all your ways acknowledge him, and he will make your paths straight.", "web", "World English Bible"),
        BibleVerseItem("Isaiah", 40, 31, "But those who wait for Yahweh will renew their strength. They will mount up with wings like eagles. They will run, and not be weary. They will walk, and not faint.", "web", "World English Bible"),
        BibleVerseItem("Isaiah", 41, 10, "Don’t you be afraid, for I am with you. Don’t be dismayed, for I am your God. I will strengthen you. Yes, I will help you. Yes, I will uphold you with the right hand of my righteous one.", "web", "World English Bible"),
        BibleVerseItem("Jeremiah", 29, 11, "“For I know the thoughts that I think toward you,” says Yahweh, “thoughts of peace, and not of evil, to give you hope and a future.”", "web", "World English Bible"),
        BibleVerseItem("Joshua", 1, 9, "Haven’t I commanded you? Be strong and courageous. Don’t be afraid. Don’t be dismayed, for Yahweh your God is with you wherever you go.", "web", "World English Bible"),
        BibleVerseItem("Lamentations", 3, 22, "It is because of Yahweh’s loving kindnesses that we are not consumed, because his mercies don’t fail.", "web", "World English Bible"),
        BibleVerseItem("Lamentations", 3, 23, "They are new every morning. Great is your faithfulness.", "web", "World English Bible"),
        BibleVerseItem("Micah", 6, 8, "He has shown you, O man, what is good. What does Yahweh require of you, but to act justly, to love mercy, and to walk humbly with your God?", "web", "World English Bible"),
        BibleVerseItem("Romans", 8, 28, "We know that all things work together for good for those who love God, for those who are called according to his purpose.", "web", "World English Bible"),
        BibleVerseItem("Romans", 12, 2, "Don’t be conformed to this world, but be transformed by the renewing of your mind, so that you may prove what is the good, well-pleasing, and perfect will of God.", "web", "World English Bible"),
        BibleVerseItem("Romans", 15, 13, "Now may the God of hope fill you with all joy and peace in believing, that you may abound in hope in the power of the Holy Spirit.", "web", "World English Bible"),
        BibleVerseItem("1 Corinthians", 13, 4, "Love is patient and is kind. Love doesn’t envy. Love doesn’t brag, is not proud,", "web", "World English Bible"),
        BibleVerseItem("1 Corinthians", 16, 14, "Let all that you do be done in love.", "web", "World English Bible"),
        BibleVerseItem("2 Corinthians", 5, 7, "for we walk by faith, not by sight.", "web", "World English Bible"),
        BibleVerseItem("Galatians", 5, 22, "But the fruit of the Spirit is love, joy, peace, patience, kindness, goodness, faith,", "web", "World English Bible"),
        BibleVerseItem("Galatians", 5, 23, "gentleness, and self-control. Against such things there is no law.", "web", "World English Bible"),
        BibleVerseItem("Ephesians", 2, 8, "for by grace you have been saved through faith, and that not of yourselves; it is the gift of God,", "web", "World English Bible"),
        BibleVerseItem("Ephesians", 4, 32, "And be kind to one another, tender hearted, forgiving each other, just as God also in Christ forgave you.", "web", "World English Bible"),
        BibleVerseItem("Philippians", 4, 6, "In nothing be anxious, but in everything, by prayer and petition with thanksgiving, let your requests be made known to God.", "web", "World English Bible"),
        BibleVerseItem("Philippians", 4, 7, "And the peace of God, which surpasses all understanding, will guard your hearts and your thoughts in Christ Jesus.", "web", "World English Bible"),
        BibleVerseItem("Philippians", 4, 13, "I can do all things through Christ, who strengthens me.", "web", "World English Bible"),
        BibleVerseItem("Colossians", 3, 23, "And whatever you do, work heartily, as for the Lord and not for men,", "web", "World English Bible"),
        BibleVerseItem("2 Timothy", 1, 7, "For God didn’t give us a spirit of fear, but of power, love, and self-control.", "web", "World English Bible"),
        BibleVerseItem("Hebrews", 11, 1, "Now faith is assurance of things hoped for, proof of things not seen.", "web", "World English Bible"),
        BibleVerseItem("James", 1, 5, "But if any of you lacks wisdom, let him ask of God, who gives to all liberally and without reproach, and it will be given to him.", "web", "World English Bible"),
        BibleVerseItem("1 Peter", 5, 7, "casting all your worries on him, because he cares for you.", "web", "World English Bible"),
        BibleVerseItem("1 John", 1, 9, "If we confess our sins, he is faithful and righteous to forgive us the sins and to cleanse us from all unrighteousness.", "web", "World English Bible"),
        BibleVerseItem("1 John", 4, 19, "We love him, because he first loved us.", "web", "World English Bible")
    )

    val faqEntries: List<OfflineKnowledgeEntry> = listOf(
        OfflineKnowledgeEntry(
            id = "john_3_16",
            category = "Bible Verse Explanation",
            title = "Meaning of John 3:16",
            keywords = listOf("john 3:16", "john", "3:16", "eternal life", "loved the world", "salvation", "believes"),
            reference = "John 3:16 (WEB)",
            scriptureText = "For God so loved the world, that he gave his one and only Son, that whoever believes in him should not perish, but have eternal life.",
            explanation = "John 3:16 summarizes the heart of the Christian Gospel: salvation begins with God's generous love, not human merit. By trusting in Jesus Christ, anyone can receive forgiveness and eternal fellowship with God.",
            prayer = "Heavenly Father, thank You for Your unfailing love shown through Jesus Christ. Strengthen my faith in You today. Amen."
        ),
        OfflineKnowledgeEntry(
            id = "forgiveness",
            category = "Biblical Teaching",
            title = "What the Bible Teaches About Forgiveness",
            keywords = listOf("forgive", "forgiveness", "mercy", "sin", "guilt", "reconcile", "ephesians", "1 john 1:9"),
            reference = "Ephesians 4:32 & 1 John 1:9 (WEB)",
            scriptureText = "And be kind to one another, tender hearted, forgiving each other, just as God also in Christ forgave you.",
            explanation = "Scripture teaches both vertical forgiveness from God—received freely when we confess our sins in Christ (1 John 1:9)—and horizontal forgiveness toward others. Forgiving someone does not excuse wrong, but releases bitterness and reflects God's mercy.",
            prayer = "Lord Jesus, thank You for forgiving me completely. Help me extend grace and forgiveness to those who have hurt me. Amen."
        ),
        OfflineKnowledgeEntry(
            id = "faith",
            category = "Biblical Teaching",
            title = "Bible Verses & Teaching About Faith",
            keywords = listOf("faith", "trust", "believe", "hebrews 11:1", "proverbs 3:5", "doubt"),
            reference = "Hebrews 11:1 & Proverbs 3:5-6 (WEB)",
            scriptureText = "Now faith is assurance of things hoped for, proof of things not seen.",
            explanation = "Biblical faith is not blind optimism; it is settled confidence in God's faithful character and promises. Even when circumstances feel uncertain, trusting God with all your heart invites His guidance along every path.",
            prayer = "God of faithfulness, steady my heart when I cannot see the road ahead, and teach me to walk by faith in Your Word. Amen."
        ),
        OfflineKnowledgeEntry(
            id = "anxiety_peace",
            category = "Devotional Reflection",
            title = "Finding Peace During Anxiety",
            keywords = listOf("peace", "anxiety", "anxious", "worry", "worries", "fear", "afraid", "stress", "philippians 4", "1 peter 5:7"),
            reference = "Philippians 4:6-7 & 1 Peter 5:7 (WEB)",
            scriptureText = "In nothing be anxious, but in everything, by prayer and petition with thanksgiving, let your requests be made known to God. And the peace of God, which surpasses all understanding, will guard your hearts and your thoughts in Christ Jesus.",
            explanation = "Scripture encourages believers to bring every burden honestly to God in prayer rather than carrying worry alone. God's peace acts like a sentinel guarding both heart and mind when we cast our cares on Him (1 Peter 5:7).",
            prayer = "Prince of Peace, I place every worry and fear into Your hands today. Guard my heart and quiet my mind with Your presence. Amen."
        ),
        OfflineKnowledgeEntry(
            id = "beatitudes",
            category = "Gospel Explanation",
            title = "Message of Jesus in the Beatitudes",
            keywords = listOf("beatitudes", "sermon on the mount", "matthew 5", "blessed", "poor in spirit", "meek", "peacemakers"),
            reference = "Matthew 5:3-9 (WEB)",
            scriptureText = "Blessed are the poor in spirit, for theirs is the Kingdom of Heaven. Blessed are those who mourn, for they shall be comforted.",
            explanation = "In the Beatitudes (Matthew 5), Jesus reverses worldly values: true blessing belongs to the humble, merciful, pure-hearted, and peacemakers. He teaches that God's Kingdom meets people in their humility and transforms their character from within.",
            prayer = "Lord Jesus, shape my heart to love humility, mercy, and peace so that my life reflects Your Kingdom. Amen."
        ),
        OfflineKnowledgeEntry(
            id = "prayer_guidance",
            category = "Biblical Teaching",
            title = "How to Pray & Seek God's Guidance",
            keywords = listOf("pray", "prayer", "guidance", "wisdom", "james 1:5", "psalm 119:105", "help"),
            reference = "James 1:5 & Psalm 119:105 (WEB)",
            scriptureText = "But if any of you lacks wisdom, let him ask of God, who gives to all liberally and without reproach, and it will be given to him.",
            explanation = "Prayer is honest conversation with a loving Father—combining worship, thanksgiving, confession, and asking for wisdom. God guides His people patiently through His Word and the gentle counsel of the Holy Spirit.",
            prayer = "Father, teach me to listen to Your voice in Scripture and grant me clear wisdom for the decisions before me today. Amen."
        ),
        OfflineKnowledgeEntry(
            id = "good_shepherd",
            category = "Gospel Explanation",
            title = "Jesus the Good Shepherd & Psalm 23",
            keywords = listOf("shepherd", "psalm 23", "john 10", "rest", "green pastures", "protection", "care"),
            reference = "Psalm 23:1-3 & John 10:11 (WEB)",
            scriptureText = "Yahweh is my shepherd; I shall lack nothing. He makes me lie down in green pastures. He leads me beside still waters.",
            explanation = "Throughout Scripture, God presents Himself as a caring Shepherd who guides, restores, and protects His flock. In John 10:11, Jesus fulfills this image completely as the Good Shepherd who lays down His life for His sheep.",
            prayer = "Good Shepherd, lead me beside quiet waters today and restore my soul whenever I grow weary. Amen."
        ),
        OfflineKnowledgeEntry(
            id = "strength_courage",
            category = "Devotional Reflection",
            title = "Strength and Courage in Hard Seasons",
            keywords = listOf("strength", "courage", "weak", "tired", "weary", "isaiah 41:10", "isaiah 40:31", "joshua 1:9", "matthew 11:28"),
            reference = "Isaiah 41:10 & Matthew 11:28 (WEB)",
            scriptureText = "Don’t you be afraid, for I am with you. Don’t be dismayed, for I am your God. I will strengthen you. Yes, I will help you.",
            explanation = "Biblical courage never comes from pretending life is easy; it flows from knowing God is personally present with us. Jesus invites the weary to come directly to Him for soul-deep rest (Matthew 11:28-30).",
            prayer = "Almighty God, renew my strength when I feel exhausted, and remind me that You walk beside me every step. Amen."
        ),
        OfflineKnowledgeEntry(
            id = "love_neighbor",
            category = "Gospel Explanation",
            title = "Christian Love & Serving Others",
            keywords = listOf("love", "charity", "kindness", "serve", "neighbor", "1 corinthians 13", "mark 10:45", "luke 6:31"),
            reference = "1 Corinthians 13:4 & Mark 10:45 (WEB)",
            scriptureText = "Love is patient and is kind. Love doesn’t envy. Love doesn’t brag, is not proud.",
            explanation = "Jesus showed that true greatness is measured by humble service (Mark 10:45). Christian love is practical patience, kindness, and truthfulness rooted in the truth that God loved us first (1 John 4:19).",
            prayer = "Lord, fill my words and actions with patience, humility, and genuine love for everyone I meet today. Amen."
        ),
        OfflineKnowledgeEntry(
            id = "calming_storm",
            category = "Gospel Explanation",
            title = "Jesus Calms the Storm",
            keywords = listOf("storm", "mark 4", "wind", "waves", "afraid", "calm", "gospel"),
            reference = "Mark 4:39-40 (WEB)",
            scriptureText = "He awoke and rebuked the wind, and said to the sea, “Peace! Be still!” The wind ceased and there was a great calm.",
            explanation = "When the disciples panicked in a sudden storm, Jesus spoke peace over the wind and waves. This Gospel passage reminds believers that Christ's authority is greater than any crisis we face.",
            prayer = "Lord Jesus, speak peace into the storms of my life and deepen my trust in Your steady care. Amen."
        ),
        OfflineKnowledgeEntry(
            id = "rapture_hope",
            category = "End Times & Prophecy",
            title = "The Rapture & Blessed Hope",
            keywords = listOf("rapture", "caught up", "pagdagit", "1 thessalonians 4", "blessed hope", "clouds", "twinkling of an eye"),
            reference = "1 Thessalonians 4:16-17 & 1 Corinthians 15:51-52 (KJV)",
            scriptureText = "Then we which are alive and remain shall be caught up together with them in the clouds, to meet the Lord in the air: and so shall we ever be with the Lord.",
            explanation = "In Scripture, the Rapture refers to the catching up of believers—both the resurrected dead in Christ and living saints—to meet Jesus in the air (1 Thessalonians 4:16-17; 1 Corinthians 15:51-52). Paul teaches this truth to comfort believers with hope and call us to live watchfully and purely until Christ appears (Titus 2:13; 1 John 3:2-3).",
            prayer = "Lord Jesus, keep my heart awake, faithful, and ready as I look forward to Your glorious appearing. Amen."
        ),
        OfflineKnowledgeEntry(
            id = "final_judgment_day",
            category = "End Times & Prophecy",
            title = "Final Judgment Day & the Book of Life",
            keywords = listOf("final judgment", "final judgement", "judgment day", "judgement day", "paghuhukom", "great white throne", "book of life", "revelation 20"),
            reference = "Revelation 20:11-15 & 2 Corinthians 5:10 (KJV)",
            scriptureText = "And I saw the dead, small and great, stand before God; and the books were opened: and another book was opened, which is the book of life.",
            explanation = "Scripture teaches that God has appointed a righteous Day of Judgment (Acts 17:31; Hebrews 9:27). Every secret deed and word will be brought to light before Christ, and those whose names are written in the Lamb's Book of Life through faith in Jesus Christ will enter eternal life (Matthew 25:31-46; Revelation 20:11-15).",
            prayer = "Righteous Father, thank You for salvation in Christ. Teach me to live reverently and faithfully in light of eternity. Amen."
        ),
        OfflineKnowledgeEntry(
            id = "second_coming",
            category = "End Times & Prophecy",
            title = "The Second Coming of Jesus Christ",
            keywords = listOf("second coming", "return of christ", "revelation 1:7", "acts 1:11", "pagbabalik", "king of kings"),
            reference = "Revelation 1:7 & Acts 1:11 (KJV)",
            scriptureText = "Behold, he cometh with clouds; and every eye shall see him, and they also which pierced him.",
            explanation = "Jesus promised to return visibly in power and great glory (Matthew 24:30; Acts 1:11). At His Second Coming, every eye will behold Him as King of kings and Lord of lords (Revelation 19:16), bringing justice, resurrection, and His everlasting Kingdom.",
            prayer = "Come, Lord Jesus! Help me walk in holiness, love, and endurance until the day You return in glory. Amen."
        ),
        OfflineKnowledgeEntry(
            id = "salvation_grace",
            category = "Core Doctrine",
            title = "Salvation by Grace Through Faith",
            keywords = listOf("salvation", "saved", "grace", "ephesians 2:8", "kaligtasan", "romans 10:9"),
            reference = "Ephesians 2:8-9 & Romans 10:9 (KJV)",
            scriptureText = "For by grace are ye saved through faith; and that not of yourselves: it is the gift of God: Not of works, lest any man should boast.",
            explanation = "Salvation is God's undeserved gift received through repentance and faith in Jesus Christ's death and resurrection (Romans 10:9-10; Acts 4:12). Good works are the fruit of salvation, not the payment for it.",
            prayer = "Father, thank You for saving me by Your grace through Jesus Christ. Let my life honor Your gift every day. Amen."
        ),
        OfflineKnowledgeEntry(
            id = "spiritual_warfare",
            category = "Christian Walk",
            title = "Standing Firm in Spiritual Warfare",
            keywords = listOf("spiritual warfare", "armor of god", "ephesians 6", "devil", "enemy", "shield of faith"),
            reference = "Ephesians 6:10-17 & James 4:7 (KJV)",
            scriptureText = "Put on the whole armour of God, that ye may be able to stand against the wiles of the devil.",
            explanation = "Paul reminds believers that our true battle is spiritual, not against people (Ephesians 6:12). By standing in truth, righteousness, peace, faith, salvation, and the Word of God with prayer, we stand victorious in Christ.",
            prayer = "Lord Almighty, clothe me in Your full armor today so I may stand firm in truth, faith, and love. Amen."
        )
    )

    val prayerCollection: List<OfflinePrayerItem> = listOf(
        OfflinePrayerItem(
            id = "morning_dedication",
            title = "Morning Prayer of Guidance",
            occasion = "Start of the Day",
            relatedReference = "Lamentations 3:22-23",
            prayerText = "Heavenly Father, thank You for new mercies this morning. Order my steps according to Your Word, guard my thoughts with peace, and help me honor You in every conversation and task today. Amen."
        ),
        OfflinePrayerItem(
            id = "peace_in_anxiety",
            title = "Prayer for Calm & Peace",
            occasion = "Anxiety or Worry",
            relatedReference = "Philippians 4:6-7",
            prayerText = "Lord Jesus, You said, 'Peace I leave with you.' Today I lay down my anxieties before You. Calm my restless thoughts and anchor my heart in Your unshakeable faithfulness. Amen."
        ),
        OfflinePrayerItem(
            id = "strength_and_rest",
            title = "Prayer for the Weary",
            occasion = "Fatigue or Trials",
            relatedReference = "Matthew 11:28-30",
            prayerText = "Gracious Savior, when my strength feels small and the day feels heavy, draw me near to Your gentle rest. Renew my spirit and remind me that I do not walk alone. Amen."
        ),
        OfflinePrayerItem(
            id = "forgiving_heart",
            title = "Prayer for a Merciful Heart",
            occasion = "Forgiveness & Grace",
            relatedReference = "Ephesians 4:32",
            prayerText = "Father of mercy, thank You for forgiving me through Christ. Soften any bitterness in my heart and give me grace to forgive others as freely as You have forgiven me. Amen."
        ),
        OfflinePrayerItem(
            id = "evening_gratitude",
            title = "Evening Prayer of Rest",
            occasion = "Before Sleep",
            relatedReference = "Psalm 4:8 & Psalm 121:1-2",
            prayerText = "Lord, thank You for sustaining me through this day. I entrust my family, my worries, and tomorrow into Your watchfulness. Grant peaceful rest tonight. Amen."
        )
    )

    fun getOfflineReflectionForVerse(reference: String): String {
        val lower = reference.lowercase()
        val matched = faqEntries.firstOrNull { entry ->
            entry.keywords.any { kw -> lower.contains(kw) } ||
                entry.reference.lowercase().contains(lower.substringBefore(":").trim())
        }
        return matched?.explanation
            ?: "Preloaded Offline Study Note: Reflect on this passage prayerfully, noting what it reveals about God's faithful character and how you can apply its truth with love and humility today."
    }

    fun getOfflineGospelReflection(gospelAuthor: String, reference: String): DailyGospelReflection {
        val matched = faqEntries.firstOrNull { entry ->
            reference.lowercase().contains(entry.reference.substringBefore(" (").lowercase()) ||
                entry.keywords.any { reference.lowercase().contains(it) }
        }
        return if (matched != null) {
            DailyGospelReflection(
                gospelSummary = "Preloaded Offline Summary ($reference): ${matched.title}.",
                messageExplanation = matched.explanation,
                mainLesson = "Trust in the Lord's Word and follow Christ's teaching with faith and humility.",
                spiritualReflection = "Take a quiet moment offline to re-read $reference slowly and notice how Jesus speaks directly into human need.",
                practicalApplication = "Choose one concrete act of kindness, forgiveness, or prayerful trust today grounded in this passage.",
                closingPrayer = matched.prayer
            )
        } else {
            DailyGospelReflection(
                gospelSummary = "Preloaded Offline Summary: A canonical reading from the Gospel according to $gospelAuthor ($reference).",
                messageExplanation = "In the four Gospels, Jesus reveals God's heart through His compassion, teaching, and saving grace. Reading this passage slowly helps us see how Christ meets everyday life with truth and mercy.",
                mainLesson = "Follow Jesus closely in faith, love, and obedience to His Word.",
                spiritualReflection = "Pause and ask: What does this Gospel reading show me about Jesus's character and care?",
                practicalApplication = "Carry one truth from this passage into your interactions with family, friends, or neighbors today.",
                closingPrayer = "Lord Jesus, thank You for speaking through the Gospel of $gospelAuthor. Help me walk in Your light today. Amen."
            )
        }
    }

    fun getFallbackScriptureForQuery(bookName: String, chapter: Int): List<BibleVerseItem> {
        val exact = starterScriptureVerses.filter {
            it.bookName.equals(bookName, ignoreCase = true) && it.chapter == chapter
        }
        if (exact.isNotEmpty()) return exact
        return starterScriptureVerses.filter { it.bookName.equals(bookName, ignoreCase = true) }
    }
}
