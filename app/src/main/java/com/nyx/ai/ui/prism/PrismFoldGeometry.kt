package com.nyx.ai.ui.prism

import kotlin.math.ceil
import kotlin.math.floor

internal data class PrismFold(val vertical: Boolean, val start: Int, val end: Int)

internal data class PrismContinuousPane(val offset: Int, val size: Int)

/**
 * Bounds arrive in window coordinates. Keep the entire interactive shell in one continuous
 * pane during a separating fold, rather than placing controls behind the hinge. Round the
 * obstruction outwards and make the side choice independent of left-to-right text flow.
 */
internal fun prismContinuousPane(extent: Int, origin: Float, fold: PrismFold): PrismContinuousPane? {
    if (extent <= 0 || !origin.isFinite() || fold.end < fold.start) return null
    if (fold.end - origin <= 0f || fold.start - origin >= extent) return null
    val before = floor(fold.start - origin).toInt().coerceIn(0, extent)
    val after = ceil(fold.end - origin).toInt().coerceIn(0, extent)
    if (before == 0 && after == extent) return null
    val remaining = extent - after
    return if (before >= remaining) PrismContinuousPane(0, before)
    else PrismContinuousPane(after, remaining)
}
