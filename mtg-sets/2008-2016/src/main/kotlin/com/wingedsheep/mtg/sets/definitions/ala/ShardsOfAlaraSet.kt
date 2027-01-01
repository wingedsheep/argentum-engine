package com.wingedsheep.mtg.sets.definitions.ala

import com.wingedsheep.mtg.sets.discovery.CardDiscovery
import com.wingedsheep.sdk.limited.BoosterStrategy
import com.wingedsheep.sdk.limited.StandardBooster
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.MtgSet
import com.wingedsheep.sdk.model.Printing

/**
 * Shards of Alara Set (2008)
 *
 * Shards of Alara is the first set in the Alara block. The plane of Alara is
 * split into five shards, each tied to three allied colors of mana. It
 * introduced devour, exalted, unearth, and the cycling of three-color shards.
 *
 * Set Code: ALA
 * Release Date: October 3, 2008
 * Card Count: 250
 */
object ShardsOfAlaraSet : MtgSet {

    override val code = "ALA"
    override val displayName = "Shards of Alara"
    override val releaseDate = "2008-10-03"
    override val block = "Alara"

    /**
     * Draft Booster: 10 commons, 3 uncommons and a rare slot that opens a mythic about one pack in eight (each
     * rare printed twice on the sheet, each mythic once: 53 rares and 15 mythics make it 15 in 121), plus a basic
     * land supplied at deck building. The foil that replaced a common in 9 packs of 40 is cosmetic and not
     * modelled. Every card opens (Scryfall `set:ala is:booster -t:basic` is 101 / 60 / 53 / 15; Rafiq of the
     * Many's #250 intro-pack variant is the only non-booster printing). Figures from mtg.wtf/pack/ala;
     * the color chance matches the print runs (https://www.lethe.xyz/mtg/collation/ala.html).
     */
    override val boosterStrategy: BoosterStrategy =
        StandardBooster(commons = 10, mythicChance = 15.0 / 121, commonOfEachColorChance = 0.35)

    override val cards: List<CardDefinition> by lazy {
        CardDiscovery.findIn(CARDS_PACKAGE)
    }

    override val basicLands: List<CardDefinition> by lazy {
        CardDiscovery.findBasicLandsIn(CARDS_PACKAGE, code)
    }

    override val printings: List<Printing> by lazy {
        CardDiscovery.findPrintingsIn(CARDS_PACKAGE)
    }

    private const val CARDS_PACKAGE = "com.wingedsheep.mtg.sets.definitions.ala.cards"
}
