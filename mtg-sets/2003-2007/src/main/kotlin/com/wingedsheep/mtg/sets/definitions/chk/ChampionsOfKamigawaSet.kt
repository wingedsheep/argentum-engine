package com.wingedsheep.mtg.sets.definitions.chk

import com.wingedsheep.mtg.sets.discovery.CardDiscovery
import com.wingedsheep.mtg.sets.tokens.TokenArtData
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.MtgSet
import com.wingedsheep.sdk.model.Printing
import com.wingedsheep.sdk.model.TokenPrinting

/**
 * Champions of Kamigawa (2004)
 *
 * Set Code: CHK
 * Release Date: 2004-10-01
 */
object ChampionsOfKamigawaSet : MtgSet {

    override val code = "CHK"
    override val displayName = "Champions of Kamigawa"
    override val releaseDate = "2004-10-01"
    override val block = "Kamigawa"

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
     * Champions of Kamigawa predates token *cards* — Scryfall has no `tchk` set to sync from — so its
     * token art is self-hosted under `web-client/public/images/tokens/` and declared here, the
     * same route Invasion, Apocalypse and Odyssey take.
     */
    override val tokenArt: List<TokenPrinting> = listOf(
        TokenPrinting(
            name = "Rat",
            imageUri = "/images/tokens/chk-rat.jpeg",
            power = 1,
            toughness = 1,
            colors = setOf(Color.BLACK),
        ),
        // Keiga, the Tide Star
        TokenPrinting(
            name = "Dragon Spirit",
            imageUri = "https://cards.scryfall.io/art_crop/front/e/a/ea83eaeb-cf82-406b-977f-2bac41925739.jpg?1783944325",
        ),
    ) +
        TokenArtData.borrowedFrom("CMR", code, "Illusion") +
        TokenArtData.borrowedFrom("KTK", code, "Snake") +
        TokenArtData.borrowedFrom("NEO", code, "Spirit")
            .filter { it.colors == emptySet<Color>() && it.power == 1 }

    private const val CARDS_PACKAGE = "com.wingedsheep.mtg.sets.definitions.chk.cards"
}
