package com.mudita.kompakt.commonUi.util

import androidx.compose.foundation.interaction.Interaction
import androidx.compose.foundation.interaction.MutableInteractionSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

/**
 * Interaktionsquelle, die nichts meldet — damit Material keinen Ripple zeichnet.
 *
 * Auf E-Ink ist ein Ripple ein Vollbild-Neuzeichnen für einen Effekt, den das Panel
 * ohnehin nicht flüssig darstellt.
 */
class NoRippleInteractionSource : MutableInteractionSource {
    override val interactions: Flow<Interaction> = emptyFlow()
    override suspend fun emit(interaction: Interaction) = Unit
    override fun tryEmit(interaction: Interaction) = true
}
