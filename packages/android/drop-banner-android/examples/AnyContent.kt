import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.BasicText
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import com.repgem.dropbanner.DropBannerItem
import com.repgem.dropbanner.DropBannerState

// Any composable can go inside a banner. The lambda gets the banner's colours and a dismiss() action.
fun showUploading(banner: DropBannerState) {
    banner.show(
        DropBannerItem(background = SolidColor(Color(0xFF1E2A4A)), contentColor = Color.White) { b ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                BasicText("Uploading photo…", style = TextStyle(color = b.contentColor))
                BasicText("Cancel", Modifier.clickable { b.dismiss() }, style = TextStyle(color = b.contentColor))
            }
        }
    )
}
