package com.wingedsheep.mtg.sets.definitions.m21

import com.wingedsheep.mtg.sets.discovery.CardDiscovery
import com.wingedsheep.sdk.limited.BoosterStrategy
import com.wingedsheep.sdk.limited.LandSlotBooster
import com.wingedsheep.sdk.limited.StandardBooster
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.MtgSet
import com.wingedsheep.sdk.model.Printing

/**
 * Core Set 2021 (2020)
 *
 * Set Code: M21
 * Release Date: July 3, 2020
 */
object CoreSet2021Set : MtgSet {

    override val code = "M21"
    override val displayName = "Core Set 2021"
    override val releaseDate = "2020-07-03"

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
     * Draft Booster: 10 commons, 3 uncommons, a rare or mythic, and a land slot that holds one of the ten common gain
     * lands half of the time and a basic otherwise. The rare slot weights rares twice to mythics' once (53 rares,
     * 15 mythics -> 15/121). Source: the M21 draft booster sheets as kept in taw/magic-search-engine (mtg.wtf/pack/m21).
     */
    override val boosterStrategy: BoosterStrategy by lazy {
        LandSlotBooster(
            base = StandardBooster(commons = 10, mythicChance = 15.0 / 121),
            nonbasicLandNames = GAIN_LANDS,
            basicLands = basicLands.filter { it.metadata.inBooster },
            nonbasicChance = 0.5,
        )
    }

    private val GAIN_LANDS = setOf(
        "Bloodfell Caves", "Blossoming Sands", "Dismal Backwater", "Jungle Hollow", "Rugged Highlands",
        "Scoured Barrens", "Swiftwater Cliffs", "Thornwood Falls", "Tranquil Cove", "Wind-Scarred Crag",
    )

    private const val CARDS_PACKAGE = "com.wingedsheep.mtg.sets.definitions.m21.cards"
}
