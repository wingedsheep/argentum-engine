package com.wingedsheep.mtg.sets.definitions.mmq

import com.wingedsheep.mtg.sets.discovery.CardDiscovery
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.limited.BoosterStrategy
import com.wingedsheep.sdk.limited.StandardBooster
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.MtgSet
import com.wingedsheep.sdk.model.Printing
import com.wingedsheep.sdk.model.TokenPrinting

/**
 * Mercadian Masques (1999)
 *
 * Set Code: MMQ
 * Release Date: 1999-10-04
 */
object MercadianMasquesSet : MtgSet {

    override val code = "MMQ"
    override val displayName = "Mercadian Masques"
    override val releaseDate = "1999-10-04"
    override val block = "Masques"

    // Original nonfoil packs had no dedicated land or mythic slot (mtg.wtf/pack/mmq).
    override val boosterStrategy: BoosterStrategy = StandardBooster(commons = 11, mythicChance = 0.0)

    override val cards: List<CardDefinition> by lazy {
        CardDiscovery.findIn(CARDS_PACKAGE)
    }

    override val basicLands: List<CardDefinition> by lazy {
        CardDiscovery.findBasicLandsIn(CARDS_PACKAGE, code)
    }

    override val printings: List<Printing> by lazy {
        CardDiscovery.findPrintingsIn(CARDS_PACKAGE)
    }

    override val tokenArt = listOf(
        TokenPrinting("Butterfly", "https://cards.scryfall.io/normal/front/d/7/d7636957-f183-4f58-87a6-056cde657114.jpg?1783916646", 1, 1, setOf(Color.GREEN)),
        TokenPrinting("Insect", "https://cards.scryfall.io/normal/front/a/a/aa47df37-f246-4f80-a944-008cdf347dad.jpg?1783944982", 1, 1, setOf(Color.GREEN)),
        TokenPrinting("Monkey", "/images/tokens/mmq-monkey.svg", 2, 2, setOf(Color.GREEN)),
        TokenPrinting("Saproling", "https://cards.scryfall.io/normal/front/6/1/61587ac5-0cfe-4e5d-baa2-c9a458e40474.jpg?1783945636", 1, 1, setOf(Color.GREEN)),
        TokenPrinting("Snake", "https://cards.scryfall.io/normal/front/8/3/83a6a142-f065-4a74-9a73-8105be29bc94.jpg?1783942176", 1, 1, setOf(Color.GREEN)),
        TokenPrinting("Soldier", "/images/tokens/mrd-soldier.jpeg", 1, 1, setOf(Color.WHITE)),
        TokenPrinting("Spirit", "https://cards.scryfall.io/normal/front/1/4/14ef4815-3dfe-47b3-ad81-1506925280d3.jpg?1783945636", 1, 1, setOf(Color.WHITE)),
        TokenPrinting("Zombie", "/images/tokens/j22-zombie.jpeg", 2, 2, setOf(Color.BLACK)),
    )

    private const val CARDS_PACKAGE = "com.wingedsheep.mtg.sets.definitions.mmq.cards"
}
