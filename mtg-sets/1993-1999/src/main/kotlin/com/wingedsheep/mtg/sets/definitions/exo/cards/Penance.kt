package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.PreventionDirection

val Penance = card("Penance") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "Put a card from your hand on top of your library: The next time a black or red source of your " +
        "choice would deal damage this turn, prevent that damage."

    activatedAbility {
        cost = Costs.PutFromHandOnTopOfLibrary()
        effect = Effects.Pipeline {
            val chosen = chooseDamageSource(GameObjectFilter.Any.withAnyColor(Color.BLACK, Color.RED))
            run(Effects.PreventDamage(
                target = chosen.asTarget,
                direction = PreventionDirection.FromTarget,
                nextInstanceOnly = true
            ))
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "15"
        artist = "Terese Nielsen"
        imageUri = "https://cards.scryfall.io/normal/front/1/f/1f3db848-8394-43bd-a236-264641033a6d.jpg?1783946530"
    }
}
