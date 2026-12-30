package com.wingedsheep.mtg.sets.definitions.dmc

import com.wingedsheep.mtg.sets.discovery.CardDiscovery
import com.wingedsheep.mtg.sets.tokens.TokenArtData
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.MtgSet
import com.wingedsheep.sdk.model.Printing
import com.wingedsheep.sdk.model.TokenPrinting

/**
 * Dominaria United Commander (2022)
 *
 * Commander preconstructed decks.
 *
 * [sealedSupported] stays false: Commander precons are fixed 100-card decks, not a draftable product.
 *
 * Set Code: DMC
 * Release Date: 2022-09-09
 */
object DominariaUnitedCommanderSet : MtgSet {

    override val code = "DMC"
    override val displayName = "Dominaria United Commander"
    override val releaseDate = "2022-09-09"
    override val sealedSupported = false

    override val tokenArt: List<TokenPrinting> =
        TokenArtData.borrowedFrom("DMU", code, "Angel", "Powerstone", "Soldier", "Treasure")

    override val cards: List<CardDefinition> by lazy {
        CardDiscovery.findIn(CARDS_PACKAGE)
    }

    override val printings: List<Printing> by lazy {
        CardDiscovery.findPrintingsIn(CARDS_PACKAGE)
    }

    private const val CARDS_PACKAGE = "com.wingedsheep.mtg.sets.definitions.dmc.cards"
}
