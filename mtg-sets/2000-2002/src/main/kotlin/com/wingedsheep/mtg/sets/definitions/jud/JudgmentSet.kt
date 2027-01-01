package com.wingedsheep.mtg.sets.definitions.jud

import com.wingedsheep.mtg.sets.discovery.CardDiscovery
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.limited.BoosterStrategy
import com.wingedsheep.sdk.limited.StandardBooster
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.MtgSet
import com.wingedsheep.sdk.model.Printing
import com.wingedsheep.sdk.model.TokenPrinting

/**
 * Judgment (2002)
 *
 * The third and final set in the Odyssey block, set on the continent of Otaria.
 *
 * Set Code: JUD
 * Release Date: May 27, 2002
 */
object JudgmentSet : MtgSet {

    override val code = "JUD"
    override val displayName = "Judgment"
    override val releaseDate = "2002-05-27"
    override val block = "Odyssey"
    override val basicLandsFallbackCode = "ODY"

    // Each foil takes a slot of its own rarity (mtg.wtf/pack/jud). The color chance matches the print runs, whose
    // packs miss a color of common a third of the time (https://www.lethe.xyz/mtg/collation/jud.html).
    override val boosterStrategy: BoosterStrategy =
        StandardBooster(commons = 11, mythicChance = 0.0, commonOfEachColorChance = 0.3)

    override val cards: List<CardDefinition> by lazy {
        CardDiscovery.findIn(CARDS_PACKAGE)
    }

    override val printings: List<Printing> by lazy {
        CardDiscovery.findPrintingsIn(CARDS_PACKAGE)
    }

    /**
     * Scryfall has no dedicated token set for Judgment. The Bird uses the same white 1/1
     * printing as Beck // Call. The other five images are served by the client.
     */
    override val tokenArt: List<TokenPrinting> = listOf(
        TokenPrinting("Bear", "/images/tokens/ons-bear.jpeg", 2, 2, setOf(Color.GREEN)),
        TokenPrinting("Bird", "https://cards.scryfall.io/normal/front/4/5/456832f6-60b5-46d7-b37e-4fb44e60e792.jpg?1783902809", 1, 1, setOf(Color.WHITE)),
        TokenPrinting("Elemental Cat", "/images/tokens/jud-elemental-cat.svg", 1, 1, setOf(Color.RED)),
        TokenPrinting("Elephant", "/images/tokens/ody-elephant.jpeg", 3, 3, setOf(Color.GREEN)),
        TokenPrinting("Spirit", "/images/tokens/dka-spirit.jpeg", 1, 1, setOf(Color.WHITE)),
        TokenPrinting(
            name = "Wurm",
            imageUri = "/images/tokens/jud-wurm.jpeg",
            power = 6,
            toughness = 6,
            colors = setOf(Color.GREEN),
        ),
    )

    private const val CARDS_PACKAGE = "com.wingedsheep.mtg.sets.definitions.jud.cards"
}
