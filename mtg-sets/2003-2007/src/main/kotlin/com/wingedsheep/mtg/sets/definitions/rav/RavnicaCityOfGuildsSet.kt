package com.wingedsheep.mtg.sets.definitions.rav

import com.wingedsheep.mtg.sets.discovery.CardDiscovery
import com.wingedsheep.mtg.sets.tokens.TokenArtData
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.limited.BoosterStrategy
import com.wingedsheep.sdk.limited.StandardBooster
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.MtgSet
import com.wingedsheep.sdk.model.Printing
import com.wingedsheep.sdk.model.TokenPrinting

/**
 * Ravnica: City of Guilds (2005)
 *
 * Set Code: RAV
 * Release Date: October 7, 2005
 */
object RavnicaCityOfGuildsSet : MtgSet {

    override val code = "RAV"
    override val displayName = "Ravnica: City of Guilds"
    override val releaseDate = "2005-10-07"
    override val block = "Ravnica"

    override val cards: List<CardDefinition> by lazy {
        CardDiscovery.findIn(CARDS_PACKAGE)
    }

    override val basicLands: List<CardDefinition> by lazy {
        CardDiscovery.findBasicLandsIn(CARDS_PACKAGE, code)
    }

    override val printings: List<Printing> by lazy {
        CardDiscovery.findPrintingsIn(CARDS_PACKAGE)
    }

    /**
     * Ravnica: City of Guilds predates token *cards* — Scryfall has no `trav` set to sync from — so its
     * token art is self-hosted under `web-client/public/images/tokens/` and declared here, the
     * same route Invasion, Apocalypse and Odyssey take.
     */
    override val tokenArt: List<TokenPrinting> = listOf(
        TokenPrinting(
            name = "Saproling",
            imageUri = "/images/tokens/rav-saproling.jpeg",
            power = 1,
            toughness = 1,
            colors = setOf(Color.GREEN),
        ),
        // Centaur Safeguard
        TokenPrinting(
            name = "Centaur",
            imageUri = "https://cards.scryfall.io/art_crop/front/6/4/647d3e06-93e6-4948-a3ec-6a00bdfc0f99.jpg",
        ),
    ) +
        TokenArtData.borrowedFrom("WOE", code, "Faerie") +
        TokenArtData.borrowedFrom("RTR", code, "Goblin") +
        TokenArtData.borrowedFrom("C21", code, "Horror") +
        TokenArtData.borrowedFrom("CM2", code, "Knight") +
        TokenArtData.borrowedFrom("MKC", code, "Spirit")

    /**
     * 11 commons, 3 uncommons and a rare. Figures from mtg.wtf/pack/rav, which doesn't balance Ravnica's commons,
     * many of them gold or hybrid, by color.
     */
    override val boosterStrategy: BoosterStrategy =
        StandardBooster(commons = 11, mythicChance = 0.0, commonOfEachColorChance = 0.0)

    private const val CARDS_PACKAGE = "com.wingedsheep.mtg.sets.definitions.rav.cards"
}
