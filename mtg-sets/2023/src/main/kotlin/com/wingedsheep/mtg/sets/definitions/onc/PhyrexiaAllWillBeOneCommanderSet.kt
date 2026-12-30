package com.wingedsheep.mtg.sets.definitions.onc

import com.wingedsheep.mtg.sets.discovery.CardDiscovery
import com.wingedsheep.mtg.sets.tokens.TokenArtData
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.MtgSet
import com.wingedsheep.sdk.model.Printing
import com.wingedsheep.sdk.model.TokenPrinting

/**
 * Phyrexia: All Will Be One Commander (2023)
 *
 * Commander preconstructed decks released alongside Phyrexia: All Will Be One.
 *
 * Set Code: ONC
 * Release Date: February 10, 2023
 */
object PhyrexiaAllWillBeOneCommanderSet : MtgSet {

    override val code = "ONC"
    override val displayName = "Phyrexia: All Will Be One Commander"
    override val releaseDate = "2023-02-10"
    override val sealedSupported = false

    override val cards: List<CardDefinition> by lazy {
        CardDiscovery.findIn(CARDS_PACKAGE)
    }

    override val printings: List<Printing> by lazy {
        CardDiscovery.findPrintingsIn(CARDS_PACKAGE)
    }

    override val tokenArt: List<TokenPrinting> = listOf(
        TokenPrinting(name = "Phyrexian Germ", imageUri = "https://cards.scryfall.io/normal/front/1/1/113959ba-be71-47ce-93e2-b81157034822.jpg?1783918169"),
        TokenPrinting(name = "Rebel", imageUri = "https://cards.scryfall.io/normal/front/a/4/a41eb9df-d8b4-4697-a759-886faf16754d.jpg?1783918169"),
    ) +
        TokenArtData.borrowedFrom("ONE", code, "Phyrexian Mite")

    private const val CARDS_PACKAGE = "com.wingedsheep.mtg.sets.definitions.onc.cards"
}
