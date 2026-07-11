package com.palmettodentalstudio.smile.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.palmettodentalstudio.smile.core.database.dao.AssessmentDraftDao
import com.palmettodentalstudio.smile.core.database.dao.PhotoUploadDao
import com.palmettodentalstudio.smile.core.database.entity.AssessmentDraftEntity
import com.palmettodentalstudio.smile.core.database.entity.PhotoUploadEntity

@Database(
    entities = [AssessmentDraftEntity::class, PhotoUploadEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun assessmentDraftDao(): AssessmentDraftDao
    abstract fun photoUploadDao(): PhotoUploadDao

    companion object {
        const val DATABASE_NAME = "palmetto_smile_studio.db"
    }
}
