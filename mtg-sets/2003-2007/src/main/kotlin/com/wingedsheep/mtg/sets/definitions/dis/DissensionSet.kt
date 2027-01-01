package com.wingedsheep.mtg.sets.definitions.dis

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
 * Dissension (2006)
 *
 * The third set of the Ravnica block, about its last three guilds: Azorius (forecast), Rakdos
 * (hellbent) and Simic (graft), with split cards across guild lines.
 *
 * Set Code: DIS
 * Release Date: 2006-05-05
 */
object DissensionSet : MtgSet {

    override val code = "DIS"
    override val displayName = "Dissension"
    override val releaseDate = "2006-05-05"
    override val block = "Ravnica"

    /** Dissension printed no basic lands; its drafts and sealed pools used Ravnica's. */
    override val basicLandsFallbackCode = "RAV"

    /**
     * Booster pack: 11 commons, 3 uncommons and a rare from 60 / 60 / 60 cards. No mythics in 2006 and no
     * basic land slot. The foil that replaced a card of its rarity is cosmetic and not modelled. Figures
     * from mtg.wtf/pack/dis, which doesn't balance these mostly gold commons by color.
     */
    override val boosterStrategy: BoosterStrategy =
        StandardBooster(commons = 11, mythicChance = 0.0, commonOfEachColorChance = 0.0)

    override val cards: List<CardDefinition> by lazy {
        CardDiscovery.findIn(CARDS_PACKAGE)
    }

    override val printings: List<Printing> by lazy {
        CardDiscovery.findPrintingsIn(CARDS_PACKAGE)
    }

    /** Dissension predates token cards, so its Saproling borrows Ravnica's self-hosted art. */
    override val tokenArt: List<TokenPrinting> = listOf(
        TokenPrinting(
            name = "Saproling",
            imageUri = "/images/tokens/rav-saproling.jpeg",
            power = 1,
            toughness = 1,
            colors = setOf(Color.GREEN),
        ),
        // TRVR #9
        TokenPrinting(
            name = "Goblin",
            imageUri = "https://cards.scryfall.io/normal/front/7/9/79707ef3-9ac8-4774-b34b-f227546ff4bd.jpg?1783913156",
        ),
    ) +
        TokenArtData.borrowedFrom("CMA", code, "Drake") +
        TokenArtData.borrowedFrom("C15", code, "Snake")
            .filter { it.colors == setOf(Color.BLUE, Color.GREEN) }

    private const val CARDS_PACKAGE = "com.wingedsheep.mtg.sets.definitions.dis.cards"
}
