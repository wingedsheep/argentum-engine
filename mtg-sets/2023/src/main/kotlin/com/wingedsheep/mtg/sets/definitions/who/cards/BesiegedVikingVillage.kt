package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivatedAbility
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BesiegedVikingVillage = card("Besieged Viking Village") {
    colorIdentity = ""
    typeLine = "Plane — Earth"
    oracleText = "All creatures have \"Boast — {1}: Put a +1/+1 counter on this creature.\" (Activate only if that creature attacked this turn and only once each turn.)\nWhenever chaos ensues, put an indestructible counter on target creature you control that attacked this turn."

    staticAbility {
        ability = GrantActivatedAbility(
            ActivatedAbility(
                cost = Costs.Mana("{1}"),
                effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self),
                isBoast = true,
                restrictions = listOf(
                    ActivationRestriction.OncePerTurn,
                    ActivationRestriction.OnlyIfCondition(Conditions.SourceAttackedThisTurn),
                ),
            ),
            GroupFilter.AllCreatures,
        )
    }

    triggeredAbility {
        trigger = VariantTriggers.chaos()
        val attacker = target(TargetFilter(GameObjectFilter.Creature.youControl().attackedThisTurn()))
        effect = Effects.AddCounters(CounterType.INDESTRUCTIBLE, 1, attacker)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "570"
        artist = "Randy Gallegos"
        imageUri = "https://cards.scryfall.io/normal/front/8/b/8bb62bd5-79e5-4af0-aafd-c1bd53765c67.jpg?1783914485"
    }
}
