package com.jjrapps.aquihaytomate.ui.common

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jjrapps.aquihaytomate.R
import com.jjrapps.aquihaytomate.ui.theme.AmbarBright
import com.jjrapps.aquihaytomate.ui.theme.AquiHayTomateTheme
import com.jjrapps.aquihaytomate.ui.theme.BackgroundVoid
import com.jjrapps.aquihaytomate.ui.theme.ControlLabel
import com.jjrapps.aquihaytomate.ui.theme.TextMuted
import com.jjrapps.aquihaytomate.ui.theme.TextSecondary
import com.jjrapps.aquihaytomate.ui.theme.TomateBright

private val TOUCH_HEIGHT = 48.dp
private val ICON_SIZE = 18.dp
private val ICON_GAP = 6.dp

/**
 * A switch of the Timer screen — "screen always on", "vibration only" — drawn as a pill button.
 *
 * The old screen toggle was a dot and a word with no box, and it did not read as something to tap. This
 * one has the shape of the action buttons above it, so it is obviously a button, and tells its state by
 * **fill**, not by colour alone: off it is an outline in muted ink, on it is a solid pill in the phase
 * accent with black ink. Screen readers hear it as a switch, with its on/off state.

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
    val on = stringResource(R.string.a11y_state_on)
    val off = stringResource(R.string.a11y_state_off)

    OutlinedButton(
        onClick = onClick,
        modifier = modifier
            .heightIn(min = TOUCH_HEIGHT)
            .semantics {
                this.contentDescription = contentDescription
                role = Role.Switch
                toggleableState = ToggleableState(checked)
                stateDescription = if (checked) on else off
            },
        shape = CircleShape,
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = if (checked) accent else Color.Transparent,
            contentColor = if (checked) BackgroundVoid else TextSecondary,
        ),
        border = BorderStroke(1.dp, if (checked) accent else TextMuted),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
    ) {
        Icon(painterResource(icon), contentDescription = null, modifier = Modifier.size(ICON_SIZE))
        Spacer(Modifier.width(ICON_GAP))
        Text(
            text = label,
            style = ControlLabel,
            fontSize = 15.sp,
            letterSpacing = 0.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun TimerToggleButtonPreview() {
    AquiHayTomateTheme {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            TimerToggleButton(
                label = "Pantalla",
                icon = R.drawable.ic_screen_on,
                checked = false,
                accent = TomateBright,
                contentDescription = "",
                onClick = {},
                modifier = Modifier.weight(1f),
            )
            TimerToggleButton(
                label = "Vibración",
                icon = R.drawable.ic_vibration,
                checked = true,
                accent = TomateBright,
                contentDescription = "",
                onClick = {},
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun TimerToggleButtonBreakPreview() {
    AquiHayTomateTheme {
        TimerToggleButton(
            label = "Pantalla",
            icon = R.drawable.ic_screen_on,
            checked = true,
            accent = AmbarBright,
            contentDescription = "",
            onClick = {},
        )
    }
}
