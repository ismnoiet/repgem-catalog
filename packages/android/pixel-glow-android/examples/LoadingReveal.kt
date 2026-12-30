import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.unit.dp
import com.repgem.pixelglow.PixelGlowShape
import com.repgem.pixelglow.pixelGlowLoading
import com.repgem.pixelglow.pixelGlowReveal
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// While the work runs the glow sweeps over the card. When it finishes, turn the glow off and
// the result on at the same moment: the result develops along the glow's own diagonal and the
// light is used up behind it, so there is no empty frame and no hard cut.
@Composable
fun GeneratedImage(makeImage: suspend () -> ImageBitmap) {   // your own async work
    var generating by remember { mutableStateOf(false) }
    var image by remember { mutableStateOf<ImageBitmap?>(null) }
    var revealed by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Column(
        Modifier.fillMaxSize().background(Color.Black),
        verticalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier
                .size(300.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(Color(0xFF1A1A1A))
                .pixelGlowLoading(generating, PixelGlowShape.RoundedRect(0.19f)),
        ) {
            image?.let {
                Image(it, null, Modifier.fillMaxSize().pixelGlowReveal(revealed))
            }
        }
        Text(
            "Generate",
            color = Color.White,
            modifier = Modifier.clickable(enabled = !generating) {
                scope.launch {
                    generating = true
                    revealed = false
                    image = makeImage()
                    generating = false     // the glow hands off along the front...
                    revealed = true        // ...while the result develops through it
                }
            },
        )
    }
}
