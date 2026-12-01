import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.repgem.zoomslider.ZoomSlider

@Composable
fun StepGoal() {
    var steps by remember { mutableIntStateOf(8000) }

    ZoomSlider(
        value = steps,
        onValueChange = { steps = it },          // 2,000..16,000 in steps of 250
        modifier = Modifier.padding(horizontal = 26.dp),
    )
}
