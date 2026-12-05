import SwiftUI
import CosmicOrb

// Feed the orb a number from 0 to 1 and the light, the spin and the aurora follow it.
// Use the level of a microphone, a speech synthesizer or a player. The orb never opens the microphone itself.
struct Assistant: View {
    var meter: VoiceMeter     // your own object that reports how loud the voice is

    var body: some View {
        CosmicOrb(.coreTeal01)
            .orbState(.speaking)
            .orbLevel(meter.level)                                  // 0 to 1, smoothed inside
            .orbAudioResponse(CosmicOrbAudioResponse(brightness: 1.2, motion: 0.6, pulse: 1))
    }
}

struct VoiceMeter { var level: Double }
