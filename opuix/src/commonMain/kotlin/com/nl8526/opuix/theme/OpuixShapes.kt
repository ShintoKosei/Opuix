package com.nl8526.opuix.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Corner geometry tokens. Avoids 4dp/8dp sharp boxes; smallest control radius is 12dp,
 * standard cards are 20dp, dialogs/sheets are 24dp–42dp, and interactive CTAs/chips are 1000dp pills.
 */
@Immutable
data class OpuixShapes(
    val xs: RoundedCornerShape = RoundedCornerShape(12.dp),
    val sm: RoundedCornerShape = RoundedCornerShape(16.dp),
    val md: RoundedCornerShape = RoundedCornerShape(20.dp),
    val lg: RoundedCornerShape = RoundedCornerShape(24.dp),
    val xl: RoundedCornerShape = RoundedCornerShape(33.dp),
    val xxl: RoundedCornerShape = RoundedCornerShape(42.dp),
    val pill: RoundedCornerShape = RoundedCornerShape(1000.dp),
    val circle: Shape = CircleShape,
    val sheetTop: RoundedCornerShape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
    val raisedSheetTop: RoundedCornerShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    val sheetHeroTop: RoundedCornerShape = RoundedCornerShape(topStart = 42.dp, topEnd = 42.dp),
    val popover: RoundedCornerShape = RoundedCornerShape(24.dp),
    val popoverItem: RoundedCornerShape = RoundedCornerShape(12.dp),
    val composer: RoundedCornerShape = RoundedCornerShape(24.dp),
    val segmentedSingle: RoundedCornerShape = RoundedCornerShape(20.dp),
    val segmentedFirst: RoundedCornerShape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 2.dp, bottomEnd = 2.dp),
    val segmentedMiddle: RoundedCornerShape = RoundedCornerShape(2.dp),
    val segmentedLast: RoundedCornerShape = RoundedCornerShape(topStart = 2.dp, topEnd = 2.dp, bottomStart = 20.dp, bottomEnd = 20.dp),
    val connectedGroupStart: RoundedCornerShape = RoundedCornerShape(topStart = 22.dp, bottomStart = 22.dp, topEnd = 10.dp, bottomEnd = 10.dp),
    val connectedGroupMiddle: RoundedCornerShape = RoundedCornerShape(10.dp),
    val connectedGroupEnd: RoundedCornerShape = RoundedCornerShape(topStart = 10.dp, bottomStart = 10.dp, topEnd = 22.dp, bottomEnd = 22.dp),
    val asymmetricFrame: RoundedCornerShape = RoundedCornerShape(
        topStart = 42.dp,
        topEnd = 42.dp,
        bottomStart = 24.dp,
        bottomEnd = 24.dp,
    ),
) {
    /**
     * Computes concentric inner corner radius (`outerRadius - padding`, floored at `12.dp`).
     */
    fun nested(outerRadius: Dp, innerPadding: Dp): RoundedCornerShape {
        val r = (outerRadius - innerPadding).coerceAtLeast(12.dp)
        return RoundedCornerShape(r)
    }
}

val LocalOpuixShapes = staticCompositionLocalOf { OpuixShapes() }
