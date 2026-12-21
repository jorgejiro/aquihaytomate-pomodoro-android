package com.jjrapps.aquihaytomate.ui.timer

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jjrapps.aquihaytomate.R
import com.jjrapps.aquihaytomate.domain.model.SlotType
import com.jjrapps.aquihaytomate.domain.model.TimerStatus
import com.jjrapps.aquihaytomate.domain.usecase.TimerMath
import com.jjrapps.aquihaytomate.ui.common.CycleDots
import com.jjrapps.aquihaytomate.ui.common.LiquidCountdown
import com.jjrapps.aquihaytomate.ui.common.PhaseLabel
import com.jjrapps.aquihaytomate.ui.common.TimerToggleButton
import com.jjrapps.aquihaytomate.ui.common.phaseLabelRes
import com.jjrapps.aquihaytomate.ui.common.phaseNameRes
import com.jjrapps.aquihaytomate.ui.theme.AquiHayTomateTheme
import com.jjrapps.aquihaytomate.ui.theme.BackgroundVoid
import com.jjrapps.aquihaytomate.ui.theme.ControlLabel
import com.jjrapps.aquihaytomate.ui.theme.ControlLabelLarge
import com.jjrapps.aquihaytomate.ui.theme.SurfacePressed
import com.jjrapps.aquihaytomate.ui.theme.SectionLabelStyle
import com.jjrapps.aquihaytomate.ui.theme.TextMuted
import com.jjrapps.aquihaytomate.ui.theme.TextPrimary
import com.jjrapps.aquihaytomate.ui.theme.phaseColorsOf

private val TOMATO_DIAMETER = 268.dp
private val TOMATO_DIAMETER_COMPACT = 224.dp
private val COMPACT_HEIGHT_THRESHOLD = 600.dp

private val TOMATO_TO_PHASE = 28.dp
private val PRIMARY_HEIGHT = 56.dp

/**
 * Minimum air above and below the control cluster in portrait, for when there is no free height to
 * distribute.
 */
private val CONTROLS_MIN_GAP = 10.dp
private val SCREEN_PADDING = 20.dp

/** Air under the status line at the bottom of the screen. See design-spec §5.1. */
private val STATUS_BOTTOM_MARGIN = 24.dp

/** Between the actions on the pomodoro and the two switches of the screen under them. */
private val CONTROLS_TO_TOGGLES = 16.dp

/** Reserved whether or not the secondary controls are showing, so the tomato does not jump. */
private val SECONDARY_ROW_HEIGHT = 48.dp

/**
 * Reserved for the status line, so nothing moves when "up next" goes away while ringing or wraps to a
 * second line beside a long cycle.
 */
private val STATUS_LINE_HEIGHT = 36.dp
private val STATUS_LINE_GAP = 16.dp
private const val NEXT_UP_MAX_LINES = 2

private val BUTTON_GAP = 10.dp

/** Between the two round switches: enough that they read as two, close enough to read as a pair. */
private val TOGGLE_GAP = 28.dp
private val CONTROL_WIDTH = 320.dp

/**
 * Landscape sizing. The tomato takes this much of the height it is offered — enough to stay the biggest
 * thing on screen, with room left for the phase label to breathe — and never grows past the portrait
 * diameter, so turning the phone does not make it bigger.
 */
private const val LANDSCAPE_TOMATO_FRACTION = 0.84f
private val LANDSCAPE_TOMATO_MIN = 140.dp
private val LANDSCAPE_COLUMN_GAP = 24.dp

/** Between the phase label and the actions under it, in landscape. */
private val LANDSCAPE_PHASE_TO_CONTROLS = 20.dp

/** Minimum air between the blocks of the landscape column, and the whole gap when it has to stack. */
private val LANDSCAPE_MIN_GAP = 10.dp

/**
 * How the free vertical space is spent in portrait.
 *
 * [SPACE_ABOVE_WEIGHT] goes above the tomato, and the rest is split **evenly above and below the control
 * cluster** — the actions and the two switches under them — which centres it in the gap between the
 * fruit and the status line at the bottom.
 */
private const val SPACE_ABOVE_WEIGHT = 1f
private const val CONTROLS_SLACK_WEIGHT = 0.675f

private const val CONTROL_FADE_MS = 150

@Composable
fun TimerScreen(
    modifier: Modifier = Modifier,
    viewModel: TimerViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    TimerContent(
        state = state,
        onPrimaryClick = viewModel::onPrimaryControlClick,
        onResetClick = viewModel::onResetClick,
        onSkipClick = viewModel::onSkipClick,
        onScreenAlwaysOnClick = viewModel::onScreenAlwaysOnClick,
        onVibrationOnlyClick = viewModel::onVibrationOnlyClick,
        modifier = modifier,
    )
}

/** Every action of the Timer screen, so the two layouts take one parameter instead of five. */
private class TimerActions(
    val onPrimaryClick: () -> Unit,
    val onResetClick: () -> Unit,
    val onSkipClick: () -> Unit,
    val onScreenAlwaysOnClick: () -> Unit,
    val onVibrationOnlyClick: () -> Unit,
)

@Composable
private fun TimerContent(
    state: TimerUiState,
    onPrimaryClick: () -> Unit,
    onResetClick: () -> Unit,
    onSkipClick: () -> Unit,
    onScreenAlwaysOnClick: () -> Unit,
    onVibrationOnlyClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val actions = TimerActions(
        onPrimaryClick = onPrimaryClick,
        onResetClick = onResetClick,
        onSkipClick = onSkipClick,
        onScreenAlwaysOnClick = onScreenAlwaysOnClick,
        onVibrationOnlyClick = onVibrationOnlyClick,
    )

    BoxWithConstraints(
        modifier = modifier.fillMaxSize().padding(horizontal = SCREEN_PADDING),
    ) {
        val landscape = maxWidth > maxHeight
        val diameter = when {
            // Landscape has width to spare and no height at all, so the tomato is sized off the height
            // it is given rather than off a fixed number, and the block turns into two columns.
            landscape -> (maxHeight * LANDSCAPE_TOMATO_FRACTION)
                .coerceIn(LANDSCAPE_TOMATO_MIN, TOMATO_DIAMETER)
            // 224 dp on a short screen, so the whole block still fits without clipping. See §5.1.
            maxHeight < COMPACT_HEIGHT_THRESHOLD -> TOMATO_DIAMETER_COMPACT
            else -> TOMATO_DIAMETER
        }

        when (state) {
            TimerUiState.Loading -> Unit
            is TimerUiState.Success -> {
                KeepScreenOn(state.keepScreenOn)

                if (landscape) {
                    TimerBlockLandscape(state, diameter, actions)
                } else {
                    TimerBlock(state, diameter, actions)
                }
            }
        }
    }
}

@Composable
private fun TimerBlock(
    state: TimerUiState.Success,
    diameter: Dp,
    actions: TimerActions,
) {
    val colors = phaseColorsOf(state.slotType)
    val primaryLabel = stringResource(state.primaryControl.labelRes)

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.weight(SPACE_ABOVE_WEIGHT))

        LiquidCountdown(
            timeText = state.timeText,
            fillFraction = state.fillFraction,
            colors = colors,
            contentDescription = tomatoContentDescription(state),
            // Tapping the tomato is the primary control: it is by far the biggest target on the screen.
            onClick = actions.onPrimaryClick,
            onClickLabel = primaryLabel,
            modifier = Modifier.size(diameter),
        )

        Spacer(Modifier.height(TOMATO_TO_PHASE))
        PhaseLabel(slotType = state.slotType, status = state.status, accent = colors.bright)

        // Equal slack on both sides: the cluster floats in the middle of what is left between the fruit
        // and the status line instead of hanging off the phase label.
        Spacer(Modifier.weight(CONTROLS_SLACK_WEIGHT))
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(vertical = CONTROLS_MIN_GAP),
        ) {
            TimerControls(state = state, primaryLabel = primaryLabel, actions = actions)
            Spacer(Modifier.height(CONTROLS_TO_TOGGLES))
            TimerToggles(state = state, accent = colors.bright, actions = actions)
        }
        Spacer(Modifier.weight(CONTROLS_SLACK_WEIGHT))

        StatusLine(state = state, accent = colors.bright)
        Spacer(Modifier.height(STATUS_BOTTOM_MARGIN))
    }
}

/**
 * The same block laid out as two columns, for a phone on its side.
 *
 * A phone on its side has around 370 dp of height, and the portrait column needs more than that: the
 * tomato alone eats two thirds of it. Two columns spend the width that landscape does have instead, and
 * the tomato stays the biggest thing on screen, which is the whole design. An open foldable, a hair
 * wider than tall under the tabs, gets it too, with the gaps grown to its height.
 */
@Composable
private fun TimerBlockLandscape(
    state: TimerUiState.Success,
    diameter: Dp,
    actions: TimerActions,
) {
    val colors = phaseColorsOf(state.slotType)
    val primaryLabel = stringResource(state.primaryControl.labelRes)

    Row(
        modifier = Modifier.fillMaxSize(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(LANDSCAPE_COLUMN_GAP),
    ) {
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.Center,
        ) {
            LiquidCountdown(
                timeText = state.timeText,
                fillFraction = state.fillFraction,
                colors = colors,
                contentDescription = tomatoContentDescription(state),
                onClick = actions.onPrimaryClick,
                onClickLabel = primaryLabel,
                modifier = Modifier.size(diameter),
            )
        }

        LandscapeColumn(modifier = Modifier.weight(1f).widthIn(max = CONTROL_WIDTH).fillMaxHeight()) {
            PhaseLabel(slotType = state.slotType, status = state.status, accent = colors.bright)
            TimerControls(state = state, primaryLabel = primaryLabel, actions = actions)
            TimerToggles(state = state, accent = colors.bright, actions = actions)
            StatusLine(state = state, accent = colors.bright)
        }
    }
}

/**
 * The right half of landscape, laid out against the height of the screen rather than as a stack:
 *
 * - the actions (`PAUSAR` / `REINICIAR` / `SALTAR`) **centred on the height**, level with the tomato,
 *   with the phase label just above them;
 * - the status line **pinned to the bottom**, with the same air under it as in portrait;
 * - the two switches **halfway** between the actions and the status line.
 *
 * Takes exactly four children in that order: phase, actions, switches, status. When the height is too
 * short for that — a phone on its side — it falls back to stacking them centred with fixed gaps, which is
 * the only arrangement that fits there.
 */
@Composable
private fun LandscapeColumn(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Layout(content = content, modifier = modifier) { measurables, constraints ->
        val childConstraints = constraints.copy(minWidth = 0, minHeight = 0)
        val (phase, controls, toggles, status) = measurables.map { it.measure(childConstraints) }
        val width = constraints.maxWidth
        val height = constraints.maxHeight
        val phaseGap = LANDSCAPE_PHASE_TO_CONTROLS.roundToPx()
        val minGap = LANDSCAPE_MIN_GAP.roundToPx()

        val controlsTop = (height - controls.height) / 2
        val controlsBottom = controlsTop + controls.height
        val phaseTop = controlsTop - phaseGap - phase.height
        val statusTop = height - STATUS_BOTTOM_MARGIN.roundToPx() - status.height
        val freeBelow = statusTop - controlsBottom - toggles.height
        val fits = phaseTop >= 0 && freeBelow >= 2 * minGap

        val tops = if (fits) {
            listOf(phaseTop, controlsTop, controlsBottom + freeBelow / 2, statusTop)
        } else {
            val total = phase.height + phaseGap + controls.height + toggles.height + status.height +
                2 * minGap
            var y = ((height - total) / 2).coerceAtLeast(0)
            listOf(phase, controls, toggles, status).mapIndexed { index, placeable ->
                val top = y
                y += placeable.height + if (index == 0) phaseGap else minGap
                top
            }
        }

        layout(width, height) {
            listOf(phase, controls, toggles, status).zip(tops).forEach { (placeable, top) ->
                placeable.placeRelative((width - placeable.width) / 2, top)
            }
        }
    }
}

@Composable
private fun TimerControls(
    state: TimerUiState.Success,
    primaryLabel: String,
    actions: TimerActions,
) {
    Column(
        modifier = Modifier.widthIn(max = CONTROL_WIDTH).fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(BUTTON_GAP),
    ) {
        TimerButton(
            label = primaryLabel,
            icon = if (state.primaryControl == PrimaryControl.PAUSE) {
                R.drawable.ic_notif_pause
            } else {
                R.drawable.ic_notif_play
            },
            onClick = actions.onPrimaryClick,
            primary = true,
        )

        // Reserve both slots during fades so the tomato and the remaining action stay put.
        Row(
            modifier = Modifier.fillMaxWidth().heightIn(min = SECONDARY_ROW_HEIGHT),
            horizontalArrangement = Arrangement.spacedBy(BUTTON_GAP),
        ) {
            AnimatedVisibility(
                visible = state.showReset,
                modifier = Modifier.weight(1f),
                enter = fadeIn(tween(CONTROL_FADE_MS)),
                exit = fadeOut(tween(CONTROL_FADE_MS)),
            ) {
                TimerButton(
                    stringResource(R.string.control_reset),
                    R.drawable.ic_notif_reset,
                    actions.onResetClick,
                )
            }
            AnimatedVisibility(
                visible = state.showSkip,
                modifier = Modifier.weight(1f),
                enter = fadeIn(tween(CONTROL_FADE_MS)),
                exit = fadeOut(tween(CONTROL_FADE_MS)),
            ) {
                TimerButton(
                    stringResource(R.string.control_skip),
                    R.drawable.ic_notif_skip,
                    actions.onSkipClick,
                )
            }
        }
    }
}

/**
 * The two switches of the screen: keep it on, and vibrate instead of ringing. They change how the app
 * behaves, not the pomodoro, so they sit under the actions as small round buttons that weigh less than
 * them, centred as a pair.
 */
@Composable
private fun TimerToggles(
    state: TimerUiState.Success,
    accent: Color,
    actions: TimerActions,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(TOGGLE_GAP)) {
        TimerToggleButton(
            label = stringResource(R.string.screen_always_on_label),
            icon = R.drawable.ic_screen_on,
            checked = state.screenAlwaysOn,
            accent = accent,
            contentDescription = stringResource(R.string.a11y_screen_always_on),
            onClick = actions.onScreenAlwaysOnClick,
        )
        TimerToggleButton(
            label = stringResource(R.string.vibration_only_label),
            icon = R.drawable.ic_vibration,
            checked = state.vibrationOnly,
            accent = accent,
            contentDescription = stringResource(
                if (state.vibrationOnlyFromSettings) {
                    R.string.a11y_vibration_only_from_settings
                } else {
                    R.string.a11y_vibration_only
                },
            ),
            onClick = actions.onVibrationOnlyClick,
        )
    }
}

/**
 * The bottom line of the screen: what comes next and where you are in the cycle. Both are readouts, not
 * actions, so they share one line instead of mixing with the buttons above.
 */
@Composable
private fun StatusLine(
    state: TimerUiState.Success,
    accent: Color,
) {
    Row(
        modifier = Modifier.widthIn(max = CONTROL_WIDTH).fillMaxWidth().heightIn(min = STATUS_LINE_HEIGHT),
        horizontalArrangement = Arrangement.spacedBy(STATUS_LINE_GAP),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        NextUpLine(state.nextSlot, modifier = Modifier.weight(1f))
        CycleDots(
            completed = state.completedInCycle,
            current = state.cyclePosition,
            total = state.pomodorosPerCycle,
            accent = accent,
        )
    }
}

@Composable
private fun TimerButton(
    label: String,
    @DrawableRes icon: Int,
    onClick: () -> Unit,
    primary: Boolean = false,
) {
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().heightIn(min = if (primary) PRIMARY_HEIGHT else SECONDARY_ROW_HEIGHT),
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (primary) TextPrimary else SurfacePressed,
            contentColor = if (primary) BackgroundVoid else TextPrimary,
        ),
        border = if (primary) null else BorderStroke(1.dp, TextMuted),
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
    ) {
        Icon(painterResource(icon), contentDescription = null, modifier = Modifier.size(if (primary) 24.dp else 20.dp))
        Spacer(Modifier.width(6.dp))
        Text(
            text = label,
            style = if (primary) ControlLabelLarge else ControlLabel,
            letterSpacing = 0.sp,
            textAlign = TextAlign.Center,
        )
    }
}

/**
 * `SIGUIENTE: DESCANSO · 5 MIN`, in the same `sectionLabel` as the headers of Settings.
 *
 * It answers the question the old screen left hanging — what happens when this runs out — which matters
 * most right at the end of a slot. Fed by the same pure planner as the ongoing notification, so the two
 * cannot disagree about what is coming. Absent while ringing; it may wrap to a second line beside a long
 * cycle, and the status line reserves the height for both.
 */
@Composable
private fun NextUpLine(nextSlot: NextSlot?, modifier: Modifier = Modifier) {
    Box(modifier = modifier, contentAlignment = Alignment.CenterStart) {
        if (nextSlot != null) {
            val text = stringResource(
                R.string.next_up,
                stringResource(phaseNameRes(nextSlot.type)),
                pluralStringResource(R.plurals.settings_minutes, nextSlot.minutes, nextSlot.minutes),
            )
            // A plain Text rather than the SectionLabel component: that one fills the width for the
            // trailing arrows of the charts.
            Text(
                text = text.uppercase(),
                style = SectionLabelStyle,
                color = TextMuted,
                maxLines = NEXT_UP_MAX_LINES,
            )
        }
    }
}

/** The label of the primary control, from docs/design-spec.md §5.1. */
private val PrimaryControl.labelRes: Int
    get() = when (this) {
        PrimaryControl.START -> R.string.control_start
        PrimaryControl.PAUSE -> R.string.control_pause
        PrimaryControl.RESUME -> R.string.control_resume
        PrimaryControl.START_BREAK -> R.string.control_start_break
        PrimaryControl.BACK_TO_WORK -> R.string.control_back_to_work
    }

/**
 * What a screen reader announces for the tomato: the phase, how far along the slot is, and the time
 * left spelled out — never the raw `18:42`, which is read as a ratio. See docs/design-spec.md §12.
 */
@Composable
private fun tomatoContentDescription(state: TimerUiState.Success): String {
    val phase = stringResource(phaseLabelRes(state.slotType, state.status))
    val elapsedPercent = ((1f - state.fillFraction) * 100).toInt().coerceIn(0, 100)
    val progress = stringResource(R.string.a11y_tomato_progress, phase, elapsedPercent)

    return "$progress. ${remainingSpokenText(state)}"
}

@Composable
private fun remainingSpokenText(state: TimerUiState.Success): String {
    val totalSeconds = TimerMath.displaySeconds(state.remainingMs)
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    val secondsText = pluralStringResource(R.plurals.a11y_seconds, seconds, seconds)

    return if (minutes > 0) {
        val minutesText = pluralStringResource(R.plurals.a11y_minutes, minutes, minutes)
        stringResource(R.string.a11y_remaining_with_minutes, minutesText, secondsText)
    } else {
        stringResource(R.string.a11y_remaining_seconds_only, secondsText)
    }
}

/**
 * Honours the "keep the screen on" setting, already resolved against the charger by the ViewModel.
 *
 * Set on the window through the view rather than with a wakelock: the flag is dropped automatically
 * when the window goes away, which a wakelock is not. `onDispose` clearing it is also what confines the
 * whole thing to this screen — leave the Timer tab and the display goes back to its normal timeout.
 */
@Composable
private fun KeepScreenOn(enabled: Boolean) {
    val view = LocalView.current
    DisposableEffect(enabled) {
        view.keepScreenOn = enabled
        onDispose { view.keepScreenOn = false }
    }
}

private fun previewState(
    status: TimerStatus = TimerStatus.RUNNING,
    slotType: SlotType = SlotType.FOCUS,
    timeText: String = "18:42",
    fillFraction: Float = 0.74f,
    primaryControl: PrimaryControl = PrimaryControl.PAUSE,
    nextSlot: NextSlot? = NextSlot(SlotType.SHORT_BREAK, 5),
    screenAlwaysOn: Boolean = false,
) = TimerUiState.Success(
    status = status,
    slotType = slotType,
    timeText = timeText,
    remainingMs = 18 * 60_000L + 42_000L,
    fillFraction = fillFraction,
    primaryControl = primaryControl,
    completedInCycle = 1,
    cyclePosition = 2,
    pomodorosPerCycle = 4,
    keepScreenOn = screenAlwaysOn,
    screenAlwaysOn = screenAlwaysOn,
    nextSlot = nextSlot,
)

@Preview(showBackground = true, backgroundColor = 0xFF000000, heightDp = 720)
@Composable
private fun TimerScreenRunningPreview() {
    AquiHayTomateTheme {
        TimerContent(
            previewState(),
            onPrimaryClick = {},
            onResetClick = {},
            onSkipClick = {},
            onScreenAlwaysOnClick = {},
            onVibrationOnlyClick = {},
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000, heightDp = 720)
@Composable
private fun TimerScreenIdlePreview() {
    AquiHayTomateTheme {
        TimerContent(
            previewState(
                status = TimerStatus.IDLE,
                timeText = "25:00",
                fillFraction = 1f,
                primaryControl = PrimaryControl.START,
            ),
            onPrimaryClick = {},
            onResetClick = {},
            onSkipClick = {},
            onScreenAlwaysOnClick = {},
            onVibrationOnlyClick = {},
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000, heightDp = 720)
@Composable
private fun TimerScreenBreakPreview() {
    AquiHayTomateTheme {
        TimerContent(
            previewState(
                slotType = SlotType.SHORT_BREAK,
                timeText = "04:07",
                fillFraction = 0.82f,
                // The screen toggle lit, in the amber of the break.
                screenAlwaysOn = true,
            ),
            onPrimaryClick = {},
            onResetClick = {},
            onSkipClick = {},
            onScreenAlwaysOnClick = {},
            onVibrationOnlyClick = {},
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000, heightDp = 720)
@Composable
private fun TimerScreenRingingPreview() {
    AquiHayTomateTheme {
        TimerContent(
            previewState(
                status = TimerStatus.RINGING,
                slotType = SlotType.SHORT_BREAK,
                timeText = "00:00",
                fillFraction = 0f,
                primaryControl = PrimaryControl.START_BREAK,
            ),
            onPrimaryClick = {},
            onResetClick = {},
            onSkipClick = {},
            onScreenAlwaysOnClick = {},
            onVibrationOnlyClick = {},
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000, heightDp = 560)
@Composable
private fun TimerScreenCompactPreview() {
    AquiHayTomateTheme {
        TimerContent(
            previewState(),
            onPrimaryClick = {},
            onResetClick = {},
            onSkipClick = {},
            onScreenAlwaysOnClick = {},
            onVibrationOnlyClick = {},
        )
    }
}

/** A phone on its side, which is where `SALTAR` used to fall off the bottom of the screen. */
@Preview(showBackground = true, backgroundColor = 0xFF000000, widthDp = 900, heightDp = 370)
@Composable
private fun TimerScreenLandscapePreview() {
    AquiHayTomateTheme {
        TimerContent(
            previewState(),
            onPrimaryClick = {},
            onResetClick = {},
            onSkipClick = {},
            onScreenAlwaysOnClick = {},
            onVibrationOnlyClick = {},
        )
    }
}

/** An open Galaxy Fold: a hair wider than tall under the tabs, so two columns with roomier gaps. */
@Preview(showBackground = true, backgroundColor = 0xFF000000, widthDp = 750, heightDp = 690)
@Composable
private fun TimerScreenFoldPreview() {
    AquiHayTomateTheme {
        TimerContent(
            previewState(),
            onPrimaryClick = {},
            onResetClick = {},
            onSkipClick = {},
            onScreenAlwaysOnClick = {},
            onVibrationOnlyClick = {},
        )
    }
}
