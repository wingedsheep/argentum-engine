package com.wingedsheep.mtg.sets.definitions.moc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val FiligreeVector = card("Filigree Vector") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Artifact Creature — Phyrexian Construct"
    power = 1
    toughness = 1
    oracleText = "When this creature enters, put a +1/+1 counter on each of any number of target creatures and a " +
        "charge counter on each of any number of target artifacts.\n" +
        "{1}, {T}, Sacrifice another artifact: Proliferate. (Choose any number of permanents and/or " +
        "players, then give each another counter of each kind already there.)"

    triggeredAbility {
        trigger = Triggers.self.enters()
        val creatures = targets(TargetFilter.Creature, unlimited = true)
        val artifacts = targets(TargetFilter.Artifact, unlimited = true)
        effect = Effects.ForEachTargetOf(
            creatures, Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.IterationEntity)
        ) then Effects.ForEachTargetOf(
            artifacts, Effects.AddCounters(CounterType.CHARGE, 1, EffectTarget.IterationEntity)
        )
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.Tap, Costs.SacrificeAnother(GameObjectFilter.Artifact))
        effect = Effects.Proliferate()
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "15"
        artist = "Lorenzo Mastroianni"
        imageUri = "https://cards.scryfall.io/normal/front/9/7/97fb9c9a-2278-42d0-9632-3a7e8faff74d.jpg?1783917289"
        ruling("2023-04-14", "You may choose an artifact creature as a target for both parts of the triggered ability. It will get a +1/+1 counter and a charge counter.")
    }
}
