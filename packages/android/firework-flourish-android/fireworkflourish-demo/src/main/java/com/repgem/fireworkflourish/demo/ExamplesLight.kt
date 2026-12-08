//
//  ExamplesLight.kt
//  FireworkFlourishDemo
//
//  Author: ismnoiet
//  Minimum supported: Android 7.0 (API 24)
//
package com.repgem.fireworkflourish.demo

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview

/** Same demo, starting in the light theme: pastel stages with fireworks drawn for a light surface. */
@Composable
fun FireworkFlourishExamplesLight(modifier: Modifier = Modifier, onBack: (() -> Unit)? = null) =
    FireworkFlourishExamples(modifier = modifier, dark = false, onBack = onBack)

@Preview(widthDp = 390, heightDp = 844)
@Composable
private fun FireworkFlourishExamplesLightPreview() = FireworkFlourishExamplesLight()
