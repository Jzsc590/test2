package com.palmettodentalstudio.smile.core.work

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.palmettodentalstudio.smile.core.domain.repository.PhotoRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

/**
 * Uploads one queued smile-assessment photo to Supabase Storage in the
 * background, retrying with WorkManager's backoff policy when offline or on
 * transient failure (product spec section 13: "Show upload progress",
 * "Allow retry"). Enqueued by [PhotoRepository] as soon as a photo is added
 * to an assessment step, so uploads keep progressing even if the patient
 * moves on to later steps or backgrounds the app.
 */
@HiltWorker
class PhotoUploadWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val photoRepository: PhotoRepository,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val uploadId = inputData.getString(KEY_UPLOAD_ID) ?: return Result.failure()

        val outcome = photoRepository.uploadPendingPhoto(uploadId)
        return if (outcome.isSuccess) {
            Result.success()
        } else if (runAttemptCount < MAX_ATTEMPTS) {
            Result.retry()
        } else {
            Result.failure()
        }
    }

    companion object {
        const val KEY_UPLOAD_ID = "upload_id"
        const val MAX_ATTEMPTS = 5

        fun uniqueWorkName(uploadId: String) = "photo_upload_$uploadId"
    }
}
