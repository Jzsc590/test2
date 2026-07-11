package com.palmettodentalstudio.smile.core.di

import android.content.Context
import androidx.room.Room
import com.palmettodentalstudio.smile.core.database.AppDatabase
import com.palmettodentalstudio.smile.core.database.dao.AssessmentDraftDao
import com.palmettodentalstudio.smile.core.database.dao.PhotoUploadDao
import com.palmettodentalstudio.smile.core.security.DatabasePassphraseProvider
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import net.sqlcipher.database.SupportFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(
        @ApplicationContext context: Context,
        passphraseProvider: DatabasePassphraseProvider,
    ): AppDatabase {
        val passphrase = passphraseProvider.getOrCreatePassphrase()
        val supportFactory = SupportFactory(
            net.sqlcipher.database.SQLiteDatabase.getBytes(passphrase),
        )
        return Room.databaseBuilder(context, AppDatabase::class.java, AppDatabase.DATABASE_NAME)
            .openHelperFactory(supportFactory)
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    fun provideAssessmentDraftDao(db: AppDatabase): AssessmentDraftDao = db.assessmentDraftDao()

    @Provides
    fun providePhotoUploadDao(db: AppDatabase): PhotoUploadDao = db.photoUploadDao()
}
