package com.eu.agroleaf.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import org.json.JSONArray

// The local SQLite database (proposal section 4: E-R diagram).
// Tables: disease, symptom, solution, scan_result.
// The disease, symptom and solution tables are filled once from assets/diseases.json
// when the database is first created. The user cannot change them.
class AgroDatabase private constructor(private val context: Context) :
    SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {

    companion object {
        const val DB_NAME = "agroleaf.db"
        const val DB_VERSION = 1

        // ids in diseases.json that are messages, not diseases: not stored in the disease table
        val NOT_DISEASES = setOf("not_rice", "not_sure")

        @Volatile private var instance: AgroDatabase? = null

        // One shared database object for the whole app
        fun get(context: Context): AgroDatabase {
            return instance ?: synchronized(this) {
                instance ?: AgroDatabase(context.applicationContext).also { instance = it }
            }
        }
    }

    override fun onConfigure(db: SQLiteDatabase) {
        db.setForeignKeyConstraintsEnabled(true)   // make the FK rules real
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE disease (
                disease_id     TEXT PRIMARY KEY,
                name_en        TEXT NOT NULL,
                name_bn        TEXT NOT NULL,
                about_en       TEXT,
                about_bn       TEXT,
                severity       TEXT,
                call_expert_bn TEXT
            )""")
        db.execSQL("""
            CREATE TABLE symptom (
                symptom_id  INTEGER PRIMARY KEY AUTOINCREMENT,
                disease_id  TEXT NOT NULL REFERENCES disease(disease_id),
                symptom_en  TEXT,
                symptom_bn  TEXT
            )""")
        db.execSQL("""
            CREATE TABLE solution (
                solution_id   INTEGER PRIMARY KEY AUTOINCREMENT,
                disease_id    TEXT NOT NULL REFERENCES disease(disease_id),
                solution_type TEXT NOT NULL,
                solution_en   TEXT,
                solution_bn   TEXT
            )""")
        db.execSQL("""
            CREATE TABLE scan_result (
                scan_id          INTEGER PRIMARY KEY AUTOINCREMENT,
                disease_id       TEXT NOT NULL REFERENCES disease(disease_id),
                image_path       TEXT NOT NULL,
                confidence_score REAL NOT NULL,
                scan_date        TEXT NOT NULL,
                scan_time        TEXT NOT NULL
            )""")
        seedDiseases(db)
    }

    // Version 1 only. If a new version changes the tables, drop and rebuild them here.
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS scan_result")
        db.execSQL("DROP TABLE IF EXISTS solution")
        db.execSQL("DROP TABLE IF EXISTS symptom")
        db.execSQL("DROP TABLE IF EXISTS disease")
        onCreate(db)
    }

    // Copy diseases.json into the disease, symptom and solution tables
    private fun seedDiseases(db: SQLiteDatabase) {
        val json = context.assets.open("diseases.json").bufferedReader(Charsets.UTF_8).use { it.readText() }
        val all = JSONArray(json)
        for (i in 0 until all.length()) {
            val item = all.getJSONObject(i)
            val id = item.getString("id")
            if (id in NOT_DISEASES) continue

            val name = item.getJSONObject("name")
            val summary = item.optJSONObject("summary")
            val expert = item.optJSONObject("whenToCallExpert")
            db.insertOrThrow("disease", null, ContentValues().apply {
                put("disease_id", id)
                put("name_en", name.getString("en"))
                put("name_bn", name.getString("bn"))
                put("about_en", summary?.optString("en") ?: "")
                put("about_bn", summary?.optString("bn") ?: "")
                put("severity", item.optString("severity", ""))
                put("call_expert_bn", expert?.optString("bn") ?: "")
            })

            val symptoms = item.optJSONArray("symptoms") ?: JSONArray()
            for (s in 0 until symptoms.length()) {
                val t = symptoms.getJSONObject(s)
                db.insertOrThrow("symptom", null, ContentValues().apply {
                    put("disease_id", id)
                    put("symptom_en", t.optString("en"))
                    put("symptom_bn", t.optString("bn"))
                })
            }
            insertSolutions(db, id, "cause", item.optJSONArray("causes"))
            insertSolutions(db, id, "prevention", item.optJSONArray("prevention"))
        }
    }

    private fun insertSolutions(db: SQLiteDatabase, diseaseId: String, type: String, list: JSONArray?) {
        if (list == null) return
        for (s in 0 until list.length()) {
            val t = list.getJSONObject(s)
            db.insertOrThrow("solution", null, ContentValues().apply {
                put("disease_id", diseaseId)
                put("solution_type", type)
                put("solution_en", t.optString("en"))
                put("solution_bn", t.optString("bn"))
            })
        }
    }
}
