package com.wingedsheep.mtg.sets.definitions.isd

import com.wingedsheep.mtg.sets.discovery.CardDiscovery
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.MtgSet
import com.wingedsheep.sdk.model.Printing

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
    override val sealedSupported = false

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
