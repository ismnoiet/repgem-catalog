import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import com.repgem.dropbanner.DropBannerAction
import com.repgem.dropbanner.DropBannerHost
import com.repgem.dropbanner.DropBannerItem
import com.repgem.dropbanner.DropBannerPlacement
import com.repgem.dropbanner.rememberDropBannerState

@Composable
fun Root() {
    val banner = rememberDropBannerState()

    // Put the host at the root of your screen so the banner can reach the top edge.
    DropBannerHost(banner) {
        HomeScreen(onOffline = {
            banner.show(
                DropBannerItem(
                    "Connection lost",
                    message = "Check your connection.",
                    icon = "📡",
                    action = DropBannerAction("Retry") { reload() },
                    placement = DropBannerPlacement.Floating,
                    background = SolidColor(Color(0xFFDB2B40)),
                    contentColor = Color.White,
                )
            )
        })
    }
}
