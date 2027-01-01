package com.wingedsheep.mtg.sets.definitions.isd

import com.wingedsheep.mtg.sets.discovery.CardDiscovery
import com.wingedsheep.sdk.limited.BoosterStrategy
import com.wingedsheep.sdk.limited.DedicatedSlot
import com.wingedsheep.sdk.limited.DedicatedSlotBooster
import com.wingedsheep.sdk.limited.SheetSelector
import com.wingedsheep.sdk.limited.StandardBooster
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.MtgSet
import com.wingedsheep.sdk.model.Printing
import com.wingedsheep.sdk.model.Rarity

/**
 * Innistrad (2011)
 *
 * Innistrad, every card authored.
 *
 * Set Code: ISD
 * Release Date: 2011-09-30
 */
object InnistradSet : MtgSet {

    override val code = "ISD"
    override val displayName = "Innistrad"
    override val releaseDate = "2011-09-30"
    override val block = "Innistrad"

    /**
     * Draft Booster: 9 single-faced commons, 3 single-faced uncommons, a single-faced rare or mythic, a basic land,
     * and a double-faced card of any rarity in its own slot (it replaced a common). The double-faced sheet holds
     * 121 cards: each of the 6 commons 11 times, each of the 7 uncommons 6 times, each of the 6 rares twice and
     * the 1 mythic once — 66 : 42 : 12 : 1. The basic land is supplied at deck building, and the traditional foil
     * that replaced a common in 9 packs in 40 is not modelled. Figures from taw/magic-search-engine
     * `data/boosters/isd/draft.yaml` (after the WotC Card Set Archive and the MTG Salvation sheet count).
     */
    override val boosterStrategy: BoosterStrategy by lazy {
        DedicatedSlotBooster(
            base = StandardBooster(commons = 9, uncommons = 3, commonOfEachColorChance = 0.3),
            slots = listOf(
                DedicatedSlot(
                    SheetSelector.DoubleFaced,
                    mapOf(
                        Rarity.COMMON to 6.0 * 11,
                        Rarity.UNCOMMON to 7.0 * 6,
                        Rarity.RARE to 6.0 * 2,
                        Rarity.MYTHIC to 1.0 * 1,
                    ),
                ),
            ),
        )
    }

    override val cards: List<CardDefinition> by lazy {
        CardDiscovery.findIn(CARDS_PACKAGE)
    }

    override val basicLands: List<CardDefinition> by lazy {
        CardDiscovery.findBasicLandsIn(CARDS_PACKAGE, code)
    }

    override val printings: List<Printing> by lazy {
        CardDiscovery.findPrintingsIn(CARDS_PACKAGE)
    }

    private const val CARDS_PACKAGE = "com.wingedsheep.mtg.sets.definitions.isd.cards"
}
