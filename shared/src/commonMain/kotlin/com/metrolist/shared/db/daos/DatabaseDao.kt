/*
 * Copyright (C) 2026 Metrolist Project & MetroSpot Contributors
 * Modificado por DarwinSin en 2026 para Elegant
 * Modified by DarwinSin — see NOTICE and CHANGELOG.md
 * Licencia: GPL-3.0
 */

package com.metrolist.shared.db.daos

import androidx.room3.Dao
import androidx.room3.RoomWarnings

@Dao
@Suppress(RoomWarnings.QUERY_MISMATCH)
interface DatabaseDao :
    SongDao,
    PlaylistDao,
    HistoryDao,
    CacheDao
