package com.wingedsheep.mtg.sets.definitions.som

import com.wingedsheep.mtg.sets.discovery.CardDiscovery
import com.wingedsheep.sdk.limited.BoosterStrategy
import com.wingedsheep.sdk.limited.StandardBooster
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.MtgSet
import com.wingedsheep.sdk.model.Printing

/**
 * Scars of Mirrodin (2010)
 *
 * Set Code: SOM
 * Release Date: October 1, 2010
 */
object ScarsOfMirrodinSet : MtgSet {

    override val code = "SOM"
    override val displayName = "Scars of Mirrodin"
    override val releaseDate = "2010-10-01"
    override val block = "Scars of Mirrodin"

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
     * 10 commons, 3 uncommons and a rare slot that prints rares twice to mythics' once (53 rares, 15 mythics), plus a
     * basic land supplied at deck building. The color chance matches the set's print runs
     * (https://www.lethe.xyz/mtg/collation/som.html).
     */
    override val boosterStrategy: BoosterStrategy =
        StandardBooster(commons = 10, mythicChance = 15.0 / 121, commonOfEachColorChance = 0.15)

    private const val CARDS_PACKAGE = "com.wingedsheep.mtg.sets.definitions.som.cards"
}
