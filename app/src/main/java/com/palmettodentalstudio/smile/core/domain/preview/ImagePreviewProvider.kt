package com.palmettodentalstudio.smile.core.domain.preview

import com.palmettodentalstudio.smile.core.model.SmilePreviewInterest

/**
 * Provider-agnostic interface for generating a cosmetic smile-preview image.
 * The app must never be hard-coded to one image-generation vendor (product
 * spec section 14). Implementations call out to a specific server-side
 * function or third-party API and are selected at runtime by
 * [BuildConfig.IMAGE_PREVIEW_PROVIDER]; when that value is "none" (the
 * default) [NoOpImagePreviewProvider] is used and every request is simply
 * routed into the staff review queue instead — the app never fabricates a
 * "generated" result.
 */
interface ImagePreviewProvider {
    val providerId: String

    /** Returns null if no image could be produced (including when unconfigured); never a fake placeholder. */
    suspend fun generatePreview(
        sourcePhotoUrl: String,
        interests: Set<SmilePreviewInterest>,
    ): Result<String?>
}

class NoOpImagePreviewProvider @javax.inject.Inject constructor() : ImagePreviewProvider {
    override val providerId: String = "none"

    override suspend fun generatePreview(
        sourcePhotoUrl: String,
        interests: Set<SmilePreviewInterest>,
    ): Result<String?> = Result.success(null)
}
