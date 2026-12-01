import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.repgem.zoomslider.ZoomLabels
import com.repgem.zoomslider.ZoomSlider

@Composable
fun OtherUnits() {
    var volume by remember { mutableIntStateOf(64) }
    var budget by remember { mutableIntStateOf(1500) }

    // 0 to 100, one tick per percent, a taller tick every 10
    ZoomSlider(volume, { volume = it }, bounds = 0..100, step = 1, majorEvery = 10, unit = "%")

    // Your own labels: pill shows $1.5k, bubble shows $1,500
    ZoomSlider(
        budget, { budget = it }, bounds = 0..10_000, step = 250, unit = "/ month",
        compactLabel = { "$" + ZoomLabels.compact(it) },
        fullLabel = { "$" + ZoomLabels.grouped(it) },
    )
}
