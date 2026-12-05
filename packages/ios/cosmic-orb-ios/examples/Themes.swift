import SwiftUI
import CosmicOrb

// Your own colours: pick a family, three accent colours (0xRRGGBB) and a seed that moves the stars around.
struct BrandOrb: View {
    private let theme = CosmicOrbTheme(
        family: .nebula,
        seed: 2.4,
        base: 0x101820,
        interior: 0x020408,
        primary: 0x0066FF, secondary: 0x00D4FF, highlight: 0xFFFFFF,
        glass: 0.35
    )

    var body: some View {
        CosmicOrb(theme: theme)
            .orbSize(180)
            .orbAppearance(CosmicOrbAppearance(intensity: 0.9, detail: 0.7, glow: 0.8))
            .orbMotion(CosmicOrbMotion(speed: 0.75, drift: 0.6, ambient: false))
            .orbQuality(.compact)      // cheaper: no glass edge, for small orbs or many at once
    }
}
