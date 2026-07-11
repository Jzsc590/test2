package com.palmettodentalstudio.smile.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * One row per photo slot queued for background upload by
 * [com.palmettodentalstudio.smile.core.work.PhotoUploadWorker]. Separate
 * from the draft's JSON snapshot so WorkManager can efficiently query only
 * "what still needs to go out" without deserializing whole drafts.
 */
@Entity(tableName = "photo_uploads")
data class PhotoUploadEntity(
    @PrimaryKey val id: String,
    val draftId: String,
    val slotType: String,
    val localUri: String,
    val remoteUrl: String?,
    val state: String,
    val attemptCount: Int,
    val lastErrorMessage: String?,
    val updatedAtMillis: Long,
)
