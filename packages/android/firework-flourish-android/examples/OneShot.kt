import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.repgem.fireworkflourish.FireworkStyle
import com.repgem.fireworkflourish.fireworkFlourish

// A celebration that plays once each time the trigger changes, then stops costing anything.
@Composable
fun GoalButton() {
    var goals by remember { mutableIntStateOf(0) }
    Box(
        Modifier
            .clip(RoundedCornerShape(50))                                              // clip BEFORE the modifier
            .clickable { goals += 1 }
            .fireworkFlourish(trigger = goals, duration = 1.8, style = FireworkStyle.neonPop)
            .padding(horizontal = 24.dp, vertical = 12.dp),
    ) {
        BasicText("Home scores")
    }
}
