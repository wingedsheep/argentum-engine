package com.wingedsheep.mtg.sets.definitions.tmp

import com.wingedsheep.mtg.sets.discovery.CardDiscovery
import com.wingedsheep.mtg.sets.tokens.TokenArtData
import com.wingedsheep.sdk.limited.BoosterStrategy
import com.wingedsheep.sdk.limited.StandardBooster
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.MtgSet
import com.wingedsheep.sdk.model.Printing
import com.wingedsheep.sdk.model.TokenPrinting

/**
 * Tempest Set (1997)
 *
 * Tempest was the first set in the Tempest block, set on the plane of Rath.
 * It introduced Shadow, Buyback, and Slivers, and established the modern
 * keyword templating that's still in use today.
 *
 * Set Code: TMP
 * Release Date: October 14, 1997
 * Card Count: 350
 */
object TempestSet : MtgSet {

    override val code = "TMP"
    override val displayName = "Tempest"
    override val releaseDate = "1997-10-14"
    override val block = "Tempest"

    // The original packs have no mythic or basic land slot (mtg.wtf/pack/tmp).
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

    override val tokenArt = listOf(
        TokenPrinting("Reflection", "/images/tokens/inv-reflection.jpeg", power = 2, toughness = 2),
        // TEMA #7
        TokenPrinting(
            name = "Carnivore",
            imageUri = "https://cards.scryfall.io/normal/front/8/4/8437b125-6057-4d17-9f2c-28ea56553f84.jpg?1783937530",
        ),
        // Mongrel Pack
        TokenPrinting(
            name = "Dog",
            imageUri = "https://cards.scryfall.io/art_crop/front/5/6/56b84315-5287-4401-a4c8-34c192423270.jpg?1783946616",
        ),
    ) +
        TokenArtData.borrowedFrom("C14", code, "Pegasus") +
        TokenArtData.borrowedFrom("ISD", code, "Spirit") +
        TokenArtData.borrowedFrom("10E", code, "Zombie")

    private const val CARDS_PACKAGE = "com.wingedsheep.mtg.sets.definitions.tmp.cards"
}
