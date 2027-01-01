package com.wingedsheep.mtg.sets.definitions.arn

import com.wingedsheep.mtg.sets.discovery.CardDiscovery
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.limited.BoosterStrategy
import com.wingedsheep.sdk.limited.PrintSheetBooster
import com.wingedsheep.sdk.limited.StripedSheet
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.MtgSet
import com.wingedsheep.sdk.model.TokenPrinting

/**
 * Arabian Nights (1993)
 *
 * The first Magic: The Gathering expansion. 78 cards, no block. Many of its
 * mechanics (banding, landwalk variants, coin flips, control-changing effects,
 * subgames, ante) predate or stress the modern rules.
 *
 * All 78 cards are implemented, including Shahrazad's subgame and Jeweled Bird for ante games.
 *
 * Set Code: ARN
 * Release Date: December 17, 1993
 * Card Count: 78
 */
object ArabianNightsSet : MtgSet {

    override val code = "ARN"
    override val displayName = "Arabian Nights"
    override val releaseDate = "1993-12-17"
    override val basicLandsFallbackCode = "POR"
    override val sealedSupported = true

    override val cards: List<CardDefinition> by lazy {
        // Self-stamp [code] onto every card, honouring the MtgSet contract that `cards` is already
        // set-stamped. This makes `CardDefinition.setCode` a reliable "originally printed in ARN"
        // signal for every consumer (engine tests included), not only the game-server load path —
        // which is what City in a Bottle's OriginallyPrintedInSet("ARN") predicate reads.
        CardDiscovery.findIn(CARDS_PACKAGE).map { if (it.setCode == null) it.copy(setCode = code) else it }
    }

    /**
     * ARN printed only Mountain. Keep [basicLandsFallbackCode] for a complete Limited land supply while
     * exposing the set's own printing here so discovery and set coverage include it.
     */
    override val basicLands: List<CardDefinition> by lazy {
        CardDiscovery.findBasicLandsIn(CARDS_PACKAGE, code)
    }

    /**
     * Arabian Nights predates token *cards* — Scryfall has no `tarn` set to sync from — so its token
     * art is self-hosted under `web-client/public/images/tokens/` and declared here, the same route
     * Invasion, Apocalypse and Odyssey take.
     */
    override val tokenArt: List<TokenPrinting> = listOf(
        TokenPrinting(
            name = "Bird",
            imageUri = "/images/tokens/arn-bird.jpeg",
            power = 4,
            toughness = 4,
            colors = setOf(Color.RED),
        ),
        TokenPrinting(
            name = "Djinn",
            imageUri = "/images/tokens/arn-djinn.jpeg",
            power = 5,
            toughness = 5,
            colors = emptySet(),
        ),
    )

    /**
     * Arabian Nights boosters held 8 cards: 6 neighbors from the common print sheet and 2 from the uncommon sheet, each
     * card as often as it was printed on its sheet — Desert is C11 and Flying Men C5; Scryfall's rares are the U2
     * cards. The sheet's single Mountain opens like any other card.
     * Sheet layouts are from The Collation Project (https://www.lethe.xyz/mtg/collation/arn.html), stripe heights from
     * Tavis King's work on striped collation.
     */
    override val boosterStrategy: BoosterStrategy by lazy {
        PrintSheetBooster(
            sheets = listOf(
                StripedSheet(slots = 6, COMMON_SHEET, STRIPE_HEIGHTS),
                StripedSheet(slots = 2, UNCOMMON_SHEET, STRIPE_HEIGHTS),
            ),
            basicLands = basicLands,
        )
    }

    private val STRIPE_HEIGHTS = listOf(3, 4, 4, 3, 5)

    private val COMMON_SHEET: List<List<String>> = listOf(
        listOf(
            "Army of Allah", "Flying Men", "Hasran Ogress", "Hurr Jackal", "Metamorphosis", "Desert", "Piety",
            "Dandân", "Hasran Ogress", "Desert Nomads", "Wyluli Wolf",
        ),
        listOf(
            "Giant Tortoise", "Cuombajj Witches", "Rukh Egg", "Nafs Asp", "Desert", "Moorish Cavalry",
            "Fishliver Oil", "Oubliette", "Bird Maiden", "Sandstorm", "War Elephant",
        ),
        listOf(
            "Erg Raiders", "Kird Ape", "Ghazbán Ogre", "Desert", "Camel", "Unstable Mutation", "Army of Allah",
            "Flying Men", "Stone-Throwing Devils", "Hurr Jackal", "Metamorphosis",
        ),
        listOf(
            "Desert Nomads", "Wyluli Wolf", "Desert", "Piety", "Dandân", "Hasran Ogress", "Rukh Egg", "Nafs Asp",
            "Moorish Cavalry", "Flying Men", "Cuombajj Witches",
        ),
        listOf(
            "Sandstorm", "Desert", "War Elephant", "Fishliver Oil", "Oubliette", "Bird Maiden", "Ghazbán Ogre",
            "Camel", "Unstable Mutation", "Erg Raiders", "Kird Ape",
        ),
        listOf(
            "Desert", "Army of Allah", "Flying Men", "Stone-Throwing Devils", "Hurr Jackal", "Metamorphosis",
            "Desert", "Piety", "Dandân", "Hasran Ogress", "Mountain",
        ),
        listOf(
            "Wyluli Wolf", "Giant Tortoise", "Cuombajj Witches", "Rukh Egg", "Nafs Asp", "Desert", "Moorish Cavalry",
            "Fishliver Oil", "Oubliette", "Bird Maiden", "Nafs Asp",
        ),
        listOf(
            "Camel", "Erg Raiders", "Kird Ape", "Ghazbán Ogre", "Desert", "Camel", "Unstable Mutation",
            "Army of Allah", "Flying Men", "Stone-Throwing Devils", "Hurr Jackal",
        ),
        listOf(
            "Metamorphosis", "Desert Nomads", "Wyluli Wolf", "Desert", "Piety", "Dandân", "Hasran Ogress", "Rukh Egg",
            "Nafs Asp", "Moorish Cavalry", "Giant Tortoise",
        ),
        listOf(
            "Cuombajj Witches", "Sandstorm", "Desert", "War Elephant", "Fishliver Oil", "Oubliette", "Bird Maiden",
            "Ghazbán Ogre", "Camel", "Unstable Mutation", "Erg Raiders",
        ),
        listOf(
            "Kird Ape", "Moorish Cavalry", "Giant Tortoise", "Stone-Throwing Devils", "Desert Nomads", "Wyluli Wolf",
            "War Elephant", "Unstable Mutation", "Erg Raiders", "Kird Ape", "Sandstorm",
        ),
    )

    private val UNCOMMON_SHEET: List<List<String>> = listOf(
        listOf(
            "Elephant Graveyard", "Abu Ja'far", "Brass Man", "Merchant Ship", "Ring of Ma'rûf", "El-Hajjâj",
            "Bottle of Suleiman", "Island of Wak-Wak", "Mijae Djinn", "Erhnam Djinn", "Brass Man",
        ),
        listOf(
            "King Suleiman", "Island of Wak-Wak", "Old Man of the Sea", "Pyramids", "Khabál Ghoul", "Aladdin's Ring",
            "Ydwen Efreet", "Dancing Scimitar", "Elephant Graveyard", "Ifh-Bíff Efreet", "Abu Ja'far",
        ),
        listOf(
            "Shahrazad", "Island Fish Jasconius", "Bazaar of Baghdad", "Sorceress Queen", "Flying Carpet", "Oasis",
            "Aladdin's Lamp", "Magnetic Mountain", "Bazaar of Baghdad", "Drop of Honey", "Merchant Ship",
        ),
        listOf(
            "Serendib Efreet", "Juzám Djinn", "Sindbad", "Library of Alexandria", "Ali Baba", "Sandals of Abdallah",
            "Desert Twister", "Eye for an Eye", "Sindbad", "Jandor's Ring", "Eye for an Eye",
        ),
        listOf(
            "Repentant Blacksmith", "Serendib Djinn", "Junún Efreet", "Aladdin", "City of Brass", "Cyclone",
            "City in a Bottle", "Khabál Ghoul", "Pyramids", "Guardian Beast", "Ring of Ma'rûf",
        ),
        listOf(
            "Jihad", "Serendib Efreet", "Aladdin's Ring", "Guardian Beast", "Jeweled Bird", "Ali from Cairo",
            "Flying Carpet", "Singing Tree", "Oasis", "Sorceress Queen", "Ebony Horse",
        ),
        listOf(
            "Abu Ja'far", "Aladdin's Lamp", "Merchant Ship", "Brass Man", "El-Hajjâj", "Jeweled Bird", "Mijae Djinn",
            "Sandals of Abdallah", "Erhnam Djinn", "Ali from Cairo", "Diamond Valley",
        ),
        listOf(
            "Bazaar of Baghdad", "Old Man of the Sea", "Khabál Ghoul", "Diamond Valley", "Jandor's Saddlebags",
            "Ydwen Efreet", "City in a Bottle", "Ifh-Bíff Efreet", "Magnetic Mountain", "Singing Tree",
            "King Suleiman",
        ),
        listOf(
            "Shahrazad", "Island Fish Jasconius", "Oasis", "Sorceress Queen", "Flying Carpet", "Magnetic Mountain",
            "Bottle of Suleiman", "Jihad", "Ebony Horse", "Ali Baba", "City of Brass",
        ),
        listOf(
            "Eye for an Eye", "City of Brass", "Sindbad", "Sandals of Abdallah", "Juzám Djinn", "Ali Baba",
            "Desert Twister", "Dancing Scimitar", "Oasis", "Jeweled Bird", "Desert Twister",
        ),
        listOf(
            "Library of Alexandria", "Repentant Blacksmith", "Serendib Djinn", "Junún Efreet", "Aladdin",
            "Library of Alexandria", "Cyclone", "Jandor's Ring", "Cyclone", "Jandor's Saddlebags", "Drop of Honey",
        ),
    )

    private const val CARDS_PACKAGE = "com.wingedsheep.mtg.sets.definitions.arn.cards"
}
