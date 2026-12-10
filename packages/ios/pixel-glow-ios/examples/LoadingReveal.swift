import SwiftUI
import PixelGlow

// While the work runs the glow sweeps over the card. When it finishes, turn the glow off and
// the result on at the same moment: the result develops along the glow's own diagonal and the
// light is used up behind it, so there is no empty frame and no hard cut.
struct GeneratedImage: View {
    @State private var generating = false
    @State private var image: Image?
    @State private var revealed = false

    var body: some View {
        VStack(spacing: 24) {
            ZStack {
                RoundedRectangle(cornerRadius: 28, style: .continuous).fill(Color(white: 0.1))
                if let image {
                    image.resizable().scaledToFill()
                        .pixelGlowReveal(revealed)
                        .clipShape(.rect(cornerRadius: 28, style: .continuous))
                }
            }
            .frame(width: 300, height: 300)
            .pixelGlowLoading(generating, shape: .roundedRect(corner: 0.19))

            Button("Generate") { generate() }
                .disabled(generating)
        }
        .frame(maxWidth: .infinity, maxHeight: .infinity)
        .background(.black)
    }

    private func generate() {
        generating = true
        revealed = false
        Task {
            image = await makeImage()      // your own async work
            generating = false             // the glow hands off along the front...
            revealed = true                // ...while the result develops through it
        }
    }

    private func makeImage() async -> Image {
        try? await Task.sleep(for: .seconds(2.5))
        return Image(systemName: "leaf.fill")
    }
}
