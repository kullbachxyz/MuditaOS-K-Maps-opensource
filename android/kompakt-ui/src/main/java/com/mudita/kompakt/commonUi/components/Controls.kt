package com.mudita.kompakt.commonUi.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mudita.kompakt.commonUi.colorBlack
import com.mudita.kompakt.commonUi.colorGray_11
import com.mudita.kompakt.commonUi.util.NoRippleInteractionSource
import com.mudita.kompakt.commonUi.util.extensions.noRippleClick
import com.mudita.mmd.components.radio_button.RadioButtonMMD
import com.mudita.mmd.components.switcher.SwitchMMD

/**
 * Symbolknopf ohne Ripple.
 *
 * Die Reihenfolge der ersten beiden Parameter ist nicht beliebig: mehrere Aufrufer
 * geben den Modifier benannt und die Ressourcen-Id danach positional mit.
 */
@Composable
fun KompaktIconButton(
    modifier: Modifier = Modifier,
    iconResId: Int,
    iconSize: Dp = 24.dp,
    touchAreaPadding: PaddingValues = PaddingValues(8.dp),
    enabled: Boolean = true,
    onClick: () -> Unit = {},
) {
    Box(
        modifier = modifier
            .padding(touchAreaPadding)
            .noRippleClick(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(iconResId),
            contentDescription = null,
            modifier = Modifier.size(iconSize),
            tint = if (enabled) colorBlack else colorGray_11,
        )
    }
}

/** Auswahlknopf — MMDs `RadioButtonMMD`, mit der Tippfläche von kompakt-ui darum. */
@Composable
fun KompaktRadioButton(
    isSwitchedOn: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 28.dp,
    touchAreaPadding: Dp = 8.dp,
    enabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit = {},
) {
    RadioButtonMMD(
        isSwitchedOn,
        { onCheckedChange(!isSwitchedOn) },
        modifier.padding(touchAreaPadding).size(size),
        enabled,
    )
}

/** Schalter — MMDs `SwitchMMD`. */
@Composable
fun KompaktSwitch(
    isSwitchedOn: Boolean,
    modifier: Modifier = Modifier,
    height: Dp = 30.dp,
    width: Dp = 48.dp,
    horizontalTouchAreaPadding: Dp = 16.dp,
    verticalTouchAreaPadding: Dp = 8.dp,
    enabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit = {},
) {
    SwitchMMD(
        isSwitchedOn,
        onCheckedChange,
        modifier
            .padding(horizontal = horizontalTouchAreaPadding, vertical = verticalTouchAreaPadding)
            .size(width = width, height = height),
    )
}
