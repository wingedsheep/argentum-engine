package com.wingedsheep.mtg.sets.definitions.nph

import com.wingedsheep.mtg.sets.discovery.CardDiscovery
import com.wingedsheep.mtg.sets.tokens.TokenArtData
import com.wingedsheep.sdk.limited.BoosterStrategy
import com.wingedsheep.sdk.limited.StandardBooster
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.MtgSet
import com.wingedsheep.sdk.model.Printing
import com.wingedsheep.sdk.model.TokenPrinting

/**
 * New Phyrexia Set (2011)
 *
 * Third and final set in the Scars of Mirrodin block. Phyrexia's victory over Mirrodin;
 * introduces Phyrexian mana and the Living Weapon mechanic's continuation.
 *
 * Set Code: NPH
 * Release Date: May 13, 2011
 * Card Count: 175
 */
object NewPhyrexiaSet : MtgSet {

    override val code = "NPH"
    override val displayName = "New Phyrexia"
    override val releaseDate = "2011-05-13"
    override val block = "Scars of Mirrodin"

    // The printed token is titled "Golem". Keep its art under the engine's token name.
    override val tokenArt: List<TokenPrinting> =
        TokenArtData.forSet(code).filter { it.name == "Golem" }.map { it.copy(name = "Phyrexian Golem") }

    override val cards: List<CardDefinition> by lazy {
        CardDiscovery.findIn(CARDS_PACKAGE)
    }

    override val printings: List<Printing> by lazy {
        CardDiscovery.findPrintingsIn(CARDS_PACKAGE)
    }

    override val basicLands: List<CardDefinition> by lazy {
        CardDiscovery.findBasicLandsIn(CARDS_PACKAGE, code)
    }

    /**
     * 10 commons, 3 uncommons and a rare slot that prints rares twice to mythics' once (35 rares, 10 mythics), plus a
     * basic land supplied at deck building. The color chance matches the set's print runs
     * (https://www.lethe.xyz/mtg/collation/nph.html).
     */
    override val boosterStrategy: BoosterStrategy =
        StandardBooster(commons = 10, mythicChance = 10.0 / 80, commonOfEachColorChance = 0.65)

    private const val CARDS_PACKAGE = "com.wingedsheep.mtg.sets.definitions.nph.cards"
}
