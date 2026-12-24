package com.wingedsheep.mtg.sets.definitions.scd

import com.wingedsheep.mtg.sets.discovery.CardDiscovery
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.MtgSet
import com.wingedsheep.sdk.model.Printing

/**
 * Starter Commander Decks
 *
 *
 * Set Code: SCD
 * Release Date: 2022-12-02
 */
object StarterCommanderDecksSet : MtgSet {

    override val code = "SCD"
    override val displayName = "Starter Commander Decks"
    override val releaseDate = "2022-12-02"
    override val sealedSupported = false
    override val incomplete = true

    override val cards: List<CardDefinition> by lazy {
        CardDiscovery.findIn(CARDS_PACKAGE)
    }

    override val basicLands: List<CardDefinition> by lazy {
        CardDiscovery.findBasicLandsIn(CARDS_PACKAGE, code)
    }

    override val printings: List<Printing> by lazy {
        CardDiscovery.findPrintingsIn(CARDS_PACKAGE)
    }

    private const val CARDS_PACKAGE = "com.wingedsheep.mtg.sets.definitions.scd.cards"
}
