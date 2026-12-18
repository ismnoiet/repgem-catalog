<p align="center">
  <a href="https://media.repgem.com/pixel-glow-ios/demo.mp4"><img src="https://media.repgem.com/pixel-glow-ios/poster.jpg" width="240" alt="PixelGlow iOS demo (click to play)" /></a>
</p>

<h1 align="center">PixelGlow</h1>

A soft light that sweeps across any SwiftUI shape over a fine dot grid. Use it for loading and "thinking" states, then let the result develop through it.

[![version](https://img.shields.io/badge/version-1.1.0-blue.svg)](#)
[![license](https://img.shields.io/badge/license-MIT-green.svg)](./LICENSE)
[![platform](https://img.shields.io/badge/platform-iOS%2017%2B-lightgrey.svg)](#installation)

* * *

## ✨ Features

- 🔷 **Any shape**: rounded rectangle, circle, capsule, squircle, or your own SwiftUI `Shape`
- ⚡ **One GPU pass**: the light and the dots are drawn by a small Metal shader. No blur layers, no image assets
- 🧩 **Three drop-in modifiers**: `pixelGlowBackground`, `pixelGlowLoading` and `pixelGlowReveal`
- 🪄 **A seamless hand-off**: the result develops along the glow's own diagonal and the light is used up behind it, so there is no empty frame and no hard cut
- 🎛️ **Speed, dot amount and a frozen moment** as parameters
- ☀️ **Light and dark**: follows the system theme, and the glow becomes a soft neutral sheen with blue, green and red edges on light surfaces
- 🎨 **Your colour**: one `colors` parameter matches the glow to your accent
- ♿ **Calm when asked**: holds a still frame for Reduce Motion and Low Power Mode, and stays out of VoiceOver

* * *

## Installation

**Swift Package Manager**: Xcode → *File → Add Package Dependencies…* and enter
`https://github.com/ismnoiet/pixel-glow-ios`, or in `Package.swift`:

```swift
.package(url: "https://github.com/ismnoiet/pixel-glow-ios", from: "1.1.0")
```

then add the `PixelGlow` product to your target and `import PixelGlow`.

**CocoaPods** (experimental)

```ruby
pod 'PixelGlow', '~> 1.0'
```

### Requirements

| Platform | Minimum |
|---|---|
| iOS | 17.0 |
| Swift / Xcode | 5.9 / 15 |

* * *

## Quick start

```swift
import PixelGlow

// As a view: it fills the frame you give it
PixelGlow(shape: .circle)
    .frame(width: 120, height: 120)

// Behind your own content
Text("Continue")
    .padding(.horizontal, 44)
    .padding(.vertical, 18)
    .pixelGlowBackground(.capsule)

// While something is loading
card.pixelGlowLoading(isGenerating, shape: .roundedRect(corner: 0.19))
```

* * *

## Props

`PixelGlow` (the view) and `.pixelGlowBackground(...)` (the modifier) share these:

| Prop | Type | Default | Description |
|---|---|---|---|
| `shape` | `PixelGlowShape` | `.tile` | The outline to fill, see Shapes below |
| `speed` | `Double` | `1` | Playback speed. 1 is one loop in about 5 seconds |
| `dotAmount` | `Double` | `1` | 0 is smooth light, 1 is the full dot grid |
| `colors` | `PixelGlowColors` | `.default` | Glow colour on dark and on light surfaces: `.init(dark: .cyan, light: .indigo)` or `.tint(.purple)`. The default is white on dark and a light neutral sheen on light |
| `playback` | `PixelGlowPlayback` | `.automatic` | `.automatic` holds a calm still frame when Reduce Motion or Low Power Mode is on; `.always` and `.still` force it either way |
| `loadingLabel` | `LocalizedStringKey` | `"Loading"` | `pixelGlowLoading` only. What VoiceOver reads as the view's value while it is loading |
| `frozenTime` | `Double?` | `nil` | `PixelGlow` view only. Shows one still moment of the loop, in seconds |

The shape fills the frame you give it. The soft edge of the glow spills a little past it.

* * *

## Shapes

| Shape | Notes |
|---|---|
| `.tile` | A softly rounded square (the default) |
| `.roundedRect(corner:)` | `corner` is a fraction of the shorter half side: 0 is square, 1 is a capsule |
| `.circle` | A circle, or an ellipse in a frame that is not square |
| `.capsule` | Pill buttons and chips |
| `.squircle` | App-icon style |
| `.custom(AnyShape(MyShape()))` | Any SwiftUI shape. Its edge is cut with a mask, so it is a little less soft |

* * *

## Loading, then reveal

While the work runs, `pixelGlowLoading` sweeps the glow over the view. When it finishes, turn the loading flag off and the revealed flag on at the same moment. The result appears as a coarse dot grid that sharpens into the real pixels along the glow's diagonal, and the glow is used up behind it:

```swift
struct GeneratedImage: View {
    @State private var generating = false
    @State private var image: Image?
    @State private var revealed = false

    var body: some View {
        ZStack {
            RoundedRectangle(cornerRadius: 28).fill(Color(white: 0.1))
            if let image {
                image.resizable().scaledToFit()
                    .pixelGlowReveal(revealed)
                    .clipShape(.rect(cornerRadius: 28))
            }
        }
        .frame(width: 300, height: 300)
        .pixelGlowLoading(generating)
    }

    func generate() {
        Task {
            generating = true
            image = await makeImage()
            generating = false     // the glow hands off along the front...
            revealed = true        // ...while the result develops through it
        }
    }
}
```

| Modifier | Description |
|---|---|
| `pixelGlowLoading(_:shape:dotAmount:)` | Sweeps the glow over a view while `true`. Match `shape` to the view's own shape |
| `pixelGlowReveal(_:maxBlur:)` | Develops content when `true`. `maxBlur` sets how coarse the dots start (about half of it, in points) |

* * *

## Accessibility

- **Reduce Motion and Low Power Mode:** with either on, the glow does not sweep. It shows one calm still frame of the dot grid, `pixelGlowLoading` fades it out, and `pixelGlowReveal` shows the result straight away. Pass `playback: .always` to keep it moving, or `.still` to always hold still.
- **VoiceOver:** the glow is decorative and hidden from VoiceOver. While `pixelGlowLoading` is active, the view reads `loadingLabel` (default "Loading") as its value, for example "Profile photo, Loading".

* * *

## Example app

Open `Package.swift` in Xcode, choose the `PixelGlowDemo` scheme and use the preview, or show `PixelGlowExamples()` from an app.

| Demo | Shows |
|---|---|
| Classic | The softly rounded tile, the default look |
| Rewrite text | A card shimmers while its text changes |
| Generate image | The glow runs, then the new image develops through it |
| Playground | Shape, size, dots, speed and time controls, with code you can copy |

`PixelGlowExamplesLight()` opens the same demo in light mode.

Source: [`Sources/PixelGlowDemo/Examples.swift`](./Sources/PixelGlowDemo/Examples.swift)

* * *

## How it works

The glow is one SwiftUI `colorEffect` backed by a Metal shader. It draws up to three soft light sweeps over a dot grid with a fixed spacing, so the dots look the same at any size. `pixelGlowReveal` is a `layerEffect`: it looks at the content through a dot grid whose spacing shrinks down to one pixel along a diagonal front. `pixelGlowLoading` hides the glow with the same front, a little behind it.

### Performance

- One shader pass per glow. There are no blur layers and no images to load.
- Nothing is stored between frames: the picture for a moment in time is computed from that time alone.
- `pixelGlowLoading` removes the glow from the view tree as soon as the hand-off ends, so an idle view costs nothing.

> Layer shaders only draw SwiftUI views. UIKit-backed views inside the effect (`List`, `TextField`, `NavigationStack`) will not show under it.

* * *

## Inspiration

The neon glow look is inspired by [@GeminiApp](https://x.com/GeminiApp) on X. The code is original.

## ⭐ Support

If you find this useful, give this catalog a star.

## Contributing

Issues and PRs are welcome.

## License

MIT © [ismnoiet](https://github.com/ismnoiet)
