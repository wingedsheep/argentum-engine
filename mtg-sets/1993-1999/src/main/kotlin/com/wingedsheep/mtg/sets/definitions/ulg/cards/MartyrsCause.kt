package com.wingedsheep.mtg.sets.definitions.ulg.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.PreventionSourceFilter

val MartyrsCause = card("Martyr's Cause") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "Sacrifice a creature: The next time a source of your choice would deal damage to any target this " +
        "turn, prevent that damage."

    activatedAbility {
        cost = Costs.Sacrifice(GameObjectFilter.Creature)
        val t = target(Targets.Any)
        effect = Effects.PreventDamage(
            target = t,
            sources = PreventionSourceFilter.Chosen(),
            nextInstanceOnly = true
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "13"
        artist = "Jeff Laubenstein"
        flavorText = "Dying is a soldier's talent."
        imageUri = "https://cards.scryfall.io/normal/front/4/c/4c1f026b-8c7f-4051-9922-5684a6b2c06b.jpg?1783946251"
    }
}
