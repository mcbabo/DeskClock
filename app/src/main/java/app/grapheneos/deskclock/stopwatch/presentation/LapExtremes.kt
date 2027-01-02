/*
 * Copyright 2027 mcbabo
 * SPDX-License-Identifier: Apache-2.0
 */

package app.grapheneos.deskclock.stopwatch.presentation

import app.grapheneos.deskclock.stopwatch.data.Lap

internal data class LapExtremes(
    val fastestSplitMillis: Long?,
    val slowestSplitMillis: Long?,
    val shouldHighlight: Boolean
) {
    fun isFastest(lap: Lap): Boolean =
        shouldHighlight && fastestSplitMillis == lap.splitMillis

    fun isSlowest(lap: Lap): Boolean =
        shouldHighlight && slowestSplitMillis == lap.splitMillis
}

internal fun calculateLapExtremes(laps: List<Lap>): LapExtremes = LapExtremes(
    fastestSplitMillis = laps.minOfOrNull { it.splitMillis },
    slowestSplitMillis = laps.maxOfOrNull { it.splitMillis },
    shouldHighlight = laps.size > 1
)
