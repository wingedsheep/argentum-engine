package com.wingedsheep.mtg.sets.definitions.tsp

import com.wingedsheep.mtg.sets.definitions.tsb.TimeSpiralTimeshiftedSet
import com.wingedsheep.mtg.sets.discovery.CardDiscovery
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.limited.BoosterStrategy
import com.wingedsheep.sdk.limited.DedicatedSlot
import com.wingedsheep.sdk.limited.DedicatedSlotBooster
import com.wingedsheep.sdk.limited.SheetSelector
import com.wingedsheep.sdk.limited.StandardBooster
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.MtgSet
import com.wingedsheep.sdk.model.Printing
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.model.TokenPrinting

/**
 * Time Spiral (2006)
 *
 * A ruined Dominaria where time rifts bring back the past: suspend, split second, flash and storm
 * beside flanking, shadow, madness, buyback and Slivers from Magic's early years.
 *
 * Set Code: TSP
 * Release Date: October 6, 2006
 */
object TimeSpiralSet : MtgSet {

    override val code = "TSP"
    override val displayName = "Time Spiral"
    override val releaseDate = "2006-10-06"
    override val block = "Time Spiral"

    /**
     * Draft Booster: 10 commons, 3 uncommons and a rare from Time Spiral's own sheets, then one
     * Timeshifted card, each of the 121 equally likely. No mythics in 2006. Time Spiral's basics
     * weren't in draft boosters; they are supplied at deck building. The foil that replaced a common
     * in 9 packs of 40 is cosmetic and not modelled. Figures from mtg.wtf/pack/tsp.
     */
    override val boosterStrategy: BoosterStrategy by lazy {
        DedicatedSlotBooster(
            base = StandardBooster(commons = 10, mythicChance = 0.0),
            slots = listOf(
                DedicatedSlot(
                    sheet = SheetSelector.Named(boosterGuestCards.keys),
                    rarityWeights = mapOf(Rarity.SPECIAL to 1.0),
                ),
            ),
        )
    }

    /** The whole Timeshifted sheet: 121 older cards in their original frame, their own set (TSB). */
    override val boosterGuestCards: Map<String, String> by lazy {
        with(TimeSpiralTimeshiftedSet) {
            (cards.map { it.name } + printings.map { it.name }).associateWith { code }
        }
    }

    override val cards: List<CardDefinition> by lazy {
        CardDiscovery.findIn(CARDS_PACKAGE)
    }

    override val basicLands: List<CardDefinition> by lazy {
        CardDiscovery.findBasicLandsIn(CARDS_PACKAGE, code)
    }

    override val printings: List<Printing> by lazy {
        CardDiscovery.findPrintingsIn(CARDS_PACKAGE)
    }

    /**
     * Time Spiral printed no token cards. Kher Keep's named token borrows the only real
     * "Kobolds of Kher Keep" token art (Dominaria United's), so it doesn't fall back to the
     * generic Kobold.
     */
    override val tokenArt: List<TokenPrinting> = listOf(
        TokenPrinting(
            name = "Kobolds of Kher Keep",
            imageUri = "https://cards.scryfall.io/normal/front/7/4/74f7dd3d-dbb9-4cbd-8d06-381cb6a0de33.jpg?1783921127",
            power = 0,
            toughness = 1,
            colors = setOf(Color.RED),
        ),
    )

    private const val CARDS_PACKAGE = "com.wingedsheep.mtg.sets.definitions.tsp.cards"
}
