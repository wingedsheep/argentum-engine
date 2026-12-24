package com.wingedsheep.mtg.sets.definitions.onc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val UrtetRemnantOfMemnarch = card("Urtet, Remnant of Memnarch") {
    manaCost = "{3}"
    colorIdentity = "WUBRG"
    typeLine = "Legendary Artifact Creature — Myr"
    power = 2
    toughness = 2
    oracleText = "Whenever you cast a Myr spell, create a 1/1 colorless Myr artifact creature token.\n" +
        "At the beginning of combat on your turn, untap each Myr you control.\n" +
        "{W}{U}{B}{R}{G}, {T}: Put three +1/+1 counters on each Myr you control. Activate only during your " +
        "turn."

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Any.withSubtype("Myr"))
        effect = Effects.CreateToken(
            power = 1, toughness = 1, count = 1,
            creatureTypes = setOf("Myr"),
            artifactToken = true,
            imageUri = "https://cards.scryfall.io/normal/front/1/9/195b7790-7d01-48f4-a3d9-84ea94fc79ef.jpg?1783918171"
        )
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        effect = Patterns.Group.untapGroup(GroupFilter(GameObjectFilter.Permanent.withSubtype("Myr").youControl()))
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{W}{U}{B}{R}{G}"), Costs.Tap)
        effect = Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.Permanent.withSubtype("Myr").youControl()),
            Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 3, EffectTarget.IterationEntity)
        )
        restrictions = listOf(ActivationRestriction.OnlyIfCondition(Conditions.IsYourTurn))
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "28"
        artist = "Simon Dominic"
        imageUri = "https://cards.scryfall.io/normal/front/7/a/7aa01ab4-26b0-49dc-8514-b3850d355a21.jpg?1783918152"
    }
}
