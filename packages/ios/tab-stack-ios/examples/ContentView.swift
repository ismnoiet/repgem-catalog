import SwiftUI
import TabStack

// Three tabs over a backdrop, with a main action above the stack.
struct HomeScreen: View {
    var body: some View {
        TabStack(tabs: [
            TabStackItem("Lights", icon: "lightbulb.fill", detail: "2 on", tint: .stackTint(0.17, 0.14, 0.09)) {
                Text("Lights go here")
            },
            TabStackItem("Climate", icon: "thermometer.medium", detail: "21°", tint: .stackTint(0.10, 0.15, 0.19)) {
                Text("Climate goes here")
            },
            TabStackItem("Security", icon: "lock.shield.fill", detail: "Locked", tint: .stackTint(0.10, 0.14, 0.13)) {
                Text("Security goes here")
            },
        ], background: {
            Color.stackWash(0.25, 0.16, 0.06)      // fills the screen behind the stack
        }, top: {
            Button("All off") { }                  // optional: leave `top:` out if you do not need it
        })
    }
}
