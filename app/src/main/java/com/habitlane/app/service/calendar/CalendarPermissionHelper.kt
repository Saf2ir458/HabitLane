package com.habitlane.app.service.calendar

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat

/**
 * Compose helper that manages requesting `android.permission.READ_CALENDAR`.
 * If permission is already granted, it directly invokes [onPermissionResult] with `true`.
 * Otherwise, it launches the system permission dialog and reports the outcome.
 */
@Composable
fun rememberCalendarPermissionLauncher(
    onPermissionResult: (isGranted: Boolean) -> Unit
): () -> Unit {
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        onPermissionResult(isGranted)
    }

    return remember(launcher, context) {
        {
            val currentStatus = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.READ_CALENDAR
            )
            if (currentStatus == PackageManager.PERMISSION_GRANTED) {
                onPermissionResult(true)
            } else {
                launcher.launch(Manifest.permission.READ_CALENDAR)
            }
        }
    }
}
