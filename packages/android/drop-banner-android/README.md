<p align="center">
  <a href="https://media.repgem.com/drop-banner-android/demo.mp4"><img src="https://media.repgem.com/drop-banner-android/poster.jpg" width="240" alt="DropBanner Android demo (click to play)" /></a>
</p>

<h1 align="center">DropBanner</h1>

A fluid banner that slides down from the top of the screen. It can push your screen down to make room, or glide over it as a floating card.

[![version](https://img.shields.io/badge/version-1.0.0-blue.svg)](#)
[![license](https://img.shields.io/badge/license-MIT-green.svg)](./LICENSE)
[![platform](https://img.shields.io/badge/platform-Android%207.0%2B%20(API%2024)-lightgrey.svg)](#installation)
[![PRs welcome](https://img.shields.io/badge/PRs-welcome-brightgreen.svg)](#contributing)

* * *

## ✨ Features

- 📌 **Pinned or floating**: full width behind the status bar with the screen sliding down, or a rounded card over the screen
- 🧩 **Any content**: a standard icon, title and message layout, or any composable you build
- 👆 **Dismiss your way**: swipe up, tap the X, wait for a timer, or call `dismiss()` from inside the banner
- 🔁 **Swap in place**: show a different banner while one is open and the old one leaves first
- 🌗 **Light and dark theme**: with no colours given, a banner is white with black ink, or charcoal with white ink in a dark theme. A soft shadow and a hairline edge keep every banner readable
- 📳 **Haptics**: pick one for the arrival, or none (the default)
- ♿ **Remove animations**: nothing slides or scales. The banner fades in place, the screen makes room at once, and a swipe up only closes it
- 📱 **Works on Android 7.0+**: Compose foundation only, no Material needed

* * *

## Installation

**JitPack**: add the repository and the dependency (check
[jitpack.io](https://jitpack.io/#ismnoiet/drop-banner-android) for the exact coordinates of each tag):

```kotlin
// settings.gradle.kts
dependencyResolutionManagement { repositories { maven("https://jitpack.io") } }

// app/build.gradle.kts
dependencies { implementation("com.github.ismnoiet.drop-banner-android:dropbanner:1.0.0") }
```

**Local Maven**: `./gradlew :dropbanner:publishToMavenLocal`, add `mavenLocal()`, then
`implementation("com.github.ismnoiet:drop-banner-android:1.0.0")`.

### Requirements

| | Minimum |
|---|---|
| Android | 7.0 (API 24) |
| Kotlin | 1.9 |
| Compose | BOM 2024.02 (foundation and ui) |

Sibling of [drop-banner-ios](https://github.com/ismnoiet/drop-banner-ios).

* * *

## Quick start

```kotlin
import com.repgem.dropbanner.*

@Composable
fun Root() {
    val banner = rememberDropBannerState()

    DropBannerHost(banner) {
        HomeScreen(onOffline = {
            banner.show(
                DropBannerItem(
                    "Connection lost",
                    message = "Check your connection.",
                    icon = "📡",
                    action = DropBannerAction("Retry") { reload() },
                    placement = DropBannerPlacement.Floating,
                    background = SolidColor(Color(0xFFDB2B40)),
                    contentColor = Color.White,
                )
            )
        })
    }
}
```

`show` shows a banner, `dismiss` hides it, and `show` with another item swaps. Closing it from the banner (X, swipe, timer, a button) clears it for you. Put `DropBannerHost` at the root of your screen so the banner can reach the top edge, and, for the banner to sit behind the status bar, either draw edge to edge yourself or leave `behindStatusBar` on (the default) and the host does it from the first pinned banner until it leaves the screen.

* * *

## Props

`DropBannerHost(state, modifier, adjustsStatusBar, behindStatusBar, darkTheme, content)`:

| Prop | Type | Default | Description |
|---|---|---|---|
| `state` | `DropBannerState` | n/a | From `rememberDropBannerState()`. Call `show(item)` and `dismiss()` on it |
| `modifier` | `Modifier` | `Modifier` | Applied to the host, which fills the space it is given |
| `adjustsStatusBar` | `Boolean` | `true` | Keeps the status bar readable on a pinned banner: dark icons on a light banner, light icons on a dark one. They go back when the banner leaves |
| `darkTheme` | `Boolean` | system | Which theme the default look (no colours given) follows. Pass your app's own if it has a theme switch |
| `behindStatusBar` | `Boolean` | `true` | Lets a pinned banner sit behind the status bar, as on iOS. If your app does not draw edge to edge, the host turns that on the first time a pinned banner shows and puts it back when the host leaves the screen (switching it back after every banner would make the screen jump). Your content should then use the window insets. Apps that already draw edge to edge are left alone |
| `content` | `@Composable` | n/a | Your screen. A pinned banner pushes it down |

### The standard banner

`DropBannerItem(title, message, icon, badge, action, accent, placement, background, contentColor, autoDismiss, isDismissible, isRounded, haptic, onDismiss)`:

| Prop | Type | Default | Description |
|---|---|---|---|
| `title` | `String` | n/a | The headline |
| `message` | `String?` | `null` | Under the title. Use `\n` for more lines |
| `icon` | `String?` | `null` | A glyph or emoji before the text |
| `badge` | `String?` | `null` | A small tag next to the title, such as a country code |
| `action` | `DropBannerAction?` | `null` | One button: `DropBannerAction("Retry") { }`. It closes the banner unless you pass `dismisses = false` |
| `placement` | `Pinned` / `Floating` | `Pinned` | Full width and pushes the screen, or a card over it |
| `accent` | `Color?` | `null` | The icon's colour. `null` uses the content colour |
| `background` | `Brush?` | `null` | What the banner is painted with: `SolidColor(...)` or a gradient. `null` is white (charcoal in a dark theme) |
| `contentColor` | `Color?` | `null` | The colour of text and icons on the background (see below). `null` is black (white in a dark theme) |
| `autoDismiss` | `Duration?` | `null` | Time before it closes by itself, such as `6.seconds` |
| `isDismissible` | `Boolean` | `true` | Shows the X and allows swiping up |
| `isRounded` | `Boolean` | `true` | Rounded corners. Turn it off for square edges |
| `haptic` | `DropBannerHaptic` | `None` | `None`, `Light`, `Success`, `Warning`, `Error` |
| `onDismiss` | `(() -> Unit)?` | `null` | Called when the user or the timer closes it, not when you call `state.dismiss()` yourself |

### Any content you like

Skip the title and message form and give the banner your own composable. The lambda gets a `DropBannerContext` with the banner's `contentColor` and a `dismiss()` action:

```kotlin
banner.show(
    DropBannerItem(background = SolidColor(Color(0xFF1E2A4A)), contentColor = Color.White) { b ->
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            BasicText("Uploading photo…", style = TextStyle(color = b.contentColor))
            BasicText("Cancel", Modifier.clickable { b.dismiss() }, style = TextStyle(color = b.contentColor))
        }
    }
)
```

`DropBannerItem(placement, background, contentColor, autoDismiss, isDismissible, isRounded, haptic, onDismiss) { banner -> … }`. The standard layout is also available on its own as `DropBannerContent` (with `iconContent` for any composable icon), and `DropBannerPill` is the small rounded button.

### Colours

A banner is only a container. It has no colour presets: you decide what it looks like.

- **`background`** is any `Brush`: `SolidColor(Color(0xFF3F51B5))` or a gradient such as `Brush.linearGradient(...)`. Leave it out for white (charcoal in a dark theme).
- **`contentColor`** is the colour of what you draw on it. Use a light colour on a dark or saturated background and a dark one on a pale background. A pinned banner uses it to keep the status bar icons readable. Leave it out for black (white in a dark theme).
- **In your own content**, draw text with `banner.contentColor` and `banner.secondary`, and soft fills with `banner.chip`, instead of fixed white or black. They follow the content colour, so the same composable works on any background.
- **One look for each theme**: choose the background and content colour when you build the item, using your own theme state. The host's `darkTheme` only decides the default look. `DemoTones.kt` in the example app has a few ready looks (white, mint, red, amber that turns charcoal in a dark theme) to copy.

* * *

## Accessibility

The banner is a live region, so TalkBack announces it when it appears. The close button is labelled "Dismiss", and the TalkBack dismiss action closes the banner. With **Remove animations** on, nothing slides or scales: the banner appears in its resting place with a 0.2 s fade, a pinned banner makes room for the screen at once instead of pushing it down, and swiping up no longer drags the banner but still closes it when you release.

* * *

## Example app

Open the project in Android Studio, then open the preview of `DropBannerExamples` in `dropbanner-demo`, or show `DropBannerExamples()` from an app (`DropBannerExamplesLight()` for the light theme).

| Example | Placement | Shows |
|---|---|---|
| Region, Success, Error | pinned | Icon, title, message and a button, the screen slides down |
| Choice | pinned | Two buttons side by side under a question |
| Undo | pinned | One line and one word, no close button, short timer |
| Reconnect | pinned | A thin status strip with a spinner and a retry button |

Source: [`dropbanner-demo/src/main/java/com/repgem/dropbanner/demo/Demos.kt`](./dropbanner-demo/src/main/java/com/repgem/dropbanner/demo/Demos.kt)

* * *

## How it works

One number, `progress`, runs from 0 (hidden above the screen) to 1 (fully shown), and everything you see follows it.

- **Opening**: the banner slides down from above the screen. A pinned banner also pushes your screen down by its height, taking that much off the status bar inset your screen would add, so a Scaffold or a top bar simply ends up under it. A floating banner slides and scales in over the screen instead.
- **Swiping up**: the banner follows your finger by playing the opening backwards, so the banner, the screen below it and the fade move together. When you let go, distance and speed decide whether it carries on out or springs back.
- **Closing**: the same animation in reverse. Near the status bar the banner fades out, so the last strip never pops.
- **Swapping**: show a new banner while one is open and the old one leaves in 0.25 s before the new one drops in.
- **Any content**: the banner is laid out at its natural height and never clipped, so whatever you put in it fits.

### Performance

Only a translation, an alpha and a small scale change per frame, and the banner is measured once, so the cost does not depend on how much content it holds.

* * *

## ⭐ Support

If you find this useful, give this catalog a star.

## Contributing

Issues and PRs are welcome. Run `./gradlew :dropbanner:testDebugUnitTest` before sending a change.

## License

MIT © [ismnoiet](https://github.com/ismnoiet)
