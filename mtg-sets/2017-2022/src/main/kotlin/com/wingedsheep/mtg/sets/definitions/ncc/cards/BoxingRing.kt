package com.wingedsheep.mtg.sets.definitions.ncc.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.predicates.StatePredicate
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BoxingRing = card("Boxing Ring") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Artifact"
    oracleText = "Whenever a creature you control enters, it fights up to one target creature you don't control " +
        "with the same mana value.\n" +
        "{T}: Create a Treasure token. Activate only if you control a creature that fought this turn."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl()).enters()
        val t = target(TargetFilter(GameObjectFilter.Creature.youDontControl().manaValueEqualsDynamic(DynamicAmounts.triggeringManaValue())), optional = true)
        effect = Effects.Fight(EffectTarget.TriggeringEntity, t)
    }

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.CreateTreasure()
        restrictions = listOf(ActivationRestriction.OnlyIfCondition(Conditions.YouControl(GameObjectFilter.Creature.withStatePredicate(StatePredicate.FoughtThisTurn))))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "91"
        artist = "James Paick"
        imageUri = "https://cards.scryfall.io/normal/front/a/d/ade9e358-0379-4ad3-a580-4ed0fe770ed2.jpg?1783923342"
        ruling("2022-04-29", "You may activate Boxing Ring's last ability if you control a creature that fought due to any effect, not just a creature that fought in the Boxing Ring.")
        ruling("2022-04-29", "If the only creature you controlled that fought this turn died due to that fight, you can't activate Boxing Ring's last ability. Only winners get prizes!")
    }
}
