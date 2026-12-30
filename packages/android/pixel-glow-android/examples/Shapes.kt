import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.repgem.pixelglow.PixelGlow
import com.repgem.pixelglow.PixelGlowShape

@Composable
fun Shapes() {
    // With animations off or Battery Saver on, the glow holds a calm still frame by itself.
    // To always show one fixed moment of the loop, pass frozenTime (in seconds).
    Row(
        Modifier.background(Color.Black).padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        PixelGlow(Modifier.size(90.dp), shape = PixelGlowShape.Tile)
        PixelGlow(Modifier.size(90.dp), shape = PixelGlowShape.Circle)
        PixelGlow(Modifier.size(90.dp), shape = PixelGlowShape.Squircle)
        PixelGlow(Modifier.size(90.dp, 44.dp), shape = PixelGlowShape.Capsule)
        PixelGlow(Modifier.size(90.dp), shape = PixelGlowShape.RoundedRect(0.1f), dotAmount = 0.6f)
    }
}
