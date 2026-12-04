<p align="center">
  <a href="https://media.repgem.com/drop-banner-ios/demo.mp4"><img src="https://media.repgem.com/drop-banner-ios/poster.jpg" width="240" alt="DropBanner iOS demo (click to play)" /></a>
</p>

<h1 align="center">DropBanner</h1>

A fluid banner that slides down from the top of the screen. It can push your screen down to make room, or glide over it as a floating card.

[![version](https://img.shields.io/badge/version-1.0.0-blue.svg)](#)
[![license](https://img.shields.io/badge/license-MIT-green.svg)](./LICENSE)
[![platform](https://img.shields.io/badge/platform-iOS%2017%2B%20%7C%20macOS%2014%2B%20%7C%20visionOS-lightgrey.svg)](#installation)

* * *

## ✨ Features

- 📌 **Pinned or floating**: full width behind the status bar with the screen sliding down, or a rounded card over the screen
- 🧩 **Any content**: a standard icon, title and message layout, or any view you build
- 👆 **Dismiss your way**: swipe up, tap the X, wait for a timer, or call `dismiss()` from inside the banner
- 🔁 **Swap in place**: show a different banner while one is open and the old one leaves first
- 🌗 **Light and dark mode**: the default background follows the system, and a `colorScheme` option makes the system text colours read well on any background of yours. A soft shadow and a hairline edge keep every banner readable
- 📳 **Haptics**: pick one for the arrival, or none (the default)
- ♿ **Reduce Motion**: nothing slides or scales. The banner fades in place, the screen makes room at once, and a swipe up only closes it
- 📐 **Plain SwiftUI**: one modifier, no dependencies

* * *

## Installation

**Swift Package Manager**: Xcode → *File → Add Package Dependencies…* and enter
`https://github.com/ismnoiet/drop-banner-ios`, or in `Package.swift`:

```swift
.package(url: "https://github.com/ismnoiet/drop-banner-ios", from: "1.0.0")
```

then add the `DropBanner` product to your target and `import DropBanner`.

**CocoaPods** (experimental)

```ruby
pod 'DropBanner', '~> 1.0'
```

### Requirements

| Platform | Minimum |
|---|---|
| iOS | 17.0 |
| macOS | 14.0 |
| visionOS | 1.0 |
| Swift / Xcode | 5.9 / 15 |

* * *

## Quick start

```swift
import DropBanner

struct Root: View {
    @State private var banner: DropBannerItem?

    var body: some View {
        HomeScreen(onOffline: {
            banner = DropBannerItem("Connection lost",
                                    message: "Check your connection.",
                                    icon: "wifi.slash",
                                    action: .init("Retry") { reload() },
                                    placement: .floating,
                                    background: Color.red,
                                    colorScheme: .dark)
        })
        .dropBanner(item: $banner)
    }
}
```

Set the binding to an item to show it, to `nil` to hide it, or to another item to swap. Closing it from the banner (X, swipe, timer, a button) sets the binding to `nil` for you. Put `.dropBanner` on the root of your screen so the banner can reach the top edge.

* * *

## Props

`.dropBanner(item:adjustsStatusBar:)`:

| Prop | Type | Default | Description |
|---|---|---|---|
| `item` | `Binding<DropBannerItem?>` | n/a | The banner to show. `nil` hides it |
| `adjustsStatusBar` | `Bool` | `true` | Keeps the status bar readable on a pinned banner (dark text on a light banner, light text on a dark one) whatever your app uses. Your own screen keeps its colours. Turn off if you manage the status bar yourself |

### The standard banner

`DropBannerItem(_:message:icon:badge:action:accent:placement:background:colorScheme:autoDismiss:isDismissible:isRounded:haptic:onDismiss:)`:

| Prop | Type | Default | Description |
|---|---|---|---|
| title | `String` | n/a | The headline |
| `message` | `String?` | `nil` | Under the title. Use `\n` for more lines |
| `icon` | `String?` | `nil` | An SF Symbol before the text |
| `badge` | `String?` | `nil` | A small tag next to the title, such as a country code |
| `action` | `DropBannerAction?` | `nil` | One button: `DropBannerAction("Retry") { }`. It closes the banner unless you pass `dismisses: false` |
| `placement` | `.pinned` / `.floating` | `.pinned` | Full width and pushes the screen, or a card over it |
| `accent` | `Color` | `.accentColor` | The icon's colour |
| `background` | `(any ShapeStyle)?` | system background | What the banner is painted with: a colour, a gradient, a material (see below) |
| `colorScheme` | `ColorScheme?` | `nil` | The scheme your content is drawn in: `.dark` for a dark background, `.light` for a light one, `nil` to follow the app |
| `autoDismiss` | `TimeInterval?` | `nil` | Seconds before it closes by itself |
| `isDismissible` | `Bool` | `true` | Shows the X and allows swiping up |
| `isRounded` | `Bool` | `true` | Rounded corners. Turn it off for square edges |
| `haptic` | `DropBannerHaptic` | `.none` | `.none`, `.light`, `.success`, `.warning`, `.error` |
| `onDismiss` | `(() -> Void)?` | `nil` | Called when the user or the timer closes it, not when you set the item to `nil` yourself |

### Any content you like

Skip the title and message form and give the banner your own view. The closure gets a `DropBannerContext` with a `dismiss()` action:

```swift
DropBannerItem(background: Color.indigo, colorScheme: .dark) { banner in
    HStack(spacing: 12) {
        ProgressView()
        Text("Uploading photo…")
        Spacer()
        Button("Cancel") { banner.dismiss() }
    }
}
```

`DropBannerItem(placement:background:colorScheme:autoDismiss:isDismissible:isRounded:haptic:onDismiss:content:)`. The standard layout is also available on its own as `DropBannerContent` (with any view for the icon), and `DropBannerPill` is the small rounded button.

### Colours

A banner is only a container. It has no colour presets: you decide what it looks like.

- **`background`** is any `ShapeStyle`: `Color.indigo`, a `LinearGradient`, a material such as `.regularMaterial`. Leave it out for the system background (white in light mode, black in dark mode).
- **`colorScheme`** tells the banner what your background is like. Put `.dark` on a dark or saturated background and `.light` on a pale one. Inside the banner, `.primary`, `.secondary` and the other system colours then read well, and a pinned banner keeps the status bar readable. Leave it `nil` to follow your app, which is right for a background that already changes with light and dark mode.
- **In your own content**, draw text with `.primary` and `.secondary` and soft fills with `Color.primary.opacity(0.12)`, instead of fixed `.white` or `.black`. The same view then works on any background.
- **One background for each mode**: use any `ShapeStyle` that resolves from the environment. `DemoTones.swift` in the example app has a small `Adaptive` style (light colour, dark colour) and a few ready looks (white, mint, red, amber) to copy.

* * *

## Accessibility

The banner is a standard SwiftUI view, so VoiceOver reads its content, the close button is labelled "Dismiss", and the VoiceOver escape gesture closes it. With **Reduce Motion** on, nothing slides or scales: the banner appears in its resting place with a 0.2 s fade, a pinned banner makes room for the screen at once instead of pushing it down, and swiping up no longer drags the banner but still closes it when you release.

* * *

## Example app

Open `Package.swift` in Xcode, choose the `DropBannerDemo` scheme and use the preview, or show `DropBannerExamples()` from an app (`DropBannerExamples(dark: false)` or `DropBannerExamplesLight()` for the light theme). The colours the demo banners use live in [`DemoTones.swift`](./Sources/DropBannerDemo/DemoTones.swift); the library has none of its own.

| Example | Placement | Shows |
|---|---|---|
| Region, Success, Error | pinned | Icon, title, message and a button, the screen slides down |
| Choice | pinned | Two buttons side by side under a question |
| Undo | pinned | One line and one word, no close button, short timer |
| Reconnect | pinned | A thin status strip with a spinner and a retry button |

Source: [`Sources/DropBannerDemo/Demos.swift`](./Sources/DropBannerDemo/Demos.swift)

* * *

## How it works

One number, `progress`, runs from 0 (hidden above the screen) to 1 (fully shown), and everything you see follows it.

- **Opening**: the banner slides down from above the screen. A pinned banner also pushes your screen down by adding a top inset, so a scroll view or a navigation bar simply ends up under it. A floating banner slides and scales in over the screen instead.
- **Swiping up**: the banner follows your finger by playing the opening backwards, so the banner, the screen below it and the fade move together. When you let go, distance and speed decide whether it carries on out or springs back.
- **Closing**: the same animation in reverse. Near the status bar the banner fades out, so the last strip never pops.
- **Swapping**: show a new banner while one is open and the old one leaves in 0.25 s before the new one drops in.
- **Any content**: the banner is laid out at its natural height and never clipped, so whatever you put in it fits.

### Performance

Only offsets, opacity and a small scale change per frame, and the banner is measured once, so the cost does not depend on how much content it holds.

* * *

## ⭐ Support

If you find this useful, give this catalog a star.

## Contributing

Issues and PRs are welcome.

## License

MIT © [ismnoiet](https://github.com/ismnoiet)
