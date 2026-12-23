package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedActivatedAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DreadWight = card("Dread Wight") {
    manaCost = "{3}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Zombie"
    power = 3
    toughness = 4
    oracleText = "At end of combat, put a paralyzation counter on each creature blocking or blocked by this " +
        "creature and tap those creatures. Each of those creatures doesn't untap during its controller's " +
        "untap step for as long as it has a paralyzation counter on it. Each of those creatures gains " +
        "\"{4}: Remove a paralyzation counter from this creature.\""

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.END_COMBAT)
        val creature = EffectTarget.IterationEntity
        val counter = CounterType.PARALYZATION
        effect = Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.Creature.blockingOrBlockedBySource()),
            Effects.AddCounters(counter, 1, creature) then
                Effects.Tap(creature) then
                Effects.GrantKeyword(AbilityFlag.DOESNT_UNTAP, creature, Duration.WhileAffectedHasCounter(counter)) then
                Effects.GrantActivatedAbility(
                    ability = grantedActivatedAbility {
                        cost = Costs.Mana("{4}")
                        effect = Effects.RemoveCounters(counter, 1, EffectTarget.Self)
                        description = "{4}: Remove a paralyzation counter from this creature."
                    },
                    target = creature,
                    duration = Duration.Permanent
                )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "122"
        artist = "Daniel Gelon"
        imageUri = "https://cards.scryfall.io/normal/front/6/5/65d332e2-4b2d-4131-84f7-862cb138c477.jpg?1783947504"
    }
}
