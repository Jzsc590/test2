package com.palmettodentalstudio.smile.core.data.repository

import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.palmettodentalstudio.smile.core.data.remote.safeApiCall
import com.palmettodentalstudio.smile.core.database.dao.PhotoUploadDao
import com.palmettodentalstudio.smile.core.database.entity.PhotoUploadEntity
import com.palmettodentalstudio.smile.core.domain.repository.PhotoRepository
import com.palmettodentalstudio.smile.core.domain.repository.PhotoUploadRecord
import com.palmettodentalstudio.smile.core.model.PhotoSlotType
import com.palmettodentalstudio.smile.core.model.PhotoUploadState
import com.palmettodentalstudio.smile.core.work.PhotoUploadWorker
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.io.File
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.time.Duration.Companion.days

private const val SMILE_PHOTOS_BUCKET = "smile-photos"

@Singleton
class PhotoRepositoryImpl @Inject constructor(
    private val dao: PhotoUploadDao,
    private val supabaseClient: SupabaseClient,
    private val workManager: WorkManager,
) : PhotoRepository {

    override fun observeUploadsForDraft(draftId: String): Flow<List<PhotoUploadRecord>> =
        dao.observeForDraft(draftId).map { list -> list.map { it.toRecord() } }

    override suspend fun queuePhotoForUpload(draftId: String, slotType: PhotoSlotType, localUri: String) {
        val id = uploadId(draftId, slotType)
        dao.upsert(
            PhotoUploadEntity(
                id = id,
                draftId = draftId,
                slotType = slotType.name,
                localUri = localUri,
                remoteUrl = null,
                state = PhotoUploadState.QUEUED.name,
                attemptCount = 0,
                lastErrorMessage = null,
                updatedAtMillis = System.currentTimeMillis(),
            ),
        )
        enqueueUpload(id)
    }

    override suspend fun removePhoto(draftId: String, slotType: PhotoSlotType) {
        val id = uploadId(draftId, slotType)
        workManager.cancelUniqueWork(PhotoUploadWorker.uniqueWorkName(id))
        dao.deleteById(id)
    }

    override suspend fun uploadPendingPhoto(uploadId: String): Result<Unit> {
        val entity = findById(uploadId) ?: return Result.success(Unit)
        markUploading(entity)

        val result = safeApiCall {
            val file = File(entity.localUri.removePrefix("file://"))
            val remotePath = "${entity.draftId}/${entity.slotType.lowercase()}.jpg"
            supabaseClient.storage.from(SMILE_PHOTOS_BUCKET).upload(remotePath, file.readBytes()) {
                upsert = true
            }
            supabaseClient.storage.from(SMILE_PHOTOS_BUCKET).createSignedUrl(remotePath, 7.days)
        }

        result.fold(
            onSuccess = { signedUrl ->
                dao.upsert(
                    entity.copy(
                        remoteUrl = signedUrl,
                        state = PhotoUploadState.UPLOADED.name,
                        lastErrorMessage = null,
                        updatedAtMillis = System.currentTimeMillis(),
                    ),
                )
            },
            onFailure = { error ->
                dao.upsert(
                    entity.copy(
                        state = PhotoUploadState.FAILED.name,
                        attemptCount = entity.attemptCount + 1,
                        lastErrorMessage = error.message,
                        updatedAtMillis = System.currentTimeMillis(),
                    ),
                )
            },
        )

        return result.map { }
    }

    override suspend fun getPendingUploadIds(): List<String> = dao.getPendingUploads().map { it.id }

    private suspend fun markUploading(entity: PhotoUploadEntity) {
        dao.upsert(entity.copy(state = PhotoUploadState.UPLOADING.name, updatedAtMillis = System.currentTimeMillis()))
    }

    private suspend fun findById(id: String): PhotoUploadEntity? = dao.getById(id)

    private fun enqueueUpload(uploadId: String) {
        val request = OneTimeWorkRequestBuilder<PhotoUploadWorker>()
            .setInputData(workDataOf(PhotoUploadWorker.KEY_UPLOAD_ID to uploadId))
            .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
            .build()
        workManager.enqueueUniqueWork(PhotoUploadWorker.uniqueWorkName(uploadId), ExistingWorkPolicy.REPLACE, request)
    }

    private fun uploadId(draftId: String, slotType: PhotoSlotType): String = "${draftId}_${slotType.name}"

    private fun PhotoUploadEntity.toRecord() = PhotoUploadRecord(
        id = id,
        draftId = draftId,
        slotType = runCatching { PhotoSlotType.valueOf(slotType) }.getOrDefault(PhotoSlotType.FULL_SMILE),
        localUri = localUri,
        remoteUrl = remoteUrl,
        state = state,
        attemptCount = attemptCount,
    )
}
