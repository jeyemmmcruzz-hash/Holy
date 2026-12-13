package com.example.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.data.bible.BibleStudyData
import com.example.data.offline.OfflineBibleKnowledge
import com.example.data.preferences.UserPreferences
import com.example.data.preferences.UserPreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.util.Calendar

data class NotificationVersePayload(
    val reference: String,
    val bookName: String,
    val chapter: Int,
    val verseNumber: Int,
    val text: String
)

object DailyVerseNotificationHelper {
    const val CHANNEL_ID = "holy_word_daily_verse"
    const val EXTRA_OPEN_BOOK = "extra_open_book"
    const val EXTRA_OPEN_CHAPTER = "extra_open_chapter"
    const val EXTRA_OPEN_VERSE = "extra_open_verse"

    private const val ALARM_REQUEST_CODE = 7001
    private const val NOTIFICATION_ID = 105

    fun resolveActiveVerse(preferences: UserPreferences): NotificationVersePayload {
        if (preferences.adminDailyVerseRef.isNotBlank() && preferences.adminDailyVerseText.isNotBlank()) {
            return NotificationVersePayload(
                reference = preferences.adminDailyVerseRef,
                bookName = preferences.adminDailyVerseBook.ifBlank { "Psalms" },
                chapter = preferences.adminDailyVerseChapter.coerceAtLeast(1),
                verseNumber = preferences.adminDailyVerseNumber.coerceAtLeast(1),
                text = preferences.adminDailyVerseText
            )
        }

        val list = BibleStudyData.randomDailyVerses
        val dayIndex = LocalDate.now().dayOfYear % list.size
        val seed = list[dayIndex]
        val starter = OfflineBibleKnowledge.starterScriptureVerses.firstOrNull {
            it.bookName.equals(seed.bookName, ignoreCase = true) &&
                it.chapter == seed.chapter &&
                it.verse == seed.verseStart &&
                it.translationId.equals(preferences.selectedTranslationId, ignoreCase = true)
        } ?: OfflineBibleKnowledge.starterScriptureVerses.firstOrNull {
            it.bookName.equals(seed.bookName, ignoreCase = true) &&
                it.chapter == seed.chapter &&
                it.verse == seed.verseStart
        }

        return NotificationVersePayload(
            reference = seed.reference,
            bookName = seed.bookName,
            chapter = seed.chapter,
            verseNumber = seed.verseStart,
            text = starter?.text ?: "Thy word is a lamp unto my feet, and a light unto my path."
        )
    }

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Daily Bible Verse",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Daily Christian Scripture reminders from HOLY WORD"
            }
            manager.createNotificationChannel(channel)
        }
    }

    fun showDailyVerseNotification(
        context: Context,
        preferences: UserPreferences,
        customPayload: NotificationVersePayload? = null
    ): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return false
        }

        ensureChannel(context)
        val payload = customPayload ?: resolveActiveVerse(preferences)

        val tapIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_OPEN_BOOK, payload.bookName)
            putExtra(EXTRA_OPEN_CHAPTER, payload.chapter)
            putExtra(EXTRA_OPEN_VERSE, payload.verseNumber)
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            ALARM_REQUEST_CODE + 1,
            tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val summary = "${payload.reference} · ${payload.text}"
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Holy Word · Daily Bible Verse")
            .setContentText(summary)
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .setBigContentTitle("Holy Word · ${payload.reference}")
                    .bigText("“${payload.text}”\n\nTap to read ${payload.bookName} ${payload.chapter} in full.")
            )
            .setContentIntent(contentPendingIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()

        manager.notify(NOTIFICATION_ID, notification)
        return true
    }

    fun scheduleDailyReminder(
        context: Context,
        enabled: Boolean,
        hour: Int,
        minute: Int,
        forceTomorrow: Boolean = false
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, DailyVerseAlarmReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            ALARM_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        if (!enabled) {
            alarmManager.cancel(pendingIntent)
            return
        }

        val now = Calendar.getInstance()
        val next = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour.coerceIn(0, 23))
            set(Calendar.MINUTE, minute.coerceIn(0, 59))
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (forceTomorrow || !after(now)) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }

        alarmManager.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            next.timeInMillis,
            pendingIntent
        )
    }
}

class DailyVerseAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val prefs = UserPreferencesRepository(context.applicationContext).preferencesFlow.first()
                if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
                    DailyVerseNotificationHelper.scheduleDailyReminder(
                        context = context.applicationContext,
                        enabled = prefs.notificationsEnabled,
                        hour = prefs.dailyVerseHour,
                        minute = prefs.dailyVerseMinute
                    )
                } else if (prefs.notificationsEnabled) {
                    DailyVerseNotificationHelper.showDailyVerseNotification(
                        context = context.applicationContext,
                        preferences = prefs
                    )
                    DailyVerseNotificationHelper.scheduleDailyReminder(
                        context = context.applicationContext,
                        enabled = true,
                        hour = prefs.dailyVerseHour,
                        minute = prefs.dailyVerseMinute,
                        forceTomorrow = true
                    )
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
