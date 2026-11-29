<p align="center">
  <a href="https://media.repgem.com/tab-stack-ios/demo.mp4"><img src="https://media.repgem.com/tab-stack-ios/poster.jpg" width="240" alt="TabStack iOS demo (click to play)" /></a>
</p>

<h1 align="center">TabStack</h1>

A stack of tabs at the bottom of the screen that spring open into full cards when you tap or drag them. Every tab is yours to design: any header, any content, any status, in SwiftUI.

[![version](https://img.shields.io/badge/version-1.0.0-blue.svg)](#)
[![license](https://img.shields.io/badge/license-MIT-green.svg)](./LICENSE)
[![platform](https://img.shields.io/badge/platform-iOS%2017%2B%20%7C%20macOS%2014%2B%20%7C%20visionOS-lightgrey.svg)](#installation)

* * *

## ✨ Features

- 📚 **Stack of 2 or more tabs**: the last tab stays as a small bar while another is open
- 👆 **Tap or drag**: the card follows your finger, and a release springs the rest of the way
- 🧭 **Close it your way**: drag down, tap outside the card or tap the X
- 🏷️ **Any header, any status**: a tab can show a title, an avatar, a progress bar or anything else, plus an optional view on the right
- 🎯 **Main action slot**: an optional button just above the stack that never fades
- 🌓 **Light and dark**: one tint per tab, and a soft matching light version comes for free
- 🪶 **Smooth**: one number (0 = stacked, 1 = open) drives everything, and cards only move and resize their window
- 📐 **Plain SwiftUI**: no dependencies

* * *

## Installation

**Swift Package Manager**: Xcode → *File → Add Package Dependencies…* and enter
`https://github.com/ismnoiet/tab-stack-ios`, or in `Package.swift`:

```swift
.package(url: "https://github.com/ismnoiet/tab-stack-ios", from: "1.0.0")
```

then add the `TabStack` product to your target and `import TabStack`.

**CocoaPods** (experimental)

```ruby
pod 'TabStack', '~> 1.0'
```

### Requirements

| Platform | Minimum |
|---|---|
| iOS | 17.0 |
| macOS | 14.0 |
| visionOS | 1.0 |
| Swift / Xcode | 5.9 / 15 |

Also available for Jetpack Compose: [tab-stack-android](https://github.com/ismnoiet/tab-stack-android), with the same names and defaults.

* * *

## Quick start

```swift
import TabStack

struct HomeScreen: View {
    var body: some View {
        TabStack(tabs: [
            TabStackItem("Lights", icon: "lightbulb.fill", detail: "2 on", tint: .stackTint(0.17, 0.14, 0.09)) { LightsView() },
            TabStackItem("Climate", icon: "thermometer.medium", detail: "21°", tint: .stackTint(0.10, 0.15, 0.19)) { ClimateView() },
            TabStackItem("Security", icon: "lock.shield.fill", detail: "Locked", tint: .stackTint(0.10, 0.14, 0.13)) { SecurityView() },
        ], background: {
            RoomStatus()                 // fills the screen behind the stack
        }, top: {
            Button("All off") { }        // optional, sits just above the stack
        })
    }
}
```

Leave `top:` out if you do not need a main action. `TabStack` fills the space it is given, so put it in a full-screen container.

* * *

## Props

`TabStack(tabs:background:top:)`:

| Prop | Type | Default | Description |
|---|---|---|---|
| `tabs` | `[TabStackItem]` | n/a | The tabs, first at the top of the stack. The last one stays as a bar while another is open |
| `background` | `View` | n/a | Fills the screen behind the stack |
| `top` | `View` | none | Optional main action in a 60 pt slot above the stack |

### Any tab you like

A tab is just three views: a **header**, an optional **accessory** on the right and the **content** of the open card. The title, icon and status form below is only a shortcut, and the examples in this repo are only examples. Build tabs from your own data:

```swift
TabStack(tabs: chats.map { chat in
    TabStackItem(tint: .stackTint(0.17, 0.12, 0.24)) {
        HStack { Avatar(chat.user); Text(chat.user.name) }      // any header
    } accessory: {
        Badge(count: chat.unread)                                // any accessory (optional)
    } content: {
        ChatView(chat)                                           // any content
    }
}, background: { Color.black })
```

`TabStackItem(tint:header:accessory:content:)` (the `accessory` closure can be left out):

| Prop | Type | Default | Description |
|---|---|---|---|
| `tint` | `Color` | n/a | The card colour. Use `.stackTint(r, g, b)` for a light-mode version too |
| `header` | `View` | n/a | Shown on the tab and at the top of the open card. Plain `Text` gets the default title style |
| `accessory` | `View` | none | Pinned to the right while the tab is closed; the close button replaces it when open |
| `content` | `View` | n/a | What the open card shows |

The shortcut, `TabStackItem(_:icon:detail:tint:content:)`:

| Prop | Type | Default | Description |
|---|---|---|---|
| `title` | `String` | n/a | Shown on the tab and on the open card |
| `icon` | `String?` | `nil` | An SF Symbol shown before the title |
| `detail` | `String?` | `nil` | A short status shown at the right while the tab is closed |
| `tint` | `Color` | n/a | The card colour. Use `.stackTint(r, g, b)` for a light-mode version too |
| `content` | `View` | n/a | What the open card shows. Give it room for about 60 % of the screen height |

### Colours

| Helper | Use |
|---|---|
| `Color.stackTint(r, g, b)` | A card colour. The values you pass are used in dark mode, a soft matching colour in light mode |
| `Color.stackWash(r, g, b)` | A big background colour: as given in dark mode, a pale wash in light mode |
| `Color.stackInk` / `.stackInkInverse` | Text and icons (white in dark, near black in light), and the opposite |
| `Color.stackBackdrop` | What sits behind everything |
| `Color.stackPositive` | A green that works in both modes |
| `Color.stackAdaptive(dark:light:)` | Your own colour that follows the appearance |

* * *

## Accessibility

Every tab is a standard SwiftUI view, so VoiceOver reads the title, the status and the open content. The motion is a short spring on position and opacity, with no flashing or spinning. With **Reduce Motion** on, the springs become a 0.2 s ease, the content only fades in (no blur and no drift) and a drag stops at its ends instead of stretching.

* * *

## Example app

Open `Package.swift` in Xcode, choose the `TabStackDemo` scheme and use the preview, or show `TabStackExamples()` from an app (`TabStackExamplesLight()` for the light theme).

| Demo | Tabs | Shows |
|---|---|---|
| Home | 4 | Lights, Climate, Security and Scenes under the room status |
| Wallet | 3 | Activity, Cards and Limits under the balance |
| Ride | 2 | Trip and Safety under the driver's ETA |

Source: [`Sources/TabStackDemo/Demos.swift`](./Sources/TabStackDemo/Demos.swift)

* * *

## How it works

Each tab is a card whose position is worked out from three things: its index, which tab is open, and one `progress` number from 0 (stacked) to 1 (open). Taps set `progress` with a spring (a small overshoot on open, none on close). A drag sets it directly from the finger, with a light rubber band past either end, and on release the drag's speed decides whether it settles open or closed. Tabs that are not staying dissolve quickly while sinking behind the pile; the last tab slides down into a small bar. The open card's content is laid out once at full size and only a clip window grows, and it fades from blurred to sharp as `progress` rises, so nothing re-lays out during the animation.

### Performance

Only offsets, a clip window and opacity change per frame, and only the open card has content on screen. The cost does not depend on how many tabs you have.

* * *

## ⭐ Support

If you find this useful, give the repo a star.

## Contributing

Issues and PRs are welcome. Run `swift test` before sending a change.

## License

MIT © [ismnoiet](https://github.com/ismnoiet)
