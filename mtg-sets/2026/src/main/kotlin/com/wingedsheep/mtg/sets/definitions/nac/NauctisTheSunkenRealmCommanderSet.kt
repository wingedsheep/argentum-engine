package com.wingedsheep.mtg.sets.definitions.nac

import com.wingedsheep.mtg.sets.discovery.CardDiscovery
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.MtgSet
import com.wingedsheep.sdk.model.Printing

object NauctisTheSunkenRealmCommanderSet : MtgSet {

    override val code = "NAC"
    override val displayName = "Nauctis: The Sunken Realm Commander"
    override val releaseDate = "2027-02-05"
    override val sealedSupported = false
    // Only the preview cards are published so far.
    override val incomplete = true

    override val cards: List<CardDefinition> by lazy {
        CardDiscovery.findIn(CARDS_PACKAGE)
    }

    override val printings: List<Printing> by lazy {
        CardDiscovery.findPrintingsIn(CARDS_PACKAGE)
    }

    private const val CARDS_PACKAGE = "com.wingedsheep.mtg.sets.definitions.nac.cards"
}
