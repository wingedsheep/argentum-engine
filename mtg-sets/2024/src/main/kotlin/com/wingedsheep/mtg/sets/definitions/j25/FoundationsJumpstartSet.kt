package com.wingedsheep.mtg.sets.definitions.j25

import com.wingedsheep.mtg.sets.discovery.CardDiscovery
import com.wingedsheep.mtg.sets.tokens.TokenArtData
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.MtgSet
import com.wingedsheep.sdk.model.Printing
import com.wingedsheep.sdk.model.TokenPrinting

/**
 * Foundations Jumpstart (2024)
 *
 * Jumpstart half-deck boosters released alongside Foundations. Played as Jump In: pick two of the
 * 121 published 20-card packs (`game-server/src/main/resources/jumpstart/j25.txt`), like J22.
 *
 * Set Code: J25
 * Release Date: November 15, 2024
 */
object FoundationsJumpstartSet : MtgSet {

    override val code = "J25"
    override val displayName = "Foundations Jumpstart"
    override val releaseDate = "2024-11-15"

    override val tokenArt: List<TokenPrinting> = listOf(
        // Man-o'-War
        TokenPrinting(
            name = "Jellyfish",
            imageUri = "https://cards.scryfall.io/art_crop/front/4/d/4dbf9bf9-75cd-4b25-a3a1-43b7e029700b.jpg",
        ),
        // Eidolon of Astral Winds
        TokenPrinting(
            name = "Nymph",
            imageUri = "https://cards.scryfall.io/art_crop/front/f/d/fd62f1de-853e-4fc3-9137-8f419c5972f6.jpg?1783908870",
        ),
    ) +
        TokenArtData.borrowedFrom("VOW", code, "Blood") +
        TokenArtData.borrowedFrom("FDN", code, "Food", "Treasure") +
        TokenArtData.borrowedFrom("M21", code, "Saproling") +
        TokenArtData.borrowedFrom("EVE", code, "Worm")

    override val cards: List<CardDefinition> by lazy {
        CardDiscovery.findIn(CARDS_PACKAGE)
    }

    override val basicLands: List<CardDefinition> by lazy {
        CardDiscovery.findBasicLandsIn(CARDS_PACKAGE, code)
    }

    override val printings: List<Printing> by lazy {
        CardDiscovery.findPrintingsIn(CARDS_PACKAGE)
    }

    private const val CARDS_PACKAGE = "com.wingedsheep.mtg.sets.definitions.j25.cards"
}
