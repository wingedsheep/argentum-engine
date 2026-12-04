package com.wingedsheep.mtg.sets.definitions.v10

import com.wingedsheep.mtg.sets.discovery.CardDiscovery
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.MtgSet
import com.wingedsheep.sdk.model.Printing

/**
 * From the Vault: Relics
 *
 * A fifteen-card premium reprint product, all artifacts, all foil. It carries no boosters and no
 * basic lands, so it is not a sealed/draft environment — but it is the earliest real printing of
 * Sword of Body and Mind, which Scars of Mirrodin later printed.
 *
 * Set Code: V10
 * Release Date: August 27, 2010
 */
object FromTheVaultRelicsSet : MtgSet {

    override val code = "V10"
    override val displayName = "From the Vault: Relics"
    override val releaseDate = "2010-08-27"
    override val incomplete = true
    override val sealedSupported = false

    override val cards: List<CardDefinition> by lazy {
        CardDiscovery.findIn(CARDS_PACKAGE)
    }

    override val printings: List<Printing> by lazy {
        CardDiscovery.findPrintingsIn(CARDS_PACKAGE)
    }

    private const val CARDS_PACKAGE = "com.wingedsheep.mtg.sets.definitions.v10.cards"
}
