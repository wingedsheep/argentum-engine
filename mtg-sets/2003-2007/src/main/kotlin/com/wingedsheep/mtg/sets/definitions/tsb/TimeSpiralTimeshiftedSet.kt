package com.wingedsheep.mtg.sets.definitions.tsb

import com.wingedsheep.mtg.sets.discovery.CardDiscovery
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.MtgSet
import com.wingedsheep.sdk.model.Printing

/**
 * Time Spiral Timeshifted (2006)
 *
 * The 121-card "timeshifted" sheet: older cards reprinted in their original frame, one in every Time
 * Spiral booster. It was never sold on its own, so it is not a sealed/draft environment. Every card
 * but Arena, whose only earlier printing was a promo, is a reprint of a card from an earlier set.
 *
 * Set Code: TSB
 * Release Date: October 6, 2006
 */
object TimeSpiralTimeshiftedSet : MtgSet {

    override val code = "TSB"
    override val displayName = "Time Spiral Timeshifted"
    override val releaseDate = "2006-10-06"
    override val block = "Time Spiral"
    override val sealedSupported = false

    override val cards: List<CardDefinition> by lazy {
        CardDiscovery.findIn(CARDS_PACKAGE)
    }

    override val printings: List<Printing> by lazy {
        CardDiscovery.findPrintingsIn(CARDS_PACKAGE)
    }

    private const val CARDS_PACKAGE = "com.wingedsheep.mtg.sets.definitions.tsb.cards"
}
