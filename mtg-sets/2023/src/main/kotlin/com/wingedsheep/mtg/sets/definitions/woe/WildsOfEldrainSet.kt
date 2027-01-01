package com.wingedsheep.mtg.sets.definitions.woe

import com.wingedsheep.mtg.sets.discovery.CardDiscovery
import com.wingedsheep.sdk.limited.BoosterStrategy
import com.wingedsheep.sdk.limited.StandardBooster
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.MtgSet
import com.wingedsheep.sdk.model.Printing

/**
 * Wilds of Eldraine (2023)
 *
 * Set Code: WOE
 * Release Date: September 8, 2023
 */
object WildsOfEldrainSet : MtgSet {

    override val code = "WOE"
    override val displayName = "Wilds of Eldraine"
    override val releaseDate = "2023-09-08"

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
     * Draft Booster: 9 commons, 3 uncommons and a rare or mythic. The rare slot weights rares twice to mythics' once
     * (60 rares, 20 mythics -> 20/140). An Enchanting Tales card took the place of a tenth common; those cards (WOT)
     * aren't in the engine, so that slot is left out. Source: the WOE draft booster sheets as kept in
     * taw/magic-search-engine (mtg.wtf/pack/woe).
     */
    override val boosterStrategy: BoosterStrategy = StandardBooster(commons = 9, mythicChance = 20.0 / 140)

    private const val CARDS_PACKAGE = "com.wingedsheep.mtg.sets.definitions.woe.cards"
}
