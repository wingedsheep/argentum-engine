package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val Sunstone = card("Sunstone") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{2}, Sacrifice a snow land: Prevent all combat damage that would be dealt this turn."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.Sacrifice(GameObjectFilter.Land.snow()))
        effect = Effects.PreventAllCombatDamage()
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "341"
        artist = "Phil Foglio"
        flavorText = "\"I dispute Relicbane's hysterical allegations, Commissioner, but it is true that these artifacts can be dangerous.\"\n—Arcum Dagsson, Soldevi Machinist"
        imageUri = "https://cards.scryfall.io/normal/front/3/c/3c1c67fa-ff88-4a61-b8a5-8a872b3dc44f.jpg?1783947454"
    }
}
