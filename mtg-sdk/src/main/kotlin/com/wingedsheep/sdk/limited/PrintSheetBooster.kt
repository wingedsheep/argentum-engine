package com.wingedsheep.sdk.limited

import com.wingedsheep.sdk.model.CardDefinition
import kotlin.random.Random

/** A paper print sheet that fills [slots] of a [PrintSheetBooster]'s pack. */
interface BoosterSheet {
    val slots: Int

    /** Each card name with the number of times it appears on the sheet (all its art variants summed). */
    val cardCounts: Map<String, Int>

    /**
     * The cards this sheet puts in one pack.
     *
     * @param cards The openable cards by name, each with its art variants; a name not in here can't open.
     * @param opened Names the pack's earlier sheets already opened.
     */
    fun open(cards: Map<String, List<CardDefinition>>, opened: Set<String>, random: Random): List<CardDefinition>
}

/**
 * A print sheet of which only the print runs are known, not the layout: a pack slot opens a name with probability
 * proportional to its count, and never repeats a name within the pack. See [StripedSheet] for a sheet whose layout
 * is known.
 */
data class PrintSheet(override val slots: Int, override val cardCounts: Map<String, Int>) : BoosterSheet {
    init {
        require(slots >= 0) { "slots must be non-negative" }
        require(cardCounts.values.all { it > 0 }) { "Every card on a print sheet appears at least once" }
    }

    override fun open(cards: Map<String, List<CardDefinition>>, opened: Set<String>, random: Random): List<CardDefinition> {
        val used = opened.toHashSet()
        return List(slots) {
            val available = cardCounts.entries.filter { it.key in cards && it.key !in used }
            weightedPick(available, random) { it.value }?.let { picked ->
                used.add(picked.key)
                cards.getValue(picked.key).random(random)
            }
        }.filterNotNull()
    }
}

/**
 * Booster collated straight from print sheets, for the early sets whose packs predate rarity
 * slots: Arabian Nights, Antiquities, The Dark and Fallen Empires opened 8-card packs of 6 cards
 * from the common sheet and 2 from the uncommon sheet, and a card's frequency was the number of
 * times it was printed on its sheet (Arabian Nights' Flying Men is C5, its Fishliver Oil C3+C1).
 * Scryfall's "rare" for these sets is a scarcer card on the uncommon sheet, so a rarity-slot
 * booster can't express them.
 *
 * [StandardBooster] draws uniformly within a rarity and [LandSlotBooster] weights a single named
 * slot; neither takes a per-name print run across every slot, which is this type's axis. A name on
 * no sheet is never opened; a name on two (Antiquities' Strip Mine) can come from either. Banned or
 * missing cards simply drop off their sheet.
 *
 * @property basicLands The set's basic lands, for sheets that print them among the spells — Alpha and Beta filled the
 *   gaps on all three of theirs with basics, so an Island can sit in the rare slot. The generator strips basics from
 *   the pool, so they are passed here. A basic opens in any of its arts.
 */
data class PrintSheetBooster(
    val sheets: List<BoosterSheet>,
    val basicLands: List<CardDefinition> = emptyList(),
) : BoosterStrategy {
    init {
        require(basicLands.all { it.typeLine.isBasicLand }) { "basicLands must be basic lands" }
    }

    override fun generate(pool: List<CardDefinition>, random: Random): List<CardDefinition> {
        val cards = pool.associateBy { it.name }.mapValues { listOf(it.value) } + basicLands.groupBy { it.name }
        val booster = mutableListOf<CardDefinition>()
        for (sheet in sheets) {
            booster += sheet.open(cards, booster.mapTo(hashSetOf()) { it.name }, random)
        }
        return booster
    }
}
