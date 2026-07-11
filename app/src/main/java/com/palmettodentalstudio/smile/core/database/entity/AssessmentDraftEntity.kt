package com.palmettodentalstudio.smile.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * The full [com.palmettodentalstudio.smile.core.model.AssessmentDraft] is
 * stored as a JSON blob ([payloadJson], see AssessmentDraftJson) rather than
 * spread across dozens of columns — the draft shape evolves with the
 * multi-step wizard and nothing outside this feature ever needs to query
 * into individual answers at the SQL level. [currentStep], [updatedAtMillis]
 * and [submittedAtMillis] are promoted to real columns because the
 * "resume most recent draft" and "save and exit" flows query on them.
 */
@Entity(tableName = "assessment_drafts")
data class AssessmentDraftEntity(
    @PrimaryKey val id: String,
    val currentStep: Int,
    val payloadJson: String,
    val createdAtMillis: Long,
    val updatedAtMillis: Long,
    val submittedAtMillis: Long?,
)
