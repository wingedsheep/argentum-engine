package com.wingedsheep.mtg.sets.definitions.tor

import com.wingedsheep.mtg.sets.discovery.CardDiscovery
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.limited.BoosterStrategy
import com.wingedsheep.sdk.limited.StandardBooster
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.MtgSet
import com.wingedsheep.sdk.model.Printing
import com.wingedsheep.sdk.model.TokenPrinting

/**
 * Torment (2002)
 *
 * Set Code: TOR
 * Release Date: 2002-02-04
 */
object TormentSet : MtgSet {

    override val code = "TOR"
    override val displayName = "Torment"
    override val releaseDate = "2002-02-04"
    override val block = "Odyssey"
    override val basicLandsFallbackCode = "POR"

    // Each foil takes a slot of its own rarity (mtg.wtf/pack/tor). That model's guarantee of a common
    // of every colour is not modelled; it barely changes any card's odds.
    override val boosterStrategy: BoosterStrategy = StandardBooster(commons = 11, mythicChance = 0.0)

    override val cards: List<CardDefinition> by lazy {
        CardDiscovery.findIn(CARDS_PACKAGE)
    }

    override val printings: List<Printing> by lazy {
        CardDiscovery.findPrintingsIn(CARDS_PACKAGE)
    }

    /**
     * Torment predates token *cards*, so its tokens use the self-hosted art of its block's first
     * set, Odyssey.
     */
    override val tokenArt: List<TokenPrinting> = listOf(
        TokenPrinting(
            name = "Squirrel",
            imageUri = "/images/tokens/ody-squirrel.jpeg",
            power = 1,
            toughness = 1,
            colors = setOf(Color.GREEN),
        ),
    )

    private const val CARDS_PACKAGE = "com.wingedsheep.mtg.sets.definitions.tor.cards"
}
