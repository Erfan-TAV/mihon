// Adapted from https://github.com/Erfan-TAV/car-maintenance-tracker
package tachiyomi.presentation.core.components.material

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.filterIsInstance
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.Close
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.i18n.stringResource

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

/**
 * Height a floating One UI bar takes over the bottom of the screens under it. Their [Scaffold]s pad their content by
 * it, and let it scroll on under the bar.
 */
val LocalFloatingBarHeight = compositionLocalOf { 0.dp }

/** Samsung's SeslStrokeDrawable: 1 dp, white 10% (dark) / 70% (light) at the top, gone by 75% of the height. */
@Composable
fun oneUiRim(): BorderStroke {
    val topAlpha = if (isSystemInDarkTheme()) 0.1f else 0.7f
    return BorderStroke(
        1.dp,
        Brush.verticalGradient(
            0f to Color.White.copy(alpha = topAlpha),
            0.75f to Color.Transparent,
        ),
    )
}

/**
 * Floating One UI capsule (tab bar, its round button): a rim lit from above that fades out toward the bottom, and a
 * neutral shadow that only shows in light mode.
 */
@Composable
fun OneUiCapsule(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    color: Color = MaterialTheme.colorScheme.surfaceContainer,
    content: @Composable () -> Unit,
) {
    val rim = oneUiRim()
    val elevation = 4.dp // sesl_figma_elevation_md
    if (onClick == null) {
        Surface(modifier, CircleShape, color, shadowElevation = elevation, border = rim, content = content)
    } else {
        Surface(
            onClick,
            modifier,
            shape = CircleShape,
            color = color,
            shadowElevation = elevation,
            border = rim,
            content = content,
        )
    }
}

/** The list fades out under a floating bottom bar. Put it before the insets so it reaches the edge. */
@Composable
fun Modifier.oneUiBottomFade(): Modifier {
    val surface = MaterialTheme.colorScheme.surface
    return drawBehind {
        val top = -size.height * 0.2f // starts just above the bar
        val fade = Brush.verticalGradient(
            0f to Color.Transparent,
            0.6f to surface.copy(alpha = 0.57f),
            1f to surface.copy(alpha = 0.75f),
            startY = top,
            endY = size.height,
        )
        drawRect(fade, topLeft = Offset(0f, top), size = size.copy(height = size.height - top))
    }
}

/**
 * Samsung's press feedback (SeslRecoilDrawable): no ripple, a flat overlay of white 20% (dark) / black 10% (light)
 * that fades in over 100 ms and out over 350 ms. Keyboard focus shows it at 80%, mouse hover at 60%.
 */
@Composable
fun recoilColor(source: InteractionSource): Color {
    val press = remember { Animatable(0f) }
    LaunchedEffect(source) {
        source.interactions.filterIsInstance<PressInteraction>().collectLatest {
            if (it is PressInteraction.Press) {
                press.animateTo(1f, tween(100, easing = LinearEasing))
            } else {
                press.snapTo(1f) // a quick tap still flashes fully, as on Samsung
                press.animateTo(0f, tween(350, easing = CubicBezierEasing(0.17f, 0.17f, 0.67f, 1f)))
            }
        }
    }
    val focused by source.collectIsFocusedAsState()
    val hovered by source.collectIsHoveredAsState()
    val base = if (isSystemInDarkTheme()) Color.White.copy(alpha = 0.2f) else Color.Black.copy(alpha = 0.1f)
    val strength = maxOf(
        press.value,
        if (focused) {
            0.8f
        } else if (hovered) {
            0.6f
        } else {
            0f
        },
    )
    return base.copy(alpha = base.alpha * strength)
}

/** A tab of [OneUiTabBar]. [icon] gets whether the tab shows as selected, which a press previews. */
@Immutable
class OneUiTab(
    val title: String,
    val icon: @Composable (selected: Boolean) -> Painter,
    val badge: (@Composable () -> Unit)? = null,
)

/**
 * One UI floating tab bar, from Samsung's TabLayout "main tab" (decompiled Clock, Galaxy Store, Routines): a 56 dp
 * capsule sized to its tabs and centred, tabs 8 dp apart and all as wide as the widest. The round [button] sits at
 * the far end; the capsule stays screen-centred unless that would crowd it. Selecting the selected tab calls
 * [onSelect] again.
 */
@Composable
fun OneUiTabBar(
    tabs: List<OneUiTab>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    button: (@Composable () -> Unit)? = null,
) {
    // Samsung floats the bar 8 dp above the screen edge, over the gesture handle; only nav buttons push it up.
    Layout(
        modifier = modifier
            .fillMaxWidth()
            .oneUiBottomFade()
            .windowInsetsPadding(WindowInsets.navigationBars.only(WindowInsetsSides.Bottom))
            .padding(start = 20.dp, end = 20.dp, bottom = 8.dp),
        content = {
            OneUiTabCapsule(tabs, selectedIndex, onSelect)
            button?.invoke()
        },
    ) { measurables, constraints ->
        val width = constraints.maxWidth
        val loose = constraints.copy(minWidth = 0, minHeight = 0)
        val buttonPlaceable = measurables.getOrNull(1)?.measure(loose)
        val buttonWidth = buttonPlaceable?.width ?: 0
        val gap = if (buttonPlaceable == null) 0 else 8.dp.roundToPx()
        val capsule = measurables[0].measure(loose.copy(maxWidth = width - buttonWidth - gap))
        val height = maxOf(capsule.height, buttonPlaceable?.height ?: 0)
        layout(width, height) {
            capsule.placeRelative(oneUiTabBarX(width, capsule.width, buttonWidth, gap), (height - capsule.height) / 2)
            buttonPlaceable?.placeRelative(width - buttonWidth, (height - buttonPlaceable.height) / 2)
        }
    }
}

/** Centre the capsule on the screen; if that would crowd the button, centre it in the space left of the button. */
fun oneUiTabBarX(width: Int, capsule: Int, button: Int, gap: Int): Int {
    val room = width - button - gap
    val centred = (width - capsule) / 2
    return if (centred + capsule <= room) centred else (room - capsule) / 2
}

@Composable
private fun OneUiTabCapsule(tabs: List<OneUiTab>, selectedIndex: Int, onSelect: (Int) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val sources = remember(tabs.size) { List(tabs.size) { MutableInteractionSource() } }
    // Samsung's TabView: touching another tab moves the selected look to it at once; sliding off or cancelling hands
    // it back, and lifting on it switches. Compose cancels the press the same way.
    val pressedIndex = sources.map { it.collectIsPressedAsState().value }.indexOf(true)
    val shownIndex = if (pressedIndex >= 0) pressedIndex else selectedIndex
    OneUiCapsule(Modifier.height(56.dp)) {
        Row(
            modifier = Modifier
                .width(IntrinsicSize.Max)
                .padding(horizontal = 12.dp, vertical = 4.dp)
                .selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            tabs.forEachIndexed { index, tab ->
                val shownSelected = index == shownIndex
                val tint = if (shownSelected) colors.onSurface else colors.onSurface.copy(alpha = 0.92f)
                val pillColor = colors.onSurface.copy(alpha = 0.1f)
                val source = sources[index]
                val pressColor = recoilColor(source)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .widthIn(min = if (tabs.size == 2) 86.dp else 64.dp)
                        .fillMaxHeight()
                        .drawBehind {
                            // Selected pill and press overlay share one shape: the tab plus 8 dp each side.
                            val side = 8.dp.toPx()
                            val topLeft = Offset(-side, 0f)
                            val pillSize = Size(size.width + 2 * side, size.height)
                            val radius = CornerRadius(size.height / 2)
                            if (shownSelected) drawRoundRect(pillColor, topLeft, pillSize, radius)
                            drawRoundRect(pressColor, topLeft, pillSize, radius)
                        }
                        .selectable(
                            selected = index == selectedIndex,
                            interactionSource = source,
                            indication = null,
                            role = Role.Tab,
                            onClick = { onSelect(index) },
                        ),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    BadgedBox(badge = { tab.badge?.invoke() }) {
                        Icon(tab.icon(shownSelected), contentDescription = null, tint = tint)
                    }
                    Text(
                        text = tab.title,
                        color = tint,
                        fontSize = 10.sp,
                        fontWeight = if (shownSelected) FontWeight.Bold else FontWeight.SemiBold,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

/** One UI's round button that floats beside [OneUiTabBar]. */
@Composable
fun OneUiRoundButton(icon: ImageVector, contentDescription: String, onClick: () -> Unit) {
    OneUiCapsule(Modifier.size(56.dp), onClick = onClick) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = contentDescription)
        }
    }
}

/**
 * One UI 9.5 bottom search field (Settings' search page): a 52 dp capsule 22 dp from the sides with a 1 dp hairline,
 * text 24 dp in, above the keyboard. It opens focused. X clears the text, then closes.
 */
@Composable
fun OneUiSearchBar(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    onSearch: (String) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isDark = isSystemInDarkTheme()
    val hintColor = if (isDark) Color(0xFFA3A3A7) else Color(0xFF848487)
    val focusRequester = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    LaunchedEffect(Unit) { focusRequester.requestFocus() }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .oneUiBottomFade()
            .windowInsetsPadding(WindowInsets.navigationBars.only(WindowInsetsSides.Bottom))
            .imePadding()
            .padding(start = 22.dp, end = 22.dp, bottom = 8.dp),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = CircleShape,
            // Light values are the floating search pill's; the search page was only measured dark.
            color = if (isDark) Color(0xFF212120) else Color(0xFFF8F7F7),
            border = BorderStroke(1.dp, if (isDark) Color(0xFF292828) else Color(0xFFE4E4E7)),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                val textStyle = MaterialTheme.typography.bodyLarge
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 24.dp)
                        .focusRequester(focusRequester),
                    singleLine = true,
                    textStyle = textStyle.copy(color = MaterialTheme.colorScheme.onSurface),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(
                        onSearch = {
                            onSearch(value)
                            keyboard?.hide()
                        },
                    ),
                    decorationBox = { field ->
                        Box {
                            if (value.isEmpty()) Text(placeholder, style = textStyle, color = hintColor)
                            field()
                        }
                    },
                )
                IconButton(
                    onClick = if (value.isEmpty()) {
                        onClose
                    } else {
                        { onValueChange("") }
                    },
                ) {
                    Icon(
                        imageVector = MaterialSymbols.Rounded.Close,
                        contentDescription = stringResource(
                            if (value.isEmpty()) MR.strings.action_close else MR.strings.action_reset,
                        ),
                        tint = hintColor,
                    )
                }
            }
        }
    }
}

/** One UI's sub-tab pills (My Files' "Recent files | Internal storage"): the selected one tinted, the rest plain. */
@Composable
fun OneUiPillSwitch(labels: List<String>, selectedIndex: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = modifier.selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        labels.forEachIndexed { index, label ->
            val selected = index == selectedIndex
            Text(
                text = label,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(if (selected) colors.secondaryContainer else Color.Transparent)
                    .selectable(selected = selected, role = Role.Tab, onClick = { onSelect(index) })
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                color = if (selected) colors.onSecondaryContainer else colors.onSurfaceVariant,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
            )
        }
    }
}
