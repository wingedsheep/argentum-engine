package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val FungusElemental = card("Fungus Elemental") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Fungus Elemental"
    power = 3
    toughness = 3
    oracleText = "{G}, Sacrifice a Forest: Put a +2/+2 counter on this creature. Activate only if this creature " +
        "entered this turn."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{G}"), Costs.Sacrifice(GameObjectFilter.Land.withSubtype(Subtype.FOREST)))
        effect = Effects.AddCounters(CounterType.PLUS_TWO_PLUS_TWO, 1, EffectTarget.Self)
        restrictions = listOf(ActivationRestriction.OnlyIfCondition(Conditions.SourceEnteredThisTurn))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "128"
        artist = "Scott M. Fischer"
        flavorText = "I rot growth and grow rot. What am I?\n—Elvish riddle"
        imageUri = "https://cards.scryfall.io/normal/front/4/3/4336bfd1-27a4-414d-b6fe-f186a0563dc0.jpg?1783946719"
    }
}
