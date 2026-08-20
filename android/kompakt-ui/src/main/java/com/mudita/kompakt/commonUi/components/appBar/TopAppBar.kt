package com.mudita.kompakt.commonUi.components.appBar

import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.height
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mudita.kompakt.commonUi.KompaktTypography900
import com.mudita.kompakt.commonUi.components.KompaktIconButton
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
    TopAppBarMMD(
        title = { Text(text = title, style = titleTextStyle) },
        modifier = modifier.height(barHeight),
        navigationIcon = {
            if (navigationIconResId != null) {
                KompaktIconButton(
                    iconResId = navigationIconResId,
                    onClick = onNavigationIconClick,
                )
            }
        },
        actions = actionView,
    )
}
