package com.wingedsheep.mtg.sets.definitions.dis

import com.wingedsheep.mtg.sets.discovery.CardDiscovery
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
 * The third Ravnica set introduces the Azorius, Rakdos and Simic guilds.
 *
 * Set Code: DIS
 * Release Date: 2006-05-05
 */
object DissensionSet : MtgSet {

    override val code = "DIS"
    override val displayName = "Dissension"
    override val releaseDate = "2006-05-05"
    override val block = "Ravnica"

    override val basicLandsFallbackCode = "RAV"

    /** mtg.wtf/pack/dis-draft has 11 commons, 3 uncommons and 1 rare, with no basic land slot. */
    override val boosterStrategy: BoosterStrategy = StandardBooster(commons = 11, mythicChance = 0.0)

    override val cards: List<CardDefinition> by lazy {
        CardDiscovery.findIn(CARDS_PACKAGE)
    }

    override val basicLands: List<CardDefinition> by lazy {
        CardDiscovery.findBasicLandsIn(CARDS_PACKAGE, code)
    }

    override val printings: List<Printing> by lazy {
        CardDiscovery.findPrintingsIn(CARDS_PACKAGE)
    }

    /** Dissension predates token cards, so use Ravnica's Saproling and Commander 2020's Elemental. */
    override val tokenArt: List<TokenPrinting> = listOf(
        TokenPrinting(
            name = "Elemental",
            imageUri = "https://cards.scryfall.io/normal/front/9/d/9d952cde-4b40-4a05-833e-029da3554c6d.jpg?1783931101",
            power = 3,
            toughness = 1,
            colors = setOf(Color.RED),
        ),
        TokenPrinting(
            name = "Saproling",
            imageUri = "/images/tokens/rav-saproling.jpeg",
            power = 1,
            toughness = 1,
            colors = setOf(Color.GREEN),
        ),
    )

    private const val CARDS_PACKAGE = "com.wingedsheep.mtg.sets.definitions.dis.cards"
}
