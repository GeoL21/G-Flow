/*
 * Copyright (C) 2026 Metrolist Project & MetroSpot Contributors
 * Modificado por DarwinSin en 2026 para Elegant
 * Modified by DarwinSin — see NOTICE and CHANGELOG.md
 * Licencia: GPL-3.0
 */

package com.metrolist.shared.auth

import com.metrolist.innertubex.models.response.AccountsListResponse
import com.metrolist.shared.ui.sanitizeDataSyncId

fun AccountsListResponse.Account.selectionDataSyncId(currentDataSyncId: String): String? =
    currentDataSyncId
        .takeIf { isSelected }
        ?.let(::sanitizeDataSyncId)
        ?.takeIf(String::isNotBlank)
        ?: dataSyncId?.let(::sanitizeDataSyncId)?.takeIf(String::isNotBlank)
        ?: pageId?.takeIf(String::isNotBlank)

enum class AccountDiscoveryAction {
    SELECT_ACCOUNT,
    BROWSE_ACCOUNTS,
    COMPLETE_LOGIN,
}

fun accountDiscoveryAction(
    accountCount: Int,
    isSwitchingChannel: Boolean,
): AccountDiscoveryAction =
    when {
        accountCount > 1 -> AccountDiscoveryAction.SELECT_ACCOUNT
        isSwitchingChannel -> AccountDiscoveryAction.BROWSE_ACCOUNTS
        else -> AccountDiscoveryAction.COMPLETE_LOGIN
    }
