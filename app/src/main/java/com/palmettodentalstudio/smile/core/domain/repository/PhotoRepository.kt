package com.palmettodentalstudio.smile.core.domain.repository

import com.palmettodentalstudio.smile.core.model.PhotoSlotType
import kotlinx.coroutines.flow.Flow

data class PhotoUploadRecord(
    val id: String,
    val draftId: String,
    val slotType: PhotoSlotType,
    val localUri: String,
    val remoteUrl: String?,
    val state: String,
    val attemptCount: Int,
)

interface PhotoRepository {
    fun observeUploadsForDraft(draftId: String): Flow<List<PhotoUploadRecord>>

    /** Persists the (already compressed/EXIF-stripped) local file and enqueues a background upload. */
    suspend fun queuePhotoForUpload(draftId: String, slotType: PhotoSlotType, localUri: String)

    suspend fun removePhoto(draftId: String, slotType: PhotoSlotType)

    /** Called by PhotoUploadWorker: performs the actual Supabase Storage upload for one queued photo. */
    suspend fun uploadPendingPhoto(uploadId: String): Result<Unit>

    suspend fun getPendingUploadIds(): List<String>
}
