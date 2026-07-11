package com.palmettodentalstudio.smile.core.data.repository

import com.palmettodentalstudio.smile.core.data.remote.dto.StaffProfileDto
import com.palmettodentalstudio.smile.core.data.remote.safeApiCall
import com.palmettodentalstudio.smile.core.domain.repository.StaffAuthRepository
import com.palmettodentalstudio.smile.core.model.StaffRole
import com.palmettodentalstudio.smile.core.model.StaffSession
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Staff sign-in via Supabase Auth (email/password). Staff routes in the app
 * (staff/*) check [session] before rendering; the corresponding Postgres
 * RLS policies (see supabase/schema.sql) independently enforce the same
 * rule server-side, so a compromised client can't read patient leads.
 */
@Singleton
class StaffAuthRepositoryImpl @Inject constructor(
    private val supabaseClient: SupabaseClient,
) : StaffAuthRepository {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val _session = MutableStateFlow<StaffSession?>(null)
    override val session: StateFlow<StaffSession?> = _session.asStateFlow()

    override suspend fun login(email: String, password: String): Result<StaffSession> = safeApiCall {
        supabaseClient.auth.signInWith(Email) {
            this.email = email
            this.password = password
        }
        val userId = requireNotNull(supabaseClient.auth.currentUserOrNull()?.id) { "Sign-in did not return a user" }

        val profile = supabaseClient.postgrest.from("staff_profiles")
            .select { filter { eq("user_id", userId) } }
            .decodeSingleOrNull<StaffProfileDto>()
            ?: StaffProfileDto(userId = userId, displayName = email.substringBefore("@"), role = StaffRole.FRONT_DESK.name)

        val staffSession = StaffSession(
            userId = userId,
            displayName = profile.displayName,
            email = email,
            role = runCatching { StaffRole.valueOf(profile.role) }.getOrDefault(StaffRole.FRONT_DESK),
        )
        _session.value = staffSession
        staffSession
    }

    override suspend fun logout() {
        runCatching { supabaseClient.auth.signOut() }
        _session.value = null
    }

    override suspend fun restoreSession(): StaffSession? {
        val user = supabaseClient.auth.currentUserOrNull() ?: return null
        val profile = safeApiCall {
            supabaseClient.postgrest.from("staff_profiles")
                .select { filter { eq("user_id", user.id) } }
                .decodeSingleOrNull<StaffProfileDto>()
        }.getOrNull() ?: return null

        val restored = StaffSession(
            userId = user.id,
            displayName = profile.displayName,
            email = user.email.orEmpty(),
            role = runCatching { StaffRole.valueOf(profile.role) }.getOrDefault(StaffRole.FRONT_DESK),
        )
        _session.value = restored
        return restored
    }

    init {
        scope.launch { restoreSession() }
    }
}
