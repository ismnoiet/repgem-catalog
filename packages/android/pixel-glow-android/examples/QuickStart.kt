import androidx.compose.foundation.layout.*
import androidx.compose.foundation.background
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.repgem.pixelglow.PixelGlow
import com.repgem.pixelglow.PixelGlowShape
import com.repgem.pixelglow.pixelGlowBackground

@Composable
fun QuickStart() {
    Column(
        Modifier.fillMaxSize().background(Color.Black),
        verticalArrangement = Arrangement.spacedBy(32.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // As a composable: it fills the size you give it
        PixelGlow(Modifier.size(120.dp), shape = PixelGlowShape.Circle)

        // Behind your own content
        Text(
            "Continue",
            color = Color.White,
            fontSize = 17.sp,
            modifier = Modifier
                .pixelGlowBackground(PixelGlowShape.Capsule)
                .padding(horizontal = 44.dp, vertical = 18.dp),
        )
    }
}
