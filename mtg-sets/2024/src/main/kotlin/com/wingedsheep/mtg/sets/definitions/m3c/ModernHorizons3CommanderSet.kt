package com.wingedsheep.mtg.sets.definitions.m3c

import com.wingedsheep.mtg.sets.discovery.CardDiscovery
import com.wingedsheep.mtg.sets.tokens.TokenArtData
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.MtgSet
import com.wingedsheep.sdk.model.Printing
import com.wingedsheep.sdk.model.TokenPrinting

/**
 * Modern Horizons 3 Commander (2024)
 *
 * Commander preconstructed decks released alongside Modern Horizons 3.
 *
 * Set Code: M3C
 * Release Date: June 14, 2024
 */
object ModernHorizons3CommanderSet : MtgSet {

    override val code = "M3C"
    override val displayName = "Modern Horizons 3 Commander"
    override val releaseDate = "2024-06-14"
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

    override val tokenArt: List<TokenPrinting> = listOf(
        TokenPrinting(name = "Aetherborn", imageUri = "https://cards.scryfall.io/normal/front/f/1/f1101ead-ac4c-4975-afd1-e0f6f956251d.jpg?1783911126"),
        TokenPrinting(name = "Servo", imageUri = "https://cards.scryfall.io/normal/front/2/3/23165814-3eb8-4d94-b9c8-ecc798afe7a0.jpg?1783911109"),
    ) +
        TokenArtData.borrowedFrom("MH3", code, "Eldrazi Spawn")

    private const val CARDS_PACKAGE = "com.wingedsheep.mtg.sets.definitions.m3c.cards"
}
