//
//  DemoSupport.kt
//  DropBannerDemo
//
//  Author: ismnoiet
//  Minimum supported: Android 7.0 (API 24)
//
//  Small helpers shared by the demo screens (plain Compose foundation, no Material needed).
//
package com.repgem.dropbanner.demo

import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/** Text in a given colour. */
@Composable
internal fun T(
    text: String, size: Float, color: Color, weight: FontWeight = FontWeight.Normal,
    mono: Boolean = false, modifier: Modifier = Modifier,
) = BasicText(
    text, modifier,
    style = TextStyle(color = color, fontSize = size.sp, fontWeight = weight, fontFamily = if (mono) FontFamily.Monospace else null),
)
