package com.wingedsheep.mtg.sets.definitions.fic.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedTriggeredAbility
import com.wingedsheep.sdk.dsl.minus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ConformerShuriken = card("Conformer Shuriken") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Legendary Artifact — Equipment"
    oracleText = "Equipped creature has \"Whenever this creature attacks, tap target creature defending player " +
        "controls. If that creature has greater power than this creature, put a number of +1/+1 counters " +
        "on this creature equal to the difference.\"\n" +
        "Equip {2}"

    staticAbility {
        ability = GrantTriggeredAbility(
            grantedTriggeredAbility {
                trigger = Triggers.self.attacks()
                val t = target(TargetFilter(GameObjectFilter.Creature.defendingPlayerControls()))
                effect = Effects.Tap(t) then
                    Effects.If(Conditions.CompareAmounts(DynamicAmounts.targetPower(), ComparisonOperator.GT, DynamicAmounts.sourcePower()), Effects.AddDynamicCounters(CounterType.PLUS_ONE_PLUS_ONE, DynamicAmounts.targetPower() - DynamicAmounts.sourcePower(), EffectTarget.Self))
            }
        )
    }

    equipAbility("{2}")

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "98"
        artist = "Nakamura8"
        imageUri = "https://cards.scryfall.io/normal/front/0/1/019615fa-4bec-41e8-9c4c-2c6f91bdefb2.jpg?1783906341"
    }
}
