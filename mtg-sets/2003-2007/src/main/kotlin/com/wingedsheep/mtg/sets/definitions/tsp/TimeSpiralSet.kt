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
     * Time Spiral printed no token cards. Use the Remastered sheet where possible.
     * Kher Keep's named token borrows the only real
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
        // TTSR #14
        TokenPrinting(
            name = "Assembly-Worker",
            imageUri = "https://cards.scryfall.io/normal/front/e/7/e72daa68-0680-431c-a616-b3693fd58813.jpg?1783927692",
        ),
        // TTSR #8
        TokenPrinting(
            name = "Goblin",
            imageUri = "https://cards.scryfall.io/normal/front/2/3/234007e2-624f-42d0-af7f-9788f9f35fab.jpg?1783927695",
        ),
        // TTSR #1
        TokenPrinting(
            name = "Griffin",
            imageUri = "https://cards.scryfall.io/normal/front/2/e/2e7a7388-3f80-41c0-a042-d6b8ef3cf291.jpg?1783927700",
        ),
        // TTSR #13
        TokenPrinting(
            name = "Saproling",
            imageUri = "https://cards.scryfall.io/normal/front/e/d/ed58cd8c-b11a-4109-b789-0eb92eaf0184.jpg?1783927694",
        ),
        // TTSR #6
        TokenPrinting(
            name = "Spider",
            imageUri = "https://cards.scryfall.io/normal/front/9/6/96e8f429-5a66-4bcd-8a1f-69f9b79c0f5b.jpg?1783927696",
        ),
        // TUMA #1
        TokenPrinting(
            name = "Citizen",
            imageUri = "https://cards.scryfall.io/normal/front/1/6/165164e7-5693-4d65-b789-8ed8a222365b.jpg?1783933883",
        ),
        TokenPrinting("Camarid", "/images/tokens/art_crop/fem-camarid.jpeg"),
    )

    private const val CARDS_PACKAGE = "com.wingedsheep.mtg.sets.definitions.tsp.cards"
}
