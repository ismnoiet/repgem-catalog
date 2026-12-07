import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.repgem.dropbanner.DropBannerAction
import com.repgem.dropbanner.DropBannerHaptic
import com.repgem.dropbanner.DropBannerItem
import com.repgem.dropbanner.DropBannerPlacement
import com.repgem.dropbanner.DropBannerState
import kotlin.time.Duration.Companion.seconds

// A floating card with a gradient, a button, a short timer and a soft tap on arrival.
fun showSaved(banner: DropBannerState) {
    banner.show(
        DropBannerItem(
            "Saved to your library",
            message = "Find it under Downloads.",
            icon = "✅",
            action = DropBannerAction("Undo") { undoSave() },
            placement = DropBannerPlacement.Floating,
            background = Brush.linearGradient(listOf(Color(0xFF0B6B4F), Color(0xFF1E9E78))),
            contentColor = Color.White,
            autoDismiss = 5.seconds,
            haptic = DropBannerHaptic.Success,
        )
    )
}
