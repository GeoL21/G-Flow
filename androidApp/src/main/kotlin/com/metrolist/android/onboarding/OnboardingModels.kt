/*
 * Copyright (C) 2026 Metrolist Project & MetroSpot Contributors
 * Modificado por DarwinSin en 2026 para Elegant
 * Modified by DarwinSin — see NOTICE and CHANGELOG.md
 * Licencia: GPL-3.0
 */

package com.metrolist.android.onboarding

import androidx.compose.ui.graphics.vector.ImageVector

internal enum class OnboardingDestination {
    HOME,
    LOGIN,
    BACKUP_RESTORE,
}

internal data class OnboardingAccount(
    val service: String,
    val displayName: String,
    val imageUrl: String?,
    val fallbackIcon: ImageVector,
    val fetchGoogleImage: Boolean = false,
    val fetchLastFmImage: Boolean = false,
)
