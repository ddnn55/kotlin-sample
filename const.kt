package co.dn5.snailjet.app.snailcore

import kotlin.math.roundToInt

/************************** OTHER STUFF ***************************************/
val ONE_MEGABYTE: Long = 1024 * 1024

const val MAX_RECENT_ADDRESSES_TO_FETCH: UInt = 50u
const val MAX_HISTORY_ENTRIES_TO_FETCH: UInt = 100u

/************************** POSTCARD RENDERING ********************************/
const val POSTCARD_BLEED_WIDTH: Inches = 6.25
const val POSTCARD_BLEED_HEIGHT: Inches = 4.25
const val POSTCARD_DPI: Int = 300

val postcardBleedPixelWidth: Int = (POSTCARD_BLEED_WIDTH * POSTCARD_DPI.toDouble()).roundToInt()
val postcardBleedPixelHeight: Int = (POSTCARD_BLEED_HEIGHT * POSTCARD_DPI.toDouble()).roundToInt()

val POSTCARD_SAFE_MARGIN: Inches = 0.375 / 2.0
val edgeMarginInches = 0.15
val SAFE_MARGIN_PIXELS = POSTCARD_SAFE_MARGIN * POSTCARD_DPI.toDouble()
val SNAIL_MARK_PLACED_WIDTH = 223.toDouble()
val POSTCARD_NOTE_WIDTH: Inches = 2.30
val noteTextWidth = POSTCARD_NOTE_WIDTH * POSTCARD_DPI.toDouble()
val noteTextHeight = (POSTCARD_BLEED_HEIGHT - 2.toDouble() * (POSTCARD_SAFE_MARGIN + edgeMarginInches)) * POSTCARD_DPI.toDouble()
val noteTextLeftInches = POSTCARD_SAFE_MARGIN + edgeMarginInches
val noteTextTopInches = POSTCARD_SAFE_MARGIN + edgeMarginInches

val noteTextLeftPixels = noteTextLeftInches * POSTCARD_DPI.toDouble()
val noteTextTopPixels = noteTextTopInches * POSTCARD_DPI.toDouble()

val markLeft = postcardBleedPixelWidth - SAFE_MARGIN_PIXELS - edgeMarginInches * POSTCARD_DPI.toDouble() - SNAIL_MARK_PLACED_WIDTH
val markTop = SAFE_MARGIN_PIXELS + edgeMarginInches * POSTCARD_DPI.toDouble()

val toAddressPreviewInchesBounds = Bounds(
    2.875,
    1.972,
    POSTCARD_BLEED_WIDTH - POSTCARD_SAFE_MARGIN * 2,
    POSTCARD_BLEED_HEIGHT - POSTCARD_SAFE_MARGIN * 2
)
val toAddressPreviewPixelBounds = toAddressPreviewInchesBounds.scaled(POSTCARD_DPI.toDouble())

