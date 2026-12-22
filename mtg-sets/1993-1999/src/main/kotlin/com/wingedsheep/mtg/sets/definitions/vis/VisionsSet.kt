package com.wingedsheep.mtg.sets.definitions.vis

import com.wingedsheep.mtg.sets.discovery.CardDiscovery
import com.wingedsheep.sdk.limited.BoosterStrategy
import com.wingedsheep.sdk.limited.StandardBooster
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.MtgSet
import com.wingedsheep.sdk.model.Printing
import com.wingedsheep.sdk.model.TokenPrinting

/**
 * Visions Set (1997)
 *
 * Visions was the second set in the Mirage block, a stand-alone expansion set
 * on the plane of Jamuraa. It continued the Mirage block's themes and is the
 * earliest printing of several cards later reprinted in Invasion.
 *
 * Set Code: VIS
 * Release Date: February 3, 1997
 * Card Count: 167
 */
object VisionsSet : MtgSet {

    override val code = "VIS"
    override val displayName = "Visions"
    override val releaseDate = "1997-02-03"
    override val block = "Mirage"
    override val basicLandsFallbackCode = "POR"

    // The original packs have no mythic or basic land slot (mtg.wtf/pack/vis).
    override val boosterStrategy: BoosterStrategy = StandardBooster(commons = 11, mythicChance = 0.0)

    override val cards: List<CardDefinition> by lazy {
        CardDiscovery.findIn(CARDS_PACKAGE)
    }

    override val printings: List<Printing> by lazy {
        CardDiscovery.findPrintingsIn(CARDS_PACKAGE)
    }

    // Visions predates printed tokens. Use matching later printings where available.
    override val tokenArt = listOf(
        TokenPrinting(
            name = "Butterfly",
            imageUri = "https://cards.scryfall.io/normal/front/d/7/d7636957-f183-4f58-87a6-056cde657114.jpg?1783916646",
        ),
        TokenPrinting(name = "Prism", imageUri = "/images/tokens/vis-prism.svg"),
        TokenPrinting(
            name = "Sheep",
            imageUri = "https://cards.scryfall.io/normal/front/3/a/3acb4442-e7e5-482b-9ce8-f1af8069114e.jpg?1783918310",
        ),
        TokenPrinting(
            name = "Snake",
            imageUri = "https://cards.scryfall.io/normal/front/4/b/4bfc751d-af71-49ff-a8b2-0d3a20eb136a.jpg?1783907688",
        ),
    )

    private const val CARDS_PACKAGE = "com.wingedsheep.mtg.sets.definitions.vis.cards"
}
