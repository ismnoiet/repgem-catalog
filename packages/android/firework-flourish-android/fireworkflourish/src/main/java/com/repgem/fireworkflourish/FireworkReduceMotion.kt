//
//  FireworkReduceMotion.kt
//  FireworkFlourish
//
//  Author: ismnoiet
//  Minimum supported: Android 7.0 (API 24)
//
package com.repgem.fireworkflourish

/** What a one-shot celebration does when animations are turned off. Same cases as the iOS `FireworkReduceMotion`. */
enum class FireworkReduceMotion {
    /**
     * A brief still frame of bursts that fades in and out (about half a second). No rockets, drift or
     * twinkle. The default, so the moment is still acknowledged.
     */
    Fade,

    /** Draw nothing. */
    None,
}
