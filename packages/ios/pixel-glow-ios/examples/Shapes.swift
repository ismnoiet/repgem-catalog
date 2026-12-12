import SwiftUI
import PixelGlow

struct Shapes: View {
    @Environment(\.accessibilityReduceMotion) private var reduceMotion

    var body: some View {
        // frozenTime shows one still moment of the loop, handy when Reduce Motion is on
        let still: Double? = reduceMotion ? 1.2 : nil

        HStack(spacing: 20) {
            PixelGlow(shape: .tile, frozenTime: still).frame(width: 90, height: 90)
            PixelGlow(shape: .circle, frozenTime: still).frame(width: 90, height: 90)
            PixelGlow(shape: .squircle, frozenTime: still).frame(width: 90, height: 90)
            PixelGlow(shape: .capsule, frozenTime: still).frame(width: 90, height: 44)
            PixelGlow(shape: .roundedRect(corner: 0.1), dotAmount: 0.6, frozenTime: still).frame(width: 90, height: 90)
        }
        .padding()
        .background(.black)
    }
}
