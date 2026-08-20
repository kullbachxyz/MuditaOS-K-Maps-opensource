package com.mudita.kompakt.commonUi.components.appBar

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.ui.unit.dp
import com.mudita.kompakt.commonUi.KompaktTypography900
import com.mudita.kompakt.commonUi.components.KompaktIconButton
import com.mudita.mmd.components.divider.HorizontalDividerMMD
import com.mudita.mmd.components.top_app_bar.TopAppBarMMD

/**
 * Kopfzeile.
 *
 * MMDs eigene Trennlinie bleibt an — sie ist die der Systemapps. Die Höhe kommt über
 * den Modifier statt über MMDs Höhenparameter, damit dieser Nachbau nicht an einem
 * Parameternamen hängt, den nur das Original kennt.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KompaktTopAppBar(
    title: String,
    modifier: Modifier = Modifier,
    titleTextStyle: TextStyle = KompaktTypography900.titleMedium,
    navigationIconResId: Int? = null,
    onNavigationIconClick: () -> Unit = {},
    barHeight: Dp = 64.dp,
    actionView: @Composable RowScope.() -> Unit = {},
) {
    // Die Hoehe geht an MMDs eigenen Parameter, nicht an den Modifier: mit
    // Modifier.height() sass der Titel 27 px zu hoch (am Geraet gegen die
    // vorinstallierte App gemessen, y 55 statt 82) — MMD zentriert seinen Inhalt
    // selbst und kann das nur, wenn es die Hoehe kennt.
    //
    // MMDs eigene Trennlinie ist 1 dp, die des Originals 4 px = 3 dp
    // (dividerThicknessMedium, die Hauskonvention der App). Deshalb showDivider =
    // false und die Linie selbst gezogen.
    Column(modifier) {
        TopAppBarMMD(
            title = { Text(text = title, style = titleTextStyle) },
            navigationIcon = {
                if (navigationIconResId != null) {
                    KompaktIconButton(
                        // 26 dp statt der Voreinstellung: der Pfeil des Originals ist
                        // 35 px breit, mit 24 dp kamen 30 px heraus.
                        iconSize = 26.dp,
                        // end 15 dp: der Titel des Originals beginnt bei x 83,
                        // mit 8 dp begann er bei 74.
                        touchAreaPadding = PaddingValues(start = 12.dp, end = 15.dp),
                        iconResId = navigationIconResId,
                        onClick = onNavigationIconClick,
                    )
                }
            },
            actions = actionView,
            // Die 3 dp der Linie zaehlen beim Original zur Balkenhoehe; hier
            // steht sie darunter, also abziehen — sonst sitzt sie 4 px zu tief.
            expandedHeight = (barHeight - 3.dp).coerceAtLeast(0.dp),
            showDivider = false,
        )
        HorizontalDividerMMD(thickness = 3.dp)
    }
}
