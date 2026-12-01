//
//  ExamplesLight.kt
//  ZoomSliderDemo
//
//  Author: ismnoiet
//  Minimum supported: Android 7.0 (API 24)
//
//  Light-theme demos, same layout as the dark ones. Open the project in Android Studio and use
//  the Compose preview (or call `ZoomSliderExamplesLight()` from an activity).
//
package com.repgem.zoomslider.demo

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview

/** The light showcase screen. Pass [onBack] to show a back chevron before the title. */
@Composable
fun ZoomSliderExamplesLight(modifier: Modifier = Modifier, onBack: (() -> Unit)? = null) =
    ZoomSliderExamples(modifier = modifier, dark = false, onBack = onBack)

@Preview(widthDp = 390, heightDp = 844)
@Composable
private fun ZoomSliderExamplesLightPreview() {
    ZoomSliderExamplesLight()
}
