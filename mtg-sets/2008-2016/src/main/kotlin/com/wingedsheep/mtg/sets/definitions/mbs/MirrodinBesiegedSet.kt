package com.wingedsheep.mtg.sets.definitions.mbs

import com.wingedsheep.mtg.sets.discovery.CardDiscovery
import com.wingedsheep.mtg.sets.tokens.TokenArtData
import com.wingedsheep.sdk.limited.BoosterStrategy
import com.wingedsheep.sdk.limited.StandardBooster
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.MtgSet
import com.wingedsheep.sdk.model.Printing
import com.wingedsheep.sdk.model.TokenPrinting

/**
 * Mirrodin Besieged Set (2011)
 *
 * Second set in the Scars of Mirrodin block. Continues the Mirran vs. Phyrexian
 * war on the plane of Mirrodin and introduces Battle Cry and Living Weapon.
 *
 * Set Code: MBS
 * Release Date: February 4, 2011
 * Card Count: 155
 */
object MirrodinBesiegedSet : MtgSet {

    override val code = "MBS"
    override val displayName = "Mirrodin Besieged"
    override val releaseDate = "2011-02-04"
    override val block = "Scars of Mirrodin"

    override val tokenArt: List<TokenPrinting> =
        TokenArtData.borrowedFrom("SOM", code, "Myr") +
        TokenArtData.borrowedFrom("CMM", code, "Phyrexian Myr")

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
     * 10 commons, 3 uncommons and a rare slot that prints rares twice to mythics' once (35 rares, 10 mythics), plus a
     * basic land supplied at deck building. The color chance matches the set's print runs
     * (https://www.lethe.xyz/mtg/collation/mbs.html).
     */
    override val boosterStrategy: BoosterStrategy =
        StandardBooster(commons = 10, mythicChance = 10.0 / 80, commonOfEachColorChance = 0.4)

    private const val CARDS_PACKAGE = "com.wingedsheep.mtg.sets.definitions.mbs.cards"
}
