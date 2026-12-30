package com.wingedsheep.mtg.sets.definitions.voc

import com.wingedsheep.mtg.sets.discovery.CardDiscovery
import com.wingedsheep.mtg.sets.tokens.TokenArtData
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.MtgSet
import com.wingedsheep.sdk.model.Printing
import com.wingedsheep.sdk.model.TokenPrinting

/**
 * Innistrad: Crimson Vow Commander (2021)
 *
 * Commander preconstructed decks released alongside Innistrad: Crimson Vow.
 *
 * Set Code: VOC
 * Release Date: November 19, 2021
 */
object InnistradCrimsonVowCommanderSet : MtgSet {

    override val code = "VOC"
    override val displayName = "Innistrad: Crimson Vow Commander"
    override val releaseDate = "2021-11-19"
    override val sealedSupported = false

    override val tokenArt: List<TokenPrinting> =
        TokenArtData.borrowedFrom("VOW", code, "Blood", "Treasure")

    override val cards: List<CardDefinition> by lazy {
        CardDiscovery.findIn(CARDS_PACKAGE)
    }

    override val printings: List<Printing> by lazy {
        CardDiscovery.findPrintingsIn(CARDS_PACKAGE)
    }

    private const val CARDS_PACKAGE = "com.wingedsheep.mtg.sets.definitions.voc.cards"
}
