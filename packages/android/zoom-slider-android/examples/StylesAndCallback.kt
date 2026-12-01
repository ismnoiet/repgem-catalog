import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import com.repgem.zoomslider.ZoomSlider
import com.repgem.zoomslider.ZoomSliderStyle
import com.repgem.zoomslider.ZoomTiming

@Composable
fun StylesAndCallback() {
    var steps by remember { mutableIntStateOf(8000) }
    var pressing by remember { mutableStateOf(false) }   // blur or dim the rest of your screen while true

    // On a dark surface, or in your own color
    ZoomSlider(steps, { steps = it }, style = ZoomSliderStyle.paper)
    ZoomSlider(steps, { steps = it }, style = ZoomSliderStyle.accent(Color(0xFF1FB86E)))

    // Slower, softer motion, and a callback for press and release
    ZoomSlider(
        steps, { steps = it },
        timing = ZoomTiming(open = 0.6, close = 0.55, follow = 0.3),
        onEditingChanged = { editing -> pressing = editing },
    )
}
