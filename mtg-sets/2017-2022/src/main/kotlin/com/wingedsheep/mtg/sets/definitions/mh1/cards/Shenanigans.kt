package com.wingedsheep.mtg.sets.definitions.mh1.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Shenanigans = card("Shenanigans") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Destroy target artifact.\n" +
        "Dredge 1 (If you would draw a card, you may mill a card instead. If you do, return this card from your graveyard to your hand.)"

    keywordAbility(KeywordAbility.dredge(1))

    spell {
        val t = target(TargetFilter.Artifact)
        effect = Effects.Destroy(t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "146"
        artist = "Lindsey Look"
        flavorText = "Pricy baubles are no match for cheap tricks."
        imageUri = "https://cards.scryfall.io/normal/front/5/8/580c6fe2-ab43-491e-a1b2-d076a5c2a74e.jpg?1783933104"
        ruling("2024-01-12", "If you're drawing multiple cards, each draw is performed one at a time. For example, if you're instructed to draw two cards and you replace the first draw with a dredge ability, another card with a dredge ability (including one that was milled by the first dredge ability) may be used to replace the second draw.")
        ruling("2024-01-12", "Once you've announced that you're applying a card's dredge ability to replace a draw, players can't take any actions until you've put that card into your hand and milled cards.")
        ruling("2024-01-12", "Dredge can replace any card draw, not only the one during your draw step.")
        ruling("2024-01-12", "If an effect puts a card into your hand without specifically using the word \"draw,\" you're not drawing a card. Dredge can't replace this event.")
        ruling("2024-01-12", "One card draw can't be replaced by multiple dredge abilities.")
        ruling("2024-01-12", "You can't attempt to use a dredge ability if you don't have enough cards in your library.")
    }
}
