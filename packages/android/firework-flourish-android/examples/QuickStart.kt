import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.repgem.fireworkflourish.FireworkFlourish
import com.repgem.fireworkflourish.FireworkStyle

// Fireworks over a card. Clip the box to the shape that should hold them.
@Composable
fun AnniversaryCard() {
    Box(
        Modifier
            .clip(RoundedCornerShape(28.dp))
            .background(Color(0.2f, 0.08f, 0.16f))
            .padding(24.dp),
    ) {
        Column {
            BasicText("Anniversary · Alex & Sam", style = TextStyle(color = Color.White.copy(alpha = 0.6f), fontSize = 13.sp))
            BasicText("5 years today", style = TextStyle(color = Color.White, fontSize = 32.sp))
        }
        FireworkFlourish(FireworkStyle.romance)   // runs while it is on screen
    }
}
