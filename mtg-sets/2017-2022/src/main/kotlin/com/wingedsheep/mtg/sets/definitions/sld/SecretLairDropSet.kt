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
 * Completion covers playable exclusives. Reprint art remains available separately.
 *
 * Set Code: SLD
 * Release Date: 2019-12-02
 */
object SecretLairDropSet : MtgSet {

    override val code = "SLD"
    override val displayName = "Secret Lair Drop"
    override val releaseDate = "2019-12-02"
    override val sealedSupported = false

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
        TokenPrinting("Blood", "https://cards.scryfall.io/normal/front/6/b/6b563165-b97f-42c6-82a8-65d8ee69e381.jpg?1783905165"),
        TokenPrinting("Cordyceps Infected", "https://cards.scryfall.io/normal/front/f/f/ff00d5aa-2fea-47cd-82f4-f7e388d1ecb6.jpg?1783905140"),
        TokenPrinting("Cordyceps Infected", "https://cards.scryfall.io/normal/front/1/4/14a3f3bc-2968-4861-849c-4a79da12bb03.jpg?1783905139"),
        TokenPrinting("Food", "https://cards.scryfall.io/normal/front/2/7/276dedb8-3d41-499c-8804-bb1471fcb06f.jpg?1786586750"),
        TokenPrinting("Treasure", "https://cards.scryfall.io/normal/front/c/8/c860c832-ab9d-4618-9d7b-6e9e2807c885.jpg?1796042083"),
        TokenPrinting(
            name = "Mechtitan",
            power = 10,
            toughness = 10,
            imageUri = "https://cards.scryfall.io/normal/front/5/d/5d02dee4-2071-448f-9fd3-58d63635d712.jpg?1783907927",
        ),
    )

    private const val CARDS_PACKAGE = "com.wingedsheep.mtg.sets.definitions.sld.cards"
}
