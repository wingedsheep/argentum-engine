package com.wingedsheep.mtg.sets.definitions.pcy

import com.wingedsheep.mtg.sets.discovery.CardDiscovery
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.limited.BoosterStrategy
import com.wingedsheep.sdk.limited.StandardBooster
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.MtgSet
import com.wingedsheep.sdk.model.Printing
import com.wingedsheep.sdk.model.TokenPrinting

/**
 * Prophecy (2000)
 *
 * Set Code: PCY
 * Release Date: 2000-06-05
 */
object ProphecySet : MtgSet {

    override val code = "PCY"
    override val displayName = "Prophecy"
    override val releaseDate = "2000-06-05"
    override val block = "Masques"
    override val basicLandsFallbackCode = "MMQ"

    // Original nonfoil packs (mtg.wtf/pack/pcy) have no dedicated land or mythic slot.
    override val boosterStrategy: BoosterStrategy = StandardBooster(commons = 11, mythicChance = 0.0)

    override val cards: List<CardDefinition> by lazy {
        CardDiscovery.findIn(CARDS_PACKAGE)
    }

    override val printings: List<Printing> by lazy {
        CardDiscovery.findPrintingsIn(CARDS_PACKAGE)
    }

    /**
     * Prophecy predates token *cards* — Scryfall has no `tpcy` set to sync from — so its
     * token art is self-hosted under `web-client/public/images/tokens/` and declared here, the
     * same route Invasion, Apocalypse and Odyssey take.
     */
    override val tokenArt: List<TokenPrinting> = listOf(
        TokenPrinting("Elephant", "/images/tokens/pcy-elephant.svg", 0, 0, setOf(Color.GREEN)),
        TokenPrinting("Minion", "/images/tokens/pcy-minion.svg", 1, 1, setOf(Color.BLACK)),
        TokenPrinting(
            name = "Squirrel",
            imageUri = "/images/tokens/pcy-squirrel.jpeg",
            power = 1,
            toughness = 1,
            colors = setOf(Color.GREEN),
        ),
    )

    private const val CARDS_PACKAGE = "com.wingedsheep.mtg.sets.definitions.pcy.cards"
}
