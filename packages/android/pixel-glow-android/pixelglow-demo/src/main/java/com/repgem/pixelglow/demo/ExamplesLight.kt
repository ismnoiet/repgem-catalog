//
//  ExamplesLight.kt
//  PixelGlowDemo
//
//  Author: ismnoiet
//  Minimum supported: Android 7.0 (API 24)
//
package com.repgem.pixelglow.demo

import androidx.compose.runtime.Composable

/** Same demo, starting in the light theme: a white page with the glow drawn as a neutral sheen with blue, green and red edges and dots. */
@Composable
fun PixelGlowExamplesLight(onBack: (() -> Unit)? = null) = PixelGlowExamples(dark = false, onBack = onBack)
