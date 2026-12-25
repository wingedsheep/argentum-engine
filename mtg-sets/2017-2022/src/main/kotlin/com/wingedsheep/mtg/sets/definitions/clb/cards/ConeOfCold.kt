package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.PermanentsEnterTapped
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ConeOfCold = card("Cone of Cold") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Roll a d20.\n" +
        "1—9 | Tap all creatures your opponents control.\n" +
        "10—19 | Tap all creatures your opponents control. Those creatures don't untap during their " +
        "controllers' next untap steps.\n" +
        "20 | Tap all creatures your opponents control. Those creatures don't untap during their " +
        "controllers' next untap steps. Until your next turn, creatures your opponents control enter tapped."

    spell {
        effect = Effects.Pipeline {
            val result = rollDiceResult(sides = 20)
            run(Effects.If(Conditions.CompareAmounts(result.amount, ComparisonOperator.LTE, DynamicAmounts.fixed(9)), Patterns.Group.tapAll(GroupFilter.AllCreaturesOpponentsControl), Effects.If(Conditions.CompareAmounts(result.amount, ComparisonOperator.LTE, DynamicAmounts.fixed(19)), Effects.ForEachInGroup(GroupFilter.AllCreaturesOpponentsControl, Effects.Tap(EffectTarget.IterationEntity) then Effects.GrantKeyword(AbilityFlag.DOESNT_UNTAP, EffectTarget.IterationEntity, Duration.UntilAfterAffectedControllersNextUntap())), Effects.ForEachInGroup(GroupFilter.AllCreaturesOpponentsControl, Effects.Tap(EffectTarget.IterationEntity) then Effects.GrantKeyword(AbilityFlag.DOESNT_UNTAP, EffectTarget.IterationEntity, Duration.UntilAfterAffectedControllersNextUntap())) then Effects.GrantReplacementEffect(PermanentsEnterTapped(EventPattern.ZoneChangeEvent(filter = GameObjectFilter.Creature.opponentControls(), to = Zone.BATTLEFIELD)), duration = Duration.UntilYourNextTurn))))
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "61"
        artist = "Kim Sokol"
        imageUri = "https://cards.scryfall.io/normal/front/d/0/d010948a-d3f8-4ce3-9c9b-6e905a3f7087.jpg?1783922795"
    }
}
