package com.wingedsheep.mtg.sets.definitions.usg

import com.wingedsheep.mtg.sets.discovery.CardDiscovery
import com.wingedsheep.sdk.limited.BoosterStrategy
import com.wingedsheep.sdk.limited.StandardBooster
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.MtgSet
import com.wingedsheep.sdk.model.Printing
import com.wingedsheep.sdk.model.TokenPrinting

/**
 * Urza's Saga Set (1998)
 *
 * Urza's Saga is the first set in the Urza block, set on Dominaria and
 * focused on Urza Planeswalker's preparations for the Phyrexian Invasion.
 * Infamous for being one of the most powerful sets ever printed, kicking
 * off the "Combo Winter" Standard era.
 *
 * Set Code: USG
 * Release Date: October 12, 1998
 * Card Count: 350
 */
object UrzasSagaSet : MtgSet {

    override val code = "USG"
    override val displayName = "Urza's Saga"
    override val releaseDate = "1998-10-12"
    override val block = "Urza"

    // The original packs have no mythic or basic land slot (mtg.wtf/pack/usg).
    override val boosterStrategy: BoosterStrategy =
        StandardBooster(commons = 11, mythicChance = 0.0, commonOfEachColorChance = 0.45)

    override val cards: List<CardDefinition> by lazy {
        CardDiscovery.findIn(CARDS_PACKAGE)
    }

    override val basicLands: List<CardDefinition> by lazy {
        CardDiscovery.findBasicLandsIn(CARDS_PACKAGE, code)
    }

    override val printings: List<Printing> by lazy {
        CardDiscovery.findPrintingsIn(CARDS_PACKAGE)
    }

    // This set predates a dedicated token sheet. Use the matching printings linked by Scryfall.
    override val tokenArt = listOf(
        TokenPrinting("Beast", "https://cards.scryfall.io/normal/front/c/a/ca8e8a9a-d673-4644-9eec-f4f549307d9b.jpg?1793363664", power = 3, toughness = 3),
        TokenPrinting("Gnome", "https://cards.scryfall.io/normal/front/e/3/e32673cc-bec9-49b3-bc34-e2b3982ca245.jpg?1783905790", power = 1, toughness = 1),
        TokenPrinting("Goblin", "https://cards.scryfall.io/normal/front/0/c/0c7f299e-4774-4e8b-bb0e-db27d57d2621.jpg?1789737534", power = 1, toughness = 1),
        TokenPrinting("Knight", "https://cards.scryfall.io/normal/front/a/7/a7758a0b-9e85-4b4a-bf1c-ffcc6761dbad.jpg?1783906135", power = 2, toughness = 2),
        TokenPrinting("Phyrexian Minion", "https://cards.scryfall.io/normal/front/f/8/f85b3716-0352-4401-afae-e5927f2acae0.jpg?1794305276"),
        TokenPrinting("Saproling", "https://cards.scryfall.io/normal/front/2/4/248ade83-ac57-42d6-985c-1e4cc3639f36.jpg?1783903570", power = 1, toughness = 1),
    )

    private const val CARDS_PACKAGE = "com.wingedsheep.mtg.sets.definitions.usg.cards"
}
