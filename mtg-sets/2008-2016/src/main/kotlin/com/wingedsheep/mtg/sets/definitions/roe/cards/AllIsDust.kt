package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.predicates.CardPredicate

/**
 * All Is Dust
 * {7}
 * Kindred Sorcery — Eldrazi
 * Each player sacrifices all permanents they control that are one or more colors.
 *
 * Every colored permanent is sacrificed by its controller at the same time; "one or more colors"
 * is [CardPredicate.IsColored], read off projected colors at resolution.
 */
val AllIsDust = card("All Is Dust") {
    manaCost = "{7}"
    colorIdentity = ""
    typeLine = "Kindred Sorcery — Eldrazi"
    oracleText = "Each player sacrifices all permanents they control that are one or more colors."

    spell {
        effect = Effects.SacrificeAll(GameObjectFilter.Permanent.withCardPredicate(CardPredicate.IsColored))
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "1"
        artist = "Jason Felix"
        flavorText = "\"The emergence of the Eldrazi isn't necessarily a bad thing, as long as you've already " +
            "lived a fulfilling and complete life without regrets.\"\n—Javad Nasrin, Ondu relic hunter"
        imageUri = "https://cards.scryfall.io/normal/front/6/2/62dba377-7446-4517-a504-ee04568fd6cf.jpg?1783942013"
        ruling(
            "2013-07-01",
            "All Is Dust doesn't destroy permanents. Rather, it causes them to be sacrificed. Regeneration, " +
                "umbra armor, and indestructible can't save permanents from All Is Dust."
        )
        ruling("2018-12-07", "A land card that produces colored mana, even a land with a basic land type, normally has no color.")
        ruling("2010-06-15", "All permanents with one or more colors are sacrificed at the same time.")
        ruling(
            "2010-06-15",
            "Tokens may have one or more colors. The effect that creates a token states what color it is or whether it's colorless."
        )
        ruling("2010-06-15", "Lands have no mana cost, so they are colorless unless an effect states otherwise.")
    }
}
