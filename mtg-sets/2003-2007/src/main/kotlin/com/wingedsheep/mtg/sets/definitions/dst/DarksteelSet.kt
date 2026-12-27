package com.wingedsheep.mtg.sets.definitions.dst

import com.wingedsheep.mtg.sets.discovery.CardDiscovery
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.limited.BoosterStrategy
import com.wingedsheep.sdk.limited.StandardBooster
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.MtgSet
import com.wingedsheep.sdk.model.Printing
import com.wingedsheep.sdk.model.TokenPrinting

/**
 * Darksteel (2004)
 *
 * Set Code: DST
 * Release Date: 2004-02-06
 */
object DarksteelSet : MtgSet {

    override val code = "DST"
    override val displayName = "Darksteel"
    override val releaseDate = "2004-02-06"
    override val block = "Mirrodin"
    override val basicLandsFallbackCode = "MRD"
    override val boosterStrategy: BoosterStrategy = StandardBooster(commons = 11, mythicChance = 0.0)

    override val cards: List<CardDefinition> by lazy {
        CardDiscovery.findIn(CARDS_PACKAGE)
    }

    override val printings: List<Printing> by lazy {
        CardDiscovery.findPrintingsIn(CARDS_PACKAGE)
    }

    /**
     * Darksteel predates printed token sets. Match later token printings by characteristics
     * and use local illustrations for shapes with no matching print.
     */
    override val tokenArt: List<TokenPrinting> = listOf(
        TokenPrinting(
            name = "Elemental",
            imageUri = "/images/tokens/dst-elemental-blue.jpeg",
            power = 2,
            toughness = 2,
            colors = setOf(Color.BLUE),
        ),
        TokenPrinting(
            name = "Elemental",
            imageUri = "/images/tokens/dst-elemental-red.jpeg",
            power = 3,
            toughness = 3,
            colors = setOf(Color.RED),
        ),
        TokenPrinting("Myr", "https://cards.scryfall.io/normal/front/1/8/182308b3-86e0-46d8-9104-95576a3d3921.jpg?1783941681"),
        TokenPrinting("Beast", "https://cards.scryfall.io/normal/front/d/9/d93d0098-2147-4e84-af15-91dec8b98d21.jpg?1783909755"),
        TokenPrinting("Insect", "https://cards.scryfall.io/normal/front/9/d/9d3d855d-93a1-4ec4-af19-e544f271ae10.jpg?1783907678"),
        TokenPrinting("Wirefly", "/images/tokens/dst-wirefly.svg"),
        TokenPrinting("Spawn", "/images/tokens/dst-spawn.svg"),
        TokenPrinting("Twin", "/images/tokens/dst-twin.svg"),
    )

    private const val CARDS_PACKAGE = "com.wingedsheep.mtg.sets.definitions.dst.cards"
}
