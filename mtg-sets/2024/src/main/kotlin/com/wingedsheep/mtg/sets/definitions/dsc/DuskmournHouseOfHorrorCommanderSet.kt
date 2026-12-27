package com.wingedsheep.mtg.sets.definitions.dsc

import com.wingedsheep.mtg.sets.definitions.dsk.DuskmournSet
import com.wingedsheep.mtg.sets.discovery.CardDiscovery
import com.wingedsheep.mtg.sets.tokens.TokenArtData
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.MtgSet
import com.wingedsheep.sdk.model.Printing
import com.wingedsheep.sdk.model.TokenPrinting

/**
 * Duskmourn: House of Horror Commander (2024)
 *
 * Commander preconstructed decks and the accompanying Archenemy schemes.
 *
 * [sealedSupported] stays false: Commander precons are fixed 100-card decks, not a draftable product.
 *
 * Set Code: DSC
 * Release Date: 2024-09-27
 */
object DuskmournHouseOfHorrorCommanderSet : MtgSet {

    override val code = "DSC"
    override val displayName = "Duskmourn: House of Horror Commander"
    override val releaseDate = "2024-09-27"
    override val sealedSupported = false

    // The scheme decks use the Commander token sheet and the main set's Treasure.
    override val tokenArt: List<TokenPrinting> by lazy {
        listOf(
            TokenPrinting("Demon", "https://cards.scryfall.io/normal/front/6/6/66f75b9d-b1e2-42e3-8a74-f596ae16996c.jpg?1783909279", power = 5, toughness = 5),
            TokenPrinting("Devil", "https://cards.scryfall.io/normal/front/d/7/d7a88466-7f44-4535-a8d5-097ed747454d.jpg?1783909277", power = 1, toughness = 1),
            TokenPrinting("Ooze", "https://cards.scryfall.io/normal/front/7/8/786e11b0-1b63-4243-a16d-e75caebe20d7.jpg?1783909272", power = 2, toughness = 2),
            TokenPrinting("Scarecrow", "https://cards.scryfall.io/normal/front/7/a/7a88d2c4-9275-4e87-ac69-18218a57422d.jpg?1783909267", power = 4, toughness = 4),
        ) + TokenArtData.forSet(DuskmournSet.code).filter { it.name == "Treasure" }
    }

    override val cards: List<CardDefinition> by lazy {
        CardDiscovery.findIn(CARDS_PACKAGE)
    }

    override val printings: List<Printing> by lazy {
        CardDiscovery.findPrintingsIn(CARDS_PACKAGE)
    }

    private const val CARDS_PACKAGE = "com.wingedsheep.mtg.sets.definitions.dsc.cards"
}
