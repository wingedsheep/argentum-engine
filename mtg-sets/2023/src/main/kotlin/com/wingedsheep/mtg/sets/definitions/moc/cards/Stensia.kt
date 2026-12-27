package com.wingedsheep.mtg.sets.definitions.moc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.AbilityId
import com.wingedsheep.sdk.scripting.ActivatedAbility
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Stensia = card("Stensia") {
    colorIdentity = ""
    typeLine = "Plane — Innistrad"
    oracleText = "Whenever a creature deals damage to one or more players for the first time each turn, put a +1/+1 counter on it.\nWhenever chaos ensues, each creature you control gains \"{T}: This creature deals 1 damage to target player or planeswalker\" until end of turn."

    staticAbility {
        ability = GrantTriggeredAbility(
            ability = TriggeredAbility.create(
                trigger = Triggers.self.dealsDamage(Recipient.AnyPlayer),
                effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self),
                oncePerTurn = true
            ),
            filter = GroupFilter.AllCreatures
        )
    }

    triggeredAbility {
        trigger = VariantTriggers.chaos()
        effect = Effects.GrantActivatedAbilityToGroup(
            ActivatedAbility(
                id = AbilityId.next(),
                cost = Costs.Tap,
                effect = Effects.DealDamage(1, EffectTarget.ContextTarget(0)),
                targetRequirements = listOf(Targets.PlayerOrPlaneswalker)
            )
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "159"
        artist = "Vincent Proce"
        imageUri = "https://cards.scryfall.io/normal/front/c/3/c31b0240-38c7-4f0b-a851-cbfdfee9d193.jpg?1783917208"
        ruling("2012-06-01", "Unlike the Vampires in the Innistrad(TM) block, Stensia's ability triggers whenever a creature deals any damage, not just combat damage.")
        ruling("2012-06-01", "Each creature can have only one +1/+1 counter put on it this way per turn.")
    }
}
