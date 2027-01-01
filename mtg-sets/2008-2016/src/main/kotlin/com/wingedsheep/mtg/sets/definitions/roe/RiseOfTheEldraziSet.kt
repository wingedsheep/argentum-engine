package com.wingedsheep.mtg.sets.definitions.roe

import com.wingedsheep.mtg.sets.discovery.CardDiscovery
import com.wingedsheep.mtg.sets.tokens.TokenArtData
import com.wingedsheep.sdk.limited.BoosterStrategy
import com.wingedsheep.sdk.limited.StandardBooster
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.MtgSet
import com.wingedsheep.sdk.model.Printing
import com.wingedsheep.sdk.model.TokenPrinting

/**
 * Rise of the Eldrazi Set (2010)
 *
 * Rise of the Eldrazi is the third set in the Zendikar block, introducing
 * the Eldrazi as colorless titans and the Level Up, Rebound, and Totem
 * Armor mechanics. The Eldrazi titans Emrakul, Kozilek, and Ulamog
 * debuted here.
 *
 * Set Code: ROE
 * Release Date: April 23, 2010
 * Card Count: 248
 */
object RiseOfTheEldraziSet : MtgSet {

    override val code = "ROE"
    override val displayName = "Rise of the Eldrazi"
    override val releaseDate = "2010-04-23"
    override val block = "Zendikar"

    /**
     * Draft Booster: 10 commons, 3 uncommons and a rare or mythic (rares print twice on the sheet,
     * mythics once: 53 rares and 15 mythics make the upgrade 15 in 121), plus a basic land from a
     * basic-only land slot, supplied at deck building. The foil that replaced a common in 9 packs
     * of 40 is cosmetic and not modelled. Every non-basic card opens (Scryfall
     * `set:roe is:booster -t:basic` is 100 / 60 / 53 / 15). Figures from mtg.wtf/pack/roe
     * (taw/magic-search-engine) and Scryfall.
     */
    override val boosterStrategy: BoosterStrategy =
        StandardBooster(commons = 10, mythicChance = 15.0 / 121, commonOfEachColorChance = 0.5)

    override val tokenArt: List<TokenPrinting> =
        TokenArtData.borrowedFrom("C14", code, "Elephant") +
        TokenArtData.borrowedFrom("ZEN", code, "Kor Soldier")

    override val cards: List<CardDefinition> by lazy {
        CardDiscovery.findIn(CARDS_PACKAGE)
    }

    override val basicLands: List<CardDefinition> by lazy {
        CardDiscovery.findBasicLandsIn(CARDS_PACKAGE, code)
    }

    override val printings: List<Printing> by lazy {
        CardDiscovery.findPrintingsIn(CARDS_PACKAGE)
    }

    private const val CARDS_PACKAGE = "com.wingedsheep.mtg.sets.definitions.roe.cards"
}
