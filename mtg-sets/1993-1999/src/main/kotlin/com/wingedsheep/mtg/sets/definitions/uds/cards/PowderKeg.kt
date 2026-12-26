package com.wingedsheep.mtg.sets.definitions.uds.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.values.CardNumericProperty

val PowderKeg = card("Powder Keg") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "At the beginning of your upkeep, you may put a fuse counter on this artifact.\n" +
        "{T}, Sacrifice this artifact: Destroy each artifact and creature with mana value equal to the " +
        "number of fuse counters on this artifact."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.May(Effects.AddCounters(CounterType.FUSE, 1, EffectTarget.Self))
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.SacrificeSelf)
        effect = Effects.DestroyAll(
            GameObjectFilter.CreatureOrArtifact.compareNumericProperty(
                CardNumericProperty.MANA_VALUE, ComparisonOperator.EQ,
                DynamicAmounts.lastKnownSourceCounters(CounterType.FUSE)
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "136"
        artist = "Dan Frazier"
        imageUri = "https://cards.scryfall.io/normal/front/4/d/4d9715c2-9036-4ae2-a5b4-1b190d50c963.jpg?1783946055"
        ruling("2004-10-04", "Only destroys artifacts and creatures with exactly the specified cost. It does not mean “less than or equal to”.")
        ruling("2004-10-04", "Putting on a counter is optional. If you forget, you can’t go back later even if it is something you usually do.")
    }
}
