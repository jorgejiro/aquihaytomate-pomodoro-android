package com.jjrapps.aquihaytomate.ui.common

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.jjrapps.aquihaytomate.R
import com.jjrapps.aquihaytomate.ui.theme.AmbarBright
import com.jjrapps.aquihaytomate.ui.theme.AquiHayTomateTheme
import com.jjrapps.aquihaytomate.ui.theme.BackgroundVoid
import com.jjrapps.aquihaytomate.ui.theme.TextMuted
import com.jjrapps.aquihaytomate.ui.theme.TextSecondary
import com.jjrapps.aquihaytomate.ui.theme.TomateBright

private val CIRCLE_SIZE = 36.dp
private val ICON_SIZE = 17.dp
private val RING_WIDTH = 1.dp

/** The touch target: 48 dp is the accessibility minimum, and the circle sits centred in it. */
val TIMER_TOGGLE_TOUCH_SIZE = 48.dp

/**
 * A switch of the Timer screen — "screen always on", "vibration only" — drawn as a small round icon
 * button that sits in a top corner of the screen, out of the way of the pomodoro.
 *
 * There is no visible name: the icon and the corner are enough once learnt, and the text under the pair
 * made them weigh as much as the actions. The state is told by **fill**, not by colour alone: off it is
 * a ring in muted ink, on it is a solid disc in the phase accent with a black icon. The touch target is
 * 48 dp, and screen readers hear it as a switch with [contentDescription] as its name.
 */
@Composable
fun TimerToggleButton(
    @DrawableRes icon: Int,
    checked: Boolean,
    accent: Color,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(TIMER_TOGGLE_TOUCH_SIZE)
            .clip(CircleShape)
            .toggleable(value = checked, role = Role.Switch, onValueChange = { onClick() })
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(CIRCLE_SIZE)
                .clip(CircleShape)
                .then(
                    if (checked) {
                        Modifier.background(accent)
                    } else {
                        Modifier.border(RING_WIDTH, TextMuted, CircleShape)
                    },
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(icon),
                contentDescription = null,
                tint = if (checked) BackgroundVoid else TextSecondary,
                modifier = Modifier.size(ICON_SIZE),
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun TimerToggleButtonPreview() {
    AquiHayTomateTheme {
        Row(horizontalArrangement = Arrangement.spacedBy(28.dp), modifier = Modifier.padding(16.dp)) {
            TimerToggleButton(R.drawable.ic_screen_on, false, TomateBright, "", {})
            TimerToggleButton(R.drawable.ic_vibration, true, TomateBright, "", {})
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun TimerToggleButtonBreakPreview() {
    AquiHayTomateTheme {
        TimerToggleButton(R.drawable.ic_screen_on, true, AmbarBright, "", {}, Modifier.padding(16.dp))
    }
}
