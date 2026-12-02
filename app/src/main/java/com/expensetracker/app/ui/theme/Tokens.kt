package com.expensetracker.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

// The Kharcha design system's spacing, corner and size tokens, named as in its tokens.json
// (`space-20` is Space.S20, `radius-chip` is Corners.Chip). Values are the ones the screens
// already used; naming them is what stops them drifting apart again.

/** Spacing steps, in dp. Only the values the layouts actually use. */
object Space {
    /** Minimum bar height in SpendingBars, so a tiny bucket still shows. */
    val S2 = 2.dp
    val S4 = 4.dp
    /** Icon-to-label gap in the Offline badge. */
    val S6 = 6.dp
    /** Gap between chips; BackBar's inset, which lines its arrow up with the 20dp gutter. */
    val S8 = 8.dp
    /** TransactionRow vertical padding. */
    val S10 = 10.dp
    /** Avatar-to-text gap; ScreenHeader vertical padding; badge side padding. */
    val S12 = 12.dp
    val S14 = 14.dp
    /** Between stacked cards and sections. */
    val S16 = 16.dp
    /** AppCard's default inner padding. */
    val S18 = 18.dp
    /** The content gutter: screens, rows, the chip row and the FAB inset all sit 20dp in. */
    val S20 = 20.dp
    /** The Summary card's inner padding. */
    val S22 = 22.dp
    val S24 = 24.dp
    /** Spacer under scrolling lists so the FAB never covers the last row. */
    val S96 = 96.dp
}

/** Corner radii. The M3 scale (extraSmall…extraLarge) is also installed as MaterialTheme.shapes. */
object Corners {
    /** Canvas corner radius for SpendingBars bars and legend squares. */
    val BarRadius = 3.dp

    val Bar = RoundedCornerShape(BarRadius)
    /** Onboarding's progress track: a pill at its 10dp height. */
    val Progress = RoundedCornerShape(5.dp)
    val ExtraSmall = RoundedCornerShape(6.dp)
    val Small = RoundedCornerShape(12.dp)
    /** Fields and option tiles in the edit sheet and the review card. */
    val Field = RoundedCornerShape(14.dp)
    val Medium = RoundedCornerShape(16.dp)
    /** Filter chips. Deliberately off the button scale so chips don't read as buttons. */
    val Chip = RoundedCornerShape(18.dp)
    /** Cards and the FAB. */
    val Large = RoundedCornerShape(20.dp)
    /** The Privacy Center card. */
    val Privacy = RoundedCornerShape(22.dp)
    /** The Summary (hero) card and the search field. */
    val Hero = RoundedCornerShape(24.dp)
    /** Buttons: a full pill at the 56dp button height. */
    val ExtraLarge = RoundedCornerShape(28.dp)
    /** MerchantAvatar: 32% of its side. */
    val Avatar = RoundedCornerShape(percent = 32)
}

/** Fixed component dimensions. */
object Sizes {
    /** Minimum touch target. */
    val Touch = 48.dp
    /** BackBar height. */
    val TopBar = 56.dp
    /** The Offline badge's visual height. */
    val Badge = 32.dp
    /** MerchantAvatar's default side. */
    val Avatar = 40.dp
    /** DonutChart ring thickness. */
    val DonutStroke = 18.dp
    /** The widest a SpendingBars bar gets. */
    val BarMax = 28.dp
    /** Every border and divider. */
    val Hairline = 1.dp
}
