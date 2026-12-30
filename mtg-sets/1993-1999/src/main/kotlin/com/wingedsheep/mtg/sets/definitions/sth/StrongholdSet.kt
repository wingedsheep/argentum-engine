package com.wingedsheep.mtg.sets.definitions.sth

import com.wingedsheep.mtg.sets.discovery.CardDiscovery
import com.wingedsheep.mtg.sets.tokens.TokenArtData
import com.wingedsheep.sdk.limited.BoosterStrategy
import com.wingedsheep.sdk.limited.StandardBooster
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.MtgSet
import com.wingedsheep.sdk.model.Printing
import com.wingedsheep.sdk.model.TokenPrinting

/**
 * Stronghold (1998)
 *
 * Set Code: STH
 * Release Date: 1998-03-02
 */
object StrongholdSet : MtgSet {

    override val code = "STH"
    override val displayName = "Stronghold"
    override val releaseDate = "1998-03-02"
    override val block = "Tempest"
    override val basicLandsFallbackCode = "TMP"

    // The original packs have no mythic or basic land slot (mtg.wtf/pack/sth).
    override val boosterStrategy: BoosterStrategy = StandardBooster(commons = 11, mythicChance = 0.0)

    override val tokenArt: List<TokenPrinting> = listOf(
        // TDDE #1
        TokenPrinting(
            name = "Hornet",
            imageUri = "https://cards.scryfall.io/normal/front/5/4/54ec2cd6-51f6-4e12-af90-fa254f14ad32.jpg?1783942015",
        ),
        // Spike Breeder
        TokenPrinting(
            name = "Spike",
            imageUri = "https://cards.scryfall.io/art_crop/front/f/7/f7e11ef7-18a9-4ab1-981e-b337b1488ebd.jpg?1783946548",
        ),
    ) +
        TokenArtData.borrowedFrom("10E", code, "Goblin") +
        TokenArtData.borrowedFrom("GTC", code, "Rat") +
        TokenArtData.borrowedFrom("M14", code, "Sliver")

    override val cards: List<CardDefinition> by lazy {
        CardDiscovery.findIn(CARDS_PACKAGE)
    }

    override val printings: List<Printing> by lazy {
        CardDiscovery.findPrintingsIn(CARDS_PACKAGE)
    }

    private const val CARDS_PACKAGE = "com.wingedsheep.mtg.sets.definitions.sth.cards"
}
