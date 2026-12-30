package com.wingedsheep.mtg.sets.definitions.exo

import com.wingedsheep.mtg.sets.discovery.CardDiscovery
import com.wingedsheep.mtg.sets.tokens.TokenArtData
import com.wingedsheep.sdk.limited.BoosterStrategy
import com.wingedsheep.sdk.limited.StandardBooster
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.MtgSet
import com.wingedsheep.sdk.model.Printing
import com.wingedsheep.sdk.model.TokenPrinting

/**
 * Exodus (1998)
 *
 * The third and final set in the Tempest block, set on the plane of Rath.
 * Exodus introduced the Buyback follow-up cards and the "tutor" enchantments,
 * and is home to staples like Survival of the Fittest and Recurring Nightmare.
 *
 * Set Code: EXO
 * Release Date: June 15, 1998
 * Card Count: 143
 */
object ExodusSet : MtgSet {

    override val code = "EXO"
    override val displayName = "Exodus"
    override val releaseDate = "1998-06-15"
    override val block = "Tempest"
    override val basicLandsFallbackCode = "TMP"

    // The original packs have no mythic or basic land slot (mtg.wtf/pack/exo).
    override val boosterStrategy: BoosterStrategy = StandardBooster(commons = 11, mythicChance = 0.0)

    override val tokenArt: List<TokenPrinting> = listOf(
        // Jackalope Herd
        TokenPrinting(
            name = "Beast",
            imageUri = "https://cards.scryfall.io/art_crop/front/c/b/cb80105c-d2c0-4f8c-9302-5e6152a60f54.jpg?1783946505",
        ),
    ) +
        TokenArtData.borrowedFrom("C14", code, "Pegasus") +
        TokenArtData.borrowedFrom("BRO", code, "Thopter")

    override val cards: List<CardDefinition> by lazy {
        CardDiscovery.findIn(CARDS_PACKAGE)
    }

    override val printings: List<Printing> by lazy {
        CardDiscovery.findPrintingsIn(CARDS_PACKAGE)
    }

    private const val CARDS_PACKAGE = "com.wingedsheep.mtg.sets.definitions.exo.cards"
}
