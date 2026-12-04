import SwiftUI
import DropBanner

// Build the banner from any view. `banner.dismiss()` closes it with the usual animation.
func uploadBanner() -> DropBannerItem {
    DropBannerItem(background: Color.indigo, colorScheme: .dark) { banner in
        HStack(spacing: 12) {
            ProgressView()
            Text("Uploading photo…")
            Spacer()
            Button("Cancel") { banner.dismiss() }
        }
    }
}
