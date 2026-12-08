<p align="center">
  <a href="https://media.repgem.com/firework-flourish-android/demo.mp4"><img src="https://media.repgem.com/firework-flourish-android/poster.jpg" width="240" alt="FireworkFlourish Android demo (click to play)" /></a>
</p>

<h1 align="center">FireworkFlourish</h1>

Fireworks for any Jetpack Compose UI - Continuous or one-shot, with built-in styles and palettes.

[![version](https://img.shields.io/badge/version-1.0.0-blue.svg)](#)
[![license](https://img.shields.io/badge/license-MIT-green.svg)](./LICENSE)
[![platform](https://img.shields.io/badge/platform-Android%207.0%2B%20(API%2024)-lightgrey.svg)](#installation)

* * *

## ✨ Features

- 🧩 **Wrap anything**: cards, banners, buttons, calendar cells or a whole screen
- 🎆 **Continuous or one-shot**: `FireworkFlourish(...)` runs while it is on screen, `Modifier.fireworkFlourish(trigger = …)` plays once per trigger
- 🎨 **13 presets and 9 palettes**: card, subtle, milestone, grand, tap, romance, neonPop, embers, sparkle, pastelBloom, newYear, like, frost
- 🔧 **Every knob is a parameter**: interval, particle count, spread, gravity, fade time, where bursts happen
- 🪶 **Stateless**: no stored particles. Each rocket and particle is computed from its index, so nothing is allocated between frames
- 🎯 **State-driven**: drive `active` from anything, idle layers stop their frame clock and cost nothing
- 🌓 **Dark and light surfaces**
- ♿ **Animations-off aware**: the one-shot plays a brief still fade instead, the continuous layer draws nothing
- 📱 **Works on Android 7.0+**: plain Compose `Canvas`, no shader or API-level split

* * *

## Installation

**JitPack**: add the repository, then the dependency (check the build page on
[jitpack.io](https://jitpack.io/#ismnoiet/firework-flourish-android) for the exact coordinates of each tag):

```kotlin
// settings.gradle.kts
dependencyResolutionManagement { repositories { maven("https://jitpack.io") } }

// app/build.gradle.kts
dependencies { implementation("com.github.ismnoiet.firework-flourish-android:fireworkflourish:1.0.0") }
```

**Local Maven**: `./gradlew :fireworkflourish:publishToMavenLocal`, add `mavenLocal()`, then
`implementation("com.github.ismnoiet:firework-flourish-android:1.0.0")`.

**As a module**: copy `fireworkflourish/` into your project and `include(":fireworkflourish")`.

### Requirements

| Platform | Minimum |
|---|---|
| Android | 7.0 (API 24) |
| Kotlin / Compose compiler | 1.9.22 / 1.5.10 |
| Jetpack Compose | BOM 2024.02.00 |

Sibling of [firework-flourish-ios](https://github.com/ismnoiet/repgem-catalog/tree/main/packages/ios/firework-flourish-ios), with the same names, parameter order and defaults.

* * *

## Quick start

Continuous fireworks inside a card (clip the box to the shape that should hold them):

```kotlin
import com.repgem.fireworkflourish.*

@Composable
fun BirthdayCard() {
    Box(
        Modifier
            .clip(RoundedCornerShape(28.dp))
            .background(Color.White.copy(alpha = 0.1f))
            .padding(24.dp),
    ) {
        Column {
            BasicText("Birthday · Found in Contacts", style = TextStyle(color = Color.White))
            BasicText("Today, Mar 13", style = TextStyle(color = Color.White, fontSize = 32.sp))
        }
        FireworkFlourish(FireworkStyle.card)
    }
}
```

One-shot celebration each time a value changes:

```kotlin
Card(
    Modifier
        .clip(RoundedCornerShape(28.dp))                 // clip BEFORE the modifier
        .fireworkFlourish(trigger = levelUps, duration = 2.0, style = FireworkStyle.milestone)
)
```

Continuous while a condition holds:

```kotlin
Row(Modifier.clip(RoundedCornerShape(16.dp)).fireworkFlourish(FireworkStyle.subtle, active = isBirthdayToday))
```

Fireworks add light, so they look best on a dark surface (see [Light surfaces](#light-surfaces) for light ones). In Compose, modifier order matters: put `.clip(...)` before `.fireworkFlourish(...)` to keep the effect inside a rounded shape.

* * *

### Light surfaces

The default look adds light, so it suits dark surfaces. On a light surface, switch to the light look: normal blending, deeper colors, no white glow.

```kotlin
CompositionLocalProvider(LocalFireworkLightBackground provides true) {
    Box(Modifier.clip(RoundedCornerShape(28.dp))) {
        CardContent()
        FireworkFlourish(FireworkStyle.card)
    }
}
```

## Props

`FireworkFlourish(...)` (layer), `Modifier.fireworkFlourish(style, active)` (continuous modifier) and `Modifier.fireworkFlourish(trigger, duration, style)` (one-shot modifier):

| Prop | Type | Default | Description |
|---|---|---|---|
| `style` | `FireworkStyle` | `FireworkStyle.card` | Preset or your own, see below |
| `active` | `Boolean` | `true` | Fades the layer in/out and stops the frame clock, so an idle layer costs nothing |
| `trigger` | `Any?` | n/a | One-shot only. Fireworks play each time it changes (not on first composition) |
| `duration` | `Double` | `2.0` | One-shot only. Seconds rockets keep launching; particles then fade out on their own |
| `modifier` | `Modifier` | `Modifier` | Layer only |

> Overloads: `fireworkFlourish(someValue)` is the one-shot form, `fireworkFlourish(FireworkStyle.x)` and `fireworkFlourish()` are the continuous form. Pass `trigger` by name if it could be confused with a style.

* * *

## Styles

A `FireworkStyle` is a plain data class. Use a preset, or build one:

```kotlin
FireworkStyle(interval = 0.2, particles = 90, maxRadius = 60.dp, palettes = FireworkPalette.gold)
```

| Field | Default | Description |
|---|---|---|
| `interval` | `0.30` | Seconds between rockets |
| `rocketTime` | `0.34` | Rise duration of the rocket trail |
| `flashTime` | `0.30` | Glow ball before the burst |
| `burstLife` | `2.8` | Seconds the particles take to fade out |
| `particles` | `64` | Particles per burst |
| `maxRadius` | `24.dp` | Burst spread |
| `gravity` | `5.dp` | Downward drift in dp/s². Negative makes particles rise |
| `showRockets` | `true` | Draw the thin rocket trail |
| `yRange` / `xRange` | `0.08..0.78` / `0.04..0.96` | Where bursts happen, as a fraction of height / width |
| `palettes` | `FireworkPalette.rainbow` | Color pairs; every burst picks one pair |

### Presets

| Preset | Look |
|---|---|
| `FireworkStyle.card` | Small bursts inside a card. The default |
| `.subtle` | Quiet and sparse, for banners and list rows |
| `.milestone` | Gold sparkle |
| `.grand` | Full-screen celebration |
| `.tap` | Tight burst for button taps |
| `.romance` | Pink bursts for anniversaries |
| `.neonPop` | Fast, saturated, for scoreboards and games |
| `.embers` | Embers rising instead of falling, no rockets |
| `.sparkle` | Tiny twinkles, great as a "today" marker |
| `.pastelBloom` | Wide, slow, pastel |
| `.newYear` | Big finale for countdowns |
| `.like` | Tiny burst centred on a button (use inside a ~150dp square) |
| `.frost` | Cold and calm |

`FireworkStyle.all` lists every preset with its name.

### Palettes

`FireworkPalette.rainbow`, `.gold`, `.success`, `.pink`, `.neon`, `.ice`, `.fire`, `.pastel`, `.mono`, or your own `List<Pair<Color, Color>>`:

```kotlin
FireworkStyle(palettes = listOf(Color.Cyan to Color(0xFF7FFFD4), Color.White to Color.Blue))
```

`FireworkPalette.all` lists every palette with its name.

* * *

## Accessibility

When animations are turned off in the system settings, nothing moves. The one-shot modifier plays a brief still fade (a frozen frame of bursts, about half a second) so the moment is still acknowledged; pass `reduceMotion = FireworkReduceMotion.None` to draw nothing. The continuous `FireworkFlourish(...)` layer draws nothing. Haptics are up to your app, so pair the celebration with feedback and text:

```kotlin
val haptics = LocalHapticFeedback.current
// on the event:
haptics.performHapticFeedback(HapticFeedbackType.LongPress)
```

* * *

## Example app

Open the project in Android Studio and use the Compose preview in `fireworkflourish-demo`, or show `FireworkFlourishExamples()` (`FireworkFlourishExamplesLight()` for the light theme) from an activity.

| Demo | Shows |
|---|---|
| Anniversary card | Continuous, romance palette |
| Scoreboard goal | Neon one-shot per goal |
| Achievement toast | Celebrates inside a capsule while it is on screen |
| New Year countdown | 3 → 0 then a full-stage finale |
| Calendar today sparkle | Quiet `sparkle` in a cell |
| Style lab | Every preset and palette with live sliders |

Source: [`Examples.kt`](./fireworkflourish-demo/src/main/java/com/repgem/fireworkflourish/demo/Examples.kt)

* * *

## How it works

Everything is drawn with one Compose `Canvas`, driven by the frame clock. Each rocket's position, color and every particle's angle, reach and twinkle come from a hash of its index, so no particle state is stored and the loop never repeats a fixed clip. A rocket is a thin trail, then a white glow ball, then particles that fly out fast, drift with gravity, twinkle and fade. Glows and dots use additive blending (`BlendMode.Plus`), which is why fireworks look best on dark surfaces. For light surfaces, `LocalFireworkLightBackground` switches to normal blending and deeper colors. Time is read while drawing, so only the draw phase runs each frame, not recomposition. A one-shot modifier starts a fresh seed each time, so two celebrations never look the same.

### Performance

Drawing is CPU-side `Canvas` work: roughly 500 to 800 dots per frame for the card-sized presets, several thousand for `grand` and `newYear`. That is fine for cards, banners, buttons and calendar cells; for a full-screen finale on low-end devices, lower `particles` or raise `interval`.

* * *

## ⭐ Support

If you find this useful, give this catalog a star.

## Contributing

Issues and PRs are welcome.

## License

MIT © [ismnoiet](https://github.com/ismnoiet)
