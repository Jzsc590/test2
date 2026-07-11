package com.palmettodentalstudio.smile.core.domain.repository

import com.palmettodentalstudio.smile.core.model.StaffSession
import com.palmettodentalstudio.smile.core.model.StaffTask
import kotlinx.coroutines.flow.StateFlow

interface StaffAuthRepository {
    val session: StateFlow<StaffSession?>
    suspend fun login(email: String, password: String): Result<StaffSession>
    suspend fun logout()
    suspend fun restoreSession(): StaffSession?
}

interface StaffTaskRepository {
    suspend fun getTasks(): Result<List<StaffTask>>
    suspend fun setTaskComplete(id: String, complete: Boolean): Result<Unit>
}
