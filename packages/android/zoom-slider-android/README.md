<p align="center">
  <a href="https://media.repgem.com/zoom-slider-android/demo.mp4"><img src="https://media.repgem.com/zoom-slider-android/poster.jpg" width="240" alt="ZoomSlider Android demo (click to play)" /></a>
</p>

<h1 align="center">ZoomSlider</h1>

A Jetpack Compose slider for picking a number from a long range. Press the pill and it opens into a bubble that magnifies the ticks under your finger.

Sibling of [zoom-slider-ios](https://github.com/ismnoiet/zoom-slider-ios).

[![version](https://img.shields.io/badge/version-1.0.0-blue.svg)](#)
[![license](https://img.shields.io/badge/license-MIT-green.svg)](./LICENSE)
[![platform](https://img.shields.io/badge/platform-Android%207.0%2B%20(API%2024)-lightgrey.svg)](#installation)
[![PRs welcome](https://img.shields.io/badge/PRs-welcome-brightgreen.svg)](#contributing)

* * *

## ✨ Features

- 🔍 **Zoom bubble**: a small pill grows into a bubble with the full number while you press
- 📏 **Easy to be precise**: the ticks under your finger spread out, so each step is easy to land on
- 🎯 **Reaches both ends**: drag from the first tick to the last, even on the smallest and largest values
- 🧲 **Snaps to steps**: one tick per step, with a taller tick every few steps (`majorEvery`)
- 🌫️ **Press and release callback**: blur or dim the rest of your screen while the bubble is open
- 🎨 **Your colors**: dark and light presets, or `ZoomSliderStyle.accent(color)` for any color
- 🏷️ **Your labels**: show values your way (`8k`, `$1.5k`, `7h30`)
- ⏱️ **Tunable motion**: set how fast it opens, closes and follows your finger
- 📳 **Haptics**: a soft tap when the bubble opens and a tick on every step
- ♿ **Accessible**: works with TalkBack, and skips the animation when Remove animations is on

* * *

## Installation

**JitPack**: add the repository, then the dependency (check the build page on
[jitpack.io](https://jitpack.io/#ismnoiet/zoom-slider-android) for the exact coordinates of each tag):

```kotlin
// settings.gradle.kts
dependencyResolutionManagement { repositories { maven("https://jitpack.io") } }

// app/build.gradle.kts
dependencies { implementation("com.github.ismnoiet.zoom-slider-android:zoomslider:1.0.0") }
```

**Local Maven**: `./gradlew :zoomslider:publishToMavenLocal`, add `mavenLocal()`, then
`implementation("com.github.ismnoiet:zoom-slider-android:1.0.0")`.

**As a module**: copy `zoomslider/` into your project and `include(":zoomslider")`.

### Requirements

| Platform | Minimum |
|---|---|
| Android | 7.0 (API 24) |
| Kotlin / Compose compiler | 1.9.22 / 1.5.10 |
| Jetpack Compose | BOM 2024.02.00 |

* * *

## Quick start

```kotlin
import com.repgem.zoomslider.*

@Composable
fun StepGoal() {
    var steps by remember { mutableIntStateOf(8000) }

    ZoomSlider(
        value = steps,
        onValueChange = { steps = it },          // 2,000..16,000 in steps of 250
        modifier = Modifier.padding(horizontal = 26.dp),
    )
}
```

Other ranges and units:

```kotlin
ZoomSlider(volume, { volume = it }, bounds = 0..100, step = 1, majorEvery = 10, unit = "%")
ZoomSlider(
    budget, { budget = it }, bounds = 0..10_000, step = 250, unit = "/ month",
    compactLabel = { "$" + ZoomLabels.compact(it) },       // pill:   $1.5k
    fullLabel = { "$" + ZoomLabels.grouped(it) },          // bubble: $1,500
)
```

On a dark surface, or in your own color:

```kotlin
ZoomSlider(steps, { steps = it }, style = ZoomSliderStyle.paper)
ZoomSlider(steps, { steps = it }, style = ZoomSliderStyle.accent(Color(0xFF1FB86E)))
```

React to pressing, for example to blur everything else:

```kotlin
ZoomSlider(steps, { steps = it }, onEditingChanged = { editing -> blurTheRest = editing })
```

* * *

## Props

| Prop | Type | Default | Description |
|---|---|---|---|
| `value` | `Int` | n/a | The selected value |
| `onValueChange` | `(Int) -> Unit` | n/a | Called on every step while dragging, and for TalkBack changes |
| `modifier` | `Modifier` | `Modifier` | Applied to the slider; it fills the width you give it |
| `bounds` | `IntRange` | `2000..16000` | Smallest and largest value |
| `step` | `Int` | `250` | Values snap to multiples of this, one tick per step |
| `majorEvery` | `Int` | `4` | Every Nth tick is taller (1,000 steps here) |
| `unit` | `String` | `"steps"` | Small text next to the big number in the bubble; `""` for none |
| `style` | `ZoomSliderStyle` | `ZoomSliderStyle.ink` | Colors, see below |
| `timing` | `ZoomTiming` | `ZoomTiming()` | Spring timing |
| `haptics` | `Boolean` | `true` | Tap on press, tick on every step |
| `accessibilityName` | `String` | `"Value"` | TalkBack label |
| `compactLabel` | `(Int) -> String` | `ZoomLabels::compact` | Text in the idle pill |
| `fullLabel` | `(Int) -> String` | `ZoomLabels::grouped` | Big number in the bubble |
| `onEditingChanged` | `(Boolean) -> Unit` | no-op | `true` when a press starts, `false` when it ends |

> The slider is 100 dp tall. While you press, the bubble rises about 44 dp above the ruler and may hang 20 dp past either end of it, so leave some room around the slider.

`zoomSliderProgress(value, bounds, step)` returns a value's position as `0f..1f`, handy for driving something that follows the slider (a glow, a progress ring).

* * *

## Styles

| Style | Look |
|---|---|
| `ZoomSliderStyle.ink` | Near-black pill and ticks, white bubble, for light surfaces (default) |
| `ZoomSliderStyle.paper` | Near-white pill and ticks, graphite bubble, for dark surfaces |
| `ZoomSliderStyle.accent(color)` | A colored pill, ticks and bubble number |

Or build your own:

```kotlin
val brand = ZoomSliderStyle(
    pill = indigo, pillLabel = Color.White,
    bubble = Color.White, bubbleLabel = indigo, bubbleSecondary = Color.Gray,
    tickOn = indigo, tickOff = indigo.copy(alpha = 0.2f), tickOffZoomed = indigo.copy(alpha = 0.35f),
    shadow = indigo.copy(alpha = 0.3f),
)
```

* * *

## Labels

`ZoomLabels` has the two formatters the defaults use:

| Function | 8250 | 16000 | 750 |
|---|---|---|---|
| `ZoomLabels.compact` | `8.25k` | `16k` | `750` |
| `ZoomLabels.grouped` | `8,250` | `16,000` | `750` |

Pass any `(Int) -> String` for anything else; the same value is formatted twice, once for the pill and once for the bubble.

* * *

## Timing

```kotlin
ZoomSlider(v, { v = it }, timing = ZoomTiming(open = 0.6, close = 0.55, follow = 0.3))   // slow and soft
```

| `ZoomTiming` field | Default | Description |
|---|---|---|
| `open` | `0.34` | Seconds for the pill to open into the bubble |
| `close` | `0.32` | Seconds for the bubble to collapse and settle on a tick |
| `follow` | `0.14` | Seconds for the thumb and lens to catch up with your finger |

The open spring is slightly under-damped, so the bubble pops open with a little overshoot.

* * *

## How it behaves

- **Grabbing.** Press the pill anywhere and the value stays put; the thumb then follows your finger. Press empty ruler and the thumb jumps there.
- **Both ends.** Drag past either end and the value pins to the first or last tick.
- **Snapping.** The label changes on every step. The thumb moves smoothly while you drag and settles onto the nearest tick on release.
- **Driving it from code.** Change `value` and the pill glides there (not while a press is in charge).
- **Bounds.** Use bounds a multiple of `step` apart; a trailing partial step is unreachable.

> Inside a scrolling list, a vertical swipe that starts on the slider is taken by the slider. Leave some space around it.

* * *

## Example app

Open the project in Android Studio and use the Compose previews, or call `ZoomSliderExamples()` (dark) or `ZoomSliderExamplesLight()` from an activity.

| Demo | Shows |
|---|---|
| Daily step goal | The hero: the rest of the card blurs while you press, the tile glow follows the value |
| Other units | Volume, thermostat, sleep goal and budget with custom labels |
| Drive it from code | Preset chips that glide the slider |
| Your colors | `ZoomSliderStyle.accent(...)` in blue, green and orange |
| Heavy springs | Slower `ZoomTiming` |

Source: [`DemoSupport.kt`](./zoomslider-demo/src/main/java/com/repgem/zoomslider/demo/DemoSupport.kt), [`StepGoalCard.kt`](./zoomslider-demo/src/main/java/com/repgem/zoomslider/demo/StepGoalCard.kt), [`Examples.kt`](./zoomslider-demo/src/main/java/com/repgem/zoomslider/demo/Examples.kt), [`ExamplesLight.kt`](./zoomslider-demo/src/main/java/com/repgem/zoomslider/demo/ExamplesLight.kt)

* * *

## How it works

The ruler and the pill are drawn in one `Canvas`. Each tick is mapped through a small fisheye function: inside the lens ticks spread apart by up to 1.75× at your finger and ease back to normal spacing at the lens edge, so ticks outside it never move. Ticks inside the lens also grow taller and thicker, and the ones after the value brighten.

The pill and the bubble are the same rounded rectangle at two sizes. Two `Animatable`s drive everything: `z` (0 = pill, 1 = bubble) controls size, corner radius, fill, shadow and which label shows, and the position along the ruler follows your finger on its own spring. Both are read only in the draw and layer phases, so a drag never recomposes the slider. The ruler is drawn on top of the bubble so the magnified ticks sit inside it.

The geometry and value math lives in `ZoomMath.kt`, free of Compose state, and is unit-tested. All lengths are in dp, so the slider looks the same on every density, and the numbers are the same as in the iOS package.

* * *

## Tests

```sh
./gradlew :zoomslider:testDebugUnitTest
```

The pure math (snapping, positions, the lens, grabbing, labels) is covered in [`ZoomMathTest.kt`](./zoomslider/src/test/java/com/repgem/zoomslider/ZoomMathTest.kt).

* * *

## 💡 Inspiration

Inspired by the great work of: [@kshvbgde on X](https://x.com/kshvbgde/status/2121127151902871946). This is an independent implementation.

* * *

## ⭐ Support

If you find this useful, give this catalog a star.

## Contributing

Issues and PRs are welcome.

## License

MIT © [ismnoiet](https://github.com/ismnoiet)
