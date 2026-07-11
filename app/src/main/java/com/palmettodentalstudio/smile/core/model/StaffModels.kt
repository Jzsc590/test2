package com.palmettodentalstudio.smile.core.model

enum class StaffRole { ADMIN, FRONT_DESK, CLINICAL }

data class StaffSession(
    val userId: String,
    val displayName: String,
    val email: String,
    val role: StaffRole,
)

data class StaffTask(
    val id: String,
    val title: String,
    val relatedLeadId: String?,
    val isComplete: Boolean,
    val dueAtMillis: Long?,
)
