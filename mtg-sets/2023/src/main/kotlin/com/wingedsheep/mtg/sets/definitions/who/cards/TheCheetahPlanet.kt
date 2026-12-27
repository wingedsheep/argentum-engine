package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedTriggeredAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TheCheetahPlanet = card("The Cheetah Planet") {
    colorIdentity = ""
    typeLine = "Plane — Outside Mutter's Spiral"
    oracleText = "When you planeswalk to The Cheetah Planet and at the beginning of your upkeep, put two +1/+1 counters on target non-Cat creature you control. It becomes a Cat in addition to its other types.\nWhenever chaos ensues, all Cats gain provoke until end of turn. (Whenever a Cat attacks, its controller may have target creature defending player controls untap and block it if able.)"

    triggeredAbility {
        trigger = Triggers.or(VariantTriggers.planeswalkTo(), Triggers.you.beginningOf(Step.UPKEEP))
        val creature = target(TargetFilter(GameObjectFilter.Creature.youControl().notSubtype(Subtype("Cat"))))
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 2, creature) then
            Effects.AddCreatureType("Cat", creature)
    }

    triggeredAbility {
        trigger = VariantTriggers.chaos()
        effect = Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.Permanent.withSubtype("Cat")),
            Effects.GrantKeyword(Keyword.PROVOKE, EffectTarget.IterationEntity) then
                Effects.GrantTriggeredAbility(
                    grantedTriggeredAbility {
                        trigger = Triggers.self.attacks()
                        val blocker = target(TargetFilter(GameObjectFilter.Creature.defendingPlayerControls()))
                        effect = Effects.May(Effects.Provoke(blocker))
                    },
                    EffectTarget.IterationEntity,
                ),
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "574"
        artist = "Andreas Rocha"
        imageUri = "https://cards.scryfall.io/normal/front/4/b/4b6bd680-18c6-46d9-b747-825fb0fee6dd.jpg?1783914475"
    }
}
