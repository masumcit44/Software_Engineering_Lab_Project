package com.eu.agroleaf

import com.eu.agroleaf.data.Disease

// Decides which diseases become cards on the Disease List screen.
// The database already leaves out "not_rice" and "not_sure"; this is a second safety check so a
// bad row (no id, no name, a repeated id) can never produce an empty or duplicate card.
object DiseaseCards {

    private val MESSAGE_IDS = setOf("not_rice", "not_sure")

    fun visible(all: List<Disease>): List<Disease> =
        all.filter { it.id.isNotBlank() && it.id !in MESSAGE_IDS }
            .filter { it.nameBn.isNotBlank() || it.nameEn.isNotBlank() }
            .distinctBy { it.id }
}
