package com.wingedsheep.mtg.sets.definitions.one

import com.wingedsheep.mtg.sets.discovery.CardDiscovery
import com.wingedsheep.sdk.limited.BoosterStrategy
import com.wingedsheep.sdk.limited.StandardBooster
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.MtgSet
import com.wingedsheep.sdk.model.Printing

/**
 * Phyrexia: All Will Be One (2023)
 *
 * Set Code: ONE
 * Release Date: February 10, 2023
 */
object PhyrexiaAllWillBeOneSet : MtgSet {

    override val code = "ONE"
    override val displayName = "Phyrexia: All Will Be One"
    override val releaseDate = "2023-02-10"

    override val cards: List<CardDefinition> by lazy {
        CardDiscovery.findIn(CARDS_PACKAGE)
    }

    override val printings: List<Printing> by lazy {
        CardDiscovery.findPrintingsIn(CARDS_PACKAGE)
    }

    override val basicLands: List<CardDefinition> by lazy {
        CardDiscovery.findBasicLandsIn(CARDS_PACKAGE, code)
    }

    /**
     * Draft Booster: 10 commons, 3 uncommons and a rare or mythic. The rare slot weights rares twice to mythics' once
     * (60 rares, 20 mythics -> 20/140). Source: the ONE draft booster sheets as kept in
     * taw/magic-search-engine (mtg.wtf/pack/one).
     */
    override val boosterStrategy: BoosterStrategy = StandardBooster(commons = 10, mythicChance = 20.0 / 140)

    private const val CARDS_PACKAGE = "com.wingedsheep.mtg.sets.definitions.one.cards"
}
