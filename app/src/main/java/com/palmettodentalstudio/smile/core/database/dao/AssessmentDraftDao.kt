package com.palmettodentalstudio.smile.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.palmettodentalstudio.smile.core.database.entity.AssessmentDraftEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AssessmentDraftDao {

    @Upsert
    suspend fun upsert(draft: AssessmentDraftEntity)

    @Query("SELECT * FROM assessment_drafts WHERE id = :id")
    fun observe(id: String): Flow<AssessmentDraftEntity?>

    @Query("SELECT * FROM assessment_drafts WHERE id = :id")
    suspend fun getById(id: String): AssessmentDraftEntity?

    @Query("SELECT * FROM assessment_drafts WHERE submittedAtMillis IS NULL ORDER BY updatedAtMillis DESC LIMIT 1")
    fun observeMostRecentUnsubmitted(): Flow<AssessmentDraftEntity?>

    @Query("DELETE FROM assessment_drafts WHERE id = :id")
    suspend fun deleteById(id: String)
}
