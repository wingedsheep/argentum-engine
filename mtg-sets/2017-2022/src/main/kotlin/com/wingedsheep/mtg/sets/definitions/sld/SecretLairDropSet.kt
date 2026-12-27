package com.wingedsheep.mtg.sets.definitions.sld

import com.wingedsheep.mtg.sets.discovery.CardDiscovery
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.MtgSet
import com.wingedsheep.sdk.model.Printing
import com.wingedsheep.sdk.model.TokenPrinting

/**
 * Secret Lair Drop (2019–)
 *
 * Wizards' direct-to-consumer drop series. Scaffolded here as the canonical home for
 * cards whose only printings are Secret Lair drops (Scryfall set type `box`), and so
 * every already-implemented card it reprints carries its Secret Lair printing.
 * Intentionally incomplete relative to the official set.
 *
 * Set Code: SLD
 * Release Date: 2019-12-02
 */
object SecretLairDropSet : MtgSet {

    override val code = "SLD"
    override val displayName = "Secret Lair Drop"
    override val releaseDate = "2019-12-02"
    override val sealedSupported = false
    override val incomplete = true

    override val cards: List<CardDefinition> by lazy {
        CardDiscovery.findIn(CARDS_PACKAGE)
    }

    override val basicLands: List<CardDefinition> by lazy {
        CardDiscovery.findBasicLandsIn(CARDS_PACKAGE, code)
    }

    override val printings: List<Printing> by lazy {
        CardDiscovery.findPrintingsIn(CARDS_PACKAGE)
    }

    override val tokenArt: List<TokenPrinting> = listOf(
        TokenPrinting(
            name = "Mechtitan",
            power = 10,
            toughness = 10,
            imageUri = "https://cards.scryfall.io/normal/front/5/d/5d02dee4-2071-448f-9fd3-58d63635d712.jpg?1783907927",
        ),
    )

    private const val CARDS_PACKAGE = "com.wingedsheep.mtg.sets.definitions.sld.cards"
}
