// Adapted from https://github.com/Erfan-TAV/car-maintenance-tracker
package tachiyomi.presentation.core.components.material

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

// One UI 9.5 widgets, measured on a Samsung phone running One UI 9.5.

/** Space between the screen edge and a One UI card. */
val OneUiPageMargin = 10.dp

/** Space between two One UI grouped cards. */
val OneUiGroupGap = 20.dp

private val GroupCornerRadius = 26.dp

/**
 * A row of a One UI grouped list: the rows of a group share one rounded card, split by hairlines that start at
 * [dividerInset], where the row's text starts. [index] is the row's place among the group's [count] rows; any other
 * value draws a square row with no hairline.
 */
@Composable
fun Modifier.oneUiGroupItem(index: Int, count: Int, dividerInset: Dp = 16.dp): Modifier {
    val isFirst = index == 0
    val isLast = index == count - 1
    val shape = RoundedCornerShape(
        topStart = if (isFirst) GroupCornerRadius else 0.dp,
        topEnd = if (isFirst) GroupCornerRadius else 0.dp,
        bottomStart = if (isLast) GroupCornerRadius else 0.dp,
        bottomEnd = if (isLast) GroupCornerRadius else 0.dp,
    )
    val dividerColor = MaterialTheme.colorScheme.outlineVariant
    return padding(horizontal = OneUiPageMargin)
        .clip(shape)
        .background(MaterialTheme.colorScheme.surfaceContainer)
        .drawWithContent {
            drawContent()
            if (index <= 0) return@drawWithContent
            val inset = dividerInset.toPx()
            val endMargin = 16.dp.toPx()
            val (startX, endX) = if (layoutDirection == LayoutDirection.Ltr) {
                inset to size.width - endMargin
            } else {
                endMargin to size.width - inset
            }
            drawLine(dividerColor, Offset(startX, 0f), Offset(endX, 0f), strokeWidth = 1.dp.toPx())
        }
}

/**
 * One UI switch: a 32×20 dp track with a white 16 dp thumb; the off thumb wears a grey ring. Without
 * [onCheckedChange] it only shows the state, for rows that toggle it themselves.
 */
@Composable
fun OneUiSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val colors = MaterialTheme.colorScheme
    val isDark = isSystemInDarkTheme()
    // The thumb is always white, and the dark theme's primary is too pale to show it.
    val onColor = if (isDark) colors.inversePrimary else colors.primary
    val offTrackColor = if (isDark) Color(0xFF636368) else Color(0xFFA3A3A7)
    val offRingColor = if (isDark) Color(0xFF8F8F8F) else Color(0xFF8C8C8C)
    val thumbOffset by animateDpAsState(if (checked) 12.dp else 0.dp, label = "thumbOffset")
    val trackColor by animateColorAsState(if (checked) onColor else offTrackColor, label = "trackColor")
    val ringColor by animateColorAsState(if (checked) onColor else offRingColor, label = "ringColor")
    val toggleModifier = if (onCheckedChange != null) {
        Modifier
            .minimumInteractiveComponentSize()
            .toggleable(checked, enabled = enabled, role = Role.Switch, onValueChange = onCheckedChange)
    } else {
        Modifier
    }
    Box(
        modifier = modifier
            .then(toggleModifier)
            .alpha(if (enabled) 1f else 0.38f),
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.size(32.dp, 20.dp).background(trackColor, CircleShape)) {
            // A 20 dp disc: the 16 dp thumb plus a 2 dp ring, which blends into the track when on.
            Box(
                Modifier
                    .offset(x = thumbOffset)
                    .size(20.dp)
                    .border(2.dp, ringColor, CircleShape)
                    .padding(2.dp)
                    .background(Color(0xFFFCFCFC), CircleShape),
            )
        }
    }
}
