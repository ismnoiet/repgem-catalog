<p align="center">
  <a href="https://media.repgem.com/pixel-glow-android/demo.mp4"><img src="https://media.repgem.com/pixel-glow-android/poster.jpg" width="240" alt="PixelGlow Android demo (click to play)" /></a>
</p>

<h1 align="center">PixelGlow</h1>

A soft light that sweeps across any Jetpack Compose shape over a fine dot grid. Use it for loading and "thinking" states, then let the result develop through it.

[![version](https://img.shields.io/badge/version-1.0.0-blue.svg)](#)
[![license](https://img.shields.io/badge/license-MIT-green.svg)](./LICENSE)
[![platform](https://img.shields.io/badge/platform-Android%207.0%2B%20(API%2024)-lightgrey.svg)](#installation)

* * *

## ✨ Features

- 🔷 **Any shape**: rounded rectangle, circle, capsule, squircle, or your own Compose `Shape`
- ⚡ **One GPU pass**: the light and the dots are drawn by a small AGSL shader. No blur layers, no image assets
- 🧩 **Three drop-in modifiers**: `pixelGlowBackground`, `pixelGlowLoading` and `pixelGlowReveal`
- 🪄 **A seamless hand-off**: the result develops along the glow's own diagonal and the light is used up behind it, so there is no empty frame and no hard cut
- 🎛️ **Speed, dot amount and a frozen moment** as parameters
- ☀️ **Light and dark**: follows the theme, and the glow becomes a soft neutral sheen with blue, green and red edges on light surfaces
- 🎨 **Your colour**: one `colors` parameter matches the glow to your accent
- ♿ **Calm when asked**: holds a still frame when animations are off or Battery Saver is on, and stays out of TalkBack

* * *

## Installation

**JitPack**: add the repository, then the dependency (check the build page on
[jitpack.io](https://jitpack.io/#ismnoiet/pixel-glow-android) for the exact coordinates of each tag):

```kotlin
// settings.gradle.kts
dependencyResolutionManagement { repositories { maven("https://jitpack.io") } }

// app/build.gradle.kts
dependencies { implementation("com.github.ismnoiet.pixel-glow-android:pixelglow:1.0.0") }
```

**Local Maven**: `./gradlew :pixelglow:publishToMavenLocal`, add `mavenLocal()`, then
`implementation("com.github.ismnoiet:pixel-glow-android:1.0.0")`.

**As a module**: copy `pixelglow/` into your project and `include(":pixelglow")`.

### Requirements

| Platform | Minimum |
|---|---|
| Android | 7.0 (API 24) to build and run. The glow is drawn on Android 13 (API 33) and newer |
| Kotlin / Compose compiler | 1.9.22 / 1.5.10 |
| Jetpack Compose | BOM 2024.02.00 |

On Android 12 and older the glow draws nothing and your layout is unaffected. Check `isPixelGlowSupported` if you want a fallback. `pixelGlowReveal` blurs on Android 12 (API 31) and up, and older versions still get the fade and scale.

Sibling of [pixel-glow-ios](https://github.com/ismnoiet/repgem-catalog/tree/main/packages/ios/pixel-glow-ios), with the same names, parameter order and defaults.

* * *

## Quick start

```kotlin
import com.repgem.pixelglow.*

// As a composable: it fills the size you give it
PixelGlow(Modifier.size(120.dp), shape = PixelGlowShape.Circle)

// Behind your own content
Text(
    "Continue",
    modifier = Modifier
        .pixelGlowBackground(PixelGlowShape.Capsule)
        .padding(horizontal = 44.dp, vertical = 18.dp),
)

// While something is loading
Box(Modifier.pixelGlowLoading(isGenerating, PixelGlowShape.RoundedRect(0.19f)))
```

* * *

## Props

`PixelGlow` (the composable) and `Modifier.pixelGlowBackground(...)` share these:

| Prop | Type | Default | Description |
|---|---|---|---|
| `shape` | `PixelGlowShape` | `Tile` | The outline to fill, see Shapes below |
| `speed` | `Float` | `1f` | Playback speed. 1 is one loop in about 5 seconds |
| `dotAmount` | `Float` | `1f` | 0 is smooth light, 1 is the full dot grid |
| `colors` | `PixelGlowColors` | `PixelGlowColors.Default` | Glow colour on dark and on light surfaces: `PixelGlowColors(dark = Color.Cyan, light = Color(0xFF3F51B5))` or `PixelGlowColors.tint(Color.Magenta)`. The default is white on dark and a light neutral sheen on light |
| `playback` | `PixelGlowPlayback` | `Automatic` | `Automatic` holds a calm still frame when animations are off or Battery Saver is on; `Always` and `Still` force it either way |
| `loadingLabel` | `String` | `"Loading"` | `pixelGlowLoading` only. The state description TalkBack reads while it is loading |
| `frozenTime` | `Float?` | `null` | Shows one still moment of the loop, in seconds |
| `darkTheme` | `Boolean?` | `null` | Which theme to draw for. Null follows `LocalPixelGlowDarkTheme`, then the system theme |

The shape fills the size you give it. The soft edge of the glow spills a little past it.

* * *

## Shapes

| Shape | Notes |
|---|---|
| `PixelGlowShape.Tile` | A softly rounded square (the default) |
| `PixelGlowShape.RoundedRect(corner)` | `corner` is a fraction of the shorter half side: 0 is square, 1 is a capsule |
| `PixelGlowShape.Circle` | A circle, or an ellipse in a frame that is not square |
| `PixelGlowShape.Capsule` | Pill buttons and chips |
| `PixelGlowShape.Squircle` | App-icon style |
| `PixelGlowShape.Custom(shape)` | Any Compose `Shape`. It is clipped to the frame, so the soft edge does not spill |

* * *

## Loading, then reveal

While the work runs, `pixelGlowLoading` sweeps the glow over the view. When it finishes, turn the loading flag off and the revealed flag on at the same moment. The result appears as a coarse dot grid that sharpens into the real pixels along the glow's diagonal, and the glow is used up behind it:

```kotlin
@Composable
fun GeneratedImage() {
    var generating by remember { mutableStateOf(false) }
    var image by remember { mutableStateOf<ImageBitmap?>(null) }
    var revealed by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Box(
        Modifier
            .size(300.dp)
            .clip(RoundedCornerShape(28.dp))
            .pixelGlowLoading(generating),
    ) {
        image?.let { Image(it, null, Modifier.fillMaxSize().pixelGlowReveal(revealed)) }
    }

    fun generate() = scope.launch {
        generating = true
        image = makeImage()
        generating = false     // the glow hands off along the front...
        revealed = true        // ...while the result develops through it
    }
}
```

| Modifier | Description |
|---|---|
| `pixelGlowLoading(isActive, shape, dotAmount, ...)` | Sweeps the glow over a view while `true`. Match `shape` to the view's own shape |
| `pixelGlowReveal(revealed, maxBlur)` | Develops content when `true`. `maxBlur` sets how coarse the dots start |

* * *

## Accessibility

- **Animations off and Battery Saver:** with either on, the glow does not sweep. It shows one calm still frame of the dot grid, `pixelGlowLoading` fades it out, and `pixelGlowReveal` shows the result straight away. Pass `PixelGlowPlayback.Always` to keep it moving, or `Still` to always hold still.
- **TalkBack:** the glow is decorative and skipped. While `pixelGlowLoading` is active, the view gets `loadingLabel` (default "Loading") as its state description.

* * *

## Example app

Open the project in Android Studio and use the Compose preview in `pixelglow-demo`, or show `PixelGlowExamples()` (`PixelGlowExamplesLight()` for the light theme) from an activity.

| Demo | Shows |
|---|---|
| Classic | The softly rounded tile, the default look |
| Rewrite text | A card shimmers while its text changes |
| Generate image | The glow runs, then the new image develops through it |
| Playground | Shape, size, dots, speed, colour and motion controls, with code you can copy |

Source: [`Examples.kt`](./pixelglow-demo/src/main/java/com/repgem/pixelglow/demo/Examples.kt)

* * *

## How it works

The glow is one AGSL `RuntimeShader` drawn behind your content. It paints up to three soft light sweeps over a dot grid with a fixed spacing, so the dots look the same at any size. `pixelGlowReveal` looks at the content through a dot grid whose spacing shrinks down to one pixel along a diagonal front. `pixelGlowLoading` hides the glow with the same front, a little behind it.

### Performance

- One shader pass per glow. There are no blur layers and no images to load.
- Nothing is stored between frames: the picture for a moment in time is computed from that time alone.
- `pixelGlowLoading` removes the glow as soon as the hand-off ends, so an idle view costs nothing.

* * *

## Inspiration

The neon glow look is inspired by [@GeminiApp](https://x.com/GeminiApp) on X. The code is original.

## ⭐ Support

If you find this useful, give this catalog a star.

## Contributing

Issues and PRs are welcome.

## License

MIT © [ismnoiet](https://github.com/ismnoiet)
