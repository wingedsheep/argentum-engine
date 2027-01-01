package com.wingedsheep.mtg.sets.definitions.eve

import com.wingedsheep.mtg.sets.discovery.CardDiscovery
import com.wingedsheep.mtg.sets.tokens.TokenArtData
import com.wingedsheep.sdk.limited.BoosterStrategy
import com.wingedsheep.sdk.limited.StandardBooster
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.MtgSet
import com.wingedsheep.sdk.model.Printing
import com.wingedsheep.sdk.model.TokenPrinting

/**
 * Eventide (2008)
 *
 * The second, small set of the Shadowmoor block: enemy-colour hybrid cards, retrace, chroma and
 * the untap symbol.
 *
 * Set Code: EVE
 * Release Date: 2008-07-25
 */
object EventideSet : MtgSet {

    override val code = "EVE"
    override val displayName = "Eventide"
    override val releaseDate = "2008-07-25"
    override val block = "Shadowmoor"

    /** Eventide printed no basic lands; its drafts and sealed pools used Shadowmoor's. */
    override val basicLandsFallbackCode = "SHM"

    /**
     * Draft Booster: 11 commons, 3 uncommons and a rare — no mythic rarity yet, and no basic land
     * slot (see [basicLandsFallbackCode]). The foil that replaced a common in 9 packs of 40 is
     * cosmetic and not modelled. Every card opens (Scryfall `set:eve is:booster` is 60 / 60 / 60).
     * Figures from mtg.wtf/pack/eve, which doesn't balance these mostly hybrid commons by color.
     */
    override val boosterStrategy: BoosterStrategy =
        StandardBooster(commons = 11, mythicChance = 0.0, commonOfEachColorChance = 0.0)

    override val tokenArt: List<TokenPrinting> =
        TokenArtData.borrowedFrom("SHM", code, "Wolf")

    override val cards: List<CardDefinition> by lazy {
        CardDiscovery.findIn(CARDS_PACKAGE)
    }

    override val basicLands: List<CardDefinition> by lazy {
        CardDiscovery.findBasicLandsIn(CARDS_PACKAGE, code)
    }

    override val printings: List<Printing> by lazy {
        CardDiscovery.findPrintingsIn(CARDS_PACKAGE)
    }

    private const val CARDS_PACKAGE = "com.wingedsheep.mtg.sets.definitions.eve.cards"
}
