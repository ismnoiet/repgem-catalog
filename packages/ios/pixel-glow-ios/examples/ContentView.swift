import SwiftUI
import PixelGlow

struct ContentView: View {
    var body: some View {
        VStack(spacing: 32) {
            // As a view: it fills the frame you give it
            PixelGlow(shape: .circle)
                .frame(width: 120, height: 120)

            // Behind your own content
            Text("Continue")
                .font(.headline)
                .foregroundStyle(.white)
                .padding(.horizontal, 44)
                .padding(.vertical, 18)
                .pixelGlowBackground(.capsule)
        }
        .frame(maxWidth: .infinity, maxHeight: .infinity)
        .background(.black)
    }
}
