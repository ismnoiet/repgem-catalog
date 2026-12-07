//
//  DropBannerContent.kt
//
//  Author: ismnoiet
//  Minimum supported: Android 7.0 (API 24)
//
//  The standard banner layout: icon, title, optional badge, message lines and one button. It is drawn with
//  the banner's content colour, so it reads well on any background you choose.
//  Use it as it is, or inside your own content.
//
package com.repgem.dropbanner

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * The standard layout. [icon] is a glyph or emoji; pass [iconContent] for any composable instead
 * (a custom image, an avatar). [accent] colours a glyph icon (default: the content colour).
 */
@Composable
fun DropBannerContent(
    title: String,
    banner: DropBannerContext,
    modifier: Modifier = Modifier,
    message: String? = null,
    icon: String? = null,
    badge: String? = null,
    action: DropBannerAction? = null,
    iconContent: (@Composable () -> Unit)? = null,
    accent: Color? = null,
) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        if (iconContent != null) {
            iconContent()
        } else if (icon != null) {
            Box(Modifier.width(36.dp), contentAlignment = Alignment.Center) {
                BasicText(icon, style = TextStyle(color = accent ?: banner.contentColor, fontSize = 30.sp))
            }
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                BasicText(title, style = TextStyle(color = banner.contentColor, fontSize = 14.sp, fontWeight = FontWeight.SemiBold))
                if (!badge.isNullOrEmpty()) {
                    Box(Modifier.clip(CircleShape).background(banner.chip).padding(horizontal = 5.dp, vertical = 2.dp)) {
                        BasicText(badge, style = TextStyle(color = banner.secondary, fontSize = 8.sp, fontWeight = FontWeight.Bold))
                    }
                }
            }
            message?.split("\n")?.filter { it.isNotEmpty() }?.forEach { line ->
                BasicText(line, style = TextStyle(color = banner.secondary, fontSize = 12.sp))
            }
            if (action != null) {
                DropBannerPill(action.title, banner, Modifier.padding(top = 6.dp)) {
                    action.handler()
                    if (action.dismisses) banner.dismiss()
                }
            }
        }
    }
}

/** The small rounded button used inside banners. Handy in your own content too. */
@Composable
fun DropBannerPill(title: String, banner: DropBannerContext, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier
            .height(26.dp)
            .clip(CircleShape)
            .background(banner.chip)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        BasicText(title, style = TextStyle(color = banner.contentColor, fontSize = 12.sp, fontWeight = FontWeight.SemiBold))
    }
}
