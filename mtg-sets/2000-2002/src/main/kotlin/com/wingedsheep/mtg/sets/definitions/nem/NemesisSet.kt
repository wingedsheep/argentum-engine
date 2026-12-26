package com.wingedsheep.mtg.sets.definitions.nem

import com.wingedsheep.mtg.sets.discovery.CardDiscovery
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.limited.BoosterStrategy
import com.wingedsheep.sdk.limited.StandardBooster
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.MtgSet
import com.wingedsheep.sdk.model.Printing
import com.wingedsheep.sdk.model.TokenPrinting

/**
 * Nemesis (2000)
 *
 * Set Code: NEM
 * Release Date: 2000-02-14
 */
object NemesisSet : MtgSet {

    override val code = "NEM"
    override val displayName = "Nemesis"
    override val releaseDate = "2000-02-14"
    override val block = "Masques"
    override val basicLandsFallbackCode = "MMQ"

    // Original nonfoil packs had no dedicated land or mythic slot (mtg.wtf/pack/nem).
    override val boosterStrategy: BoosterStrategy = StandardBooster(commons = 11, mythicChance = 0.0)

    override val cards: List<CardDefinition> by lazy {
        CardDiscovery.findIn(CARDS_PACKAGE)
    }

    override val printings: List<Printing> by lazy {
        CardDiscovery.findPrintingsIn(CARDS_PACKAGE)
    }

    override val tokenArt = listOf(
        TokenPrinting("Angel", "https://cards.scryfall.io/normal/front/1/1/1159d02c-0291-42de-91e6-e9a49d5ed968.jpg?1789737317", 4, 4, setOf(Color.WHITE)),
        TokenPrinting("Goblin", "https://cards.scryfall.io/normal/front/0/c/0c7f299e-4774-4e8b-bb0e-db27d57d2621.jpg?1789737534", 1, 1, setOf(Color.RED)),
        TokenPrinting("Saproling", "https://cards.scryfall.io/normal/front/2/4/248ade83-ac57-42d6-985c-1e4cc3639f36.jpg?1783903570", 1, 1, setOf(Color.GREEN)),
    )

    private const val CARDS_PACKAGE = "com.wingedsheep.mtg.sets.definitions.nem.cards"
}
