package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val ToothAndClaw = card("Tooth and Claw") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "Sacrifice two creatures: Create a 3/1 red Beast creature token named Carnivore."

    activatedAbility {
        cost = Costs.SacrificeMultiple(2, GameObjectFilter.Creature)
        effect = Effects.CreateToken(
            count = 1, power = 3, toughness = 1,
            colors = setOf(Color.RED),
            creatureTypes = setOf("Beast"), name = "Carnivore"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "210"
        artist = "Val Mayerik"
        flavorText = "\"You deify nature as female—kind and gentle—yet you cringe at what is natural.\"\n—Mirri of the *Weatherlight*"
        imageUri = "https://cards.scryfall.io/normal/front/7/1/71696093-0867-4889-8fb4-56fa143f9b27.jpg?1783946622"
    }
}
