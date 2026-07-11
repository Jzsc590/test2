package com.palmettodentalstudio.smile.core.ui.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.net.toUri

/** Opens the system dialer pre-filled with [phoneNumber]; the patient places the call (no CALL_PHONE permission needed). */
fun Context.launchDialer(phoneNumber: String) {
    startActivity(Intent(Intent.ACTION_DIAL, "tel:$phoneNumber".toUri()))
}

fun Context.launchDirections(mapsQuery: String) {
    val uri = "geo:0,0?q=${Uri.encode(mapsQuery)}".toUri()
    startActivity(Intent(Intent.ACTION_VIEW, uri))
}

fun Context.launchEmail(email: String, subject: String? = null) {
    val intent = Intent(Intent.ACTION_SENDTO, "mailto:$email".toUri()).apply {
        subject?.let { putExtra(Intent.EXTRA_SUBJECT, it) }
    }
    startActivity(intent)
}

fun Context.launchUrl(url: String) {
    startActivity(Intent(Intent.ACTION_VIEW, url.toUri()))
}
