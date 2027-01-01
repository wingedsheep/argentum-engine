package com.wingedsheep.mtg.sets.definitions.shm

import com.wingedsheep.mtg.sets.discovery.CardDiscovery
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.MtgSet
import com.wingedsheep.sdk.model.Printing
import com.wingedsheep.sdk.limited.BoosterStrategy
import com.wingedsheep.sdk.limited.StandardBooster

/**
 * Shadowmoor (2008)
 *
 * The first set of the Shadowmoor block: Lorwyn's dark mirror, with allied-colour hybrid cards,
 * -1/-1 counters (wither and persist), the untap symbol and colour-count payoffs.
 *
 * Set Code: SHM
 * Release Date: 2008-05-02
 */
object ShadowmoorSet : MtgSet {

    override val code = "SHM"
    override val displayName = "Shadowmoor"
    override val releaseDate = "2008-05-02"
    override val block = "Shadowmoor"

    /**
     * Draft Booster: 11 commons, 3 uncommons and a rare — no mythic rarity yet, and no basic land
     * slot (basics are supplied at deck building). The foil that replaced a common in 9 packs of 40
     * is cosmetic and not modelled. Every non-basic card opens (Scryfall `set:shm is:booster -t:basic`
     * is 121 / 80 / 80). Figures from mtg.wtf/pack/shm; the
     * color chance matches the print runs (https://www.lethe.xyz/mtg/collation/shm.html).
     */
    override val boosterStrategy: BoosterStrategy =
        StandardBooster(commons = 11, mythicChance = 0.0, commonOfEachColorChance = 0.25)

    override val cards: List<CardDefinition> by lazy {
        CardDiscovery.findIn(CARDS_PACKAGE)
    }

    override val basicLands: List<CardDefinition> by lazy {
        CardDiscovery.findBasicLandsIn(CARDS_PACKAGE, code)
    }

    override val printings: List<Printing> by lazy {
        CardDiscovery.findPrintingsIn(CARDS_PACKAGE)
    }

    private const val CARDS_PACKAGE = "com.wingedsheep.mtg.sets.definitions.shm.cards"
}
