package com.wingedsheep.mtg.sets.definitions.pc2

import com.wingedsheep.mtg.sets.discovery.CardDiscovery
import com.wingedsheep.mtg.sets.tokens.TokenArtData
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.MtgSet
import com.wingedsheep.sdk.model.Printing
import com.wingedsheep.sdk.model.TokenPrinting

object Planechase2012Set : MtgSet {

    override val code = "PC2"
    override val displayName = "Planechase 2012"
    override val releaseDate = "2012-06-01"
    override val sealedSupported = false

    override val tokenArt: List<TokenPrinting> = listOf(
        // T2X2 #15
        TokenPrinting(
            name = "Boar",
            imageUri = "https://cards.scryfall.io/normal/front/8/a/8a911fad-7af3-4bc4-bafc-cac2d5f18f22.jpg?1783921674",
        ),
    ) +
        TokenArtData.borrowedFrom("C14", code, "Goblin") +
        TokenArtData.borrowedFrom("TRC", code, "Insect") +
        TokenArtData.borrowedFrom("C16", code, "Saproling")

    override val cards: List<CardDefinition> by lazy {
        CardDiscovery.findIn(CARDS_PACKAGE)
    }

    override val basicLands: List<CardDefinition> by lazy {
        CardDiscovery.findBasicLandsIn(CARDS_PACKAGE, code)
    }

    override val printings: List<Printing> by lazy {
        CardDiscovery.findPrintingsIn(CARDS_PACKAGE)
    }

    private const val CARDS_PACKAGE = "com.wingedsheep.mtg.sets.definitions.pc2.cards"
}
