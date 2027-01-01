package com.wingedsheep.mtg.sets.definitions.afr

import com.wingedsheep.mtg.sets.discovery.CardDiscovery
import com.wingedsheep.sdk.limited.BoosterStrategy
import com.wingedsheep.sdk.limited.StandardBooster
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.MtgSet
import com.wingedsheep.sdk.model.Printing

/**
 * Adventures in the Forgotten Realms
 *
 * Set Code: AFR
 */
object ForgottenRealmsSet : MtgSet {

    override val code = "AFR"
    override val displayName = "Adventures in the Forgotten Realms"
    override val releaseDate = "2021-07-23"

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
     * Draft Booster: 10 commons, 3 uncommons and a rare or mythic. The rare slot weights rares twice to mythics' once
     * (60 rares, 20 mythics -> 20/140). Source: the AFR draft booster sheets as kept in
     * taw/magic-search-engine (mtg.wtf/pack/afr).
     */
    override val boosterStrategy: BoosterStrategy = StandardBooster(commons = 10, mythicChance = 20.0 / 140)

    private const val CARDS_PACKAGE = "com.wingedsheep.mtg.sets.definitions.afr.cards"
}
