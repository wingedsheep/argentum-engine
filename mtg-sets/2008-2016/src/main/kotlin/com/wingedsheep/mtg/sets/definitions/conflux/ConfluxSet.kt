package com.wingedsheep.mtg.sets.definitions.conflux

import com.wingedsheep.mtg.sets.discovery.CardDiscovery
import com.wingedsheep.mtg.sets.tokens.TokenArtData
import com.wingedsheep.sdk.limited.BoosterStrategy
import com.wingedsheep.sdk.limited.StandardBooster
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.MtgSet
import com.wingedsheep.sdk.model.Printing
import com.wingedsheep.sdk.model.TokenPrinting

/**
 * Conflux (2009)
 *
 * Set Code: CON
 * Release Date: February 6, 2009
 */
object ConfluxSet : MtgSet {

    override val code = "CON"
    override val displayName = "Conflux"
    override val releaseDate = "2009-02-06"
    override val block = "Shards of Alara"

    /** Conflux printed no basic lands; its boosters carried Shards of Alara's. */
    override val basicLandsFallbackCode = "ALA"

    /**
     * Draft Booster: 10 commons, 3 uncommons and a rare slot that opens a mythic one pack in eight (each rare
     * printed twice on the sheet, each mythic once: 35 rares and 10 mythics make it 10 in 80), plus a Shards of
     * Alara basic (see [basicLandsFallbackCode]) supplied at deck building. The foil that replaced a common in
     * 9 packs of 40 is cosmetic and not modelled. Every card opens (Scryfall `set:con is:booster` is
     * 60 / 40 / 35 / 10). Figures from mtg.wtf/pack/con.
     */
    override val boosterStrategy: BoosterStrategy =
        StandardBooster(commons = 10, mythicChance = 0.125, commonOfEachColorChance = 0.5)

    override val tokenArt: List<TokenPrinting> =
        TokenArtData.borrowedFrom("ALA", code, "Saproling", "Soldier")

    override val cards: List<CardDefinition> by lazy {
        CardDiscovery.findIn(CARDS_PACKAGE)
    }

    override val basicLands: List<CardDefinition> by lazy {
        CardDiscovery.findBasicLandsIn(CARDS_PACKAGE, code)
    }

    override val printings: List<Printing> by lazy {
        CardDiscovery.findPrintingsIn(CARDS_PACKAGE)
    }

    private const val CARDS_PACKAGE = "com.wingedsheep.mtg.sets.definitions.conflux.cards"
}
