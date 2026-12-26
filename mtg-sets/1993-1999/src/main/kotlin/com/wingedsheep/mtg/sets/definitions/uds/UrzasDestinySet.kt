package com.wingedsheep.mtg.sets.definitions.uds

import com.wingedsheep.mtg.sets.discovery.CardDiscovery
import com.wingedsheep.sdk.limited.BoosterStrategy
import com.wingedsheep.sdk.limited.StandardBooster
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.MtgSet
import com.wingedsheep.sdk.model.TokenPrinting
import com.wingedsheep.sdk.model.Printing

/**
 * Urza's Destiny (1999)
 *
 * Set Code: UDS
 * Release Date: 1999-06-07
 */
object UrzasDestinySet : MtgSet {

    override val code = "UDS"
    override val displayName = "Urza's Destiny"
    override val releaseDate = "1999-06-07"
    override val block = "Urza's Saga"
    override val basicLandsFallbackCode = "USG"

    // The original packs have no mythic or basic land slot (mtg.wtf/pack/uds).
    override val boosterStrategy: BoosterStrategy = StandardBooster(commons = 11, mythicChance = 0.0)

    override val cards: List<CardDefinition> by lazy {
        CardDiscovery.findIn(CARDS_PACKAGE)
    }

    override val printings: List<Printing> by lazy {
        CardDiscovery.findPrintingsIn(CARDS_PACKAGE)
    }

    override val tokenArt = listOf(
        TokenPrinting("Goblin", "https://cards.scryfall.io/normal/front/0/c/0c7f299e-4774-4e8b-bb0e-db27d57d2621.jpg?1789737534", power = 1, toughness = 1)
    )

    private const val CARDS_PACKAGE = "com.wingedsheep.mtg.sets.definitions.uds.cards"
}
