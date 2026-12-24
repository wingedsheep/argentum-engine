package com.wingedsheep.mtg.sets.definitions.sth

import com.wingedsheep.mtg.sets.discovery.CardDiscovery
import com.wingedsheep.sdk.limited.BoosterStrategy
import com.wingedsheep.sdk.limited.StandardBooster
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.MtgSet
import com.wingedsheep.sdk.model.Printing

/**
 * Stronghold (1998)
 *
 * Set Code: STH
 * Release Date: 1998-03-02
 */
object StrongholdSet : MtgSet {

    override val code = "STH"
    override val displayName = "Stronghold"
    override val releaseDate = "1998-03-02"
    override val block = "Tempest"
    override val basicLandsFallbackCode = "TMP"

    // The original packs have no mythic or basic land slot (mtg.wtf/pack/sth).
    override val boosterStrategy: BoosterStrategy = StandardBooster(commons = 11, mythicChance = 0.0)

    override val cards: List<CardDefinition> by lazy {
        CardDiscovery.findIn(CARDS_PACKAGE)
    }

    override val printings: List<Printing> by lazy {
        CardDiscovery.findPrintingsIn(CARDS_PACKAGE)
    }

    private const val CARDS_PACKAGE = "com.wingedsheep.mtg.sets.definitions.sth.cards"
}
