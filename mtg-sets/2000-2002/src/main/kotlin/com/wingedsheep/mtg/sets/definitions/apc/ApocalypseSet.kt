package com.wingedsheep.mtg.sets.definitions.apc

import com.wingedsheep.mtg.sets.discovery.CardDiscovery
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.limited.BoosterStrategy
import com.wingedsheep.sdk.limited.StandardBooster
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.MtgSet
import com.wingedsheep.sdk.model.Printing
import com.wingedsheep.sdk.model.TokenPrinting

/**
 * Apocalypse (2001)
 *
 * Set Code: APC
 * Release Date: 2001-06-04
 */
object ApocalypseSet : MtgSet {

    override val code = "APC"
    override val displayName = "Apocalypse"
    override val releaseDate = "2001-06-04"
    override val block = "Invasion"
    override val basicLandsFallbackCode = "INV"

    // mtg.wtf/pack/apc has no land slot. Foils replace a card of the same rarity.
    override val boosterStrategy: BoosterStrategy = StandardBooster(commons = 11, mythicChance = 0.0)

    override val cards: List<CardDefinition> by lazy {
        CardDiscovery.findIn(CARDS_PACKAGE)
    }

    override val printings: List<Printing> by lazy {
        CardDiscovery.findPrintingsIn(CARDS_PACKAGE)
    }

    /**
     * There is no tapc token set. Reuse Invasion’s Saproling and supply local art
     * for Haunted Angel’s black 3/3 token.
     */
    override val tokenArt: List<TokenPrinting> = listOf(
        TokenPrinting("Saproling", "/images/tokens/inv-saproling.jpeg", 1, 1, setOf(Color.GREEN)),
        TokenPrinting(
            name = "Angel",
            imageUri = "/images/tokens/apc-angel.svg",
            power = 3,
            toughness = 3,
            colors = setOf(Color.BLACK),
        ),
        TokenPrinting(
            name = "Cat",
            imageUri = "/images/tokens/apc-cat.jpeg",
            power = 2,
            toughness = 1,
            colors = setOf(Color.BLACK),
        ),
        TokenPrinting(
            name = "Goblin Soldier",
            imageUri = "/images/tokens/apc-goblin-soldier.jpeg",
            power = 1,
            toughness = 1,
            colors = setOf(Color.WHITE, Color.RED),
        ),
        TokenPrinting(
            name = "Kavu",
            imageUri = "/images/tokens/apc-kavu.jpeg",
            power = 3,
            toughness = 3,
            colors = setOf(Color.BLACK),
        ),
        TokenPrinting(
            name = "Wurm",
            imageUri = "/images/tokens/apc-wurm.jpeg",
            power = 6,
            toughness = 6,
            colors = setOf(Color.BLACK),
        ),
    )

    private const val CARDS_PACKAGE = "com.wingedsheep.mtg.sets.definitions.apc.cards"
}
