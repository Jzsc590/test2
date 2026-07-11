package com.palmettodentalstudio.smile.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.palmettodentalstudio.smile.core.database.entity.PhotoUploadEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PhotoUploadDao {

    @Upsert
    suspend fun upsert(entity: PhotoUploadEntity)

    @Query("SELECT * FROM photo_uploads WHERE draftId = :draftId")
    fun observeForDraft(draftId: String): Flow<List<PhotoUploadEntity>>

    @Query("SELECT * FROM photo_uploads WHERE id = :id")
    suspend fun getById(id: String): PhotoUploadEntity?

    @Query("SELECT * FROM photo_uploads WHERE state IN ('QUEUED', 'FAILED')")
    suspend fun getPendingUploads(): List<PhotoUploadEntity>

    @Query("DELETE FROM photo_uploads WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM photo_uploads WHERE draftId = :draftId")
    suspend fun deleteForDraft(draftId: String)
}
