package com.palmettodentalstudio.smile.feature.assessment.photos

import android.Manifest
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Error
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.palmettodentalstudio.smile.R
import com.palmettodentalstudio.smile.core.model.PhotoSlotType
import com.palmettodentalstudio.smile.core.model.PhotoUploadState
import com.palmettodentalstudio.smile.core.ui.components.ConsentCheckboxRow
import com.palmettodentalstudio.smile.core.ui.components.DisclaimerCard
import com.palmettodentalstudio.smile.core.ui.components.SecondaryButton
import com.palmettodentalstudio.smile.core.ui.components.SectionHeader
import com.palmettodentalstudio.smile.core.ui.components.TextLinkButton
import com.palmettodentalstudio.smile.core.ui.labels.labelRes
import com.palmettodentalstudio.smile.feature.assessment.AssessmentStepScaffold
import com.palmettodentalstudio.smile.feature.assessment.AssessmentViewModel
import com.palmettodentalstudio.smile.feature.assessment.PhotoError

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun PhotosScreen(
    viewModel: AssessmentViewModel,
    onBack: () -> Unit,
    onContinue: () -> Unit,
    onSaveAndExit: () -> Unit,
    onOpenPrivacyNotice: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val draft = uiState.safeDraft

    var capturingSlot by remember { mutableStateOf<PhotoSlotType?>(null) }
    val cameraPermissionState = rememberPermissionState(Manifest.permission.CAMERA)

    if (capturingSlot != null) {
        val slot = capturingSlot!!
        CameraCaptureOverlay(
            onCaptured = { uri ->
                viewModel.processAndAddPhoto(slot, uri)
                capturingSlot = null
            },
            onDismiss = { capturingSlot = null },
        )
        return
    }

    AssessmentStepScaffold(
        stepIndex = 4,
        stepLabel = stringResource(R.string.assessment_step_label_photos),
        onBack = onBack,
        onContinue = onContinue,
        onSaveAndExit = onSaveAndExit,
    ) {
        SectionHeader(
            title = stringResource(R.string.assessment_photos_title),
            subtitle = stringResource(R.string.assessment_photos_subtitle),
        )

        uiState.photoError?.let { error ->
            DisclaimerCard(
                text = stringResource(
                    when (error) {
                        PhotoError.UNSUPPORTED_TYPE -> R.string.photo_unsupported_type
                        PhotoError.TOO_LARGE -> R.string.photo_file_too_large
                        PhotoError.UNKNOWN -> R.string.error_generic
                    },
                ),
                modifier = Modifier.padding(bottom = 12.dp),
            )
        }

        PhotoSlotType.entries.forEach { slot ->
            val photo = draft.photos.firstOrNull { it.slotType == slot }
            val uploadRecord = uiState.photoUploads.firstOrNull { it.slotType == slot }

            PhotoSlotCard(
                slot = slot,
                localUri = photo?.localUri,
                uploadState = uploadRecord?.state,
                onTakePhoto = {
                    if (cameraPermissionState.status.isGranted) {
                        capturingSlot = slot
                    } else {
                        cameraPermissionState.launchPermissionRequest()
                    }
                },
                onPhotoPicked = { uri -> viewModel.processAndAddPhoto(slot, uri) },
                onDelete = { viewModel.removePhoto(slot) },
            )
            Spacer(Modifier.height(12.dp))
        }

        Spacer(Modifier.height(8.dp))
        DisclaimerCard(text = stringResource(R.string.photo_notice))
        Spacer(Modifier.height(12.dp))
        ConsentCheckboxRow(
            checked = draft.photoConsentGiven,
            onCheckedChange = { viewModel.setPhotoConsent(it) },
            label = stringResource(R.string.photo_consent_checkbox),
        )
        TextLinkButton(text = stringResource(R.string.photo_privacy_link), onClick = onOpenPrivacyNotice)
    }
}

@Composable
private fun PhotoSlotCard(
    slot: PhotoSlotType,
    localUri: String?,
    uploadState: String?,
    onTakePhoto: () -> Unit,
    onPhotoPicked: (Uri) -> Unit,
    onDelete: () -> Unit,
) {
    val pickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri -> uri?.let(onPhotoPicked) }

    Card(shape = RoundedCornerShape(16.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(stringResource(slot.labelRes()), style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(8.dp))

            if (localUri != null) {
                Box {
                    AsyncImage(
                        model = localUri,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                            .clip(RoundedCornerShape(12.dp)),
                    )
                    UploadStatusBadge(uploadState, modifier = Modifier.align(Alignment.TopEnd).padding(8.dp))
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SecondaryButton(
                        text = stringResource(R.string.action_replace_photo),
                        onClick = onTakePhoto,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Filled.Delete, contentDescription = stringResource(R.string.action_delete_photo))
                    }
                }
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SecondaryButton(
                        text = stringResource(R.string.action_take_photo),
                        onClick = onTakePhoto,
                        modifier = Modifier.weight(1f),
                    )
                    SecondaryButton(
                        text = stringResource(R.string.action_choose_photo),
                        onClick = {
                            pickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                            )
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun UploadStatusBadge(uploadState: String?, modifier: Modifier = Modifier) {
    val icon = when (uploadState) {
        PhotoUploadState.UPLOADED.name -> Icons.Filled.CheckCircle
        PhotoUploadState.FAILED.name -> Icons.Filled.Error
        else -> null
    }
    Box(modifier = modifier) {
        when {
            uploadState == PhotoUploadState.UPLOADING.name || uploadState == PhotoUploadState.QUEUED.name ->
                CircularProgressIndicator(modifier = Modifier.size(20.dp))
            icon != null -> Icon(
                icon,
                contentDescription = null,
                tint = if (uploadState == PhotoUploadState.UPLOADED.name) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.error
                },
            )
        }
    }
}
