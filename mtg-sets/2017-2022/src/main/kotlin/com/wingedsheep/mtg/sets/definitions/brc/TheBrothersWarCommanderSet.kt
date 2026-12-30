package com.wingedsheep.mtg.sets.definitions.brc

import com.wingedsheep.mtg.sets.discovery.CardDiscovery
import com.wingedsheep.mtg.sets.tokens.TokenArtData
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.MtgSet
import com.wingedsheep.sdk.model.Printing
import com.wingedsheep.sdk.model.TokenPrinting

/**
 * The Brothers' War Commander (2022)
 *
 * Commander preconstructed decks released alongside The Brothers' War (Urza's Iron Alliance and
 * Mishra's Burnished Banner).
 *
 * Set Code: BRC
 * Release Date: November 18, 2022
 */
object TheBrothersWarCommanderSet : MtgSet {

    override val code = "BRC"
    override val displayName = "The Brothers' War Commander"
    override val releaseDate = "2022-11-18"
    override val sealedSupported = false

    // The printed token is titled "Scrap". Keep its art under the engine's token name.
    override val tokenArt: List<TokenPrinting> =
        TokenArtData.forSet(code).filter { it.name == "Scrap" }.map { it.copy(name = "Scrap Token") } +
            TokenArtData.borrowedFrom("BRO", code, "Forest Dryad", "Powerstone")

    override val cards: List<CardDefinition> by lazy {
        CardDiscovery.findIn(CARDS_PACKAGE)
    }

    override val basicLands: List<CardDefinition> by lazy {
        CardDiscovery.findBasicLandsIn(CARDS_PACKAGE, code)
    }

    override val printings: List<Printing> by lazy {
        CardDiscovery.findPrintingsIn(CARDS_PACKAGE)
    }

    private const val CARDS_PACKAGE = "com.wingedsheep.mtg.sets.definitions.brc.cards"
}
