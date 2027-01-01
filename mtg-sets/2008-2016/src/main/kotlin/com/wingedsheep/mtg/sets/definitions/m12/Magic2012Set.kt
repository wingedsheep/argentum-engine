package com.wingedsheep.mtg.sets.definitions.m12

import com.wingedsheep.mtg.sets.discovery.CardDiscovery
import com.wingedsheep.sdk.limited.BoosterStrategy
import com.wingedsheep.sdk.limited.StandardBooster
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.MtgSet
import com.wingedsheep.sdk.model.Printing

/**
 * Magic 2012 (2011)
 *
 * Set Code: M12
 * Release Date: July 15, 2011
 */
object Magic2012Set : MtgSet {

    override val code = "M12"
    override val displayName = "Magic 2012"
    override val releaseDate = "2011-07-15"

    /**
     * Draft Booster: 10 commons, 3 uncommons and a rare or mythic (rares print twice on the sheet,
     * mythics once: 53 rares and 15 mythics make the upgrade 15 in 121), plus a basic land from a
     * basic-only land slot, supplied at deck building. The foil that replaced a common is cosmetic
     * and not modelled. Every non-basic card opens (Scryfall `set:m12 is:booster -t:basic` is
     * 101 / 60 / 53 / 15). Figures from mtg.wtf/pack/m12 (taw/magic-search-engine) and Scryfall.
     */
    override val boosterStrategy: BoosterStrategy =
        StandardBooster(commons = 10, mythicChance = 15.0 / 121, commonOfEachColorChance = 0.5)

    override val cards: List<CardDefinition> by lazy {
        CardDiscovery.findIn(CARDS_PACKAGE)
    }

    override val basicLands: List<CardDefinition> by lazy {
        CardDiscovery.findBasicLandsIn(CARDS_PACKAGE, code)
    }

    override val printings: List<Printing> by lazy {
        CardDiscovery.findPrintingsIn(CARDS_PACKAGE)
    }

    private const val CARDS_PACKAGE = "com.wingedsheep.mtg.sets.definitions.m12.cards"
}
