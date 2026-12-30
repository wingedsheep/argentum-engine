package com.wingedsheep.mtg.sets.definitions.mor

import com.wingedsheep.mtg.sets.discovery.CardDiscovery
import com.wingedsheep.mtg.sets.tokens.TokenArtData
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.limited.BoosterStrategy
import com.wingedsheep.sdk.limited.StandardBooster
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.MtgSet
import com.wingedsheep.sdk.model.Printing
import com.wingedsheep.sdk.model.TokenPrinting

/**
 * Morningtide (2008)
 *
 * The second, small set of the Lorwyn block: class-based tribal (kinship, prowl, reinforce),
 * the bannerets and the Kindred Equipment cycle.
 *
 * Set Code: MOR
 * Release Date: 2008-02-01
 */
object MorningtideSet : MtgSet {

    override val code = "MOR"
    override val displayName = "Morningtide"
    override val releaseDate = "2008-02-01"
    override val block = "Lorwyn"

    /** Morningtide printed no basic lands; its drafts and sealed pools used Lorwyn's. */
    override val basicLandsFallbackCode = "LRW"

    /**
     * Draft Booster: 11 commons, 3 uncommons and a rare — no mythic rarity yet, and no basic land
     * slot (see [basicLandsFallbackCode]). The foil that replaced a common in 9 packs of 40 is
     * cosmetic and not modelled. Every card opens (60 / 40 / 50). Figures from mtg.wtf/pack/mor.
     */
    override val boosterStrategy: BoosterStrategy = StandardBooster(commons = 11, mythicChance = 0.0)

    override val tokenArt: List<TokenPrinting> =
        TokenArtData.borrowedFrom("LRW", code, "Elemental", "Elf Warrior")
            .filter { it.colors == setOf(Color.GREEN) }

    override val cards: List<CardDefinition> by lazy {
        CardDiscovery.findIn(CARDS_PACKAGE)
    }

    override val printings: List<Printing> by lazy {
        CardDiscovery.findPrintingsIn(CARDS_PACKAGE)
    }

    private const val CARDS_PACKAGE = "com.wingedsheep.mtg.sets.definitions.mor.cards"
}
