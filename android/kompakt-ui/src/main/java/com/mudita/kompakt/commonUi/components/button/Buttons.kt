package com.mudita.kompakt.commonUi.components.button

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mudita.kompakt.commonUi.KompaktTypography900
import com.mudita.mmd.components.buttons.ButtonMMD
import com.mudita.mmd.components.buttons.OutlinedButtonMMD

/**
 * Die drei Knopfgrößen.
 *
 * Form, Farbe und Rahmen kommen aus MMD und werden hier bewusst nicht überschrieben —
 * das ist der Punkt, an dem der Nachbau sonst vom Original abdriftet. Hier stehen nur
 * die Maße, die kompakt-ui zusätzlich führt: Mindesthöhe, Schriftgröße, Symbolgröße.
 */
enum class KompaktButtonAttributes(
    val height: Dp,
    val fontSize: TextUnit,
    val iconSize: Dp,
) {
    Small(height = 32.dp, fontSize = 14.sp, iconSize = 16.dp),
    Medium(height = 44.dp, fontSize = 16.sp, iconSize = 20.dp),
    Large(height = 56.dp, fontSize = 18.sp, iconSize = 24.dp),
}

/** Gefüllt — MMDs `ButtonMMD`. */
@Composable
fun KompaktPrimaryButton(
    text: String,
    modifier: Modifier = Modifier,
    size: KompaktButtonAttributes = KompaktButtonAttributes.Large,
    iconResId: Int? = null,
    enabled: Boolean = true,
    onClick: () -> Unit = {},
) {
    ButtonMMD(
        onClick = onClick,
        modifier = modifier.defaultMinSize(minHeight = size.height),
        enabled = enabled,
    ) {
        ButtonContent(text, iconResId, size)
    }
}

/** Umrandet — MMDs `OutlinedButtonMMD`. */
@Composable
fun KompaktSecondaryButton(
    text: String,
    modifier: Modifier = Modifier,
    attributes: KompaktButtonAttributes = KompaktButtonAttributes.Large,
    iconResId: Int? = null,
    enabled: Boolean = true,
    onClick: () -> Unit = {},
) {
    OutlinedButtonMMD(
        onClick = onClick,
        modifier = modifier.defaultMinSize(minHeight = attributes.height),
        enabled = enabled,
    ) {
        ButtonContent(text, iconResId, attributes)
    }
}

@Composable
private fun ButtonContent(text: String, iconResId: Int?, attributes: KompaktButtonAttributes) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        if (iconResId != null) {
            Icon(
                painter = painterResource(iconResId),
                contentDescription = null,
                modifier = Modifier.size(attributes.iconSize),
            )
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = KompaktTypography900.labelLarge.copy(fontSize = attributes.fontSize),
        )
    }
}
