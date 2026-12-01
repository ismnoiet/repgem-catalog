//
//  Examples.kt
//  ZoomSliderDemo
//
//  Author: ismnoiet
//  Minimum supported: Android 7.0 (API 24)
//
//  Dark-theme demos. Open the project in Android Studio and use the Compose preview
//  (or call `ZoomSliderExamples()` from an activity; pass `onBack` to show a back chevron). Add demos by appending a
//  `DemoSection` in `ExampleStack` (DemoSupport.kt).
//
package com.repgem.zoomslider.demo

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview

/** The showcase screen. Pass [onBack] to show a back chevron before the title. */
@Composable
fun ZoomSliderExamples(modifier: Modifier = Modifier, dark: Boolean = true, onBack: (() -> Unit)? = null) {
    val theme = DemoTheme(dark)
    DemoScreen(
        title = "ZoomSlider",
        background = theme.page,
        titleColor = theme.ink,
        modifier = modifier,
        onBack = onBack,
    ) {
        ExampleStack(theme)
    }
}

@Preview(widthDp = 390, heightDp = 844)
@Composable
private fun ZoomSliderExamplesPreview() {
    ZoomSliderExamples()
}
