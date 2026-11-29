import SwiftUI
import TabStack

// Give each colour for dark mode; a soft matching colour for light mode comes for free.
struct ColoursScreen: View {
    var body: some View {
        TabStack(tabs: [
            // stackTint: for cards
            TabStackItem("Queue", icon: "music.note.list", detail: "6", tint: .stackTint(0.17, 0.12, 0.24)) {
                Text("Up next")
            },
            TabStackItem("Lyrics", icon: "text.quote", tint: .stackTint(0.14, 0.10, 0.20)) {
                Text("Lyrics")
            },
            // stackAdaptive: your own colour that follows light and dark
            TabStackItem("Devices", icon: "airplayaudio",
                         tint: .stackAdaptive(dark: Color(red: 0.10, green: 0.12, blue: 0.22),
                                              light: Color(red: 0.86, green: 0.89, blue: 0.97))) {
                Text("Devices")
            },
        ], background: {
            // stackWash: for big backgrounds
            Color.stackWash(0.20, 0.10, 0.30)
        })
    }
}
