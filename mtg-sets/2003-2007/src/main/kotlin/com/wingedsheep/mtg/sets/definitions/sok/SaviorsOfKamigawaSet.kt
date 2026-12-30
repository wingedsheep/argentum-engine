package com.wingedsheep.mtg.sets.definitions.sok

import com.wingedsheep.mtg.sets.discovery.CardDiscovery
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.MtgSet
import com.wingedsheep.sdk.model.Printing
import com.wingedsheep.sdk.model.TokenPrinting

/**
 * Saviors of Kamigawa (2005)
 *
 * The final set of the Kamigawa block.
 *
 * Set Code: SOK
 * Release Date: 2005-06-03
 */
object SaviorsOfKamigawaSet : MtgSet {

    override val code = "SOK"
    override val displayName = "Saviors of Kamigawa"
    override val releaseDate = "2005-06-03"
    override val block = "Kamigawa"
    override val sealedSupported = false

    override val tokenArt: List<TokenPrinting> = listOf(
        TokenPrinting("Urami", "/images/tokens/art_crop/sok-urami.jpeg"),
    )

    override val cards: List<CardDefinition> by lazy {
        CardDiscovery.findIn(CARDS_PACKAGE)
    }

    override val basicLands: List<CardDefinition> by lazy {
        CardDiscovery.findBasicLandsIn(CARDS_PACKAGE, code)
    }

    override val printings: List<Printing> by lazy {
        CardDiscovery.findPrintingsIn(CARDS_PACKAGE)
    }

    private const val CARDS_PACKAGE = "com.wingedsheep.mtg.sets.definitions.sok.cards"
}
