package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Opportunist = card("Opportunist") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Human Soldier"
    power = 2
    toughness = 2
    oracleText = "{T}: This creature deals 1 damage to target creature that was dealt damage this turn."

    activatedAbility {
        cost = Costs.Tap
        val t = target(TargetFilter.Creature.wasDealtDamageThisTurn())
        effect = Effects.DealDamage(1, t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "194"
        artist = "Dan Frazier"
        flavorText = "The third time the Oracle glanced suspiciously at him, Starke decided she had glanced twice too often."
        imageUri = "https://cards.scryfall.io/normal/front/a/e/ae0026c0-8f61-4485-8909-6a44c2ca9169.jpg?1783946626"
    }
}
