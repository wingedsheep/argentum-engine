package com.wingedsheep.mtg.sets.definitions.mh1

import com.wingedsheep.mtg.sets.discovery.CardDiscovery
import com.wingedsheep.mtg.sets.tokens.TokenArtData
import com.wingedsheep.sdk.limited.BoosterStrategy
import com.wingedsheep.sdk.limited.LandSlotBooster
import com.wingedsheep.sdk.limited.StandardBooster
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.MtgSet
import com.wingedsheep.sdk.model.Printing
import com.wingedsheep.sdk.model.TokenPrinting

/**
 * Modern Horizons
 *
 * Set Code: MH1
 */
object ModernHorizonsSet : MtgSet {

    override val code = "MH1"
    override val displayName = "Modern Horizons"
    override val releaseDate = "2019-06-14"

    // MH1 prints only snow basics. Borrow ordinary basics for deck building, keeping snow in packs.
    override val basicLandsFallbackCode = "MH2"

    // The printed token is titled "Golem". Keep its art under the engine's token name.
    override val tokenArt: List<TokenPrinting> =
        TokenArtData.forSet(code).filter { it.name == "Golem" }.map { it.copy(name = "Phyrexian Golem") }

    override val cards: List<CardDefinition> by lazy {
        CardDiscovery.findIn(CARDS_PACKAGE)
    }

    override val printings: List<Printing> by lazy {
        CardDiscovery.findPrintingsIn(CARDS_PACKAGE)
    }

    /**
     * mtg.wtf/pack/mh1 — ten commons, three uncommons, one rare or mythic, one snow basic.
     * The five snow basics are reprints and arrive in the pool. The rare sheet carries each
     * of 53 rares twice and each of 15 mythics once. Omit the occasional foil substitution.
     */
    override val boosterStrategy: BoosterStrategy = LandSlotBooster(
        base = StandardBooster(commons = 10, mythicChance = 15.0 / 121),
        nonbasicLandNames = emptySet(),
        basicLands = emptyList(),
        nonbasicChance = 0.0,
    )

    private const val CARDS_PACKAGE = "com.wingedsheep.mtg.sets.definitions.mh1.cards"
}
