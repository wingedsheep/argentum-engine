package com.wingedsheep.mtg.sets.definitions.who

import com.wingedsheep.mtg.sets.discovery.CardDiscovery
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.MtgSet
import com.wingedsheep.sdk.model.Printing
import com.wingedsheep.sdk.model.TokenPrinting

/**
 * Doctor Who (2023)
 *
 * Universes Beyond Commander set, not a draftable expansion.
 *
 * Set Code: WHO
 * Release Date: October 13, 2023
 */
object DoctorWhoSet : MtgSet {

    override val code = "WHO"
    override val displayName = "Doctor Who"
    override val releaseDate = "2023-10-13"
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
        TokenPrinting("Alien", "https://cards.scryfall.io/normal/front/9/2/92520769-1e59-45d0-bfe9-cbaf80a4591e.jpg?1783914721"),
        TokenPrinting("Soldier", "https://cards.scryfall.io/normal/front/9/3/93c2a3ff-a2f6-40c1-a246-0041c6145fc0.jpg?1783914717"),
        TokenPrinting("Warrior", "https://cards.scryfall.io/normal/front/4/1/41567b9a-80cf-44fc-9c82-5a5f95014428.jpg?1783914717"),
        TokenPrinting("Alien Angel", "https://cards.scryfall.io/normal/front/b/6/b65e872a-ba16-4df2-9214-60019fd6456a.jpg?1783914716"),
        TokenPrinting("Dalek", "https://cards.scryfall.io/normal/front/f/1/f176f6ec-1ff8-4cd4-b7a6-b95830532f6a.jpg?1783914717"),
        TokenPrinting("Human Rogue", "https://cards.scryfall.io/normal/front/3/a/3a8b8e1c-ea36-4b5a-91a0-a15d109cc25a.jpg?1783914716"),
        TokenPrinting("Clue", "https://cards.scryfall.io/normal/front/0/0/008f776f-c7ce-47ed-bc04-2ab9f9bcd8ae.jpg?1783914713"),
        TokenPrinting("Food", "https://cards.scryfall.io/normal/front/8/8/883a8ba9-6a3c-4f3b-876e-ec47a08dbb8a.jpg?1783914712"),
        TokenPrinting("Treasure", "https://cards.scryfall.io/normal/front/3/8/38144274-f5c9-4276-b63e-a3c32aec971e.jpg?1783914711"),
    )

    private const val CARDS_PACKAGE = "com.wingedsheep.mtg.sets.definitions.who.cards"
}
