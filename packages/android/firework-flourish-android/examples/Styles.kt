import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.repgem.fireworkflourish.FireworkFlourish
import com.repgem.fireworkflourish.FireworkPalette
import com.repgem.fireworkflourish.FireworkStyle
import com.repgem.fireworkflourish.LocalFireworkLightBackground

// Pick a preset, or build your own style from any palette.
@Composable
fun StyleExamples(isToday: Boolean = true) {
    val custom = FireworkStyle(interval = 0.2, particles = 90, maxRadius = 60.dp, palettes = FireworkPalette.gold)

    Column {
        Box { BasicText("Today"); FireworkFlourish(FireworkStyle.sparkle, active = isToday) }   // pauses when inactive
        Box { BasicText("Level up"); FireworkFlourish(custom) }
    }
}

// On a light surface, switch to the light look (normal blending, deeper colors).
@Composable
fun LightCard() {
    CompositionLocalProvider(LocalFireworkLightBackground provides true) {
        Box(Modifier) { FireworkFlourish(FireworkStyle.card) }
    }
}
