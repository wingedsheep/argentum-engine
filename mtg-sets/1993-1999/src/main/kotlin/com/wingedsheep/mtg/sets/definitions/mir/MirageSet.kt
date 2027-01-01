package com.wingedsheep.mtg.sets.definitions.mir

import com.wingedsheep.mtg.sets.discovery.CardDiscovery
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.limited.BoosterStrategy
import com.wingedsheep.sdk.limited.StandardBooster
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.MtgSet
import com.wingedsheep.sdk.model.Printing
import com.wingedsheep.sdk.model.TokenPrinting

/**
 * Mirage Set (1996)
 *
 * Mirage was the first set in the Mirage block, set on the African-inspired
 * plane of Jamuraa. It introduced Flanking and Phasing, and was the first
 * expansion designed as part of a planned block.
 *
 * Set Code: MIR
 * Release Date: October 8, 1996
 * Card Count: 350
 */
object MirageSet : MtgSet {

    override val code = "MIR"
    override val displayName = "Mirage"
    override val releaseDate = "1996-10-08"
    override val block = "Mirage"

    // The original packs have no mythic or basic land slot (mtg.wtf/pack/mir).
    override val boosterStrategy: BoosterStrategy =
        StandardBooster(commons = 11, mythicChance = 0.0, commonOfEachColorChance = 0.55)

    override val cards: List<CardDefinition> by lazy {
        CardDiscovery.findIn(CARDS_PACKAGE)
    }

    override val basicLands: List<CardDefinition> by lazy {
        CardDiscovery.findBasicLandsIn(CARDS_PACKAGE, code)
    }

    override val printings: List<Printing> by lazy {
        CardDiscovery.findPrintingsIn(CARDS_PACKAGE)
    }

    // Mirage predates printed tokens. Match later printings where available and supply
    // local images for tokens without a corresponding printing.
    override val tokenArt: List<TokenPrinting> = listOf(
        TokenPrinting(
            name = "Cat",
            imageUri = "https://cards.scryfall.io/normal/front/7/e/7ebd7482-0f67-4afa-ba82-bf12e7e07b30.jpg?1783906758",
        ),
        TokenPrinting(name = "Goblin Scout", imageUri = "/images/tokens/mir-goblin-scout.svg"),
        TokenPrinting(name = "Insect", imageUri = "/images/tokens/mir-insect.svg"),
        TokenPrinting(
            name = "Pegasus",
            imageUri = "/images/tokens/mir-pegasus.jpeg",
            power = 1,
            toughness = 1,
            colors = setOf(Color.WHITE),
        ),
        TokenPrinting(
            name = "Spirit",
            imageUri = "https://cards.scryfall.io/normal/front/0/6/06a96ac2-94a4-4b1c-a3c5-add1a3112cb2.jpg?1789737345",
        ),
        TokenPrinting(name = "Tombspawn", imageUri = "/images/tokens/mir-tombspawn.svg"),
        TokenPrinting(
            name = "Wall",
            imageUri = "/images/tokens/mir-wall.svg",
            power = 0,
            toughness = 2,
            colors = emptySet(),
        ),
        TokenPrinting(
            name = "Wall",
            imageUri = "https://cards.scryfall.io/normal/front/3/5/353aaec9-79fb-4b83-b4f4-8c7dc2a6b1c1.jpg?1783935621",
            power = 5,
            toughness = 5,
            colors = setOf(Color.BLUE),
        ),
        TokenPrinting(name = "Wood", imageUri = "/images/tokens/mir-wood.svg"),
    )

    private const val CARDS_PACKAGE = "com.wingedsheep.mtg.sets.definitions.mir.cards"
}
