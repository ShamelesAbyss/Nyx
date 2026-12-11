package com.nyx.ai.ui.prism

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Constraints
import androidx.window.layout.FoldingFeature
import androidx.window.layout.WindowInfoTracker
import kotlinx.coroutines.flow.collect

private tailrec fun Context.findPrismActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> if (baseContext !== this) baseContext.findPrismActivity() else null
    else -> null
}

@Composable
internal fun rememberPrismFold(): PrismFold? {
    val context = LocalContext.current
    val activity = remember(context) { context.findPrismActivity() }
    val fold by produceState<PrismFold?>(initialValue = null, activity) {
        val host = activity ?: return@produceState
        WindowInfoTracker.getOrCreate(host).windowLayoutInfo(host).collect { info ->
            value = info.displayFeatures.filterIsInstance<FoldingFeature>()
                .firstOrNull { it.isSeparating }?.let { feature ->
                    val vertical = feature.orientation == FoldingFeature.Orientation.VERTICAL
                    val bounds = feature.bounds
                    PrismFold(vertical, if (vertical) bounds.left else bounds.top,
                        if (vertical) bounds.right else bounds.bottom)
                }
        }
    }
    return fold
}

/** Keep a single composition and saved navigation state when posture or IME changes. */
@Composable
internal fun PrismFoldViewport(fold: PrismFold?, content: @Composable () -> Unit) {
    var windowOrigin by remember { mutableStateOf<Offset?>(null) }
    Box(Modifier.fillMaxSize().background(PrismObsidian)
        .onGloballyPositioned { windowOrigin = it.positionInWindow() }) {
        Box(Modifier.layout { measurable, constraints ->
            val origin = windowOrigin
            val pane = if (fold == null || origin == null || !constraints.hasBoundedWidth ||
                !constraints.hasBoundedHeight) null else prismContinuousPane(
                if (fold.vertical) constraints.maxWidth else constraints.maxHeight,
                if (fold.vertical) origin.x else origin.y,
                fold
            )
            if (pane == null || fold == null) {
                val child = measurable.measure(constraints)
                layout(child.width, child.height) { child.place(0, 0) }
            } else {
                val width = constraints.maxWidth
                val height = constraints.maxHeight
                val child = measurable.measure(
                    if (fold.vertical) Constraints.fixed(pane.size, height)
                    else Constraints.fixed(width, pane.size)
                )
                layout(width, height) {
                    child.place(if (fold.vertical) pane.offset else 0,
                        if (fold.vertical) 0 else pane.offset)
                }
            }
        }) { content() }
    }
}
