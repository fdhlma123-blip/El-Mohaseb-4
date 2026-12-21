package com.example.ui.util

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class WidthClass { Compact, Medium, Expanded }

/** Screen size buckets (same breakpoints as Material window size classes): <600dp, 600-839dp, >=840dp. */
data class AppWindow(
  val widthDp: Int,
  val heightDp: Int,
  val widthClass: WidthClass,
  val isLandscape: Boolean
) {
  val isCompact: Boolean get() = widthClass == WidthClass.Compact
  val isWide: Boolean get() = widthClass != WidthClass.Compact
  val isExpanded: Boolean get() = widthClass == WidthClass.Expanded

  /** Widest the app content may grow before it is centred with side margins. */
  val maxContentWidth: Dp
    get() = when (widthClass) {
      WidthClass.Compact -> Dp.Unspecified
      WidthClass.Medium -> 840.dp
      WidthClass.Expanded -> 1200.dp
    }
}

val LocalAppWindow = compositionLocalOf { AppWindow(400, 800, WidthClass.Compact, false) }

@Composable
fun rememberAppWindow(): AppWindow {
  val config = LocalConfiguration.current
  val width = config.screenWidthDp
  val height = config.screenHeightDp
  val widthClass = when {
    width < 600 -> WidthClass.Compact
    width < 840 -> WidthClass.Medium
    else -> WidthClass.Expanded
  }
  return AppWindow(width, height, widthClass, width > height)
}

/**
 * Dialog body that scrolls when the dialog is taller than the screen (small phones, landscape, large font).
 * Do not nest another vertically scrolling container or a LazyColumn inside it.
 */
@Composable
fun ScrollableDialogBody(content: @Composable ColumnScope.() -> Unit) {
  val maxHeight = (LocalConfiguration.current.screenHeightDp * 0.6f).dp
  Column(
    modifier = Modifier.heightIn(max = maxHeight).verticalScroll(rememberScrollState()),
    content = content
  )
}
