package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val JunkGolem = card("Junk Golem") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Golem"
    power = 0
    toughness = 0
    oracleText = "This creature enters with three +1/+1 counters on it.\n" +
        "At the beginning of your upkeep, sacrifice this creature unless you remove a +1/+1 counter from it.\n" +
        "{1}, Discard a card: Put a +1/+1 counter on this creature."

    replacementEffect(EntersWithCounters(CounterType.PLUS_ONE_PLUS_ONE, 3, selfOnly = true))

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.PayOrSuffer(
            cost = Costs.pay.RemoveCounters(
                counterType = CounterType.PLUS_ONE_PLUS_ONE,
                filter = GameObjectFilter.Permanent.sourceItself()
            ),
            suffer = Effects.SacrificeTarget(EffectTarget.Self)
        )
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.Discard())
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "300"
        artist = "Brian Snõddy"
        imageUri = "https://cards.scryfall.io/normal/front/c/9/c9410da0-5693-456f-afa8-cb92ac176847.jpg?1783945204"
    }
}
