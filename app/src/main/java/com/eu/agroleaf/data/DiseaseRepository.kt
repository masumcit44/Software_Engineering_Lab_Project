package com.eu.agroleaf.data

import android.content.Context
import android.database.Cursor

// Reads disease information from the database (features F4, F7, F8, F9, F12).
class DiseaseRepository(context: Context) {

    private val db = AgroDatabase.get(context)

    // All supported diseases for the Disease Information list (healthy last)
    fun getAll(): List<Disease> {
        val list = mutableListOf<Disease>()
        db.readableDatabase.rawQuery(
            "SELECT * FROM disease ORDER BY CASE disease_id WHEN 'healthy' THEN 1 ELSE 0 END, rowid", null
        ).use { c ->
            while (c.moveToNext()) list.add(readDisease(c))
        }
        return list
    }

    // One disease with its symptoms, causes and prevention tips; null if the id is unknown
    fun getById(id: String): Disease? {
        val base = db.readableDatabase.rawQuery(
            "SELECT * FROM disease WHERE disease_id = ?", arrayOf(id)
        ).use { c -> if (c.moveToFirst()) readDisease(c) else null } ?: return null

        return base.copy(
            symptoms = texts("SELECT symptom_en, symptom_bn FROM symptom WHERE disease_id = ? ORDER BY symptom_id", id),
            causes = texts("SELECT solution_en, solution_bn FROM solution WHERE disease_id = ? AND solution_type = 'cause' ORDER BY solution_id", id),
            prevention = texts("SELECT solution_en, solution_bn FROM solution WHERE disease_id = ? AND solution_type = 'prevention' ORDER BY solution_id", id)
        )
    }

    private fun texts(sql: String, id: String): List<BilingualText> {
        val list = mutableListOf<BilingualText>()
        db.readableDatabase.rawQuery(sql, arrayOf(id)).use { c ->
            while (c.moveToNext()) list.add(BilingualText(c.getString(0) ?: "", c.getString(1) ?: ""))
        }
        return list
    }

    private fun readDisease(c: Cursor) = Disease(
        id = c.getString(c.getColumnIndexOrThrow("disease_id")),
        nameEn = c.getString(c.getColumnIndexOrThrow("name_en")),
        nameBn = c.getString(c.getColumnIndexOrThrow("name_bn")),
        aboutEn = c.getString(c.getColumnIndexOrThrow("about_en")) ?: "",
        aboutBn = c.getString(c.getColumnIndexOrThrow("about_bn")) ?: "",
        severity = c.getString(c.getColumnIndexOrThrow("severity")) ?: "",
        callExpertBn = c.getString(c.getColumnIndexOrThrow("call_expert_bn")) ?: ""
    )
}
