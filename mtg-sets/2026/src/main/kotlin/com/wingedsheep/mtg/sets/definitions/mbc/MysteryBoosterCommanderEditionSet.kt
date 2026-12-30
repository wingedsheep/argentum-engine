package com.wingedsheep.mtg.sets.definitions.mbc

import com.wingedsheep.mtg.sets.discovery.CardDiscovery
import com.wingedsheep.mtg.sets.tokens.TokenArtData
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.MtgSet
import com.wingedsheep.sdk.model.Printing
import com.wingedsheep.sdk.model.TokenPrinting

object MysteryBoosterCommanderEditionSet : MtgSet {

    override val code = "MBC"
    override val displayName = "Mystery Booster Commander Edition"
    override val releaseDate = "2026-10-19"
    override val sealedSupported = false

    override val cards: List<CardDefinition> by lazy {
        CardDiscovery.findIn(CARDS_PACKAGE)
    }

    override val printings: List<Printing> by lazy {
        CardDiscovery.findPrintingsIn(CARDS_PACKAGE)
    }

    override val tokenArt: List<TokenPrinting> = listOf(
        TokenPrinting(name = "Akroma, Angel of Wrath", imageUri = "https://cards.scryfall.io/normal/front/8/1/814245de-6105-43ef-acbf-d12d304b6331.jpg?1783944932"),
        TokenPrinting(name = "Baneslayer Angel", imageUri = "https://cards.scryfall.io/normal/front/6/7/6764ea7b-ccb3-4f39-b8ba-654a186210b9.jpg?1783942404"),
        TokenPrinting(name = "Black Lotus", imageUri = "https://cards.scryfall.io/normal/front/b/0/b0faa7f2-b547-42c4-a810-839da50dadfe.jpg?1783948669"),
        TokenPrinting(name = "Feroz's Ban", imageUri = "https://cards.scryfall.io/normal/front/0/1/01ff4430-c8f7-408a-aad2-a098d747ea62.jpg?1783947274"),
        TokenPrinting(name = "Giant Badger", imageUri = "https://cards.scryfall.io/normal/front/1/0/10e9dd66-8580-4c96-9ab9-cc392dc6ee74.jpg?1783944676"),
        TokenPrinting(name = "Lord of the Pit", imageUri = "https://cards.scryfall.io/normal/front/2/9/2926777a-4f6e-4965-ba83-22cf7df02602.jpg?1783948694"),
        TokenPrinting(name = "Phyrexian Germ", imageUri = "https://cards.scryfall.io/normal/front/1/1/113959ba-be71-47ce-93e2-b81157034822.jpg?1783918169"),
        // No separate Sanctum printing. Frame the art from its creator as a land token.
        TokenPrinting(name = "Sanctum", imageUri = "https://cards.scryfall.io/art_crop/front/c/1/c1a428e0-2e96-4c38-9ea5-ae4de39c3bce.jpg?1792741831"),
        TokenPrinting(name = "Scryb Sprites", imageUri = "https://cards.scryfall.io/normal/front/6/d/6d929c38-91e6-457c-937a-d1884f4bba44.jpg?1783948673"),
        // TRVR #9
        TokenPrinting(
            name = "Goblin",
            imageUri = "https://cards.scryfall.io/normal/front/7/9/79707ef3-9ac8-4774-b34b-f227546ff4bd.jpg?1783913156",
        ),
        // Worzel, the Protector
        TokenPrinting(
            name = "Cat",
            imageUri = "https://cards.scryfall.io/art_crop/front/3/0/309a0207-41a3-4038-98c2-fc9badbf671c.jpg?1792739700",
        ),
    ) +
        TokenArtData.borrowedFrom("EVE", code, "Bird") +
        TokenArtData.borrowedFrom("MKM", code, "Clue", "Merfolk") +
        TokenArtData.borrowedFrom("ELD", code, "Food") +
        TokenArtData.borrowedFrom("BRO", code, "Forest Dryad", "Powerstone") +
        TokenArtData.borrowedFrom("DSK", code, "Gremlin") +
        TokenArtData.borrowedFrom("BLB", code, "Otter") +
        TokenArtData.borrowedFrom("NEO", code, "Rat Rogue") +
        TokenArtData.borrowedFrom("10E", code, "Soldier", "Zombie") +
        TokenArtData.borrowedFrom("FDN", code, "Treasure")

    private const val CARDS_PACKAGE = "com.wingedsheep.mtg.sets.definitions.mbc.cards"
}
