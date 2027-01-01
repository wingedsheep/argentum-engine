package com.wingedsheep.mtg.sets.definitions.pls

import com.wingedsheep.mtg.sets.discovery.CardDiscovery
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.limited.BoosterStrategy
import com.wingedsheep.sdk.limited.StandardBooster
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.MtgSet
import com.wingedsheep.sdk.model.Printing
import com.wingedsheep.sdk.model.TokenPrinting

/**
 * Planeshift (2001)
 *
 * Set Code: PLS
 * Release Date: 2001-02-05
 */
object PlaneshiftSet : MtgSet {

    override val code = "PLS"
    override val displayName = "Planeshift"
    override val releaseDate = "2001-02-05"
    override val block = "Invasion"
    override val basicLandsFallbackCode = "INV"

    // mtg.wtf/pack/pls: foils replace cards of the same rarity. StandardBooster omits
    // foil treatments and common-sheet colour balancing. There is no basic land slot.
    override val boosterStrategy: BoosterStrategy =
        StandardBooster(commons = 11, mythicChance = 0.0, commonOfEachColorChance = 0.7)

    override val cards: List<CardDefinition> by lazy {
        CardDiscovery.findIn(CARDS_PACKAGE)
    }

    override val printings: List<Printing> by lazy {
        CardDiscovery.findPrintingsIn(CARDS_PACKAGE)
    }

    /**
     * Planeshift predates token *cards* — Scryfall has no `tpls` set to sync from — so its
     * token art is self-hosted under `web-client/public/images/tokens/` and declared here, the
     * same route Invasion, Apocalypse and Odyssey take.
     */
    override val tokenArt: List<TokenPrinting> = listOf(
        TokenPrinting("Hippo", "/images/tokens/all-hippo.svg", 1, 1, setOf(Color.GREEN)),
        TokenPrinting("Spirit", "/images/tokens/dka-spirit.jpeg", 1, 1, setOf(Color.WHITE)),
        TokenPrinting(
            name = "Saproling",
            imageUri = "/images/tokens/pls-saproling.jpeg",
            power = 1,
            toughness = 1,
            colors = setOf(Color.GREEN),
        ),
    )

    private const val CARDS_PACKAGE = "com.wingedsheep.mtg.sets.definitions.pls.cards"
}
