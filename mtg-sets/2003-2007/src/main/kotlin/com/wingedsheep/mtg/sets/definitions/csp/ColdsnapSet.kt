package com.wingedsheep.mtg.sets.definitions.csp

import com.wingedsheep.mtg.sets.discovery.CardDiscovery
import com.wingedsheep.sdk.limited.BoosterStrategy
import com.wingedsheep.sdk.limited.StandardBooster
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.MtgSet
import com.wingedsheep.sdk.model.Printing

/**
 * Coldsnap (2006)
 *
 * The late third set of the Ice Age block: snow permanents and {S} costs, cumulative upkeep, recover
 * and ripple.
 *
 * Set Code: CSP
 * Release Date: 2006-07-21
 */
object ColdsnapSet : MtgSet {

    override val code = "CSP"
    override val displayName = "Coldsnap"
    override val releaseDate = "2006-07-21"
    override val block = "Ice Age"

    /**
     * Coldsnap's only basics are its snow-covered ones, which open in packs. The basics a player adds
     * at deck building come from Ice Age.
     */
    override val basicLandsFallbackCode = "ICE"

    /**
     * 11 commons, 3 uncommons and a rare, with no mythics. The snow-covered basics are five of the 60
     * cards on the common sheet. The foil that replaced a common in 9 packs of 40 is not modelled
     * (mtg.wtf/pack/csp).
     */
    override val boosterStrategy: BoosterStrategy = StandardBooster(commons = 11, mythicChance = 0.0)

    override val cards: List<CardDefinition> by lazy {
        CardDiscovery.findIn(CARDS_PACKAGE)
    }

    override val basicLands: List<CardDefinition> by lazy {
        CardDiscovery.findBasicLandsIn(CARDS_PACKAGE, code)
    }

    override val printings: List<Printing> by lazy {
        CardDiscovery.findPrintingsIn(CARDS_PACKAGE)
    }

    private const val CARDS_PACKAGE = "com.wingedsheep.mtg.sets.definitions.csp.cards"
}
