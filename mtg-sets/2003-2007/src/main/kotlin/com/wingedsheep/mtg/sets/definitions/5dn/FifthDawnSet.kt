package com.wingedsheep.mtg.sets.definitions.`5dn`

import com.wingedsheep.mtg.sets.discovery.CardDiscovery
import com.wingedsheep.sdk.limited.BoosterStrategy
import com.wingedsheep.sdk.limited.StandardBooster
import com.wingedsheep.sdk.model.TokenPrinting
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.MtgSet
import com.wingedsheep.sdk.model.Printing

/**
 * Fifth Dawn (2004)
 *
 * Set Code: 5DN
 * Release Date: 2004-06-04
 */
object FifthDawnSet : MtgSet {

    override val code = "5DN"
    override val displayName = "Fifth Dawn"
    override val releaseDate = "2004-06-04"
    override val block = "Mirrodin"
    override val basicLandsFallbackCode = "MRD"
    override val boosterStrategy: BoosterStrategy = StandardBooster(commons = 11, mythicChance = 0.0)

    override val cards: List<CardDefinition> by lazy {
        CardDiscovery.findIn(CARDS_PACKAGE)
    }

    override val printings: List<Printing> by lazy {
        CardDiscovery.findPrintingsIn(CARDS_PACKAGE)
    }

    // Fifth Dawn predates printed token sets. Use local art for the two unique tokens.
    override val tokenArt: List<TokenPrinting> = listOf(
        TokenPrinting("Kaldra", "/images/tokens/5dn-kaldra.svg"),
        TokenPrinting("Pincher", "/images/tokens/5dn-pincher.svg"),
        TokenPrinting("Beast", "https://cards.scryfall.io/normal/front/d/9/d93d0098-2147-4e84-af15-91dec8b98d21.jpg?1783909755"),
        TokenPrinting("Insect", "https://cards.scryfall.io/normal/front/9/d/9d3d855d-93a1-4ec4-af19-e544f271ae10.jpg?1783907678"),
    )

    private const val CARDS_PACKAGE = "com.wingedsheep.mtg.sets.definitions.5dn.cards"
}
