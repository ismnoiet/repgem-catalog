<p align="center"><a href="https://media.repgem.com/cosmic-orb-ios/demo.mp4"><img src="https://media.repgem.com/cosmic-orb-ios/poster.jpg" width="240" alt="CosmicOrb iOS demo (click to play)" /></a></p>

<h1 align="center">CosmicOrb</h1>

A living orb for SwiftUI. A procedural galaxy turns inside a glass sphere, drawn by a Metal shader, and reacts to a level you feed it and to the state of your product.

[![version](https://img.shields.io/badge/version-1.0.0-blue.svg)](#)
[![license](https://img.shields.io/badge/license-MIT-green.svg)](./LICENSE)
[![platform](https://img.shields.io/badge/platform-iOS%2017%2B%20%7C%20macOS%2014%2B%20%7C%20visionOS-lightgrey.svg)](#installation)

* * *

## ✨ Features

- 🌌 **36 looks** in four families (Spiral, Nebula, Core, Deep field). Every look is deterministic: the same one always draws the same sky
- 🎨 **Your own colours**: build a theme from a base, three accents and a seed
- 🎙️ **Reacts to a level**: feed it 0 to 1 from a microphone meter, a speech synthesizer or a player, and the light, the spin and the aurora follow
- 🚦 **Product states**: idle, listening, thinking, speaking, success, error, each easing in over about 180 ms
- 🔮 **Glass edge**: refraction with a colour split at the rim. Switch to `.compact` for a cheaper look
- ♿ **Reduce Motion**: the orb freezes, the float is off and state changes apply at once
- 📐 **Plain SwiftUI**: one view, one Metal shader, no dependencies

* * *

## Installation

**Swift Package Manager**: Xcode → *File → Add Package Dependencies…* and enter
`https://github.com/ismnoiet/cosmic-orb-ios`, or in `Package.swift`:

```swift
.package(url: "https://github.com/ismnoiet/cosmic-orb-ios", from: "1.0.0")
```

then add the `CosmicOrb` product to your target and `import CosmicOrb`.

**CocoaPods** (experimental)

```ruby
pod 'CosmicOrb', '~> 1.0'
```

### Requirements

- iOS 17+, macOS 14+, visionOS 1+ (SwiftUI shaders)
- Swift 5.9+
- A device or simulator that runs Metal

* * *

## Quick start

```swift
import SwiftUI
import CosmicOrb

struct Assistant: View {
    @State private var level = 0.0

    var body: some View {
        CosmicOrb(.nebulaViolet02)
            .orbState(.speaking)
            .orbLevel(level)
    }
}
```

Every option is a modifier on `CosmicOrb`, and every one has a default, so `CosmicOrb()` already works.

## Options

| Modifier | Values | Default |
| --- | --- | --- |
| `orbState(_:)` | `.idle` `.listening` `.thinking` `.speaking` `.success` `.error` | `.idle` |
| `orbLevel(_:)` | audio level, 0 to 1 | `0` |
| `orbSize(_:)` | diameter in points | `264` |
| `orbAppearance(_:)` | `CosmicOrbAppearance(intensity:detail:glow:glass:)` | all `1`, glass from the theme |
| `orbMotion(_:)` | `CosmicOrbMotion(speed:drift:ambient:)` | `1`, `1`, `true` |
| `orbAudioResponse(_:)` | `CosmicOrbAudioResponse(brightness:motion:pulse:)` | all `1` |
| `orbQuality(_:)` | `.full` or `.compact` | `.full` |

### Ranges

| Parameter | Range | Effect |
| --- | --- | --- |
| `intensity` | 0.25 to 2 | Overall energy, same shapes |
| `detail` | 0 to 1 | Fine grain, small stars, pulsar detail |
| `glow` | 0 to 2 | Rim, glint, voice highlight, state emphasis |
| `glass` | 0 to 1 | Refraction and colour split at the edge. 0 draws the compact look |
| `speed` | 0 to 2 | Rotation speed |
| `drift` | 0 to 2 | Slow speed variation around the base rotation |
| `ambient` | on / off | The slow up-and-down float |
| `brightness`, `motion`, `pulse` | 0 to 2 | How much the level moves the light, the spin, the aurora |

Out-of-range values are clamped.

## Looks

```swift
CosmicOrb(.coreTeal01)          // the default
CosmicOrb(.spiralPink01)
CosmicOrb(.deepFieldBlue02)

CosmicOrbVariant.all            // all 36, sorted by id
CosmicOrbVariant.presets(in: .nebula)
CosmicOrbVariant(id: "nebula-violet-02")
```

| Family | Looks |
| --- | --- |
| Core | `coreBlue01` `coreBlue02` `coreCyan01` `coreLime01` `coreLime02` `coreOrange01` `coreOrange02` `coreRed01` `coreTeal01` `coreYellow01` |
| Spiral | `spiralBlue01` `spiralCyan01` `spiralCyan02` `spiralCyan03` `spiralCyan04` `spiralOrange01` `spiralOrange02` `spiralPink01` `spiralViolet01` |
| Nebula | `nebulaBlue01` `nebulaCyan01` `nebulaOrange01` `nebulaOrange02` `nebulaPink01` `nebulaRed01` `nebulaViolet01` `nebulaViolet02` `nebulaYellow01` |
| Deep field | `deepFieldBlue01` `deepFieldBlue02` `deepFieldCyan01` `deepFieldGreen01` `deepFieldOrange01` `deepFieldTeal01` `deepFieldTeal02` `deepFieldYellow01` |

### Your own colours

Start from a family and set the colours (`0xRRGGBB`):

```swift
let theme = CosmicOrbTheme(
    family: .nebula,
    seed: 2.4,                 // moves the stars and the starting phase
    base: 0x101820,            // the dark body
    interior: 0x020408,        // behind the inner gas and stars
    primary: 0x0066FF, secondary: 0x00D4FF, highlight: 0xFFFFFF,
    glass: 0.35,
    ambient: CosmicOrbAmbient(travel: 6, scale: 1.02, duration: 7)
)

CosmicOrb(theme: theme)
```

Or change a preset: `var theme = CosmicOrbVariant.coreTeal01.theme; theme.primary = 0xFF3B4E`.

## Feeding it a level

The orb draws whatever level you give it. For a microphone, read a meter and pass the number:

```swift
CosmicOrb(.coreTeal01)
    .orbState(.speaking)
    .orbLevel(meter.level)     // 0 to 1, updated as often as you like
```

The level is smoothed inside, so a value that jumps around still looks calm. The package does not open the microphone, so it asks for no permissions.

## Accessibility

The orb is decoration and is hidden from VoiceOver: say the state in your own labels. With Reduce Motion on, the orb stops turning, the float is off and a state change applies at once.

## Example app

Open `Package.swift` in Xcode and run the `CosmicOrbDemo` scheme. It is one screen with every control. "Speaking" plays a made-up voice, so it needs no microphone.

| Control | What it does |
| --- | --- |
| State | Idle, listening, thinking, speaking, success, error |
| Variant | Four family tabs, and the looks inside each one |
| Glow | How strong the rim and the highlights are, 0 to 2 |

The code is in [Examples.swift](Sources/CosmicOrbDemo/Examples.swift).

```swift
import CosmicOrbDemo

CosmicOrbExamples(dark: true)
```

## How it works

A Metal fragment shader (`CosmicOrb.metal`) draws the sphere. It looks up a procedural sky (dust bands, clouds, stars at three scales, a pulsar) in the direction of each pixel, and again through the back of the sphere. A refraction step bends the edge with a different strength per colour channel. Everything that changes over time (spin, audio smoothing, the state blend, the float) is decided in Swift and sent as a few numbers per frame.

### Performance

The sky is looked up twice per pixel, and three times at the glass edge. That is fine for one orb at any size. For a screen of many small orbs, use `.orbQuality(.compact)`.

* * *

## Inspiration

The look follows [Orbloom](https://github.com/rickybharti/orbloom) by Ricky Bharti, a WebGL orb for the web. This package is a SwiftUI and Metal rewrite with its own API.

## ⭐ Support

If you find this useful, give this catalog a star.

## Contributing

Issues and PRs are welcome. Run `./scripts/check.sh --fast` before sending a change.

## License

MIT © [ismnoiet](https://github.com/ismnoiet)
