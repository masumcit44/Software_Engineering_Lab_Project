package com.eu.agroleaf.data

// Plain data objects (one per table in the E-R diagram, proposal section 4).

// One line of text in English and Bangla (a symptom or a solution tip)
data class BilingualText(val en: String, val bn: String)

// DISEASE + its SYMPTOM rows + its SOLUTION rows
data class Disease(
    val id: String,            // disease_id, e.g. "blast" (same id the AI model uses)
    val nameEn: String,
    val nameBn: String,
    val aboutEn: String,
    val aboutBn: String,
    val severity: String,      // "none", "low", "medium", "high" (from diseases.json)
    val callExpertBn: String,  // when to call an expert (Bangla)
    val symptoms: List<BilingualText> = emptyList(),
    val causes: List<BilingualText> = emptyList(),      // SOLUTION rows with solution_type = "cause"
    val prevention: List<BilingualText> = emptyList()   // SOLUTION rows with solution_type = "prevention"
)

// SCAN_RESULT (one saved scan) + the disease name, for the history screens
data class ScanResult(
    val scanId: Long,
    val diseaseId: String,
    val diseaseNameBn: String,
    val diseaseNameEn: String,
    val imagePath: String,
    val confidence: Float,     // 0.0 - 1.0
    val scanDate: String,      // "2026-12-19"
    val scanTime: String       // "14:05"
)
