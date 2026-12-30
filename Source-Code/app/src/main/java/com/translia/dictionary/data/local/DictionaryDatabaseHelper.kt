package com.translia.dictionary.data.local

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.translia.dictionary.domain.model.DictionaryEntry
import com.translia.dictionary.domain.model.ExampleSentence
import com.translia.dictionary.domain.model.HistoryEntry
import com.translia.dictionary.domain.model.PartOfSpeech
import org.json.JSONArray
import org.json.JSONObject

class DictionaryDatabaseHelper(
    context: Context
) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $TABLE_WORDS (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_ENGLISH TEXT NOT NULL,
                $COL_TAMIL TEXT NOT NULL,
                $COL_TRANSLIT TEXT NOT NULL,
                $COL_IPA TEXT NOT NULL,
                $COL_POS TEXT NOT NULL,
                $COL_CATEGORY TEXT NOT NULL,
                $COL_EN_DEF TEXT NOT NULL,
                $COL_TA_DEF TEXT NOT NULL,
                $COL_EXAMPLES_JSON TEXT NOT NULL,
                $COL_SYNONYMS_JSON TEXT NOT NULL,
                $COL_ANTONYMS_JSON TEXT NOT NULL,
                $COL_NOTE TEXT NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL("CREATE INDEX idx_words_english ON $TABLE_WORDS($COL_ENGLISH COLLATE NOCASE)")
        db.execSQL("CREATE INDEX idx_words_translit ON $TABLE_WORDS($COL_TRANSLIT COLLATE NOCASE)")
        db.execSQL("CREATE INDEX idx_words_category ON $TABLE_WORDS($COL_CATEGORY)")

        db.execSQL(
            """
            CREATE TABLE $TABLE_BOOKMARKS (
                $COL_ENTRY_ID INTEGER PRIMARY KEY,
                $COL_CREATED_AT INTEGER NOT NULL,
                FOREIGN KEY($COL_ENTRY_ID) REFERENCES $TABLE_WORDS($COL_ID) ON DELETE CASCADE
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE $TABLE_HISTORY (
                $COL_ENTRY_ID INTEGER PRIMARY KEY,
                $COL_VIEWED_AT INTEGER NOT NULL,
                FOREIGN KEY($COL_ENTRY_ID) REFERENCES $TABLE_WORDS($COL_ID) ON DELETE CASCADE
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_HISTORY")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_BOOKMARKS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_WORDS")
        onCreate(db)
    }

    fun getWordCount(): Int {
        readableDatabase.rawQuery("SELECT COUNT(*) FROM $TABLE_WORDS", null).use { cursor ->
            return if (cursor.moveToFirst()) cursor.getInt(0) else 0
        }
    }

    fun seedEntries(entries: List<SeedEntry>) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            entries.forEach { entry ->
                val values = ContentValues().apply {
                    put(COL_ENGLISH, entry.englishWord)
                    put(COL_TAMIL, entry.tamilWord)
                    put(COL_TRANSLIT, entry.transliteration)
                    put(COL_IPA, entry.ipa)
                    put(COL_POS, entry.partOfSpeech.name)
                    put(COL_CATEGORY, entry.category)
                    put(COL_EN_DEF, entry.englishDefinition)
                    put(COL_TA_DEF, entry.tamilDefinition)
                    put(COL_EXAMPLES_JSON, encodeExamples(entry.examples))
                    put(COL_SYNONYMS_JSON, encodeStringList(entry.synonyms))
                    put(COL_ANTONYMS_JSON, encodeStringList(entry.antonyms))
                    put(COL_NOTE, entry.note)
                }
                db.insert(TABLE_WORDS, null, values)
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun getAllEntries(): List<DictionaryEntry> {
        val query = """
            SELECT w.*, CASE WHEN b.$COL_ENTRY_ID IS NOT NULL THEN 1 ELSE 0 END AS is_bookmarked
            FROM $TABLE_WORDS w
            LEFT JOIN $TABLE_BOOKMARKS b ON b.$COL_ENTRY_ID = w.$COL_ID
            ORDER BY w.$COL_ENGLISH COLLATE NOCASE ASC
        """.trimIndent()
        return readableDatabase.rawQuery(query, null).use { cursor ->
            buildList {
                while (cursor.moveToNext()) {
                    add(cursor.toDictionaryEntry())
                }
            }
        }
    }

    fun getEntryById(id: Int): DictionaryEntry? {
        val query = """
            SELECT w.*, CASE WHEN b.$COL_ENTRY_ID IS NOT NULL THEN 1 ELSE 0 END AS is_bookmarked
            FROM $TABLE_WORDS w
            LEFT JOIN $TABLE_BOOKMARKS b ON b.$COL_ENTRY_ID = w.$COL_ID
            WHERE w.$COL_ID = ?
            LIMIT 1
        """.trimIndent()
        return readableDatabase.rawQuery(query, arrayOf(id.toString())).use { cursor ->
            if (cursor.moveToFirst()) cursor.toDictionaryEntry() else null
        }
    }

    fun getWordsByCategory(category: String): List<DictionaryEntry> {
        val query = """
            SELECT w.*, CASE WHEN b.$COL_ENTRY_ID IS NOT NULL THEN 1 ELSE 0 END AS is_bookmarked
            FROM $TABLE_WORDS w
            LEFT JOIN $TABLE_BOOKMARKS b ON b.$COL_ENTRY_ID = w.$COL_ID
            WHERE LOWER(w.$COL_CATEGORY) = LOWER(?)
            ORDER BY w.$COL_ENGLISH COLLATE NOCASE ASC
        """.trimIndent()
        return readableDatabase.rawQuery(query, arrayOf(category)).use { cursor ->
            buildList {
                while (cursor.moveToNext()) {
                    add(cursor.toDictionaryEntry())
                }
            }
        }
    }

    fun getBookmarkedEntries(): List<DictionaryEntry> {
        val query = """
            SELECT w.*, 1 AS is_bookmarked
            FROM $TABLE_WORDS w
            INNER JOIN $TABLE_BOOKMARKS b ON b.$COL_ENTRY_ID = w.$COL_ID
            ORDER BY b.$COL_CREATED_AT DESC
        """.trimIndent()
        return readableDatabase.rawQuery(query, null).use { cursor ->
            buildList {
                while (cursor.moveToNext()) {
                    add(cursor.toDictionaryEntry())
                }
            }
        }
    }

    fun getHistoryEntries(limit: Int = 40): List<HistoryEntry> {
        val query = """
            SELECT w.*, CASE WHEN b.$COL_ENTRY_ID IS NOT NULL THEN 1 ELSE 0 END AS is_bookmarked,
                   h.$COL_VIEWED_AT
            FROM $TABLE_HISTORY h
            INNER JOIN $TABLE_WORDS w ON w.$COL_ID = h.$COL_ENTRY_ID
            LEFT JOIN $TABLE_BOOKMARKS b ON b.$COL_ENTRY_ID = w.$COL_ID
            ORDER BY h.$COL_VIEWED_AT DESC
            LIMIT ?
        """.trimIndent()
        return readableDatabase.rawQuery(query, arrayOf(limit.toString())).use { cursor ->
            buildList {
                val viewedAtIndex = cursor.getColumnIndexOrThrow(COL_VIEWED_AT)
                while (cursor.moveToNext()) {
                    add(
                        HistoryEntry(
                            entry = cursor.toDictionaryEntry(),
                            viewedAtMillis = cursor.getLong(viewedAtIndex)
                        )
                    )
                }
            }
        }
    }

    fun getCategoryCounts(): List<Pair<String, Int>> {
        val query = """
            SELECT $COL_CATEGORY, COUNT(*) AS cnt
            FROM $TABLE_WORDS
            GROUP BY $COL_CATEGORY
            ORDER BY $COL_CATEGORY ASC
        """.trimIndent()
        return readableDatabase.rawQuery(query, null).use { cursor ->
            buildList {
                while (cursor.moveToNext()) {
                    add(cursor.getString(0) to cursor.getInt(1))
                }
            }
        }
    }

    fun toggleBookmark(entryId: Int): Boolean {
        val db = writableDatabase
        val exists = db.rawQuery(
            "SELECT 1 FROM $TABLE_BOOKMARKS WHERE $COL_ENTRY_ID = ?",
            arrayOf(entryId.toString())
        ).use { it.moveToFirst() }

        return if (exists) {
            db.delete(TABLE_BOOKMARKS, "$COL_ENTRY_ID = ?", arrayOf(entryId.toString()))
            false
        } else {
            val values = ContentValues().apply {
                put(COL_ENTRY_ID, entryId)
                put(COL_CREATED_AT, System.currentTimeMillis())
            }
            db.insertWithOnConflict(TABLE_BOOKMARKS, null, values, SQLiteDatabase.CONFLICT_REPLACE)
            true
        }
    }

    fun recordHistory(entryId: Int) {
        val values = ContentValues().apply {
            put(COL_ENTRY_ID, entryId)
            put(COL_VIEWED_AT, System.currentTimeMillis())
        }
        writableDatabase.insertWithOnConflict(
            TABLE_HISTORY,
            null,
            values,
            SQLiteDatabase.CONFLICT_REPLACE
        )
    }

    fun removeHistoryItem(entryId: Int) {
        writableDatabase.delete(TABLE_HISTORY, "$COL_ENTRY_ID = ?", arrayOf(entryId.toString()))
    }

    fun clearHistory() {
        writableDatabase.delete(TABLE_HISTORY, null, null)
    }

    fun clearBookmarks() {
        writableDatabase.delete(TABLE_BOOKMARKS, null, null)
    }

    private fun Cursor.toDictionaryEntry(): DictionaryEntry {
        return DictionaryEntry(
            id = getInt(getColumnIndexOrThrow(COL_ID)),
            englishWord = getString(getColumnIndexOrThrow(COL_ENGLISH)),
            tamilWord = getString(getColumnIndexOrThrow(COL_TAMIL)),
            transliteration = getString(getColumnIndexOrThrow(COL_TRANSLIT)),
            ipa = getString(getColumnIndexOrThrow(COL_IPA)),
            partOfSpeech = PartOfSpeech.fromRaw(getString(getColumnIndexOrThrow(COL_POS))),
            category = getString(getColumnIndexOrThrow(COL_CATEGORY)),
            englishDefinition = getString(getColumnIndexOrThrow(COL_EN_DEF)),
            tamilDefinition = getString(getColumnIndexOrThrow(COL_TA_DEF)),
            examples = decodeExamples(getString(getColumnIndexOrThrow(COL_EXAMPLES_JSON))),
            synonyms = decodeStringList(getString(getColumnIndexOrThrow(COL_SYNONYMS_JSON))),
            antonyms = decodeStringList(getString(getColumnIndexOrThrow(COL_ANTONYMS_JSON))),
            note = getString(getColumnIndexOrThrow(COL_NOTE)),
            isBookmarked = getInt(getColumnIndexOrThrow("is_bookmarked")) == 1
        )
    }

    private fun encodeExamples(examples: List<ExampleSentence>): String {
        val array = JSONArray()
        examples.forEach { example ->
            val obj = JSONObject().apply {
                put("ta", example.tamil)
                put("tr", example.transliteration)
                put("en", example.english)
            }
            array.put(obj)
        }
        return array.toString()
    }

    private fun decodeExamples(json: String): List<ExampleSentence> {
        if (json.isBlank()) return emptyList()
        val array = JSONArray(json)
        return buildList {
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                add(
                    ExampleSentence(
                        tamil = obj.optString("ta"),
                        transliteration = obj.optString("tr"),
                        english = obj.optString("en")
                    )
                )
            }
        }
    }

    private fun encodeStringList(items: List<String>): String {
        val array = JSONArray()
        items.forEach { array.put(it) }
        return array.toString()
    }

    private fun decodeStringList(json: String): List<String> {
        if (json.isBlank()) return emptyList()
        val array = JSONArray(json)
        return buildList {
            for (i in 0 until array.length()) {
                val item = array.optString(i).trim()
                if (item.isNotEmpty()) add(item)
            }
        }
    }

    companion object {
        const val DATABASE_NAME = "translia_dictionary.db"
        const val DATABASE_VERSION = 1

        private const val TABLE_WORDS = "words"
        private const val TABLE_BOOKMARKS = "bookmarks"
        private const val TABLE_HISTORY = "history"

        private const val COL_ID = "id"
        private const val COL_ENGLISH = "english_word"
        private const val COL_TAMIL = "tamil_word"
        private const val COL_TRANSLIT = "transliteration"
        private const val COL_IPA = "ipa"
        private const val COL_POS = "part_of_speech"
        private const val COL_CATEGORY = "category"
        private const val COL_EN_DEF = "english_definition"
        private const val COL_TA_DEF = "tamil_definition"
        private const val COL_EXAMPLES_JSON = "examples_json"
        private const val COL_SYNONYMS_JSON = "synonyms_json"
        private const val COL_ANTONYMS_JSON = "antonyms_json"
        private const val COL_NOTE = "note"

        private const val COL_ENTRY_ID = "entry_id"
        private const val COL_CREATED_AT = "created_at"
        private const val COL_VIEWED_AT = "viewed_at"
    }
}
