package com.mudita.kompakt.commonUi

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import com.mudita.mmd.ThemeMMD
import com.mudita.mmd.black
import com.mudita.mmd.eInkColorScheme
import com.mudita.mmd.eInkTypography
import com.mudita.mmd.white
import com.mudita.kompakt.commonUi.components.button.KompaktButtonAttributes

/**
 * Farben.
 *
 * Schwarz und Weiß kommen aus MMD, damit sie dieselben sind wie in den Systemapps.
 * Die drei Grauwerte hat kompakt-ui, MMD führt sie nicht — die Zahl im Namen ist
 * die Stufe einer 16er-Rampe, hell aufsteigend. An den Fundstellen abgelesen:
 * `colorGray_5` und `colorGray_7` tragen Nebentext, `colorGray_11` steht für
 * „abgeschaltet". Auf dem 1-Bit-Panel werden sie ohnehin gerastert.
 */
val colorBlack: Color = black
val colorWhite: Color = white
val colorGray_5: Color = Color(0xFF555555)
val colorGray_7: Color = Color(0xFF777777)
val colorGray_11: Color = Color(0xFFBBBBBB)

/**
 * Zwei Schriftschnitte derselben Skala.
 *
 * MMD liefert eine Typography ([eInkTypography]); kompakt-ui teilt sie in einen
 * normalen und einen fetten Satz. 500 ist der Fließtext, 900 die Auszeichnung —
 * die Zahlen sind die Schriftstärken, und genau die werden hier gesetzt.
 */
val KompaktTypography500: Typography = eInkTypography.withWeight(FontWeight.Medium)
val KompaktTypography900: Typography = eInkTypography.withWeight(FontWeight.Black)

private fun Typography.withWeight(weight: FontWeight): Typography = Typography(
    displayLarge = displayLarge.copy(fontWeight = weight),
    displayMedium = displayMedium.copy(fontWeight = weight),
    displaySmall = displaySmall.copy(fontWeight = weight),
    headlineLarge = headlineLarge.copy(fontWeight = weight),
    headlineMedium = headlineMedium.copy(fontWeight = weight),
    headlineSmall = headlineSmall.copy(fontWeight = weight),
    titleLarge = titleLarge.copy(fontWeight = weight),
    titleMedium = titleMedium.copy(fontWeight = weight),
    titleSmall = titleSmall.copy(fontWeight = weight),
    bodyLarge = bodyLarge.copy(fontWeight = weight),
    bodyMedium = bodyMedium.copy(fontWeight = weight),
    bodySmall = bodySmall.copy(fontWeight = weight),
    labelLarge = labelLarge.copy(fontWeight = weight),
    labelMedium = labelMedium.copy(fontWeight = weight),
    labelSmall = labelSmall.copy(fontWeight = weight),
)

/**
 * Das Thema — Aufruf als `KompaktTheme { … }`, Zugriff auf die Maße als
 * `KompaktTheme.buttonStyle.large`. Funktion und Objekt tragen denselben Namen,
 * wie bei Material3s `MaterialTheme`.
 */
@Composable
fun KompaktTheme(content: @Composable () -> Unit) {
    ThemeMMD(eInkColorScheme, KompaktTypography500, content)
}

object KompaktTheme {
    val buttonStyle: ButtonStyle = ButtonStyle

    object ButtonStyle {
        val small: KompaktButtonAttributes = KompaktButtonAttributes.Small
        val medium: KompaktButtonAttributes = KompaktButtonAttributes.Medium
        val large: KompaktButtonAttributes = KompaktButtonAttributes.Large
    }
}
