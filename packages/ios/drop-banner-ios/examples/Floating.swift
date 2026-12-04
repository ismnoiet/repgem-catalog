import SwiftUI
import DropBanner

// A floating banner is a rounded card over your screen, and it closes itself after a few seconds.
func savedBanner() -> DropBannerItem {
    DropBannerItem("Saved",
                   message: "Your changes are safe.",
                   icon: "checkmark.circle.fill",
                   accent: .green,
                   placement: .floating,
                   autoDismiss: 4,
                   haptic: .success)
}
