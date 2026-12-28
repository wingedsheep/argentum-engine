package com.wingedsheep.mtg.sets.definitions.unf

import com.wingedsheep.mtg.sets.discovery.CardDiscovery
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.MtgSet
import com.wingedsheep.sdk.model.Printing
import com.wingedsheep.sdk.model.TokenPrinting

/**
 * Unfinity (2022)
 *
 * Format-legal cards playable digitally. The physical boosters also contain
 * acorn cards outside that pool, so this set does not provide sealed packs.
 * Set Code: UNF
 * Release Date: 2022-10-07
 */
object UnfinitySet : MtgSet {

    override val code = "UNF"
    override val displayName = "Unfinity"
    override val releaseDate = "2022-10-07"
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

    // TUNF printings, including alternate art for tokens with identical characteristics.
    override val tokenArt = listOf(
        TokenPrinting("Storm Crow", "https://cards.scryfall.io/normal/front/3/2/32c73960-1dd9-4f11-81b3-2ae4d3a5e283.jpg?1783920623"),
        TokenPrinting("Clown Robot", "https://cards.scryfall.io/normal/front/5/4/54d001ca-285e-4033-9d97-0a1db3a8ec7b.jpg?1783920625"),
        TokenPrinting("Clown Robot", "https://cards.scryfall.io/normal/front/7/f/7fcd324b-8325-40f3-8a02-b84102cc63ab.jpg?1783920624"),
        TokenPrinting("Zombie Employee", "https://cards.scryfall.io/normal/front/c/6/c6d7d1d3-8989-4c54-9029-c1298c6ff8ca.jpg?1783920623"),
        TokenPrinting("Balloon", "https://cards.scryfall.io/normal/front/4/c/4c8f2c0f-7ed8-4d72-8f94-33ad615bf21d.jpg?1783920623"),
        TokenPrinting("Squirrel", "https://cards.scryfall.io/normal/front/0/b/0b4170e0-c899-481a-8076-cae9f3effc37.jpg?1783920622"),
        TokenPrinting("Food", "https://cards.scryfall.io/normal/front/0/1/01136e91-1ad3-4e01-8f7e-2718c3a9da27.jpg?1783920622"),
        TokenPrinting("Food", "https://cards.scryfall.io/normal/front/b/9/b95643f5-16f8-4ea6-8328-b3c227d87d83.jpg?1783920620"),
        TokenPrinting("Treasure", "https://cards.scryfall.io/normal/front/e/2/e2ef2b17-e7cd-49e3-a84d-cc4653b1ca8b.jpg?1783920618"),
        TokenPrinting("Treasure", "https://cards.scryfall.io/normal/front/f/a/fab1ec58-5299-4604-8feb-212a6c5e7ffd.jpg?1783920618"),
    )

    private const val CARDS_PACKAGE = "com.wingedsheep.mtg.sets.definitions.unf.cards"
}
