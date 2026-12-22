package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.PreventionSourceFilter

val CircleOfDespair = card("Circle of Despair") {
    manaCost = "{1}{W}{B}"
    colorIdentity = "WB"
    typeLine = "Enchantment"
    oracleText = "{1}, Sacrifice a creature: The next time a source of your choice would deal damage to any target " +
        "this turn, prevent that damage."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.Sacrifice(GameObjectFilter.Creature))
        val t = target(Targets.Any)
        effect = Effects.PreventDamage(
            target = t,
            sources = PreventionSourceFilter.Chosen(),
            nextInstanceOnly = true
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "259"
        artist = "Scott M. Fischer"
        flavorText = "\"Life is a resource that should belong only to the strong.\"\n—Shauku, Endbringer"
        imageUri = "https://cards.scryfall.io/normal/front/e/f/ef9d2c05-0d2f-4d02-aef3-e1078d78e5ff.jpg?1783947055"
    }
}
