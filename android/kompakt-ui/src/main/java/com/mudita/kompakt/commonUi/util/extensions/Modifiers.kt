package com.mudita.kompakt.commonUi.util.extensions

import androidx.compose.foundation.clickable
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import com.mudita.kompakt.commonUi.util.NoRippleInteractionSource

/** Modifier nur anhängen, wenn die Bedingung zutrifft. */
fun Modifier.conditional(condition: Boolean, modifier: Modifier.() -> Modifier): Modifier =
    if (condition) then(modifier(Modifier)) else this

/** Klickbar ohne Ripple. */
fun Modifier.noRippleClick(enabled: Boolean = true, onClick: () -> Unit): Modifier = composed {
    clickable(
        interactionSource = NoRippleInteractionSource(),
        indication = null,
        enabled = enabled,
        onClick = onClick,
    )
}
