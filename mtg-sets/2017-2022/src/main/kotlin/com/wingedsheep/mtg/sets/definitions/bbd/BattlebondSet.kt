package com.wingedsheep.mtg.sets.definitions.bbd

import com.wingedsheep.mtg.sets.discovery.CardDiscovery
import com.wingedsheep.sdk.limited.BoosterStrategy
import com.wingedsheep.sdk.limited.LandSlotBooster
import com.wingedsheep.sdk.limited.PartnerDraftBooster
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.MtgSet
import com.wingedsheep.sdk.model.Printing

/** Battlebond (2018), a multiplayer draft set. */
object BattlebondSet : MtgSet {
    override val code = "BBD"
    override val displayName = "Battlebond"
    override val releaseDate = "2018-06-08"

    override val boosterStrategy: BoosterStrategy by lazy {
        val basics = basicLands.filter { it.metadata.inBooster }
        LandSlotBooster(
            base = PartnerDraftBooster(basics),
            basicLands = basics,
            nonbasicLandNames = emptySet(),
            nonbasicChance = 0.0,
        )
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

    private const val CARDS_PACKAGE = "com.wingedsheep.mtg.sets.definitions.bbd.cards"
}
