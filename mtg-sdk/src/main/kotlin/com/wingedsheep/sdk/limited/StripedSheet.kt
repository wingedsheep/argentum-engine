package com.wingedsheep.sdk.limited

import com.wingedsheep.sdk.model.CardDefinition
import kotlin.random.Random

/**
 * An uncut print sheet collated in stripes, as the Belgian printer packed Magic from Alpha on: a pack holds
 * [slots] cards that lay next to each other on the sheet, not independent draws.
 *
 * Cards come off the sheet in a stripe a few rows high: each column bottom to top, the columns right to left. The
 * next stripe lies directly above, the sheet wrapping around top to bottom, and its height is the next of
 * [stripeHeights], which repeats. A pack starts at any point of that sequence, each equally likely, so a card still
 * opens exactly as often as it is printed on the sheet. What changes is its company: the sheet's own layout decides
 * which cards share a pack, and a card printed twice close together can open twice in one pack.
 *
 * The method was worked out by Tavis King and by The Collation Project (https://www.lethe.xyz/mtg/collation/striped-collation.html).
 * [PrintSheet] is the fallback for a sheet whose counts are known but whose layout isn't.
 *
 * @property rows The back-cut sheet, top row first and left to right; every position holds a card name.
 * @property splitAfterRow The printer cut this sheet in two after this many rows and collated each half as a sheet of
 *   its own (Legends' "A" and "B" uncommons): a pack opens from one half, chosen in proportion to its size.
 */
data class StripedSheet(
    override val slots: Int,
    val rows: List<List<String>>,
    val stripeHeights: List<Int>,
    val splitAfterRow: Int? = null,
) : BoosterSheet {

    private val parts: List<List<List<String>>> =
        if (splitAfterRow == null) listOf(rows) else listOf(rows.take(splitAfterRow), rows.drop(splitAfterRow))

    init {
        require(slots >= 0) { "slots must be non-negative" }
        require(rows.isNotEmpty() && rows.first().isNotEmpty() && rows.all { it.size == rows.first().size }) {
            "A sheet is a non-empty rectangle of cards"
        }
        require(parts.all { it.isNotEmpty() }) { "splitAfterRow must leave rows on both halves" }
        require(stripeHeights.isNotEmpty() && stripeHeights.all { height -> height > 0 && parts.all { height <= it.size } }) {
            "Every stripe must fit on the sheet"
        }
    }

    override val cardCounts: Map<String, Int> = rows.flatten().groupingBy { it }.eachCount()

    /** Cards missing from [cards] (banned, unimplemented) are passed over, and the next one on the sheet opens instead. */
    override fun open(cards: Map<String, List<CardDefinition>>, opened: Set<String>, random: Random): List<CardDefinition> {
        val part = weightedPick(parts, random) { it.size } ?: return emptyList()
        return walk(part, random).mapNotNull { cards[it]?.random(random) }.take(slots).toList()
    }

    /** The names on [part] in the order they are packed, from a random point, until every position has come by. */
    private fun walk(part: List<List<String>>, random: Random): Sequence<String> = sequence {
        val columns = part.first().size
        var stripe = weightedPick(stripeHeights.indices.toList(), random) { stripeHeights[it] } ?: return@sequence
        var top = random.nextInt(part.size)
        var position = random.nextInt(columns * stripeHeights[stripe])
        // Stripes stack without gaps, so this many rows pass over the whole sheet even after starting mid-stripe.
        var rowsLeft = part.size + 2 * stripeHeights.max()
        while (rowsLeft > 0) {
            val height = stripeHeights[stripe]
            while (position < columns * height) {
                val row = (top + height - 1 - position % height) % part.size
                yield(part[row][columns - 1 - position / height])
                position++
            }
            rowsLeft -= height
            position = 0
            stripe = (stripe + 1) % stripeHeights.size
            top = (top - stripeHeights[stripe]).mod(part.size)
        }
    }
}
