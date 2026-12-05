import SwiftUI
import CosmicOrb

// One view. Every option is a modifier, and every one has a default, so CosmicOrb() already works.
struct ContentView: View {
    var body: some View {
        CosmicOrb(.nebulaViolet02)
            .orbState(.thinking)
    }
}
