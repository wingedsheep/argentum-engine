package com.wingedsheep.mtg.sets.definitions.c14.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BreachingLeviathan = card("Breaching Leviathan") {
    manaCost = "{7}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Leviathan"
    power = 9
    toughness = 9
    oracleText = "When this creature enters, if you cast it from your hand, tap all nonblue creatures. Those " +
        "creatures don't untap during their controllers' next untap steps."

    triggeredAbility {
        trigger = Triggers.self.enters()
        interveningIf = Conditions.YouCastIt(Zone.HAND)
        effect = Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.Creature.notColor(Color.BLUE)),
            Effects.Tap(EffectTarget.IterationEntity) then Effects.GrantKeyword(
                AbilityFlag.DOESNT_UNTAP,
                EffectTarget.IterationEntity,
                Duration.UntilAfterAffectedControllersNextUntap(),
            ),
        )
        description = "When this creature enters, if you cast it from your hand, tap all nonblue creatures. " +
            "Those creatures don't untap during their controllers' next untap steps."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "12"
        artist = "Tomasz Jedruszek"
        flavorText = "These waters remain uncharted, but not for lack of trying."
        imageUri = "https://cards.scryfall.io/normal/front/e/0/e02e3d91-7723-46b8-a393-855b6e89d877.jpg?1783938873"
        ruling("2014-11-07", "The triggered ability affects all nonblue creatures, including those you control.")
        ruling("2014-11-07", "The triggered ability tracks the creatures, but not their controllers. If any of the creatures changes controllers before its original controller’s next untap step has come around, that creature won’t untap during its new controller’s next untap step.")
    }
}
