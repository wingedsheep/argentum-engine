package com.wingedsheep.mtg.sets.definitions.`8ed`

import com.wingedsheep.mtg.sets.discovery.CardDiscovery
import com.wingedsheep.sdk.limited.BoosterStrategy
import com.wingedsheep.sdk.limited.StandardBooster
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.MtgSet
import com.wingedsheep.sdk.model.Printing

/**
 * Eighth Edition (2003)
 *
 * Set Code: 8ED
 * Release Date: July 28, 2003
 *
 * The eighth core set — the first to use the modern card frame. An all-reprint
 * core set, so most cards live canonically in earlier sets and contribute a
 * [Printing] row here; only cards whose earliest printing is 8ED get a full
 * `card(...)` definition.
 */
object EighthEditionSet : MtgSet {

    override val code = "8ED"
    override val displayName = "Eighth Edition"
    override val releaseDate = "2003-07-28"

    /**
     * Eighth Edition packs (mtg.wtf/pack/8ed): 10 commons, 3 uncommons, a rare and a basic land
     * (supplied at deck building). There are no mythics; foils replacing a card of the same rarity
     * are cosmetic. The seven Core Game cards (S1-S7) never open in a pack.
     */
    override val boosterStrategy: BoosterStrategy = StandardBooster(commons = 10, mythicChance = 0.0)

    override val cards: List<CardDefinition> by lazy {
        CardDiscovery.findIn(CARDS_PACKAGE)
    }

    override val basicLands: List<CardDefinition> by lazy {
        CardDiscovery.findBasicLandsIn(CARDS_PACKAGE, code)
    }

    override val printings: List<Printing> by lazy {
        CardDiscovery.findPrintingsIn(CARDS_PACKAGE)
    }

    private const val CARDS_PACKAGE = "com.wingedsheep.mtg.sets.definitions.8ed.cards"
}
