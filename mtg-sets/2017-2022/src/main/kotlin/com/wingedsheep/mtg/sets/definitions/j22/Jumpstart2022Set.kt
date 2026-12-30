package com.wingedsheep.mtg.sets.definitions.j22

import com.wingedsheep.mtg.sets.discovery.CardDiscovery
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.MtgSet
import com.wingedsheep.sdk.model.Printing
import com.wingedsheep.sdk.model.TokenPrinting

/**
 * Jumpstart 2022
 *
 * Set Code: J22
 */
object Jumpstart2022Set : MtgSet {

    override val code = "J22"
    override val displayName = "Jumpstart 2022"
    override val releaseDate = "2022-12-02"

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
     * Our Scryfall sync returns no `tj22` rows, so Jumpstart 2022's token art is self-hosted
     * under `web-client/public/images/tokens/` and declared here.
     */
    override val tokenArt: List<TokenPrinting> = listOf(
        TokenPrinting(
            name = "Zombie",
            imageUri = "/images/tokens/j22-zombie.jpeg",
            power = 2,
            toughness = 2,
            colors = setOf(Color.BLACK),
        ),
        // Daring Piracy
        TokenPrinting(
            name = "Pirate",
            imageUri = "https://cards.scryfall.io/art_crop/front/e/c/ec6ce176-a4f3-44dd-b66a-a23b6cf512e4.jpg?1783919183",
        ),
        // Stronghold Zeppelin
        TokenPrinting(
            name = "Zeppelin",
            imageUri = "https://cards.scryfall.io/art_crop/front/d/6/d672110d-b7c4-4233-9c46-73323be7204d.jpg",
        ),
        TokenPrinting("Banana", "/images/tokens/art_crop/j22-banana.jpeg"),
    )

    private const val CARDS_PACKAGE = "com.wingedsheep.mtg.sets.definitions.j22.cards"
}
