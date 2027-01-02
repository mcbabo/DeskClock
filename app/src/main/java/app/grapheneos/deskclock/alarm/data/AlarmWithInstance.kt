/*
 * Copyright 2027 mcbabo
 * SPDX-License-Identifier: Apache-2.0
 */

package app.grapheneos.deskclock.alarm.data

import androidx.room.Embedded
import androidx.room.Relation

data class AlarmWithInstance(
    @Embedded
    val alarm: AlarmEntity,

    @Relation(
        parentColumn = "id",
        entityColumn = "alarmId"
    )
    val instance: AlarmInstance?
)
