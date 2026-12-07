//
//  ExamplesLight.kt
//  DropBannerDemo
//
//  Author: ismnoiet
//  Minimum supported: Android 7.0 (API 24)
//
//
package com.repgem.dropbanner.demo

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview

/** Same demo, in the light theme: a pale screen with dark text. */
@Composable
fun DropBannerExamplesLight(modifier: Modifier = Modifier, onBack: (() -> Unit)? = null) =
    DropBannerExamples(modifier = modifier, dark = false, onBack = onBack)

@Preview(widthDp = 390, heightDp = 844)
@Composable
private fun DropBannerExamplesLightPreview() = DropBannerExamplesLight()
