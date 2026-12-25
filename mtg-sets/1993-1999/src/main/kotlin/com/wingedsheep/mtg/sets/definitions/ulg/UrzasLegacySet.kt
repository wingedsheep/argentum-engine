package com.wingedsheep.mtg.sets.definitions.ulg

import com.wingedsheep.mtg.sets.discovery.CardDiscovery
import com.wingedsheep.sdk.limited.BoosterStrategy
import com.wingedsheep.sdk.limited.StandardBooster
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.MtgSet
import com.wingedsheep.sdk.model.TokenPrinting
import com.wingedsheep.sdk.model.Printing

/**
 * Urza's Legacy (1999)
 *
 * Set Code: ULG
 * Release Date: 1999-02-15
 */
object UrzasLegacySet : MtgSet {

    override val code = "ULG"
    override val displayName = "Urza's Legacy"
    override val releaseDate = "1999-02-15"
    override val block = "Urza's Saga"
    override val basicLandsFallbackCode = "POR"

    // The original packs have no mythic or basic land slot (mtg.wtf/pack/ulg).
    override val boosterStrategy: BoosterStrategy = StandardBooster(commons = 11, mythicChance = 0.0)

    override val cards: List<CardDefinition> by lazy {
        CardDiscovery.findIn(CARDS_PACKAGE)
    }

    override val printings: List<Printing> by lazy {
        CardDiscovery.findPrintingsIn(CARDS_PACKAGE)
    }

    override val tokenArt = listOf(
        TokenPrinting("Squirrel", "https://cards.scryfall.io/normal/front/f/d/fd0474f3-682d-4c6d-b902-84f3250aa269.jpg?1783902800", power = 1, toughness = 1)
    )

    private const val CARDS_PACKAGE = "com.wingedsheep.mtg.sets.definitions.ulg.cards"
}
