package com.wingedsheep.mtg.sets.definitions.bro

import com.wingedsheep.mtg.sets.discovery.CardDiscovery
import com.wingedsheep.sdk.limited.BoosterStrategy
import com.wingedsheep.sdk.limited.StandardBooster
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.MtgSet
import com.wingedsheep.sdk.model.Printing

/**
 * The Brothers' War (2022)
 *
 * Set Code: BRO
 * Release Date: November 18, 2022
 */
object BrothersWarSet : MtgSet {

    override val code = "BRO"
    override val displayName = "The Brothers' War"
    override val releaseDate = "2022-11-18"

    override val cards: List<CardDefinition> by lazy {
        CardDiscovery.findIn(CARDS_PACKAGE)
    }

    override val basicLands: List<CardDefinition> by lazy {
        CardDiscovery.findBasicLandsIn(CARDS_PACKAGE, code)
    }

    override val printings: List<Printing> by lazy {
        CardDiscovery.findPrintingsIn(CARDS_PACKAGE)
    }

    /**
     * Draft Booster: 10 commons, 3 uncommons and a rare or mythic. The rare slot weights rares twice to mythics' once
     * (63 rares, 23 mythics that aren't meld results -> 23/149). The pack's retro artifact slot is left out: those
     * cards (BRR) aren't in the engine. Source: the BRO draft booster sheets as kept in taw/magic-search-engine
     * (mtg.wtf/pack/bro).
     */
    override val boosterStrategy: BoosterStrategy =
        StandardBooster(commons = 10, mythicChance = 23.0 / 149, commonOfEachColorChance = 0.6)

    private const val CARDS_PACKAGE = "com.wingedsheep.mtg.sets.definitions.bro.cards"
}
