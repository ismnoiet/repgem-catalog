import SwiftUI
import DropBanner

// Show a banner by setting a binding. Set it to nil to hide it, or to another item to swap.
struct ContentView: View {
    @State private var banner: DropBannerItem?

    var body: some View {
        Button("Go offline") {
            banner = DropBannerItem("Connection lost",
                                    message: "Check your connection.",
                                    icon: "wifi.slash",
                                    action: .init("Retry") { reload() },
                                    background: Color.red,
                                    colorScheme: .dark)
        }
        .dropBanner(item: $banner)       // on the root of the screen, so the banner can reach the top edge
    }

    private func reload() {}
}
