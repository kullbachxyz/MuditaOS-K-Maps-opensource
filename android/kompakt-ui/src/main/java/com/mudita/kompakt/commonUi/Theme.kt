package com.mudita.kompakt.commonUi

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.isSpecified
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
 * normalen und einen fetten Satz. 500 ist der Fliesstext, 900 die Auszeichnung —
 * die Zahlen sind die Schriftstaerken.
 *
 * MMDs Skala ist kleiner als die von kompakt-ui, und zwar ungleichmaessig. Die
 * Faktoren unten sind an der vorinstallierten Maps-App abgemessen: derselbe Text in
 * beiden Fassungen, Breite in Pixeln aus je einem Bildschirmfoto (480x800, 213 dpi).
 *
 *   "Einstellungen"            titleMedium   199 : 156 px  = 1,28
 *   "Menue"                    titleMedium    83 :  65 px  = 1,28
 *   "Bildschirm ist immer an"  labelMedium   287 : 197 px  = 1,46
 *   "Speicher"                 labelMedium   108 :  73 px  = 1,48
 *   "Massseinheiten"           labelMedium   175 : 120 px  = 1,46
 *
 * Fuer die uebrigen Stile gibt es keine Messung — sie stehen auf dem allgemeinen
 * Faktor und sind damit ausdruecklich geraten. Wer einen davon auf dem Schirm sieht
 * und schief findet, misst ihn nach demselben Muster nach und traegt ihn hier ein.
 */
private const val SKALA = 1.46f          // Voreinstellung fuer alles Ungemessene
private const val SKALA_TITEL = 1.21f    // titleMedium
private const val SKALA_LABEL_M = 1.38f  // labelMedium
private const val SKALA_BODY_M = 1.16f   // bodyMedium
private const val SKALA_LABEL_L = 1.16f  // labelLarge, mit bodyMedium gleichgesetzt
private const val SKALA_LABEL_S = 1.32f  // labelSmall

val KompaktTypography500: Typography = eInkTypography.kompaktSkala(FontWeight.Medium)
val KompaktTypography900: Typography = eInkTypography.kompaktSkala(FontWeight.Black)

private fun Typography.kompaktSkala(weight: FontWeight): Typography {
    fun TextStyle.k(faktor: Float = SKALA): TextStyle = copy(
        fontWeight = weight,
        fontSize = fontSize * faktor,
        lineHeight = if (lineHeight.isSpecified) lineHeight * faktor else lineHeight,
    )
    return Typography(
        displayLarge = displayLarge.k(),
        displayMedium = displayMedium.k(),
        displaySmall = displaySmall.k(),
        headlineLarge = headlineLarge.k(),
        headlineMedium = headlineMedium.k(),
        headlineSmall = headlineSmall.k(),
        titleLarge = titleLarge.k(),
        titleMedium = titleMedium.k(SKALA_TITEL),
        titleSmall = titleSmall.k(),
        bodyLarge = bodyLarge.k(),
        bodyMedium = bodyMedium.k(SKALA_BODY_M),
        bodySmall = bodySmall.k(),
        labelLarge = labelLarge.k(SKALA_LABEL_L),
        labelMedium = labelMedium.k(SKALA_LABEL_M),
        labelSmall = labelSmall.k(SKALA_LABEL_S),
    )
}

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
