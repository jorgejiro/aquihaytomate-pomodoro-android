package com.jjrapps.aquihaytomate.ui.common

import androidx.annotation.DrawableRes
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.jjrapps.aquihaytomate.R
import com.jjrapps.aquihaytomate.ui.theme.AmbarBright
import com.jjrapps.aquihaytomate.ui.theme.AquiHayTomateTheme
import com.jjrapps.aquihaytomate.ui.theme.BackgroundVoid
import com.jjrapps.aquihaytomate.ui.theme.SectionLabelStyle
import com.jjrapps.aquihaytomate.ui.theme.TextMuted
import com.jjrapps.aquihaytomate.ui.theme.TextSecondary
import com.jjrapps.aquihaytomate.ui.theme.TomateBright

private val CIRCLE_SIZE = 36.dp
private val ICON_SIZE = 17.dp
private val CIRCLE_TO_LABEL = 6.dp
private val RING_WIDTH = 1.dp

/** The touch target is at least this wide, whatever the label: 48 dp is the accessibility minimum. */
private val MIN_TOUCH_WIDTH = 64.dp

/**
 * A switch of the Timer screen — "screen always on", "vibration only" — drawn as a small round button
 * with its name underneath, the way the quick settings of the phone are.
 *
 * It is meant to weigh less than the actions on the pomodoro above it, but still read as a button: the
 * circle is what says "tap me", which the old dot-and-word toggle did not. The state is told by **fill**,
 * not by colour alone: off it is a ring in muted ink, on it is a solid disc in the phase accent with a
 * black icon, and the name turns the accent too. The whole column — circle and name — is the touch target,
 * well over 48 dp, and screen readers hear it as a switch.
 */
@Composable
fun TimerToggleButton(
    label: String,
    @DrawableRes icon: Int,
    checked: Boolean,
    accent: Color,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .widthIn(min = MIN_TOUCH_WIDTH)
            .clip(RoundedCornerShape(12.dp))
            .toggleable(value = checked, role = Role.Switch, onValueChange = { onClick() })
            .semantics { this.contentDescription = contentDescription }
            .padding(horizontal = 8.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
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
        Spacer(Modifier.height(CIRCLE_TO_LABEL))
        Text(
            text = label.uppercase(),
            style = SectionLabelStyle,
            color = if (checked) accent else TextMuted,
            textAlign = TextAlign.Center,
            maxLines = 1,
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun TimerToggleButtonPreview() {
    AquiHayTomateTheme {
        Row(horizontalArrangement = Arrangement.spacedBy(28.dp), modifier = Modifier.padding(16.dp)) {
            TimerToggleButton("Pantalla", R.drawable.ic_screen_on, false, TomateBright, "", {})
            TimerToggleButton("Vibración", R.drawable.ic_vibration, true, TomateBright, "", {})
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun TimerToggleButtonBreakPreview() {
    AquiHayTomateTheme {
        TimerToggleButton("Pantalla", R.drawable.ic_screen_on, true, AmbarBright, "", {}, Modifier.padding(16.dp))
    }
}
