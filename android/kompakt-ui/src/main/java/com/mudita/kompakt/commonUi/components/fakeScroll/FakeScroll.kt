package com.mudita.kompakt.commonUi.components.fakeScroll

import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.mudita.mmd.components.lazy.LazyColumnMMD

/**
 * Liste mit MMDs Scroll-Anzeige.
 *
 * „Fake scroll" heißt sie, weil das Panel keinen mitlaufenden Balken zeichnet: MMD malt
 * eine Anzeige über den Inhalt und scrollt in Zeilen statt in Pixeln. Genau das liefert
 * `LazyColumnMMD`, deshalb ist hier nichts nachzubauen.
 *
 * Der Modifier steht vorn, weil Aufrufer ihn positional übergeben
 * (`KompaktLazyFakeScroll(Modifier.weight(1f)) { … }`).
 */
@Composable
fun KompaktLazyFakeScroll(
    modifier: Modifier = Modifier,
    listState: LazyListState = rememberLazyListState(),
    content: LazyListScope.() -> Unit,
) {
    LazyColumnMMD(modifier = modifier, state = listState, content = content)
}

/**
 * Ob die Liste überhaupt scrollen kann — die Zeilen passen sonst vollständig auf den
 * Schirm, und dann sollen die Aufrufer ihre Randabstände anders setzen.
 */
val LazyListState.canScroll: Boolean
    get() = layoutInfo.totalItemsCount > layoutInfo.visibleItemsInfo.size ||
        canScrollForward || canScrollBackward
