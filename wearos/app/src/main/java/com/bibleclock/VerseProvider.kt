package com.bibleclock

import android.content.Context
import org.json.JSONObject
import java.time.LocalDateTime
import java.time.temporal.ChronoField

data class Verse(val bookCode: String, val bookName: String, val text: String)

data class VerseRef(
    val verse: Verse,
    val chapter: Int,
    val verseNumber: Int,
    val exactMatch: Boolean
) {
    val reference: String get() = "${verse.bookName} $chapter:$verseNumber"
}

/**
 * Loads verses.json once from res/raw and answers verse lookups by clock time.
 *
 * data[chapter][verse] = list of {b, n, t}
 */
class VerseProvider private constructor(private val data: JSONObject) {

    fun verseFor(now: LocalDateTime, use24Hour: Boolean = false): VerseRef? {
        val hour24 = now.hour
        val minute = now.minute

        val chapter = if (use24Hour) {
            if (hour24 == 0) 24 else hour24
        } else {
            val h12 = hour24 % 12
            if (h12 == 0) 12 else h12
        }
        val targetVerse = if (minute == 0) 1 else minute

        val chapterMap = data.optJSONObject(chapter.toString()) ?: return null
        val day = now.toLocalDate().getLong(ChronoField.EPOCH_DAY).toInt()

        // Walk down to find a covered verse in this chapter.
        for (v in targetVerse downTo 1) {
            val candidates = chapterMap.optJSONArray(v.toString()) ?: continue
            if (candidates.length() == 0) continue
            val pickIndex = ((day % candidates.length()) + candidates.length()) % candidates.length()
            val pick = candidates.getJSONObject(pickIndex)
            return VerseRef(
                verse = Verse(
                    bookCode = pick.getString("b"),
                    bookName = pick.getString("n"),
                    text = pick.getString("t")
                ),
                chapter = chapter,
                verseNumber = v,
                exactMatch = v == targetVerse
            )
        }
        return null
    }

    companion object {
        @Volatile private var instance: VerseProvider? = null

        fun get(context: Context): VerseProvider =
            instance ?: synchronized(this) {
                instance ?: load(context).also { instance = it }
            }

        private fun load(context: Context): VerseProvider {
            val json = context.resources.openRawResource(R.raw.verses)
                .bufferedReader().use { it.readText() }
            return VerseProvider(JSONObject(json))
        }
    }
}
