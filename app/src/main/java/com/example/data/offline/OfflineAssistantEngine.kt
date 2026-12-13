package com.example.data.offline

import android.content.Context
import android.os.Build
import com.example.data.local.BibleDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class OfflineAssistantResponse(
    val text: String,
    val sourceLabel: String,
    val referenceTag: String
)

/**
 * Offline Bible Assistant:
 * 1. Checks whether a local device AI runtime is provisioned (returns false unless
 *    an on-device model is actively installed; never claims cloud AI is available offline).
 * 2. Performs retrieval across the verified preloaded Christian Bible knowledge database,
 *    prayer collections, Gospel explanations, and all locally stored Room Bible verses.
 * 3. Clearly labels every response as Preloaded Offline Resource & Local Scripture.
 */
class OfflineAssistantEngine(
    private val context: Context,
    private val bibleDao: BibleDao
) {
    private val stopWords = setOf(
        "what", "does", "the", "bible", "say", "about", "teach", "me", "give", "verses",
        "verse", "explain", "this", "in", "simple", "words", "is", "are", "of", "for",
        "to", "and", "or", "a", "an", "how", "can", "i", "during", "according", "scripture",
        "please", "tell", "message", "jesus", "passage"
    )

    fun isLocalDeviceModelAvailable(): Boolean {
        // Android AICore / on-device generative models require dedicated system packages;
        // report accurately rather than simulating an on-device LLM.
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.UPSIDE_DOWN_CAKE) return false
        return runCatching {
            context.packageManager.getPackageInfo("com.google.android.aicore", 0)
            false // Model weights still require explicit on-device session provisioning
        }.getOrDefault(false)
    }

    suspend fun answerOffline(question: String): OfflineAssistantResponse = withContext(Dispatchers.IO) {
        val trimmed = question.trim()
        val lower = trimmed.lowercase()

        // 1. Check Prayer Collection requests
        val wantsPrayer = "prayer" in lower || "pray for" in lower || "prayers" in lower
        val matchedPrayer = OfflineBibleKnowledge.prayerCollection.firstOrNull { prayer ->
            lower.contains(prayer.title.lowercase()) ||
                prayer.occasion.lowercase().split(" ").any { token -> token.length > 3 && token in lower }
        }

        // 2. Score preloaded Christian Bible FAQ / Gospel Knowledge entries
        val tokens = lower
            .replace(Regex("[^a-z0-9: ]"), " ")
            .split(Regex("\\s+"))
            .filter { it.length >= 2 && it !in stopWords }

        val scoredKnowledge = OfflineBibleKnowledge.faqEntries.map { entry ->
            var score = 0
            entry.keywords.forEach { kw ->
                if (lower.contains(kw)) score += 6
            }
            tokens.forEach { token ->
                if (entry.title.lowercase().contains(token)) score += 3
                if (entry.explanation.lowercase().contains(token)) score += 1
                if (entry.reference.lowercase().contains(token)) score += 4
            }
            entry to score
        }.filter { it.second > 0 }
            .sortedByDescending { it.second }

        // 3. Search locally stored Bible verses in Room (downloaded + starter WEB passages)
        val localVerses = buildList {
            for (token in tokens.take(3)) {
                addAll(bibleDao.searchCachedVerses(token))
            }
            if (isEmpty() && trimmed.length >= 3) {
                addAll(bibleDao.searchCachedVerses(trimmed))
            }
        }.distinctBy { "${it.bookName}_${it.chapter}_${it.verse}" }
            .take(4)

        val topKnowledge = scoredKnowledge.firstOrNull()?.first

        val builder = StringBuilder()
        val sourceLabel = if (isLocalDeviceModelAvailable()) {
            "On-Device Model + Verified Offline Bible"
        } else {
            "Offline Knowledge Base & Local Scripture"
        }

        builder.append("[Offline Mode • Verified Preloaded Resource]\n")
        builder.append("Live Cloud AI is paused while offline.\n\n")

        var refTag = "Offline Study"

        if (topKnowledge != null) {
            refTag = topKnowledge.reference
            builder.append("VERIFIED SCRIPTURE (${topKnowledge.reference}):\n")
            builder.append("“${topKnowledge.scriptureText}”\n\n")
            builder.append("PRELOADED EXPLANATION — ${topKnowledge.title}:\n")
            builder.append("${topKnowledge.explanation}\n\n")
            builder.append("PRELOADED PRAYER:\n")
            builder.append(topKnowledge.prayer)
        } else if (wantsPrayer) {
            val prayer = matchedPrayer ?: OfflineBibleKnowledge.prayerCollection.first()
            refTag = prayer.relatedReference
            builder.append("PRELOADED PRAYER — ${prayer.title} (${prayer.relatedReference}):\n")
            builder.append(prayer.prayerText)
        }

        if (localVerses.isNotEmpty()) {
            if (topKnowledge != null || wantsPrayer) builder.append("\n\n")
            if (refTag == "Offline Study") {
                val first = localVerses.first()
                refTag = "${first.bookName} ${first.chapter}:${first.verse}"
            }
            builder.append("MATCHING LOCAL BIBLE VERSES:\n")
            localVerses.forEach { v ->
                builder.append("• ${v.bookName} ${v.chapter}:${v.verse} (${v.translationId.uppercase()}): “${v.text}”\n")
            }
        }

        if (topKnowledge == null && !wantsPrayer && localVerses.isEmpty()) {
            builder.append("No exact match was found in the offline knowledge base or downloaded chapters for \"$trimmed\".\n\n")
            builder.append("Try asking about topics like:\n")
            builder.append("• John 3:16 or salvation\n")
            builder.append("• Forgiveness, Faith, Peace, or Anxiety\n")
            builder.append("• The Beatitudes or Jesus Calms the Storm\n")
            builder.append("• Prayers for morning, peace, or strength\n\n")
            builder.append("Or download more Bible books when connected to Wi-Fi, or reconnect for live Cloud AI.")
        }

        OfflineAssistantResponse(
            text = builder.toString().trim(),
            sourceLabel = sourceLabel,
            referenceTag = refTag
        )
    }
}
