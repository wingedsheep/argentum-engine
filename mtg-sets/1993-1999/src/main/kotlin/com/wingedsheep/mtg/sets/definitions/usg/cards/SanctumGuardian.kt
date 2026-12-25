package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.PreventionSourceFilter

val SanctumGuardian = card("Sanctum Guardian") {
    manaCost = "{1}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Cleric"
    power = 1
    toughness = 4
    oracleText = "Sacrifice this creature: The next time a source of your choice would deal damage to any target " +
        "this turn, prevent that damage."

    activatedAbility {
        cost = Costs.SacrificeSelf
        val t = target(Targets.Any)
        effect = Effects.PreventDamage(
            target = t,
            sources = PreventionSourceFilter.Chosen(GameObjectFilter.Any),
            nextInstanceOnly = true
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "43"
        artist = "Donato Giancola"
        flavorText = "\"Protect our mother in her womb.\""
        imageUri = "https://cards.scryfall.io/normal/front/0/d/0d09137f-0f4c-4389-a915-0ce02c833d94.jpg?1783946369"
    }
}
