package com.mudita.kompakt.commonUi.components.progress

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mudita.mmd.components.progress_indicator.CircularProgressIndicatorMMD

/**
 * Wartesymbol.
 *
 * MMDs Kreisanzeige; auf E-Ink bleibt sie bewusst grob getaktet, ein flüssiger Ring
 * wäre nur ein Dauerneuzeichnen.
 */
@Composable
fun KompaktAnimatedLoader(modifier: Modifier = Modifier) {
    CircularProgressIndicatorMMD(modifier.size(32.dp))
}
