package com.wingedsheep.mtg.sets.definitions.tsp

import com.wingedsheep.mtg.sets.discovery.CardDiscovery
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.MtgSet
import com.wingedsheep.sdk.model.Printing
import com.wingedsheep.sdk.model.TokenPrinting

/**
 * Time Spiral (2006)
 *
 * Set Code: TSP
 * Release Date: October 6, 2006
 */
object TimeSpiralSet : MtgSet {

    override val code = "TSP"
    override val displayName = "Time Spiral"
    override val releaseDate = "2006-10-06"
    override val block = "Time Spiral"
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

    /**
     * Time Spiral printed no token cards. Kher Keep's named token borrows the only real
     * "Kobolds of Kher Keep" token art (Dominaria United's), so it doesn't fall back to the
     * generic Kobold.
     */
    override val tokenArt: List<TokenPrinting> = listOf(
        TokenPrinting(
            name = "Kobolds of Kher Keep",
            imageUri = "https://cards.scryfall.io/normal/front/7/4/74f7dd3d-dbb9-4cbd-8d06-381cb6a0de33.jpg?1783921127",
            power = 0,
            toughness = 1,
            colors = setOf(Color.RED),
        ),
    )

    private const val CARDS_PACKAGE = "com.wingedsheep.mtg.sets.definitions.tsp.cards"
}
