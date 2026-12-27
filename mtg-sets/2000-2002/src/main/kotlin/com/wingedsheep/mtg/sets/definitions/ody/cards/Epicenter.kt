package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val Epicenter = card("Epicenter") {
    manaCost = "{4}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Target player sacrifices a land of their choice.\n" +
        "Threshold — Each player sacrifices all lands they control instead if there are seven or more " +
        "cards in your graveyard."

    spell {
        val t = target(Targets.Player)
        effect = Effects.If(
            Conditions.CardsInGraveyardAtLeast(7),
            then = Effects.SacrificeAll(GameObjectFilter.Land),
            otherwise = Effects.Sacrifice(GameObjectFilter.Land, target = t)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "192"
        artist = "Anthony S. Waters"
        flavorText = "Sometimes destruction is Dominaria's way of rebuilding. Sometimes it's not."
        imageUri = "https://cards.scryfall.io/normal/front/1/a/1a9232ae-9f32-4bbc-a020-554b3f9cbbd3.jpg?1783945230"
    }
}
