package com.wingedsheep.mtg.sets.definitions.ywoe

import com.wingedsheep.mtg.sets.discovery.CardDiscovery
import com.wingedsheep.mtg.sets.tokens.TokenArtData
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.MtgSet
import com.wingedsheep.sdk.model.Printing
import com.wingedsheep.sdk.model.TokenPrinting

object AlchemyWildsOfEldraineSet : MtgSet {

    override val code = "YWOE"
    override val displayName = "Alchemy: Wilds of Eldraine"
    override val releaseDate = "2023-10-10"
    override val sealedSupported = false
    override val incomplete = true

    override val tokenArt: List<TokenPrinting> =
        TokenArtData.borrowedFrom("WOE", code, "Food")

    override val cards: List<CardDefinition> by lazy {
        CardDiscovery.findIn(CARDS_PACKAGE)
    }

    override val printings: List<Printing> by lazy {
        CardDiscovery.findPrintingsIn(CARDS_PACKAGE)
    }

    private const val CARDS_PACKAGE = "com.wingedsheep.mtg.sets.definitions.ywoe.cards"
}
