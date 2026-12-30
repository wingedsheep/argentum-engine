package com.wingedsheep.mtg.sets.definitions.fut

import com.wingedsheep.mtg.sets.discovery.CardDiscovery
import com.wingedsheep.sdk.limited.BoosterStrategy
import com.wingedsheep.sdk.limited.StandardBooster
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.MtgSet
import com.wingedsheep.sdk.model.Printing
import com.wingedsheep.sdk.model.TokenPrinting

/**
 * Future Sight (2007)
 *
 * The third set of the Time Spiral block: glimpses of Magic's possible futures. 81 "futureshifted" cards
 * preview mechanics from sets yet to come, beside the block's suspend, echo, vanishing and Slivers, plus
 * grandeur, the il-Dal and il-Vec mages, Pacts and the Magus cycle.
 *
 * Set Code: FUT
 * Release Date: May 4, 2007
 */
object FutureSightSet : MtgSet {

    override val code = "FUT"
    override val displayName = "Future Sight"
    override val releaseDate = "2007-05-04"
    override val block = "Time Spiral"

    /** Future Sight printed no basic lands; its drafts and sealed pools used Time Spiral's. */
    override val basicLandsFallbackCode = "TSP"

    /**
     * Draft Booster: 11 commons, 3 uncommons and a rare from the 180-card set (60 / 60 / 60). The
     * futureshifted cards share the ordinary rarity sheets. No mythics in 2007, no basic land slot (Time
     * Spiral's are supplied at deck building — see [basicLandsFallbackCode]); the foil that replaced a
     * common in 9 packs of 40 is cosmetic and not modelled. Figures from mtg.wtf/pack/fut.
     */
    override val boosterStrategy: BoosterStrategy = StandardBooster(commons = 11, mythicChance = 0.0)

    override val tokenArt: List<TokenPrinting> = listOf(
        // TTSR #13
        TokenPrinting(
            name = "Saproling",
            imageUri = "https://cards.scryfall.io/normal/front/e/d/ed58cd8c-b11a-4109-b789-0eb92eaf0184.jpg?1783927694",
        ),
        // Festering Goblin
        TokenPrinting(
            name = "Festering Goblin",
            imageUri = "https://cards.scryfall.io/art_crop/front/e/7/e7209cc8-b519-4f27-87d8-b12e239a121f.jpg",
        ),
        // Goldmeadow Harrier
        TokenPrinting(
            name = "Goldmeadow Harrier",
            imageUri = "https://cards.scryfall.io/art_crop/front/b/6/b6a7508c-2815-40eb-92f7-3e66dfb28484.jpg?1783942915",
        ),
    )

    override val cards: List<CardDefinition> by lazy {
        CardDiscovery.findIn(CARDS_PACKAGE)
    }

    override val basicLands: List<CardDefinition> by lazy {
        CardDiscovery.findBasicLandsIn(CARDS_PACKAGE, code)
    }

    override val printings: List<Printing> by lazy {
        CardDiscovery.findPrintingsIn(CARDS_PACKAGE)
    }

    private const val CARDS_PACKAGE = "com.wingedsheep.mtg.sets.definitions.fut.cards"
}
