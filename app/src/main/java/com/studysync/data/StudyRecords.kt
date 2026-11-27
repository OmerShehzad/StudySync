package com.studysync.data

import android.content.Context
import android.database.sqlite.SQLiteOpenHelper
import android.database.sqlite.SQLiteDatabase
import android.content.ContentValues
import androidx.compose.runtime.mutableStateListOf
import org.json.JSONArray
import org.json.JSONObject

/** Local records for the supplementary academic tools. */
data class StudyRecord(val title: String, val detail: String, val value: Double)

class StudyRecords(context: Context) {
    private val preferences = context.getSharedPreferences("study_records", Context.MODE_PRIVATE)
    private val database = object : SQLiteOpenHelper(context.applicationContext, (context as? AccountContext)?.databaseName("study_records.db") ?: "study_records.db", null, 1) {
        override fun onCreate(db: SQLiteDatabase) {
            db.execSQL("CREATE TABLE records (id INTEGER PRIMARY KEY, category TEXT NOT NULL, title TEXT NOT NULL, detail TEXT NOT NULL, value REAL NOT NULL)")
            db.execSQL("CREATE TABLE metadata (name TEXT PRIMARY KEY)")
        }
        override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
    }
    private val records = mutableStateListOf<Pair<String, StudyRecord>>()

    init {
        val db = database.writableDatabase
        val migrated = db.rawQuery("SELECT name FROM metadata WHERE name = 'migrated'", null).use { it.moveToFirst() }
        if (!migrated) {
            restore(preferences.getString("records", "[]") ?: "[]")
        } else {
            db.rawQuery("SELECT category, title, detail, value FROM records ORDER BY id", null).use { cursor ->
                while (cursor.moveToNext()) {
                    records.add(cursor.getString(0) to StudyRecord(cursor.getString(1), cursor.getString(2), cursor.getDouble(3)))
                }
            }
        }
    }

    fun close() = database.close()

    fun items(category: String): List<StudyRecord> = records.filter {
        it.first == category
    }.map { it.second }

    fun add(category: String, record: StudyRecord) {
        records.add(category to record)
        persist()
    }

    fun update(category: String, previous: StudyRecord, replacement: StudyRecord) {
        val index = records.indexOf(category to previous)
        if (index >= 0) {
            records[index] = category to replacement
            persist()
        }
    }

    fun remove(category: String, record: StudyRecord) {
        records.remove(category to record)
        persist()
    }

    fun export(): String {
        val array = JSONArray()
        records.forEach { (category, record) ->
            array.put(JSONObject().put("category", category).put("title", record.title)
                .put("detail", record.detail).put("value", record.value))
        }
        return array.toString(2)
    }

    /** Validates every record before replacing the existing collection. */
    fun restore(json: String) {
        val array = JSONArray(json)
        require(array.length() <= 10000)
        val restored = (0 until array.length()).map { index ->
            val item = array.getJSONObject(index)
            val category = item.getString("category")
            val title = item.getString("title")
            val detail = item.getString("detail")
            val value = item.getDouble("value")
            require(category in listOf("Grades", "Timetable", "Examinations", "Attendance", "Study history", "Goals", "Notes", "Study plan", "Reminders", "University week"))
            require(title.isNotBlank() && value.isFinite() && value >= 0)
            category to StudyRecord(title, detail, value)
        }
        records.clear()
        records.addAll(restored)
        persist()
    }

    private fun persist() {
        val db = database.writableDatabase
        db.beginTransaction()
        try {
            db.delete("records", null, null)
            records.forEach { (category, record) ->
                val values = ContentValues().apply {
                    put("category", category)
                    put("title", record.title)
                    put("detail", record.detail)
                    put("value", record.value)
                }
                db.insertOrThrow("records", null, values)
            }
            db.execSQL("INSERT OR IGNORE INTO metadata(name) VALUES ('migrated')")
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }
}
