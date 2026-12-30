package com.wingedsheep.mtg.sets.definitions.soc

import com.wingedsheep.mtg.sets.discovery.CardDiscovery
import com.wingedsheep.mtg.sets.tokens.TokenArtData
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.MtgSet
import com.wingedsheep.sdk.model.Printing
import com.wingedsheep.sdk.model.TokenPrinting

object SecretsOfStrixhavenCommanderSet : MtgSet {

    override val code = "SOC"
    override val displayName = "Secrets of Strixhaven Commander"
    override val releaseDate = "2026-04-24"
    override val sealedSupported = false

    override val tokenArt: List<TokenPrinting> =
        TokenArtData.borrowedFrom("SOS", code, "Treasure")

    override val cards: List<CardDefinition> by lazy {
        CardDiscovery.findIn(CARDS_PACKAGE)
    }

    override val printings: List<Printing> by lazy {
        CardDiscovery.findPrintingsIn(CARDS_PACKAGE)
    }

    private const val CARDS_PACKAGE = "com.wingedsheep.mtg.sets.definitions.soc.cards"
}
